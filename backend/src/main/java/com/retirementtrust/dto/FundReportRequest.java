package com.retirementtrust.dto;

import jakarta.validation.constraints.NotBlank;

public record FundReportRequest(
        @NotBlank String period
) {}
