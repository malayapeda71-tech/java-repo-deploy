package com.retirementtrust.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

/**
 * A periodic portfolio report submitted by an Asset Manager.
 * Status progresses: SUBMITTED → UNDER_AUDIT → APPROVED / FLAGGED.
 */
@Entity
@Table(name = "asset_reports")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AssetReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "asset_manager_id", nullable = false)
    private User assetManager;

    /**
     * Reporting period stored as "YYYY-MM" string for simplicity
     * (YearMonth is not directly JPA-persistable without a converter).
     */
    @Column(nullable = false)
    private String period;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private ReportStatus status = ReportStatus.SUBMITTED;

    @Column(name = "submitted_at", nullable = false, updatable = false)
    private Instant submittedAt;

    @Column(name = "reviewed_at")
    private Instant reviewedAt;

    @PrePersist
    void onCreate() {
        if (submittedAt == null) submittedAt = Instant.now();
    }
}
