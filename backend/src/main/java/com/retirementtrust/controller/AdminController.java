package com.retirementtrust.controller;

import com.retirementtrust.dto.BankKycResponse;
import com.retirementtrust.model.KycStatus;
import com.retirementtrust.model.Role;
import com.retirementtrust.model.User;
import com.retirementtrust.repository.InvestmentGoalRepository;
import com.retirementtrust.repository.UserRepository;
import com.retirementtrust.service.BankKycService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Admin-only endpoints: platform stats, user listing, and KYC approval.
 */
@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final UserRepository userRepository;
    private final InvestmentGoalRepository goalRepo;
    private final BankKycService bankKycService;

    public AdminController(UserRepository userRepository,
                           InvestmentGoalRepository goalRepo,
                           BankKycService bankKycService) {
        this.userRepository = userRepository;
        this.goalRepo = goalRepo;
        this.bankKycService = bankKycService;
    }

    /** Full platform statistics for the admin dashboard. */
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> platformStats() {
        long totalUsers      = userRepository.countByRole(Role.USER);
        long totalTrustees   = userRepository.countByRole(Role.TRUSTEE);
        long totalManagers   = userRepository.countByRole(Role.ASSET_MANAGER);
        long totalAuditors   = userRepository.countByRole(Role.AUDITOR);
        long totalGoals      = goalRepo.count();
        long pendingKyc      = userRepository.findByRole(Role.USER).stream()
                .filter(u -> u.getKycStatus() == KycStatus.PENDING)
                .count();

        return ResponseEntity.ok(Map.of(
                "totalUsers",        totalUsers,
                "totalTrustees",     totalTrustees,
                "totalAssetManagers", totalManagers,
                "totalAuditors",     totalAuditors,
                "totalGoals",        totalGoals,
                "pendingKyc",        pendingKyc
        ));
    }

    /** List all registered users with their roles and KYC status. */
    @GetMapping("/users")
    public ResponseEntity<List<Map<String, Object>>> listUsers() {
        List<Map<String, Object>> users = userRepository.findAll().stream()
                .map(u -> Map.<String, Object>of(
                        "id",         u.getId(),
                        "fullName",   u.getFullName(),
                        "email",      u.getEmail(),
                        "role",       u.getRole().name(),
                        "kycStatus",  u.getKycStatus().name(),
                        "enabled",    u.isEnabled()
                ))
                .toList();
        return ResponseEntity.ok(users);
    }

    /** Enable or disable a user account. */
    @PatchMapping("/users/{id}/enabled")
    public ResponseEntity<Map<String, Object>> setEnabled(
            @PathVariable Long id,
            @RequestParam boolean enabled) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        user.setEnabled(enabled);
        userRepository.save(user);
        return ResponseEntity.ok(Map.of("id", user.getId(), "enabled", user.isEnabled()));
    }

    /** List all users with KYC status PENDING — for the KYC approvals queue. */
    @GetMapping("/kyc/pending")
    public ResponseEntity<List<BankKycResponse>> pendingKycList() {
        List<BankKycResponse> pending = userRepository.findByRole(Role.USER).stream()
                .filter(u -> u.getKycStatus() == KycStatus.PENDING)
                .map(u -> bankKycService.getDetails(u.getEmail()))
                .filter(d -> d != null)
                .toList();
        return ResponseEntity.ok(pending);
    }

    /** Approve or reject a user's KYC (delegates to BankKycService). */
    @PatchMapping("/kyc/{userId}/status")
    public ResponseEntity<BankKycResponse> updateKycStatus(
            @PathVariable Long userId,
            @RequestParam KycStatus status) {
        return ResponseEntity.ok(bankKycService.updateVerificationStatus(userId, status));
    }
}
