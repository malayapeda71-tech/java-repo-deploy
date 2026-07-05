package com.retirementtrust.repository;

import com.retirementtrust.model.FundReport;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FundReportRepository extends JpaRepository<FundReport, Long> {
    List<FundReport> findAllByOrderByPublishedAtDesc();
    Optional<FundReport> findByPeriod(String period);
}
