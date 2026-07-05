package com.retirementtrust.service;

import com.retirementtrust.dto.FundReportRequest;
import com.retirementtrust.dto.FundReportResponse;
import com.retirementtrust.model.*;
import com.retirementtrust.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * Trustee publishes a monthly fund report.
 * Figures are computed live from the database at publish time.
 */
@Service
public class FundReportService {

    private final FundReportRepository fundReportRepo;
    private final ContributionRepository contributionRepo;
    private final AllocationRepository allocationRepo;
    private final HoldingRepository holdingRepo;
    private final InvestmentGoalRepository goalRepo;
    private final UserRepository userRepository;

    public FundReportService(FundReportRepository fundReportRepo,
                             ContributionRepository contributionRepo,
                             AllocationRepository allocationRepo,
                             HoldingRepository holdingRepo,
                             InvestmentGoalRepository goalRepo,
                             UserRepository userRepository) {
        this.fundReportRepo = fundReportRepo;
        this.contributionRepo = contributionRepo;
        this.allocationRepo = allocationRepo;
        this.holdingRepo = holdingRepo;
        this.goalRepo = goalRepo;
        this.userRepository = userRepository;
    }

    @Transactional
    public FundReportResponse publishReport(String trusteeEmail, FundReportRequest req) {
        if (fundReportRepo.findByPeriod(req.period()).isPresent()) {
            throw new IllegalStateException("Fund report for period " + req.period() + " already published");
        }

        User trustee = userRepository.findByEmail(trusteeEmail)
                .orElseThrow(() -> new IllegalArgumentException("Trustee not found"));

        // Compute portfolio figures.
        BigDecimal totalPool = contributionRepo.sumApprovedContributions();
        BigDecimal allocated = allocationRepo.sumActiveAllocations();
        BigDecimal unallocated = totalPool.subtract(allocated).max(BigDecimal.ZERO);
        BigDecimal portfolioValue = holdingRepo.sumAllCurrentMarketValues();

        // Trust liabilities = sum of all users' accrued values.
        BigDecimal liabilities = goalRepo.findByStatus(GoalStatus.ACTIVE).stream()
                .map(InvestmentGoal::getAccruedValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal reserve = portfolioValue.subtract(liabilities).setScale(2, RoundingMode.HALF_UP);

        FundReport report = FundReport.builder()
                .trustee(trustee)
                .period(req.period())
                .totalPool(totalPool)
                .allocatedAmount(allocated)
                .unallocatedAmount(unallocated)
                .trustLiabilities(liabilities)
                .currentPortfolioValue(portfolioValue)
                .reserve(reserve)
                .realizedPnl(BigDecimal.ZERO) // Extended in future when trades are closed.
                .build();

        fundReportRepo.save(report);
        return toDto(report);
    }

    @Transactional(readOnly = true)
    public List<FundReportResponse> getAll() {
        return fundReportRepo.findAllByOrderByPublishedAtDesc().stream().map(this::toDto).toList();
    }

    private FundReportResponse toDto(FundReport r) {
        return new FundReportResponse(r.getId(), r.getPeriod(), r.getTotalPool(),
                r.getAllocatedAmount(), r.getUnallocatedAmount(), r.getTrustLiabilities(),
                r.getCurrentPortfolioValue(), r.getReserve(), r.getRealizedPnl(), r.getPublishedAt());
    }
}
