package com.retirementtrust.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record FundReportResponse(
        Long id,
        String period,
        BigDecimal totalPool,
        BigDecimal allocatedAmount,
        BigDecimal unallocatedAmount,
        BigDecimal trustLiabilities,
        BigDecimal currentPortfolioValue,
        BigDecimal reserve,
        BigDecimal realizedPnl,
        Instant publishedAt
) {}
