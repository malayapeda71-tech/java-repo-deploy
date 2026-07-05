package com.retirementtrust.repository;

import com.retirementtrust.model.Contribution;
import com.retirementtrust.model.ContributionStatus;
import com.retirementtrust.model.InvestmentGoal;
import com.retirementtrust.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.List;

public interface ContributionRepository extends JpaRepository<Contribution, Long> {
    List<Contribution> findByUserOrderByCreatedAtDesc(User user);
    List<Contribution> findByGoalAndStatusOrderByCreatedAtDesc(InvestmentGoal goal, ContributionStatus status);
    List<Contribution> findByStatusOrderByCreatedAtDesc(ContributionStatus status);

    @Query("SELECT COALESCE(SUM(c.amount), 0) FROM Contribution c WHERE c.status = 'APPROVED'")
    BigDecimal sumApprovedContributions();
}
