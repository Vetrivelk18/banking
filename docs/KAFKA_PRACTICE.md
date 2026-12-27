# Kafka hands-on: transfer notifications

Goal: after a transfer commits, publish an event. A consumer saves a notification for it.
Type the code yourself, and do the "Break it" steps: they are what interviewers ask about.

    transfer commits -> topic transfers.completed -> consumer -> notification table
                                                       | fails 3 times
                                                       v
                                              transfers.completed-dlt

Work on your own branch: `git checkout -b kafka-notifications`

## Step 1. Kafka without Java

```bash
docker compose --profile kafka up -d kafka
docker compose exec kafka bash
cd /opt/kafka/bin
./kafka-topics.sh --bootstrap-server localhost:9092 --create --topic practice --partitions 3
./kafka-console-producer.sh --bootstrap-server localhost:9092 --topic practice \
  --property parse.key=true --property key.separator=:
```

Type `BK-1:first`, `BK-1:second`, `BK-2:hello`. In a second terminal, inside the container:

```bash
./kafka-console-consumer.sh --bootstrap-server localhost:9092 --topic practice --group g1 \
  --from-beginning --property print.key=true --property print.partition=true
./kafka-consumer-groups.sh --bootstrap-server localhost:9092 --describe --group g1
```

**Break it:** start a second consumer in group `g1`, then a third in group `g2`. Send more messages.
**Explain:** Why do both `BK-1` messages share a partition? What did `g2` receive, and why?
What is lag? What happens to a fourth consumer in a group with three partitions?

## Step 2. Producer

Add to `pom.xml`: `spring-boot-starter-kafka`, and `spring-boot-starter-kafka-test` with test scope
(both `org.springframework.boot`, no version). Add under `spring:` in `application.yml`:

```yaml
  kafka:
    bootstrap-servers: ${KAFKA_SERVERS:localhost:9092}
    producer:
      acks: all
      properties:
        max.block.ms: 3000      # otherwise a transfer waits up to 60s when Kafka is down
    consumer:
      group-id: notifications
      auto-offset-reset: earliest
```

Create a package `org.example.banking.event`:

```java
public record TransferCompleted(String eventId, String fromAccount, String toAccount, BigDecimal amount) {}
```

```java
@Configuration
public class KafkaTopics {
    public static final String COMPLETED = "transfers.completed";

    @Bean NewTopic completed() { return TopicBuilder.name(COMPLETED).partitions(3).replicas(1).build(); }
    @Bean NewTopic deadLetters() { return TopicBuilder.name(COMPLETED + "-dlt").partitions(3).replicas(1).build(); }
}
```

```java
@Component
public class TransferEventPublisher {
    private static final Logger log = LoggerFactory.getLogger(TransferEventPublisher.class);
    private final KafkaTemplate<String, String> kafka;
    private final JsonMapper json;                       // tools.jackson.databind.json.JsonMapper

    public TransferEventPublisher(KafkaTemplate<String, String> kafka, JsonMapper json) {
        this.kafka = kafka;
        this.json = json;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void publish(TransferCompleted event) {
        try {
            kafka.send(KafkaTopics.COMPLETED, event.fromAccount(), json.writeValueAsString(event))
                 .whenComplete((ok, error) -> {
                     if (error != null) log.error("Event {} was not published", event.eventId(), error);
                 });
        } catch (RuntimeException e) {
            log.error("Event {} was not published", event.eventId(), e);   // the money has already moved
        }
    }
}
```

In `TransferExecutor`, inject `ApplicationEventPublisher events`. Just before the final
`return toResponse(transfer)`:

```java
events.publishEvent(new TransferCompleted(transfer.getReference(), fromNo, toNo, amount));
```

Start the app, make a transfer, and watch `transfers.completed` with the console consumer.

**Break it:** try a transfer with insufficient balance. Then stop Kafka and make a valid transfer.
**Explain:** Why publish after commit and not before? Why is the key `fromAccount`?
When Kafka was down the money moved but the event was lost. Step 5 deals with that.

## Step 3. Consumer that handles duplicates

Create a `Notification` entity (`id`, unique `eventId`, `accountNo`, `message`) and a `NotificationRepo`
with `boolean existsByEventId(String eventId)`. Then:

```java
@Component
public class NotificationConsumer {
    private final NotificationRepo notifications;
    private final JsonMapper json;
    // constructor

    @KafkaListener(topics = KafkaTopics.COMPLETED)
    @Transactional
    public void on(String message) {
        TransferCompleted event = json.readValue(message, TransferCompleted.class);
        if (notifications.existsByEventId(event.eventId())) return;   // already handled
        notifications.save(new Notification(event.eventId(), event.toAccount(),
                "You received " + event.amount() + " from " + event.fromAccount()));
    }
}
```

**Break it:** stop the app and rewind the group, then start the app again. No duplicates should appear.

```bash
./kafka-consumer-groups.sh --bootstrap-server localhost:9092 --group notifications \
  --topic transfers.completed --reset-offsets --to-earliest --execute
```

Remove the `existsByEventId` line and repeat.
**Explain:** What does "at least once" mean? What does the unique constraint catch that the check cannot?

## Step 4. Retries and the dead-letter topic

```java
@Bean
DefaultErrorHandler errorHandler(KafkaTemplate<String, String> kafka) {
    return new DefaultErrorHandler(new DeadLetterPublishingRecoverer(kafka), new FixedBackOff(1000L, 2));
}
```

**Break it:** send `not json` to `transfers.completed` with the console producer, then a valid transfer.
The bad message should land in `transfers.completed-dlt` and the valid one should still be handled.
**Explain:** Without this, what would one bad message do to its partition? Which errors are not worth retrying?

## Step 5. Test it, then the outbox

Add this to `BankingApplicationTests` and `TransferIntegrationTest`, so tests start their own broker:

```java
@EmbeddedKafka(partitions = 3, bootstrapServersProperty = "spring.kafka.bootstrap-servers")
```

Write one test yourself: make a transfer, then wait until exactly one notification exists. Consuming
is asynchronous, so use Awaitility: `await().atMost(Duration.ofSeconds(10)).untilAsserted(...)`.
Clear the notification table in `@BeforeEach`.

**Stretch, the transactional outbox:** save the event to an `outbox` table inside the transfer's
transaction, and have a `@Scheduled` job send unsent rows and mark them sent. Now the event survives
Kafka being down. It can be sent twice, and step 3 already handles that.

## Resume line, once steps 1 to 5 work

> Published transfer events to **Kafka** after commit and built an idempotent consumer with retries and
> a dead-letter topic, tested with an embedded broker.

If you finish the stretch, change "after commit" to "through a transactional outbox".
