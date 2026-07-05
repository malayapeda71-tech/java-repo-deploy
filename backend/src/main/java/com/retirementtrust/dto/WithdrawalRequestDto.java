package com.retirementtrust.dto;

import com.retirementtrust.model.WithdrawalScope;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record WithdrawalRequestDto(
        @NotNull Long goalId,
        @NotNull @Positive BigDecimal requestedAmount,
        @NotNull WithdrawalScope scope
) {}
