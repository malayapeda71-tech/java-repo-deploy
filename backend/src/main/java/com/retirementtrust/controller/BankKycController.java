package com.retirementtrust.controller;

import com.retirementtrust.dto.BankKycRequest;
import com.retirementtrust.dto.BankKycResponse;
import com.retirementtrust.model.KycStatus;
import com.retirementtrust.service.BankKycService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class BankKycController {

    private final BankKycService bankKycService;

    public BankKycController(BankKycService bankKycService) {
        this.bankKycService = bankKycService;
    }

    /** USER: view own KYC/bank details. */
    @GetMapping("/user/bank-kyc")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BankKycResponse> getDetails(@AuthenticationPrincipal UserDetails principal) {
        BankKycResponse res = bankKycService.getDetails(principal.getUsername());
        return res != null ? ResponseEntity.ok(res) : ResponseEntity.noContent().build();
    }

    /** USER: submit or update KYC/bank details (moves status to PENDING). */
    @PostMapping("/user/bank-kyc")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BankKycResponse> submitDetails(
            @AuthenticationPrincipal UserDetails principal,
            @RequestBody BankKycRequest req) {
        return ResponseEntity.ok(bankKycService.submitDetails(principal.getUsername(), req));
    }

    /** ADMIN: approve or reject a user's KYC. */
    @PatchMapping("/admin/bank-kyc/{userId}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<BankKycResponse> updateStatus(
            @PathVariable Long userId,
            @RequestParam KycStatus status) {
        return ResponseEntity.ok(bankKycService.updateVerificationStatus(userId, status));
    }
}
