package org.example.banking;

import org.example.banking.entity.Account;
import org.example.banking.entity.Transactionlogentity;
import org.example.banking.repository.AccountRepo;
import org.example.banking.repository.Transactionlog;
import org.example.banking.repository.TransferRepo;
import org.example.banking.repository.Useraccount;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;

/** Real HTTP calls against a real PostgreSQL, because row locks are what is being tested. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class TransferIntegrationTest {

    @Value("${local.server.port}")
    int port;
    @Autowired
    AccountRepo accounts;
    @Autowired
    Useraccount users;
    @Autowired
    TransferRepo transfers;
    @Autowired
    Transactionlog auditLog;

    private final HttpClient http = HttpClient.newHttpClient();
    private Customer asha;
    private Customer ravi;

    record Customer(String token, String accountNo) {
    }

    @BeforeEach
    void twoCustomersWith1000Each() throws Exception {
        transfers.deleteAll();
        auditLog.deleteAll();
        accounts.deleteAll();
        users.deleteAll();
        asha = customer("asha@example.com");
        ravi = customer("ravi@example.com");
    }

    @Test
    void movesMoneyAndWritesTheAuditRecord() throws Exception {
        assertThat(transfer(asha, asha, ravi, "250.50", "k1").statusCode()).isEqualTo(200);

        assertBalance(asha, "749.50");
        assertBalance(ravi, "1250.50");
        assertThat(auditLog.findAll()).extracting(Transactionlogentity::getStatus).containsExactly("SUCCESS");
    }

    @Test
    void simultaneousTransfersCannotOverspend() throws Exception {
        // 20 transfers of 100 from a balance of 1000: exactly 10 can succeed.
        List<Integer> statuses = atTheSameTime(20,
                i -> transfer(asha, asha, ravi, "100", "k" + i).statusCode());

        assertThat(statuses).filteredOn(s -> s == 200).hasSize(10);
        assertThat(statuses).filteredOn(s -> s == 422).hasSize(10);
        assertBalance(asha, "0");
        assertBalance(ravi, "2000");
    }

    @Test
    void oppositeTransfersDoNotDeadlock() throws Exception {
        List<Integer> statuses = atTheSameTime(20, i -> i % 2 == 0
                ? transfer(asha, asha, ravi, "10", "k" + i).statusCode()
                : transfer(ravi, ravi, asha, "10", "k" + i).statusCode());

        assertThat(statuses).containsOnly(200);
        assertBalance(asha, "1000");
        assertBalance(ravi, "1000");
    }

    @Test
    void cannotSpendFromSomeoneElsesAccount() throws Exception {
        assertThat(transfer(ravi, asha, ravi, "100", "k1").statusCode()).isEqualTo(403);

        assertBalance(asha, "1000");
        assertThat(auditLog.findAll()).extracting(Transactionlogentity::getStatus).containsExactly("FAILED");
    }

    @Test
    void retriesWithTheSameKeyMoveMoneyOnce() throws Exception {
        List<String> bodies = atTheSameTime(5, i -> transfer(asha, asha, ravi, "100", "same-key").body());

        assertThat(bodies.stream().distinct()).hasSize(1);
        assertBalance(asha, "900");
        assertThat(transfer(asha, asha, ravi, "200", "same-key").statusCode()).isEqualTo(409);
        assertBalance(asha, "900");
    }

    @Test
    void failedTransferChangesNothingButIsAudited() throws Exception {
        assertThat(transfer(asha, asha, ravi, "5000", "k1").statusCode()).isEqualTo(422);

        assertBalance(asha, "1000");
        assertBalance(ravi, "1000");
        assertThat(transfers.count()).isZero();
        assertThat(auditLog.findAll()).extracting(Transactionlogentity::getMessage)
                .containsExactly("Insufficient balance");
    }

    @Test
    void requiresALogin() throws Exception {
        Customer nobody = new Customer("not-a-token", asha.accountNo());
        assertThat(transfer(nobody, asha, ravi, "1", "k1").statusCode()).isEqualTo(401);
    }

    // ------------------------------------------------------------------ helpers

    interface Attempt<T> {
        T run(int i) throws Exception;
    }

    private <T> List<T> atTheSameTime(int n, Attempt<T> attempt) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(n);
        try {
            CountDownLatch start = new CountDownLatch(1);
            List<Future<T>> futures = new ArrayList<>();
            for (int i = 0; i < n; i++) {
                int id = i;
                Callable<T> task = () -> {
                    start.await();
                    return attempt.run(id);
                };
                futures.add(pool.submit(task));
            }
            start.countDown();
            List<T> results = new ArrayList<>();
            for (Future<T> future : futures) {
                results.add(future.get(30, TimeUnit.SECONDS));
            }
            return results;
        } finally {
            pool.shutdownNow();
        }
    }

    /** The request also asks for a huge balance, which the server must ignore. */
    private Customer customer(String email) throws Exception {
        String login = "{\"email\":\"%s\",\"password\":\"%s\"}".formatted(email, UUID.randomUUID());
        assertThat(post("/auth/register", null, null, login).statusCode()).isEqualTo(200);
        String token = field(post("/auth/login", null, null, login).body(), "token");
        HttpResponse<String> created = post("/api/account/create", token, null, """
                {"holderName":"Test","mobileNo":"9876543210","dob":"2000-01-01","balance":999999}""");
        assertThat(created.statusCode()).isEqualTo(200);
        return new Customer(token, field(created.body(), "accountNo"));
    }

    private HttpResponse<String> transfer(Customer caller, Customer from, Customer to, String amount, String key)
            throws Exception {
        return post("/api/transfer", caller.token(), key,
                "{\"fromAccount\":\"%s\",\"toAccount\":\"%s\",\"amount\":%s}"
                        .formatted(from.accountNo(), to.accountNo(), amount));
    }

    private HttpResponse<String> post(String path, String token, String key, String body) throws Exception {
        HttpRequest.Builder request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body));
        if (token != null) {
            request.header("Authorization", "Bearer " + token);
        }
        if (key != null) {
            request.header("Idempotency-Key", key);
        }
        return http.send(request.build(), HttpResponse.BodyHandlers.ofString());
    }

    private static String field(String json, String name) {
        Matcher matcher = Pattern.compile("\"" + name + "\"\\s*:\\s*\"([^\"]+)\"").matcher(json);
        assertThat(matcher.find()).as("%s in %s", name, json).isTrue();
        return matcher.group(1);
    }

    private void assertBalance(Customer customer, String expected) {
        Account account = accounts.findByAccountNo(customer.accountNo()).orElseThrow();
        assertThat(account.getBalance()).isEqualByComparingTo(new BigDecimal(expected));
    }
}
