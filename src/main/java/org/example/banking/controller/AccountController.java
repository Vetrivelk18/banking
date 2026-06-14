package org.example.banking.controller;

import jakarta.validation.Valid;
import org.example.banking.dto.AccountRequest;
import org.example.banking.dto.AccountResponse;
import org.example.banking.service.AccountCreation;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/account")
public class AccountController {

    private final AccountCreation service;

    public AccountController(AccountCreation service) {
        this.service = service;
    }

    @PostMapping("/create")
    public AccountResponse create(@Valid @RequestBody AccountRequest request) {

        System.out.println(">>> CONTROLLER HIT");
       // System.out.println("AccountNo: " + request.getAccountNo());

        System.out.println("HolderName: " + request.getHolderName());
        System.out.println("Balance: " + request.getBalance());

        return service.createAccount(request);
    }
}