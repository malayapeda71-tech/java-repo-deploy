package com.retirementtrust.dto;

import java.math.BigDecimal;

public record TrusteeDashboardResponse(
        long totalActiveUsers,
        BigDecimal platformLiquidity,
        BigDecimal unallocatedMoney,
        long pendingContributions,
        long pendingWithdrawalRequests,
        long totalAssetManagers,
        long totalAuditors,
        BigDecimal totalPool,
        BigDecimal currentPortfolioValue,
        BigDecimal trustLiabilities
) {}
