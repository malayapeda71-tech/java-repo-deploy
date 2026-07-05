package com.retirementtrust.service;

import com.retirementtrust.model.GoalStatus;
import com.retirementtrust.model.InvestmentGoal;
import com.retirementtrust.model.Transaction;
import com.retirementtrust.model.TransactionType;
import com.retirementtrust.repository.InvestmentGoalRepository;
import com.retirementtrust.repository.TransactionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

/**
 * Monthly compound interest accrual on all ACTIVE investment goals.
 *
 * Formula: monthlyRate = promisedRate / 12
 *          newAccruedValue = accruedValue * (1 + monthlyRate)
 *
 * Scheduled to run at midnight on the 1st of every month.
 * Can also be triggered manually via {@link #accrueNow()} for testing.
 */
@Service
public class InterestAccrualService {

    private static final Logger log = LoggerFactory.getLogger(InterestAccrualService.class);
    private static final MathContext MC = new MathContext(18, RoundingMode.HALF_UP);
    private static final BigDecimal HUNDRED = new BigDecimal("100");
    private static final BigDecimal TWELVE = new BigDecimal("12");

    private final InvestmentGoalRepository goalRepo;
    private final TransactionRepository transactionRepo;

    public InterestAccrualService(InvestmentGoalRepository goalRepo,
                                   TransactionRepository transactionRepo) {
        this.goalRepo = goalRepo;
        this.transactionRepo = transactionRepo;
    }

    /**
     * Scheduled monthly on the 1st at 00:00 UTC.
     * Cron: "0 0 0 1 * *"
     */
    @Scheduled(cron = "0 0 0 1 * *")
    @Transactional
    public void accrueMonthly() {
        log.info("Running monthly interest accrual: {}", LocalDate.now());
        accrueNow();
    }

    /** Manually trigger accrual (used in tests / manual admin triggers). */
    @Transactional
    public int accrueNow() {
        List<InvestmentGoal> activeGoals = goalRepo.findByStatus(GoalStatus.ACTIVE);
        int count = 0;

        for (InvestmentGoal goal : activeGoals) {
            if (goal.getPrincipalInvested().compareTo(BigDecimal.ZERO) == 0) {
                continue; // Nothing invested yet — skip.
            }

            BigDecimal monthlyRate = goal.getPromisedRate()
                    .divide(HUNDRED, MC)
                    .divide(TWELVE, MC);

            BigDecimal interest = goal.getAccruedValue()
                    .multiply(monthlyRate, MC)
                    .setScale(2, RoundingMode.HALF_UP);

            BigDecimal newAccrued = goal.getAccruedValue().add(interest);
            goal.setAccruedValue(newAccrued);

            // Auto-mature if maturity date has passed.
            if (!LocalDate.now().isBefore(goal.getMaturityDate())) {
                goal.setStatus(GoalStatus.MATURED);
            }

            goalRepo.save(goal);

            // Record interest transaction.
            transactionRepo.save(Transaction.builder()
                    .user(goal.getUser())
                    .goal(goal)
                    .transactionType(TransactionType.INTEREST)
                    .amount(interest)
                    .balanceAfter(newAccrued)
                    .reference("INTEREST-" + LocalDate.now())
                    .build());

            count++;
        }

        log.info("Interest accrued for {} goals.", count);
        return count;
    }
}
