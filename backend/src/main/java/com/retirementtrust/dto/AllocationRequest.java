package com.retirementtrust.dto;

import com.retirementtrust.model.AssetCategory;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record AllocationRequest(
        @NotNull Long assetManagerId,
        @NotNull AssetCategory category,
        @NotNull @Positive BigDecimal amount
) {}
