package com.retirementtrust.repository;

import com.retirementtrust.model.BankKycDetails;
import com.retirementtrust.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BankKycDetailsRepository extends JpaRepository<BankKycDetails, Long> {
    Optional<BankKycDetails> findByUser(User user);
}
