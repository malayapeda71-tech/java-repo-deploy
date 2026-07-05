package com.retirementtrust.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record GoalResponse(
        Long id,
        String name,
        BigDecimal targetAmount,
        BigDecimal promisedRate,
        Integer tenureYears,
        String goalType,
        BigDecimal monthlySip,
        LocalDate startDate,
        LocalDate maturityDate,
        Integer lockInMonths,
        BigDecimal principalInvested,
        BigDecimal accruedValue,
        String status,
        /** Progress toward target, 0–100. */
        double progressPct
) {}
