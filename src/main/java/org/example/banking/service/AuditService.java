package org.example.banking.service;

import org.example.banking.entity.Transactionlogentity;
import org.example.banking.repository.Transactionlog;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class AuditService {

    private final Transactionlog repo;

    public AuditService(Transactionlog repo) {
        this.repo = repo;
    }

    /** Joins the caller's transaction if there is one (success), otherwise commits alone (failure). */
    @Transactional
    public void audit(String from, String to, BigDecimal amount, String status, String message) {
        Transactionlogentity entry = new Transactionlogentity();
        entry.setFromAcoount(from);
        entry.setToAccount(to);
        entry.setAmount(amount);
        entry.setStatus(status);
        entry.setMessage(message);
        repo.save(entry);
    }
}
