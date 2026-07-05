package com.retirementtrust.controller;

import com.retirementtrust.dto.AssetReportResponse;
import com.retirementtrust.dto.AuditReviewRequest;
import com.retirementtrust.model.AuditReview;
import com.retirementtrust.service.AuditService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/auditor")
public class AuditController {

    private final AuditService auditService;

    public AuditController(AuditService auditService) {
        this.auditService = auditService;
    }

    /** AUDITOR: list reports waiting for review. */
    @GetMapping("/reports/pending")
    @PreAuthorize("hasRole('AUDITOR')")
    public ResponseEntity<List<AssetReportResponse>> getPendingReports() {
        return ResponseEntity.ok(auditService.getPendingReports());
    }

    /** AUDITOR: approve or flag a report. */
    @PostMapping("/review")
    @PreAuthorize("hasRole('AUDITOR')")
    public ResponseEntity<Map<String, Object>> reviewReport(
            @AuthenticationPrincipal UserDetails principal,
            @Valid @RequestBody AuditReviewRequest req) {
        AuditReview review = auditService.reviewReport(principal.getUsername(), req);
        return ResponseEntity.ok(Map.of(
                "reviewId", review.getId(),
                "decision", review.getDecision().name(),
                "findings", review.getFindings() != null ? review.getFindings() : ""
        ));
    }
}
