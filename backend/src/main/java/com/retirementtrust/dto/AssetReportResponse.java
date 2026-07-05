package com.retirementtrust.dto;

import java.time.Instant;
import java.util.List;

public record AssetReportResponse(
        Long id,
        String period,
        String status,
        Instant submittedAt,
        Instant reviewedAt,
        List<HoldingResponse> holdings
) {}
