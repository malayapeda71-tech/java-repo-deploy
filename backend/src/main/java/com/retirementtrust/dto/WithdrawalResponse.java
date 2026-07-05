package com.retirementtrust.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record WithdrawalResponse(
        Long id,
        Long goalId,
        String goalName,
        BigDecimal requestedAmount,
        String scope,
        boolean premature,
        BigDecimal penalty,
        String status,
        String trusteeNote,
        Instant requestedAt,
        Instant decidedAt
) {}
