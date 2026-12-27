package org.example.banking.dto;

import java.math.BigDecimal;

public record TransferResponse(String reference, String fromAccount, String toAccount, BigDecimal amount) {
}
