package com.retirementtrust.controller;

import com.retirementtrust.dto.AssetReportRequest;
import com.retirementtrust.dto.AssetReportResponse;
import com.retirementtrust.dto.HoldingResponse;
import com.retirementtrust.service.HoldingService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/asset-manager")
public class HoldingController {

    private final HoldingService holdingService;

    public HoldingController(HoldingService holdingService) {
        this.holdingService = holdingService;
    }

    /** Asset Manager: submit a report with all current holdings. */
    @PostMapping("/reports")
    @PreAuthorize("hasRole('ASSET_MANAGER')")
    public ResponseEntity<AssetReportResponse> submitReport(
            @AuthenticationPrincipal UserDetails principal,
            @Valid @RequestBody AssetReportRequest req) {
        return ResponseEntity.ok(holdingService.submitReport(principal.getUsername(), req));
    }

    /** Asset Manager: list own submitted reports. */
    @GetMapping("/reports")
    @PreAuthorize("hasRole('ASSET_MANAGER')")
    public ResponseEntity<List<AssetReportResponse>> getReports(
            @AuthenticationPrincipal UserDetails principal) {
        return ResponseEntity.ok(holdingService.getManagerReports(principal.getUsername()));
    }

    /** Asset Manager: flat list of all holdings. */
    @GetMapping("/holdings")
    @PreAuthorize("hasRole('ASSET_MANAGER')")
    public ResponseEntity<List<HoldingResponse>> getHoldings(
            @AuthenticationPrincipal UserDetails principal) {
        return ResponseEntity.ok(holdingService.getManagerHoldings(principal.getUsername()));
    }
}
