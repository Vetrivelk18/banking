package org.example.banking.service;

import org.example.banking.dto.AccountRequest;
import org.example.banking.dto.AccountResponse;
import org.example.banking.entity.Account;
import org.example.banking.entity.User;
import org.example.banking.repository.AccountRepo;
import org.example.banking.repository.Useraccount;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccountCreation {

    private final AccountRepo accountRepo;
    private final Useraccount userRepo;

    public AccountCreation(AccountRepo accountRepo,
                           Useraccount userRepo) {
        this.accountRepo = accountRepo;
        this.userRepo = userRepo;
    }

    @Transactional
    public AccountResponse createAccount(AccountRequest request) {

        // Logged-in user's email from JWT
        String email = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        // Fetch logged-in user
        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Allow only one account per user
        if (accountRepo.existsByUser(user)) {
            throw new RuntimeException("Account already exists for this user");
        }

        // Create new account
        Account account = new Account();

        account.setAccountNo(generateAccountNumber());
        account.setHolderName(request.getHolderName());
        account.setBalance(request.getBalance());
        account.setMobileNo(request.getMobileNo());
        account.setDob(request.getDob());

        // Link account with logged-in user
        account.setUser(user);

        Account saved = accountRepo.save(account);

        return new AccountResponse(
                saved.getAccountNo(),
                saved.getHolderName(),
                saved.getBalance(),
                saved.getMobileNo(),
                saved.getDob()
        );
    }

    private String generateAccountNumber() {
        return "BK-" + System.currentTimeMillis();
    }
}