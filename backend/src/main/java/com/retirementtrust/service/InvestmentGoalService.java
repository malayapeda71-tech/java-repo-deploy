package com.retirementtrust.service;

import com.retirementtrust.dto.ContributionRequest;
import com.retirementtrust.dto.ContributionResponse;
import com.retirementtrust.dto.GoalRequest;
import com.retirementtrust.dto.GoalResponse;
import com.retirementtrust.model.*;
import com.retirementtrust.repository.ContributionRepository;
import com.retirementtrust.repository.InvestmentGoalRepository;
import com.retirementtrust.repository.TransactionRepository;
import com.retirementtrust.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Core investment flow:
 * - Users create goals and fund them via lump sum or SIP.
 * - Contributions >= 5,00,000 require trustee approval (PENDING_APPROVAL).
 * - Contributions < 5,00,000 are auto-approved and go straight into the pool.
 * - Approved contributions increase principalInvested and accruedValue on the goal.
 */
@Service
public class InvestmentGoalService {

    /** Big-deposit threshold from BUSINESS_LOGIC.md. */
    private static final BigDecimal BIG_DEPOSIT_THRESHOLD = new BigDecimal("500000");
    /** Default lock-in in months. */
    private static final int DEFAULT_LOCK_IN = 12;

    private final InvestmentGoalRepository goalRepo;
    private final ContributionRepository contributionRepo;
    private final UserRepository userRepository;
    private final TransactionRepository transactionRepo;

    public InvestmentGoalService(InvestmentGoalRepository goalRepo,
                                  ContributionRepository contributionRepo,
                                  UserRepository userRepository,
                                  TransactionRepository transactionRepo) {
        this.goalRepo = goalRepo;
        this.contributionRepo = contributionRepo;
        this.userRepository = userRepository;
        this.transactionRepo = transactionRepo;
    }

    // -------- Goal CRUD --------

    @Transactional(readOnly = true)
    public List<GoalResponse> getUserGoals(String email) {
        User user = getUser(email);
        return goalRepo.findByUserOrderByCreatedAtDesc(user).stream()
                .map(this::toGoalDto)
                .toList();
    }

    @Transactional
    public GoalResponse createGoal(String email, GoalRequest req) {
        User user = getUser(email);
        LocalDate start = LocalDate.now();
        LocalDate maturity = start.plusYears(req.tenureYears());

        InvestmentGoal goal = InvestmentGoal.builder()
                .user(user)
                .name(req.name())
                .targetAmount(req.targetAmount())
                .promisedRate(req.promisedRate())
                .tenureYears(req.tenureYears())
                .goalType(req.goalType())
                .monthlySip(req.monthlySip())
                .startDate(start)
                .maturityDate(maturity)
                .lockInMonths(DEFAULT_LOCK_IN)
                .build();
        goalRepo.save(goal);

        // If an initial lump sum was provided, create a contribution immediately.
        if (req.initialLumpSum() != null && req.initialLumpSum().compareTo(BigDecimal.ZERO) > 0) {
            createContributionInternal(user, goal, req.initialLumpSum(), ContributionType.LUMP_SUM);
        }

        return toGoalDto(goal);
    }

    // -------- Contributions --------

    @Transactional
    public ContributionResponse contribute(String email, ContributionRequest req) {
        User user = getUser(email);
        InvestmentGoal goal = goalRepo.findById(req.goalId())
                .orElseThrow(() -> new IllegalArgumentException("Goal not found"));
        if (!goal.getUser().getId().equals(user.getId())) {
            throw new IllegalArgumentException("Goal does not belong to this user");
        }
        return createContributionInternal(user, goal, req.amount(), req.contributionType());
    }

    @Transactional(readOnly = true)
    public List<ContributionResponse> getUserContributions(String email) {
        User user = getUser(email);
        return contributionRepo.findByUserOrderByCreatedAtDesc(user).stream()
                .map(this::toContributionDto)
                .toList();
    }

