package com.retirementtrust.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Instant;

/**
 * A user's investment goal. The promised rate is locked at creation
 * (7.0–8.0%). Interest accrues monthly on principalInvested.
 */
@Entity
@Table(name = "investment_goals")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InvestmentGoal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private String name;

    @Column(name = "target_amount", nullable = false, precision = 18, scale = 2)
    private BigDecimal targetAmount;

    /**
     * Annual return rate promised to the user — locked at creation.
     * Must be in range [7.0, 8.0].
     */
    @Column(name = "promised_rate", nullable = false, precision = 5, scale = 2)
    private BigDecimal promisedRate;

    @Column(name = "tenure_years", nullable = false)
    private Integer tenureYears;

    @Enumerated(EnumType.STRING)
    @Column(name = "goal_type", nullable = false)
    private GoalType goalType;

    @Column(name = "monthly_sip", precision = 18, scale = 2)
    private BigDecimal monthlySip;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "maturity_date", nullable = false)
    private LocalDate maturityDate;

    /** Lock-in in months — default 12 from BUSINESS_LOGIC.md. */
    @Column(name = "lock_in_months", nullable = false)
    @Builder.Default
    private Integer lockInMonths = 12;

    /** Total principal deposited and approved so far. */
    @Column(name = "principal_invested", nullable = false, precision = 18, scale = 2)
    @Builder.Default
    private BigDecimal principalInvested = BigDecimal.ZERO;

    /**
     * Current guaranteed accrued value (principal + compounded interest).
     * Updated by the monthly interest accrual job.
     */
    @Column(name = "accrued_value", nullable = false, precision = 18, scale = 2)
    @Builder.Default
    private BigDecimal accruedValue = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @Builder.Default
    private GoalStatus status = GoalStatus.ACTIVE;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    void onCreate() {
        if (createdAt == null) createdAt = Instant.now();
    }
}
