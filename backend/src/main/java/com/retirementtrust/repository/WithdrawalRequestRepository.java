package com.retirementtrust.repository;

import com.retirementtrust.model.User;
import com.retirementtrust.model.WithdrawalRequest;
import com.retirementtrust.model.WithdrawalStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WithdrawalRequestRepository extends JpaRepository<WithdrawalRequest, Long> {
    List<WithdrawalRequest> findByUserOrderByRequestedAtDesc(User user);
    List<WithdrawalRequest> findByStatusOrderByRequestedAtDesc(WithdrawalStatus status);
    long countByStatus(WithdrawalStatus status);
}
