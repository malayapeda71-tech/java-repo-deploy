package com.retirementtrust.dto;

import com.retirementtrust.model.AuditDecision;
import jakarta.validation.constraints.NotNull;

public record AuditReviewRequest(
        @NotNull Long reportId,
        @NotNull AuditDecision decision,
        String findings
) {}
