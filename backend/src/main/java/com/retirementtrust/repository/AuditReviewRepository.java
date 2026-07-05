package com.retirementtrust.repository;

import com.retirementtrust.model.AuditDecision;
import com.retirementtrust.model.AuditReview;
import com.retirementtrust.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AuditReviewRepository extends JpaRepository<AuditReview, Long> {
    List<AuditReview> findByAuditorOrderByReviewedAtDesc(User auditor);
    long countByDecision(AuditDecision decision);
    long count();
}
