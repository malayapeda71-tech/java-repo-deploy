package com.retirementtrust.dto;

import com.retirementtrust.model.AssetCategory;
import com.retirementtrust.model.HoldingAction;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record HoldingRequest(
        @NotNull Long allocationId,
        @NotBlank String assetName,
        @NotNull AssetCategory category,
        @NotNull @Positive BigDecimal quantity,
        @NotNull @Positive BigDecimal buyPrice,
        @Positive BigDecimal currentPrice,
        @NotNull HoldingAction action
) {}
