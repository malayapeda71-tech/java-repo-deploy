package com.retirementtrust.controller;

import com.retirementtrust.dto.FundReportRequest;
import com.retirementtrust.dto.FundReportResponse;
import com.retirementtrust.service.FundReportService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/trustee/fund-reports")
public class FundReportController {

    private final FundReportService fundReportService;

    public FundReportController(FundReportService fundReportService) {
        this.fundReportService = fundReportService;
    }

    /** TRUSTEE: publish monthly fund report (computes all figures live). */
    @PostMapping
    @PreAuthorize("hasRole('TRUSTEE')")
    public ResponseEntity<FundReportResponse> publishReport(
            @AuthenticationPrincipal UserDetails principal,
            @Valid @RequestBody FundReportRequest req) {
        return ResponseEntity.ok(fundReportService.publishReport(principal.getUsername(), req));
    }

    /** TRUSTEE: list all published fund reports. */
    @GetMapping
    @PreAuthorize("hasRole('TRUSTEE')")
    public ResponseEntity<List<FundReportResponse>> getAll() {
        return ResponseEntity.ok(fundReportService.getAll());
    }
}
