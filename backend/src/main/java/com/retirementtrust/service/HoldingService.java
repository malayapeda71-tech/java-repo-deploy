package com.retirementtrust.service;

import com.retirementtrust.dto.AssetReportRequest;
import com.retirementtrust.dto.AssetReportResponse;
import com.retirementtrust.dto.HoldingRequest;
import com.retirementtrust.dto.HoldingResponse;
import com.retirementtrust.model.*;
import com.retirementtrust.repository.AllocationRepository;
import com.retirementtrust.repository.AssetReportRepository;
import com.retirementtrust.repository.HoldingRepository;
import com.retirementtrust.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * Asset Manager submits a report containing their current holdings.
 * Each holding's P&L is computed server-side from buyPrice and currentPrice.
 */
@Service
public class HoldingService {

    private final HoldingRepository holdingRepo;
    private final AssetReportRepository reportRepo;
    private final AllocationRepository allocationRepo;
    private final UserRepository userRepository;

    public HoldingService(HoldingRepository holdingRepo,
                          AssetReportRepository reportRepo,
                          AllocationRepository allocationRepo,
                          UserRepository userRepository) {
        this.holdingRepo = holdingRepo;
        this.reportRepo = reportRepo;
        this.allocationRepo = allocationRepo;
        this.userRepository = userRepository;
    }

    @Transactional
    public AssetReportResponse submitReport(String email, AssetReportRequest req) {
        User manager = getUser(email);

        AssetReport report = AssetReport.builder()
                .assetManager(manager)
                .period(req.period())
                .status(ReportStatus.SUBMITTED)
                .build();
        reportRepo.save(report);

        List<Holding> holdings = req.holdings().stream()
                .map(h -> buildHolding(manager, report, h))
                .toList();
        holdingRepo.saveAll(holdings);

        return toReportDto(report, holdings.stream().map(this::toHoldingDto).toList());
    }

    @Transactional(readOnly = true)
    public List<AssetReportResponse> getManagerReports(String email) {
        User manager = getUser(email);
        return reportRepo.findByAssetManagerOrderBySubmittedAtDesc(manager).stream()
                .map(r -> toReportDto(r, holdingRepo.findByAssetReport(r)
                        .stream().map(this::toHoldingDto).toList()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AssetReportResponse> getReportsByStatus(ReportStatus status) {
        return reportRepo.findByStatusOrderBySubmittedAtDesc(status).stream()
                .map(r -> toReportDto(r, holdingRepo.findByAssetReport(r)
                        .stream().map(this::toHoldingDto).toList()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<HoldingResponse> getManagerHoldings(String email) {
        User manager = getUser(email);
        return holdingRepo.findByAssetManagerOrderByCreatedAtDesc(manager)
                .stream().map(this::toHoldingDto).toList();
    }

    private Holding buildHolding(User manager, AssetReport report, HoldingRequest req) {
        Allocation allocation = allocationRepo.findById(req.allocationId())
                .orElseThrow(() -> new IllegalArgumentException("Allocation not found: " + req.allocationId()));

        BigDecimal cost = req.buyPrice().multiply(req.quantity()).setScale(2, RoundingMode.HALF_UP);
        BigDecimal currentPrice = req.currentPrice() != null ? req.currentPrice() : req.buyPrice();
        BigDecimal marketValue = currentPrice.multiply(req.quantity()).setScale(2, RoundingMode.HALF_UP);
        BigDecimal pnl = marketValue.subtract(cost).setScale(2, RoundingMode.HALF_UP);

        return Holding.builder()
                .assetManager(manager)
                .allocation(allocation)
                .assetReport(report)
                .assetName(req.assetName())
                .category(req.category())
                .quantity(req.quantity())
                .buyPrice(req.buyPrice())
                .currentPrice(currentPrice)
                .investmentCost(cost)
                .currentMarketValue(marketValue)
                .profitLoss(pnl)
                .action(req.action())
                .build();
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    private AssetReportResponse toReportDto(AssetReport r, List<HoldingResponse> holdings) {
        return new AssetReportResponse(r.getId(), r.getPeriod(), r.getStatus().name(),
                r.getSubmittedAt(), r.getReviewedAt(), holdings);
    }

    public HoldingResponse toHoldingDto(Holding h) {
        return new HoldingResponse(h.getId(), h.getAllocation().getId(),
                h.getAssetName(), h.getCategory().name(), h.getQuantity(),
                h.getBuyPrice(), h.getCurrentPrice(), h.getInvestmentCost(),
                h.getCurrentMarketValue(), h.getProfitLoss(), h.getAction().name(),
                h.getUpdatedAt());
    }
}
