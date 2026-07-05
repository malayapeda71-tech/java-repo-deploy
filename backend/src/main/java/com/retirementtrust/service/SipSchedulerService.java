package com.retirementtrust.service;

import com.retirementtrust.model.*;
import com.retirementtrust.repository.ContributionRepository;
import com.retirementtrust.repository.InvestmentGoalRepository;
import com.retirementtrust.repository.TransactionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

/**
 * Automatically creates monthly SIP contribution records for all active goals
 * that have a positive monthlySip amount.
 *
 * SIP contributions below the ₹5L threshold are auto-approved and immediately
 * increase the goal's principalInvested and accruedValue.
 *
 * Scheduled: 1st of each month at 06:00 UTC (after interest accrual at 00:00).
 * Can also be triggered manually via {@link #processSipsNow()} for testing.
 */
@Service
public class SipSchedulerService {

    private static final Logger log = LoggerFactory.getLogger(SipSchedulerService.class);
    private static final BigDecimal BIG_DEPOSIT_THRESHOLD = new BigDecimal("500000");

    private final InvestmentGoalRepository goalRepo;
    private final ContributionRepository contributionRepo;
    private final TransactionRepository transactionRepo;

    public SipSchedulerService(InvestmentGoalRepository goalRepo,
                                ContributionRepository contributionRepo,
                                TransactionRepository transactionRepo) {
        this.goalRepo = goalRepo;
        this.contributionRepo = contributionRepo;
        this.transactionRepo = transactionRepo;
    }

    /**
     * Runs at 06:00 UTC on the 1st of every month, after the interest accrual job.
     * Cron: "0 0 6 1 * *"
     */
    @Scheduled(cron = "0 0 6 1 * *")
    @Transactional
    public void processSipsMonthly() {
        log.info("Running monthly SIP processor: {}", LocalDate.now());
        int processed = processSipsNow();
        log.info("SIP contributions created for {} goals.", processed);
    }

    /**
     * Manually trigger SIP processing — usable from admin endpoints or tests.
     * @return number of SIP contributions created.
     */
    @Transactional
    public int processSipsNow() {
        List<InvestmentGoal> activeGoals = goalRepo.findByStatus(GoalStatus.ACTIVE);
        int count = 0;

        for (InvestmentGoal goal : activeGoals) {
            // Only process goals that have a monthly SIP configured.
            if (goal.getMonthlySip() == null
                    || goal.getMonthlySip().compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            // Don't process goals where investment type is LUMP_SUM only.
            if (goal.getGoalType() == GoalType.LUMP_SUM) {
                continue;
            }

            BigDecimal sipAmount = goal.getMonthlySip();
            boolean requiresApproval = sipAmount.compareTo(BIG_DEPOSIT_THRESHOLD) >= 0;
            ContributionStatus status = requiresApproval
                    ? ContributionStatus.PENDING_APPROVAL
                    : ContributionStatus.APPROVED;

            Contribution contribution = Contribution.builder()
                    .goal(goal)
                    .user(goal.getUser())
                    .amount(sipAmount)
                    .contributionType(ContributionType.SIP)
                    .status(status)
                    .build();
            contributionRepo.save(contribution);

            // Auto-approved SIPs update the goal principal immediately.
            if (!requiresApproval) {
                goal.setPrincipalInvested(goal.getPrincipalInvested().add(sipAmount));
                goal.setAccruedValue(goal.getAccruedValue().add(sipAmount));
                goalRepo.save(goal);

                transactionRepo.save(Transaction.builder()
                        .user(goal.getUser())
                        .goal(goal)
                        .transactionType(TransactionType.SIP)
                        .amount(sipAmount)
                        .balanceAfter(goal.getAccruedValue())
                        .reference("AUTO-SIP-" + LocalDate.now())
                        .build());
            }

            count++;
        }

        return count;
    }
}
