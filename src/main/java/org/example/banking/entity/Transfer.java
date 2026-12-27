package org.example.banking.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;

/** One completed transfer. The unique constraint means one key can move money only once per account. */
@Entity
@Table(name = "transfer", uniqueConstraints = @UniqueConstraint(
        name = "uk_transfer_account_key", columnNames = {"from_account", "idempotency_key"}))
public class Transfer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String reference;

    @Column(name = "idempotency_key", nullable = false, length = 100)
    private String idempotencyKey;

    @Column(name = "from_account", nullable = false)
    private String fromAccount;

    @Column(name = "to_account", nullable = false)
    private String toAccount;

    @Column(nullable = false)
    private BigDecimal amount;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    protected Transfer() {
    }

    public Transfer(String reference, String idempotencyKey, String fromAccount, String toAccount, BigDecimal amount) {
        this.reference = reference;
        this.idempotencyKey = idempotencyKey;
        this.fromAccount = fromAccount;
        this.toAccount = toAccount;
        this.amount = amount;
    }

    public String getReference() {
        return reference;
    }

    public String getFromAccount() {
        return fromAccount;
    }

    public String getToAccount() {
        return toAccount;
    }

    public BigDecimal getAmount() {
        return amount;
    }
}
