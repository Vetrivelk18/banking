# Banking: secure money transfer API

Spring Boot REST API for accounts and transfers, with an Angular frontend.

**Stack:** Java 17, Spring Boot 4, Spring Security (JWT), Spring Data JPA, PostgreSQL, Angular, Docker

## Design decisions

| Problem | Approach |
|---|---|
| Two transfers read the same balance and overspend | `SELECT ... FOR UPDATE` on both accounts |
| A→B and B→A deadlock | Always lock the smaller account number first |
| A client retries after a timeout | `Idempotency-Key` header, checked under the sender's lock, backed by a unique constraint |
| Spending from someone else's account | Ownership check before any lock is taken |
| Failed attempts vanish on rollback | Failure audit is written after the rollback, in its own transaction |

## Run it

```bash
cp .env.example .env          # then fill in the two blank values
docker compose up --build     # API on http://localhost:8080
```

Without Docker for the app: `docker compose up -d postgres`, then
`set -a; source .env; set +a; ./mvnw spring-boot:run`.

Frontend: `cd banking-frontend && npm install && npm start`.

## Test it

Tests use a real, throwaway PostgreSQL, because row locks are what they check.

```bash
docker compose --env-file .env --profile test up -d postgres-test
./mvnw test
```

## API

| Endpoint | Body |
|---|---|
| `POST /auth/register` | `email`, `password` (8 to 72 characters) |
| `POST /auth/login` | `email`, `password`; returns `token` |
| `POST /api/account/create` | `holderName`, `mobileNo`, `dob` |
| `POST /api/transfer` | `fromAccount`, `toAccount`, `amount`, plus an `Idempotency-Key` header |

New accounts start with the demo balance set by `banking.opening-balance`.

Transfer errors: `403` not your account, `404` unknown recipient, `409` key reused for a different
transfer, `422` insufficient balance.
