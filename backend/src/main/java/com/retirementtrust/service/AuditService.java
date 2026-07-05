package com.retirementtrust.service;

import com.retirementtrust.dto.AssetReportResponse;
import com.retirementtrust.dto.AuditReviewRequest;
import com.retirementtrust.model.*;
import com.retirementtrust.repository.AssetReportRepository;
import com.retirementtrust.repository.AuditReviewRepository;
import com.retirementtrust.repository.HoldingRepository;
import com.retirementtrust.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Auditor reviews submitted asset reports.
 * APPROVED → report status moves to APPROVED (ready for trustee fund report).
 * FLAGGED  → report status moves to FLAGGED (trustee notified for remediation).
 */
@Service
public class AuditService {

    private final AuditReviewRepository auditReviewRepo;
    private final AssetReportRepository reportRepo;
    private final HoldingRepository holdingRepo;
    private final UserRepository userRepository;
    private final HoldingService holdingService;

    public AuditService(AuditReviewRepository auditReviewRepo,
                        AssetReportRepository reportRepo,
                        HoldingRepository holdingRepo,
                        UserRepository userRepository,
                        HoldingService holdingService) {
        this.auditReviewRepo = auditReviewRepo;
        this.reportRepo = reportRepo;
        this.holdingRepo = holdingRepo;
        this.userRepository = userRepository;
        this.holdingService = holdingService;
    }

    /** Returns all reports pending auditor review. */
    @Transactional(readOnly = true)
    public List<AssetReportResponse> getPendingReports() {
        return reportRepo.findByStatusOrderBySubmittedAtDesc(ReportStatus.SUBMITTED).stream()
                .map(r -> toReportDto(r))
                .toList();
    }

    @Transactional
    public AuditReview reviewReport(String auditorEmail, AuditReviewRequest req) {
        User auditor = getUser(auditorEmail);
        AssetReport report = reportRepo.findById(req.reportId())
                .orElseThrow(() -> new IllegalArgumentException("Report not found"));

        if (report.getStatus() != ReportStatus.SUBMITTED &&
                report.getStatus() != ReportStatus.UNDER_AUDIT) {
            throw new IllegalStateException("Report is not in a reviewable state");
        }

        if (req.decision() == AuditDecision.FLAGGED && (req.findings() == null || req.findings().isBlank())) {
            throw new IllegalArgumentException("Findings are required when flagging a report");
        }

        AuditReview review = AuditReview.builder()
                .report(report)
                .auditor(auditor)
                .decision(req.decision())
                .findings(req.findings())
                .build();
        auditReviewRepo.save(review);

        // Update report status.
        report.setStatus(req.decision() == AuditDecision.APPROVED
                ? ReportStatus.APPROVED : ReportStatus.FLAGGED);
        reportRepo.save(report);

        return review;
    }

    private AssetReportResponse toReportDto(AssetReport r) {
        var holdings = holdingRepo.findByAssetReport(r)
                .stream().map(holdingService::toHoldingDto).toList();
        return new AssetReportResponse(r.getId(), r.getPeriod(), r.getStatus().name(),
                r.getSubmittedAt(), r.getReviewedAt(), holdings);
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }
}
