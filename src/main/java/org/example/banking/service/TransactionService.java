package org.example.banking.service;

import org.example.banking.dto.TransferRequest;
import org.example.banking.entity.Account;
import org.example.banking.repository.AccountRepo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class TransactionService {

    private final AccountRepo repo;
    private final AuditService auditService;

    public TransactionService(AccountRepo repo, AuditService auditService) {
        this.repo = repo;
        this.auditService = auditService;
    }

    @Transactional
    public String transfer(TransferRequest request) {

        // ❌ Same account check
        if (request.getFromAccount().equals(request.getToAccount())) {
            throw new RuntimeException("Same account transfer not allowed");
        }

        try {
            Account from = repo.findByAccountNo(request.getFromAccount())
                    .orElseThrow(() -> new RuntimeException("From account not found"));

            Account to = repo.findByAccountNo(request.getToAccount())
                    .orElseThrow(() -> new RuntimeException("To account not found"));

            BigDecimal amount = request.getAmount();

            // ❌ Insufficient balance
            if (from.getBalance().compareTo(amount) < 0) {
                throw new RuntimeException("Insufficient balance");
            }

            // ✅ Transfer logic
            from.setBalance(from.getBalance().subtract(amount));
            to.setBalance(to.getBalance().add(amount));

            repo.save(from);
            repo.save(to);

            auditService.audit(
                    from.getAccountNo(),
                    to.getAccountNo(),
                    amount,
                    "SUCCESS",
                    "Amount was successfully transfered"
            );

            return "Transfer successful";

        } catch (Exception e) {

            String reason = (e.getMessage() != null) ? e.getMessage() : "Unexpected error";
            auditService.audit(
                    request.getFromAccount(),
                    request.getToAccount(),
                    request.getAmount(),
                    "FAILED",
                    reason
            );

            throw e;
        }
    }
}