package com.retirementtrust.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record AllocationResponse(
        Long id,
        Long assetManagerId,
        String assetManagerName,
        String category,
        BigDecimal amount,
        String status,
        Instant createdAt
) {}
