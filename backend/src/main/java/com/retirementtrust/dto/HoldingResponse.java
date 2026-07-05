package com.retirementtrust.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record HoldingResponse(
        Long id,
        Long allocationId,
        String assetName,
        String category,
        BigDecimal quantity,
        BigDecimal buyPrice,
        BigDecimal currentPrice,
        BigDecimal investmentCost,
        BigDecimal currentMarketValue,
        BigDecimal profitLoss,
        String action,
        Instant updatedAt
) {}
