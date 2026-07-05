package com.retirementtrust.controller;

import com.retirementtrust.dto.*;
import com.retirementtrust.service.DashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

/**
 * Role-guarded dashboard aggregate endpoints — now backed by real DB figures
 * via {@link DashboardService}.
 */
@RestController
@RequestMapping("/api")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/user/dashboard")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<UserDashboardResponse> userDashboard(
            @AuthenticationPrincipal UserDetails principal) {
        return ResponseEntity.ok(dashboardService.getUserDashboard(principal.getUsername()));
    }

    @GetMapping("/trustee/dashboard")
    @PreAuthorize("hasRole('TRUSTEE')")
    public ResponseEntity<TrusteeDashboardResponse> trusteeDashboard() {
        return ResponseEntity.ok(dashboardService.getTrusteeDashboard());
    }

    @GetMapping("/asset-manager/dashboard")
    @PreAuthorize("hasRole('ASSET_MANAGER')")
    public ResponseEntity<AssetManagerDashboardResponse> assetManagerDashboard(
            @AuthenticationPrincipal UserDetails principal) {
        return ResponseEntity.ok(dashboardService.getAssetManagerDashboard(principal.getUsername()));
    }

    @GetMapping("/auditor/dashboard")
    @PreAuthorize("hasRole('AUDITOR')")
    public ResponseEntity<AuditorDashboardResponse> auditorDashboard() {
        return ResponseEntity.ok(dashboardService.getAuditorDashboard());
    }

    @GetMapping("/admin/dashboard")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<TrusteeDashboardResponse> adminDashboard() {
        return ResponseEntity.ok(dashboardService.getTrusteeDashboard());
    }
}
