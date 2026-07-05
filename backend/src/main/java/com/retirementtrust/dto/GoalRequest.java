package com.retirementtrust.dto;

import com.retirementtrust.model.GoalType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record GoalRequest(
        @NotBlank String name,
        @NotNull @Positive BigDecimal targetAmount,
        @NotNull @DecimalMin("7.0") @DecimalMax("8.0") BigDecimal promisedRate,
        @NotNull @Min(1) Integer tenureYears,
        @NotNull GoalType goalType,
        BigDecimal monthlySip,
        BigDecimal initialLumpSum
) {}
