package com.retirementtrust.repository;

import com.retirementtrust.model.Allocation;
import com.retirementtrust.model.AllocationStatus;
import com.retirementtrust.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.List;

public interface AllocationRepository extends JpaRepository<Allocation, Long> {
    List<Allocation> findByAssetManagerAndStatusOrderByCreatedAtDesc(User assetManager, AllocationStatus status);
    List<Allocation> findByStatusOrderByCreatedAtDesc(AllocationStatus status);

    @Query("SELECT COALESCE(SUM(a.amount), 0) FROM Allocation a WHERE a.status = 'ACTIVE'")
    BigDecimal sumActiveAllocations();
}
