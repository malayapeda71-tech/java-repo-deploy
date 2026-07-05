package com.retirementtrust.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

/**
 * An auditor's review decision on a submitted AssetReport.
 * After APPROVED the report is forwarded to the Trustee for fund reporting.
 * After FLAGGED the report stays with the Trustee for remediation.
 */
@Entity
@Table(name = "audit_reviews")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditReview {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "report_id", nullable = false, unique = true)
    private AssetReport report;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "auditor_id", nullable = false)
    private User auditor;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AuditDecision decision;

    /** Required when decision = FLAGGED; optional otherwise. */
    @Column(columnDefinition = "TEXT")
    private String findings;

    @Column(name = "reviewed_at", nullable = false, updatable = false)
    private Instant reviewedAt;

    @PrePersist
    void onCreate() {
        if (reviewedAt == null) reviewedAt = Instant.now();
    }
}
