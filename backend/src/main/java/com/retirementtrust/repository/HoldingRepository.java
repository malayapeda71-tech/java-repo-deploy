package com.retirementtrust.repository;

import com.retirementtrust.model.AssetReport;
import com.retirementtrust.model.Holding;
import com.retirementtrust.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.List;

public interface HoldingRepository extends JpaRepository<Holding, Long> {
    List<Holding> findByAssetManagerOrderByCreatedAtDesc(User assetManager);
    List<Holding> findByAssetReport(AssetReport report);

    @Query("SELECT COALESCE(SUM(h.currentMarketValue), 0) FROM Holding h WHERE h.assetManager = :manager")
    BigDecimal sumCurrentMarketValueByManager(User manager);

    @Query("SELECT COALESCE(SUM(h.currentMarketValue), 0) FROM Holding h")
    BigDecimal sumAllCurrentMarketValues();
}
