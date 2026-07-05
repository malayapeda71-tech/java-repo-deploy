package com.retirementtrust.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record ContributionResponse(
        Long id,
        Long goalId,
        String goalName,
        BigDecimal amount,
        String contributionType,
        String status,
        Instant createdAt,
        Instant decidedAt,
        /** True if this contribution needed / needs trustee approval (amount >= 5L). */
        boolean requiresApproval
) {}
