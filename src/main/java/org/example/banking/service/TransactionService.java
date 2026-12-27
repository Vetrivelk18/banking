package org.example.banking.service;

import org.example.banking.dto.TransferRequest;
import org.example.banking.dto.TransferResponse;
import org.example.banking.exception.ApiException;
import org.springframework.stereotype.Service;

/**
 * Runs a transfer and records failures.
 *
 * <p>Deliberately not @Transactional: by the time the catch block runs, the transfer has rolled
 * back and released its connection, so the failure record commits on its own. Writing it from
 * inside the transfer with REQUIRES_NEW would need a second connection while holding the first,
 * and enough simultaneous transfers could then exhaust the pool and block each other.
 */
@Service
public class TransactionService {

    private final TransferExecutor executor;
    private final AuditService auditService;

    public TransactionService(TransferExecutor executor, AuditService auditService) {
        this.executor = executor;
        this.auditService = auditService;
    }

    public TransferResponse transfer(String userEmail, String idempotencyKey, TransferRequest request) {
        try {
            return executor.execute(userEmail, idempotencyKey, request);
        } catch (RuntimeException e) {
            String reason = e instanceof ApiException ? e.getMessage() : "Unexpected error";
            try {
                auditService.audit(request.getFromAccount(), request.getToAccount(),
                        request.getAmount(), "FAILED", reason);
            } catch (RuntimeException auditFailure) {
                e.addSuppressed(auditFailure); // keep the original error
            }
            throw e;
        }
    }
}
