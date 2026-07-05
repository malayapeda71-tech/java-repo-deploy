package com.retirementtrust.controller;

import com.retirementtrust.dto.WithdrawalRequestDto;
import com.retirementtrust.dto.WithdrawalResponse;
import com.retirementtrust.service.WithdrawalService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class WithdrawalController {

    private final WithdrawalService withdrawalService;

    public WithdrawalController(WithdrawalService withdrawalService) {
        this.withdrawalService = withdrawalService;
    }

    @PostMapping("/user/withdrawals")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<WithdrawalResponse> raiseWithdrawal(
            @AuthenticationPrincipal UserDetails principal,
            @Valid @RequestBody WithdrawalRequestDto dto) {
        return ResponseEntity.ok(withdrawalService.raiseWithdrawalRequest(principal.getUsername(), dto));
    }

    @GetMapping("/user/withdrawals")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<WithdrawalResponse>> getUserWithdrawals(
            @AuthenticationPrincipal UserDetails principal) {
        return ResponseEntity.ok(withdrawalService.getUserWithdrawals(principal.getUsername()));
    }

    @GetMapping("/trustee/withdrawals/pending")
    @PreAuthorize("hasRole('TRUSTEE')")
    public ResponseEntity<List<WithdrawalResponse>> getPendingWithdrawals() {
        return ResponseEntity.ok(withdrawalService.getPendingWithdrawals());
    }

    @PatchMapping("/trustee/withdrawals/{id}/decide")
    @PreAuthorize("hasRole('TRUSTEE')")
    public ResponseEntity<WithdrawalResponse> decideWithdrawal(
            @PathVariable Long id,
            @RequestParam boolean approve,
            @RequestParam(required = false, defaultValue = "") String note,
            @AuthenticationPrincipal UserDetails principal) {
        return ResponseEntity.ok(
                withdrawalService.decideWithdrawal(id, approve, note, principal.getUsername()));
    }
}
