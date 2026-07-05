package com.retirementtrust.repository;

import com.retirementtrust.model.GoalStatus;
import com.retirementtrust.model.InvestmentGoal;
import com.retirementtrust.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InvestmentGoalRepository extends JpaRepository<InvestmentGoal, Long> {
    List<InvestmentGoal> findByUserOrderByCreatedAtDesc(User user);
    List<InvestmentGoal> findByStatus(GoalStatus status);
    long countByStatus(GoalStatus status);
}
