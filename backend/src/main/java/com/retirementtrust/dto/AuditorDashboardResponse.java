package com.retirementtrust.dto;

public record AuditorDashboardResponse(
        long totalAuditedReports,
        long pendingStatements,
        long activeFlaggedReports,
        long pendingReconciliations
) {}
