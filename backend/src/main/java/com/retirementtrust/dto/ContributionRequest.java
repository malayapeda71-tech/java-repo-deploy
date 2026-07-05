package com.retirementtrust.dto;

import com.retirementtrust.model.ContributionType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record ContributionRequest(
        @NotNull Long goalId,
        @NotNull @Positive BigDecimal amount,
        @NotNull ContributionType contributionType
) {}
