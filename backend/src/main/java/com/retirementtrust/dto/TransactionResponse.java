package com.retirementtrust.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record TransactionResponse(
        Long id,
        String transactionType,
        BigDecimal amount,
        BigDecimal balanceAfter,
        String reference,
        Long goalId,
        String goalName,
        Instant createdAt
) {}
