package com.retirementtrust.dto;

import java.math.BigDecimal;
import java.util.List;

public record UserDashboardResponse(
        BigDecimal totalPortfolioValue,
        BigDecimal totalPrincipalInvested,
        BigDecimal totalReturns,
        int activeGoals,
        int totalGoals,
        List<GoalSummary> goalTrackers
) {
    public record GoalSummary(
            Long goalId,
            String name,
            BigDecimal targetAmount,
            BigDecimal accruedValue,
            double progressPct,
            int yearsLeft,
            String status
    ) {}
}
