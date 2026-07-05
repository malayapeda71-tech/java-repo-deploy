package com.retirementtrust.dto;

import java.math.BigDecimal;
import java.util.List;

public record AssetManagerDashboardResponse(
        BigDecimal allocatedCapital,
        BigDecimal currentPortfolioValue,
        BigDecimal netProfitLoss,
        List<CategoryBreakup> assetClassBreakup,
        List<AllocationResponse> assignedMandates
) {
    public record CategoryBreakup(
            String category,
            BigDecimal marketValue,
            double pct
    ) {}
}
