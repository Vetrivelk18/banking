package org.example.banking.service;

import org.example.banking.dto.AccountRequest;
import org.example.banking.dto.AccountResponse;
import org.example.banking.entity.Account;
import org.example.banking.repository.AccountRepo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccountCreation {

    private final AccountRepo repo;

    public AccountCreation(AccountRepo repo) {
        this.repo = repo;
    }

    @Transactional
    public AccountResponse createAccount(AccountRequest request) {
        System.out.println(">>> SERVICE HIT: Automating account generation");

        // 1. Generate the unique account number internally
        String generatedNo = generateUniqueAccountNo();

        // 2. Map request and generated number to Entity
        Account acc = new Account();
        acc.setAccountNo(generatedNo);
        acc.setHolderName(request.getHolderName());
        acc.setBalance(request.getBalance());

        System.out.println(">>> SAVING ACCOUNT: " + generatedNo);
        Account saved = repo.save(acc);

        return new AccountResponse(
                saved.getAccountNo(),
                saved.getHolderName(),
                saved.getBalance()
        );
    }

    private String generateUniqueAccountNo() {
        // Generates a simple ID with a "BK-" prefix and current timestamp [cite: 38, 59]
        // Note: In high-concurrency, consider a Database Sequence [cite: 62, 63]
        return "BK-" + System.currentTimeMillis();
    }
}