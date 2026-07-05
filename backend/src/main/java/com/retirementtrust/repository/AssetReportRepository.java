package com.retirementtrust.repository;

import com.retirementtrust.model.AssetReport;
import com.retirementtrust.model.ReportStatus;
import com.retirementtrust.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AssetReportRepository extends JpaRepository<AssetReport, Long> {
    List<AssetReport> findByAssetManagerOrderBySubmittedAtDesc(User assetManager);
    List<AssetReport> findByStatusOrderBySubmittedAtDesc(ReportStatus status);
    long countByStatus(ReportStatus status);
}
