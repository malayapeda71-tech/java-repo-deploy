package com.retirementtrust.controller;

import com.retirementtrust.dto.AllocationRequest;
import com.retirementtrust.dto.AllocationResponse;
import com.retirementtrust.service.AllocationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class AllocationController {

    private final AllocationService allocationService;

    public AllocationController(AllocationService allocationService) {
        this.allocationService = allocationService;
    }

    /** TRUSTEE: create a new capital allocation for an asset manager. */
    @PostMapping("/trustee/allocations")
    @PreAuthorize("hasRole('TRUSTEE')")
    public ResponseEntity<AllocationResponse> createAllocation(
            @AuthenticationPrincipal UserDetails principal,
            @Valid @RequestBody AllocationRequest req) {
        return ResponseEntity.ok(allocationService.createAllocation(principal.getUsername(), req));
    }

    /** TRUSTEE: list all active allocations. */
    @GetMapping("/trustee/allocations")
    @PreAuthorize("hasRole('TRUSTEE')")
    public ResponseEntity<List<AllocationResponse>> getAllAllocations() {
        return ResponseEntity.ok(allocationService.getAllAllocations());
    }

    /** ASSET_MANAGER: view own mandates. */
    @GetMapping("/asset-manager/allocations")
    @PreAuthorize("hasRole('ASSET_MANAGER')")
    public ResponseEntity<List<AllocationResponse>> getManagerAllocations(
            @AuthenticationPrincipal UserDetails principal) {
        return ResponseEntity.ok(allocationService.getManagerAllocations(principal.getUsername()));
    }

    /** TRUSTEE: list all registered asset managers (for the allocation form dropdown). */
    @GetMapping("/trustee/asset-managers")
    @PreAuthorize("hasRole('TRUSTEE')")
    public ResponseEntity<List<Map<String, Object>>> getAssetManagers() {
        return ResponseEntity.ok(allocationService.getAssetManagerList());
    }
}
