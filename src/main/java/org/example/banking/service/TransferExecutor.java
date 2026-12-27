package org.example.banking.service;

import org.example.banking.dto.TransferRequest;
import org.example.banking.dto.TransferResponse;
import org.example.banking.entity.Account;
import org.example.banking.entity.Transfer;
import org.example.banking.exception.ApiException;
import org.example.banking.repository.AccountRepo;
import org.example.banking.repository.TransferRepo;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

/** Moves the money. Everything here commits or rolls back together. */
@Service
public class TransferExecutor {

    private final AccountRepo accounts;
    private final TransferRepo transfers;
    private final AuditService auditService;

    public TransferExecutor(AccountRepo accounts, TransferRepo transfers, AuditService auditService) {
        this.accounts = accounts;
        this.transfers = transfers;
        this.auditService = auditService;
    }

    @Transactional
    public TransferResponse execute(String userEmail, String idempotencyKey, TransferRequest request) {
        String fromNo = request.getFromAccount();
        String toNo = request.getToAccount();
        BigDecimal amount = request.getAmount().setScale(2);

        if (fromNo.equals(toNo)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Same account transfer not allowed");
        }
        // Before any locking, so nobody can hold locks on accounts that are not theirs.
        // An unknown account gets the same answer, so this does not reveal which ones exist.
        if (!accounts.existsByAccountNoAndUser_Email(fromNo, userEmail)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You can only transfer from your own account");
        }

        // Always lock the smaller account number first. Otherwise A->B and B->A at the same
        // moment could each hold one row and wait for the other: a deadlock.
        boolean fromFirst = fromNo.compareTo(toNo) < 0;
        Optional<Account> first = accounts.findAccountWithLockingByAccountNo(fromFirst ? fromNo : toNo);
        Optional<Account> second = accounts.findAccountWithLockingByAccountNo(fromFirst ? toNo : fromNo);
        Account from = (fromFirst ? first : second)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "From account not found"));
        Account to = (fromFirst ? second : first)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "To account not found"));

        // Checked while holding the sender's lock, so a retry sees the first attempt's result.
        Optional<Transfer> previous = transfers.findByFromAccountAndIdempotencyKey(fromNo, idempotencyKey);
        if (previous.isPresent()) {
            return replay(previous.get(), toNo, amount);
        }

        if (from.getBalance().compareTo(amount) < 0) {
            throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY, "Insufficient balance");
        }

        from.setBalance(from.getBalance().subtract(amount));
        to.setBalance(to.getBalance().add(amount));

        Transfer transfer = transfers.save(
                new Transfer(UUID.randomUUID().toString(), idempotencyKey, fromNo, toNo, amount));
        auditService.audit(fromNo, toNo, amount, "SUCCESS", "Transfer " + transfer.getReference());
        return toResponse(transfer);
    }

    private TransferResponse replay(Transfer previous, String toNo, BigDecimal amount) {
        if (!previous.getToAccount().equals(toNo) || previous.getAmount().compareTo(amount) != 0) {
            throw new ApiException(HttpStatus.CONFLICT, "Idempotency-Key was already used for a different transfer");
        }
        return toResponse(previous);
    }

    private static TransferResponse toResponse(Transfer t) {
        return new TransferResponse(t.getReference(), t.getFromAccount(), t.getToAccount(), t.getAmount());
    }
}
