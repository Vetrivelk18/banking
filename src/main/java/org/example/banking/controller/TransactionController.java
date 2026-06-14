package org.example.banking.controller;

import jakarta.validation.Valid;
import org.example.banking.dto.TransferRequest;
import org.example.banking.service.TransactionService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class TransactionController {

    private final TransactionService service;

    public TransactionController(TransactionService service) {
        this.service = service;
    }

    @PostMapping("/transfer")
    public String transfer(@Valid @RequestBody TransferRequest request) {
        return service.transfer(request);
    }
}