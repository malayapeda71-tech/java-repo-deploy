package com.retirementtrust.service;

import com.retirementtrust.dto.*;
import com.retirementtrust.model.*;
import com.retirementtrust.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Aggregates DB figures for the real dashboards of each role.
 * Replaces the placeholder DashboardController strings.
 */
@Service
public class DashboardService {

    private final UserRepository userRepository;
    private final InvestmentGoalRepository goalRepo;
    private final ContributionRepository contributionRepo;
    private final WithdrawalRequestRepository withdrawalRepo;
    private final AllocationRepository allocationRepo;
    private final HoldingRepository holdingRepo;
    private final AssetReportRepository reportRepo;
    private final AuditReviewRepository auditReviewRepo;

    public DashboardService(UserRepository userRepository,
                            InvestmentGoalRepository goalRepo,
                            ContributionRepository contributionRepo,
                            WithdrawalRequestRepository withdrawalRepo,
                            AllocationRepository allocationRepo,
                            HoldingRepository holdingRepo,
                            AssetReportRepository reportRepo,
                            AuditReviewRepository auditReviewRepo) {
        this.userRepository = userRepository;
        this.goalRepo = goalRepo;
        this.contributionRepo = contributionRepo;
        this.withdrawalRepo = withdrawalRepo;
        this.allocationRepo = allocationRepo;
        this.holdingRepo = holdingRepo;
        this.reportRepo = reportRepo;
        this.auditReviewRepo = auditReviewRepo;
    }

    // ---------- USER Dashboard ----------

    @Transactional(readOnly = true)
    public UserDashboardResponse getUserDashboard(String email) {
        User user = getUser(email);
        List<InvestmentGoal> goals = goalRepo.findByUserOrderByCreatedAtDesc(user);

        BigDecimal totalPortfolio = goals.stream()
                .map(InvestmentGoal::getAccruedValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalPrincipal = goals.stream()
                .map(InvestmentGoal::getPrincipalInvested)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalReturns = totalPortfolio.subtract(totalPrincipal).max(BigDecimal.ZERO);

        long activeGoals = goals.stream().filter(g -> g.getStatus() == GoalStatus.ACTIVE).count();

        List<UserDashboardResponse.GoalSummary> trackers = goals.stream()
                .map(g -> {
                    double pct = g.getTargetAmount().compareTo(BigDecimal.ZERO) == 0 ? 0 :
                            g.getAccruedValue().doubleValue() / g.getTargetAmount().doubleValue() * 100;
                    int yearsLeft = Math.max(0,
                            (int) LocalDate.now().until(g.getMaturityDate(),
                                    java.time.temporal.ChronoUnit.YEARS));
                    return new UserDashboardResponse.GoalSummary(
                            g.getId(), g.getName(), g.getTargetAmount(),
                            g.getAccruedValue(), Math.min(100, pct), yearsLeft, g.getStatus().name());
                }).toList();

        return new UserDashboardResponse(totalPortfolio, totalPrincipal, totalReturns,
                (int) activeGoals, goals.size(), trackers);
    }

    // ---------- TRUSTEE Dashboard ----------

    @Transactional(readOnly = true)
    public TrusteeDashboardResponse getTrusteeDashboard() {
        long activeUsers = userRepository.countByRoleAndEnabled(Role.USER, true);
        long assetManagers = userRepository.countByRole(Role.ASSET_MANAGER);
        long auditors = userRepository.countByRole(Role.AUDITOR);

        BigDecimal totalPool = contributionRepo.sumApprovedContributions();
        BigDecimal allocated = allocationRepo.sumActiveAllocations();
        BigDecimal unallocated = totalPool.subtract(allocated).max(BigDecimal.ZERO);
        BigDecimal portfolioValue = holdingRepo.sumAllCurrentMarketValues();

        BigDecimal liabilities = goalRepo.findByStatus(GoalStatus.ACTIVE).stream()
                .map(InvestmentGoal::getAccruedValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal reserve = portfolioValue.subtract(liabilities).setScale(2, RoundingMode.HALF_UP);

        long pendingContrib = contributionRepo.findByStatusOrderByCreatedAtDesc(ContributionStatus.PENDING_APPROVAL).size();
        long pendingWithdrawals = withdrawalRepo.countByStatus(WithdrawalStatus.PENDING);

        return new TrusteeDashboardResponse(
                activeUsers, reserve.max(BigDecimal.ZERO), unallocated,
                pendingContrib, pendingWithdrawals,
                assetManagers, auditors, totalPool, portfolioValue, liabilities);
    }

    // ---------- ASSET MANAGER Dashboard ----------

    @Transactional(readOnly = true)
    public AssetManagerDashboardResponse getAssetManagerDashboard(String email) {
        User manager = getUser(email);

        BigDecimal allocated = allocationRepo.findByAssetManagerAndStatusOrderByCreatedAtDesc(
                        manager, AllocationStatus.ACTIVE).stream()
                .map(Allocation::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal portfolioValue = holdingRepo.sumCurrentMarketValueByManager(manager);

        // P&L = current portfolio value − allocated capital.
        BigDecimal pnl = portfolioValue.subtract(allocated).setScale(2, RoundingMode.HALF_UP);

        // Per-category breakdown.
        List<Holding> holdings = holdingRepo.findByAssetManagerOrderByCreatedAtDesc(manager);
        Map<AssetCategory, BigDecimal> byCategory = holdings.stream().collect(
                Collectors.groupingBy(Holding::getCategory,
                        Collectors.reducing(BigDecimal.ZERO,
                                h -> h.getCurrentMarketValue() != null ? h.getCurrentMarketValue() : BigDecimal.ZERO,
                                BigDecimal::add)));

        List<AssetManagerDashboardResponse.CategoryBreakup> breakup = byCategory.entrySet().stream()
                .map(e -> {
                    double pct = portfolioValue.compareTo(BigDecimal.ZERO) == 0 ? 0 :
                            e.getValue().doubleValue() / portfolioValue.doubleValue() * 100;
                    return new AssetManagerDashboardResponse.CategoryBreakup(
                            e.getKey().name(), e.getValue(), Math.round(pct * 10.0) / 10.0);
                }).toList();

        List<AllocationResponse> mandates = allocationRepo
                .findByAssetManagerAndStatusOrderByCreatedAtDesc(manager, AllocationStatus.ACTIVE)
                .stream().map(a -> new AllocationResponse(
                        a.getId(), a.getAssetManager().getId(), a.getAssetManager().getFullName(),
                        a.getCategory().name(), a.getAmount(), a.getStatus().name(), a.getCreatedAt()))
                .toList();

        return new AssetManagerDashboardResponse(allocated, portfolioValue, pnl, breakup, mandates);
    }

    // ---------- AUDITOR Dashboard ----------

    @Transactional(readOnly = true)
    public AuditorDashboardResponse getAuditorDashboard() {
        long totalAudited = auditReviewRepo.count();
        long pending = reportRepo.countByStatus(ReportStatus.SUBMITTED);
        long flags = auditReviewRepo.countByDecision(AuditDecision.FLAGGED);
        long pendingReconciliations = reportRepo.countByStatus(ReportStatus.UNDER_AUDIT);

        return new AuditorDashboardResponse(totalAudited, pending, flags, pendingReconciliations);
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }
}
