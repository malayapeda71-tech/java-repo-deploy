package com.retirementtrust.service;

import com.retirementtrust.dto.WithdrawalRequestDto;
import com.retirementtrust.dto.WithdrawalResponse;
import com.retirementtrust.model.*;
import com.retirementtrust.repository.InvestmentGoalRepository;
import com.retirementtrust.repository.TransactionRepository;
import com.retirementtrust.repository.UserRepository;
import com.retirementtrust.repository.WithdrawalRequestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Withdrawal rules from BUSINESS_LOGIC.md:
 * - Blocked during lock-in (default 12 months).
 * - After lock-in but before maturity: allowed with a 2 % penalty (premature).
 * - At / after maturity: no penalty.
 */
@Service
public class WithdrawalService {

    private static final BigDecimal PENALTY_RATE = new BigDecimal("0.02");

    private final WithdrawalRequestRepository withdrawalRepo;
    private final InvestmentGoalRepository goalRepo;
    private final UserRepository userRepository;
    private final TransactionRepository transactionRepo;

    public WithdrawalService(WithdrawalRequestRepository withdrawalRepo,
                             InvestmentGoalRepository goalRepo,
                             UserRepository userRepository,
                             TransactionRepository transactionRepo) {
        this.withdrawalRepo = withdrawalRepo;
        this.goalRepo = goalRepo;
        this.userRepository = userRepository;
        this.transactionRepo = transactionRepo;
    }

    @Transactional
    public WithdrawalResponse raiseWithdrawalRequest(String email, WithdrawalRequestDto dto) {
        User user = getUser(email);
        InvestmentGoal goal = goalRepo.findById(dto.goalId())
                .orElseThrow(() -> new IllegalArgumentException("Goal not found"));

        if (!goal.getUser().getId().equals(user.getId())) {
            throw new IllegalArgumentException("Goal does not belong to this user");
        }
        if (goal.getStatus() != GoalStatus.ACTIVE) {
            throw new IllegalStateException("Only ACTIVE goals can be withdrawn from");
        }

        // Lock-in check.
        long monthsElapsed = ChronoUnit.MONTHS.between(goal.getStartDate(), LocalDate.now());
        if (monthsElapsed < goal.getLockInMonths()) {
            throw new IllegalStateException(
                    "Goal is locked in until " + goal.getStartDate().plusMonths(goal.getLockInMonths())
                    + ". Current elapsed: " + monthsElapsed + " months.");
        }

        boolean premature = LocalDate.now().isBefore(goal.getMaturityDate());
        BigDecimal penalty = premature
                ? dto.requestedAmount().multiply(PENALTY_RATE).setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        WithdrawalRequest wr = WithdrawalRequest.builder()
                .goal(goal)
                .user(user)
                .requestedAmount(dto.requestedAmount())
                .scope(dto.scope())
                .premature(premature)
                .penalty(penalty)
                .build();
        withdrawalRepo.save(wr);
        return toDto(wr);
    }

    @Transactional(readOnly = true)
    public List<WithdrawalResponse> getUserWithdrawals(String email) {
        User user = getUser(email);
        return withdrawalRepo.findByUserOrderByRequestedAtDesc(user).stream()
                .map(this::toDto).toList();
    }

    /** Trustee: list all pending withdrawal requests. */
    @Transactional(readOnly = true)
    public List<WithdrawalResponse> getPendingWithdrawals() {
        return withdrawalRepo.findByStatusOrderByRequestedAtDesc(WithdrawalStatus.PENDING)
                .stream().map(this::toDto).toList();
    }

    /** Trustee: approve or reject a withdrawal. */
    @Transactional
    public WithdrawalResponse decideWithdrawal(Long id, boolean approve, String note, String trusteeEmail) {
        User trustee = getUser(trusteeEmail);
        WithdrawalRequest wr = withdrawalRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Withdrawal request not found"));

        wr.setDecidedBy(trustee);
        wr.setDecidedAt(Instant.now());
        wr.setTrusteeNote(note);

        if (approve) {
            wr.setStatus(WithdrawalStatus.APPROVED);
            InvestmentGoal goal = wr.getGoal();
            BigDecimal netPayout = wr.getRequestedAmount().subtract(wr.getPenalty());

            // Deduct from accruedValue.
            goal.setAccruedValue(goal.getAccruedValue().subtract(wr.getRequestedAmount()));
            if (wr.getScope() == WithdrawalScope.FULL) {
                goal.setStatus(GoalStatus.CLOSED);
            }
            goalRepo.save(goal);

            // Record withdrawal transaction.
            transactionRepo.save(Transaction.builder()
                    .user(wr.getUser())
                    .goal(goal)
                    .transactionType(TransactionType.WITHDRAWAL)
                    .amount(netPayout)
                    .balanceAfter(goal.getAccruedValue())
                    .reference("WR-" + wr.getId())
                    .build());

            // Record penalty transaction if applicable.
            if (wr.getPenalty().compareTo(BigDecimal.ZERO) > 0) {
                transactionRepo.save(Transaction.builder()
                        .user(wr.getUser())
                        .goal(goal)
                        .transactionType(TransactionType.PENALTY)
                        .amount(wr.getPenalty())
                        .balanceAfter(goal.getAccruedValue())
                        .reference("PENALTY-WR-" + wr.getId())
                        .build());
            }
        } else {
            wr.setStatus(WithdrawalStatus.REJECTED);
        }

        withdrawalRepo.save(wr);
        return toDto(wr);
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    private WithdrawalResponse toDto(WithdrawalRequest wr) {
        return new WithdrawalResponse(
                wr.getId(), wr.getGoal().getId(), wr.getGoal().getName(),
                wr.getRequestedAmount(), wr.getScope().name(), wr.isPremature(),
                wr.getPenalty(), wr.getStatus().name(), wr.getTrusteeNote(),
                wr.getRequestedAt(), wr.getDecidedAt());
    }
}
