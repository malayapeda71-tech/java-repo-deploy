package com.retirementtrust.repository;

import com.retirementtrust.model.Transaction;
import com.retirementtrust.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByUserOrderByCreatedAtDesc(User user);
    List<Transaction> findByUserOrderByCreatedAtDesc(User user, Pageable pageable);
}