    /** Trustee: list all pending contributions. */
    @Transactional(readOnly = true)
    public List<ContributionResponse> getPendingContributions() {
        return contributionRepo.findByStatusOrderByCreatedAtDesc(ContributionStatus.PENDING_APPROVAL)
                .stream().map(this::toContributionDto).toList();
    }

    /** Trustee: approve or reject a contribution. */
    @Transactional
    public ContributionResponse decideContribution(Long id, boolean approve, String trusteeEmail) {
        User trustee = getUser(trusteeEmail);
        Contribution c = contributionRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Contribution not found"));

        if (approve) {
            c.setStatus(ContributionStatus.APPROVED);
            // Add to goal principal + accrued.
            InvestmentGoal goal = c.getGoal();
            goal.setPrincipalInvested(goal.getPrincipalInvested().add(c.getAmount()));
            goal.setAccruedValue(goal.getAccruedValue().add(c.getAmount()));
            goalRepo.save(goal);

            // Record transaction.
            Transaction tx = Transaction.builder()
                    .user(c.getUser())
                    .goal(goal)
                    .transactionType(c.getContributionType() == ContributionType.SIP
                            ? TransactionType.SIP : TransactionType.DEPOSIT)
                    .amount(c.getAmount())
                    .balanceAfter(goal.getAccruedValue())
                    .reference("CONTRIB-" + c.getId())
                    .build();
            transactionRepo.save(tx);
        } else {
            c.setStatus(ContributionStatus.REJECTED);
        }
        c.setApprovedBy(trustee);
        c.setDecidedAt(java.time.Instant.now());
        contributionRepo.save(c);
        return toContributionDto(c);
    }

    // -------- Helpers --------

    private ContributionResponse createContributionInternal(User user, InvestmentGoal goal,
                                                             BigDecimal amount,
                                                             ContributionType type) {
        boolean requiresApproval = amount.compareTo(BIG_DEPOSIT_THRESHOLD) >= 0;
        ContributionStatus status = requiresApproval
                ? ContributionStatus.PENDING_APPROVAL
                : ContributionStatus.APPROVED;

        Contribution c = Contribution.builder()
                .goal(goal)
                .user(user)
                .amount(amount)
                .contributionType(type)
                .status(status)
                .build();
        contributionRepo.save(c);

        // Auto-approved: update goal principal immediately.
        if (!requiresApproval) {
            goal.setPrincipalInvested(goal.getPrincipalInvested().add(amount));
            goal.setAccruedValue(goal.getAccruedValue().add(amount));
            goalRepo.save(goal);

            Transaction tx = Transaction.builder()
                    .user(user)
                    .goal(goal)
                    .transactionType(type == ContributionType.SIP
                            ? TransactionType.SIP : TransactionType.DEPOSIT)
                    .amount(amount)
                    .balanceAfter(goal.getAccruedValue())
                    .reference("CONTRIB-" + c.getId())
                    .build();
            transactionRepo.save(tx);
        }

        return toContributionDto(c);
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    public GoalResponse toGoalDto(InvestmentGoal g) {
        double progress = g.getTargetAmount().compareTo(BigDecimal.ZERO) == 0 ? 0 :
                g.getAccruedValue().doubleValue() / g.getTargetAmount().doubleValue() * 100;
        return new GoalResponse(
                g.getId(), g.getName(), g.getTargetAmount(), g.getPromisedRate(),
                g.getTenureYears(), g.getGoalType().name(), g.getMonthlySip(),
                g.getStartDate(), g.getMaturityDate(), g.getLockInMonths(),
                g.getPrincipalInvested(), g.getAccruedValue(), g.getStatus().name(),
                Math.min(100, progress));
    }

    private ContributionResponse toContributionDto(Contribution c) {
        boolean req = c.getAmount().compareTo(BIG_DEPOSIT_THRESHOLD) >= 0;
        return new ContributionResponse(
                c.getId(), c.getGoal().getId(), c.getGoal().getName(),
                c.getAmount(), c.getContributionType().name(), c.getStatus().name(),
                c.getCreatedAt(), c.getDecidedAt(), req);
    }
}
