package org.example.banking.controller;

import jakarta.validation.Valid;
import org.example.banking.dto.TransferRequest;
import org.example.banking.dto.TransferResponse;
import org.example.banking.exception.ApiException;
import org.example.banking.service.TransactionService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class TransactionController {

    private final TransactionService service;

    public TransactionController(TransactionService service) {
        this.service = service;
    }

    /** The client sends a new Idempotency-Key per transfer and repeats it when retrying. */
    @PostMapping("/transfer")
    public TransferResponse transfer(@RequestHeader("Idempotency-Key") String idempotencyKey,
                                     @Valid @RequestBody TransferRequest request,
                                     Authentication authentication) {
        if (idempotencyKey.isBlank() || idempotencyKey.length() > 100) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Idempotency-Key must be 1 to 100 characters");
        }
        return service.transfer(authentication.getName(), idempotencyKey, request);
    }
}
