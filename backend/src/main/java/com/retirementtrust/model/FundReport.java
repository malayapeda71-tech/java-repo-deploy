package com.retirementtrust.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Monthly fund report published by the Trustee.
 * Capturing the complete portfolio snapshot triggers a cascade update of
 * dashboard figures across all modules.
 */
@Entity
@Table(name = "fund_reports")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FundReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "trustee_id", nullable = false)
    private User trustee;

    /** "YYYY-MM" string for the reporting month. */
    @Column(nullable = false, unique = true)
    private String period;

    /** Total of all approved contributions pooled on the platform. */
    @Column(name = "total_pool", precision = 18, scale = 2)
    private BigDecimal totalPool;

    /** Amount deployed to asset managers. */
    @Column(name = "allocated_amount", precision = 18, scale = 2)
    private BigDecimal allocatedAmount;

    /** totalPool − allocatedAmount. */
    @Column(name = "unallocated_amount", precision = 18, scale = 2)
    private BigDecimal unallocatedAmount;

    /** Sum of all users' guaranteed accrued values = total money owed to users. */
    @Column(name = "trust_liabilities", precision = 18, scale = 2)
    private BigDecimal trustLiabilities;

    /** Current market value of all holdings. */
    @Column(name = "current_portfolio_value", precision = 18, scale = 2)
    private BigDecimal currentPortfolioValue;

    /**
     * Reserve = currentPortfolioValue − trustLiabilities.
     * Positive = surplus; negative = the trust is drawing down reserves.
     */
    @Column(name = "reserve", precision = 18, scale = 2)
    private BigDecimal reserve;

    @Column(name = "realized_pnl", precision = 18, scale = 2)
    private BigDecimal realizedPnl;

    @Column(name = "published_at", nullable = false, updatable = false)
    private Instant publishedAt;

    @PrePersist
    void onCreate() {
        if (publishedAt == null) publishedAt = Instant.now();
    }
}
