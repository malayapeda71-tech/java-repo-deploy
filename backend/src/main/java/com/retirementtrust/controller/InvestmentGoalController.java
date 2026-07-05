package com.retirementtrust.controller;

import com.retirementtrust.dto.ContributionRequest;
import com.retirementtrust.dto.ContributionResponse;
import com.retirementtrust.dto.GoalRequest;
import com.retirementtrust.dto.GoalResponse;
import com.retirementtrust.service.InvestmentGoalService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class InvestmentGoalController {

    private final InvestmentGoalService goalService;

    public InvestmentGoalController(InvestmentGoalService goalService) {
        this.goalService = goalService;
    }

    // --------- USER endpoints ---------

    @GetMapping("/user/goals")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<GoalResponse>> getUserGoals(@AuthenticationPrincipal UserDetails principal) {
        return ResponseEntity.ok(goalService.getUserGoals(principal.getUsername()));
    }

    @PostMapping("/user/goals")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<GoalResponse> createGoal(
            @AuthenticationPrincipal UserDetails principal,
            @Valid @RequestBody GoalRequest req) {
        return ResponseEntity.ok(goalService.createGoal(principal.getUsername(), req));
    }

    @PostMapping("/user/contributions")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ContributionResponse> contribute(
            @AuthenticationPrincipal UserDetails principal,
            @Valid @RequestBody ContributionRequest req) {
        return ResponseEntity.ok(goalService.contribute(principal.getUsername(), req));
    }

    @GetMapping("/user/contributions")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<ContributionResponse>> getUserContributions(
            @AuthenticationPrincipal UserDetails principal) {
        return ResponseEntity.ok(goalService.getUserContributions(principal.getUsername()));
    }

    // --------- TRUSTEE endpoints ---------

    @GetMapping("/trustee/contributions/pending")
    @PreAuthorize("hasRole('TRUSTEE')")
    public ResponseEntity<List<ContributionResponse>> getPendingContributions() {
        return ResponseEntity.ok(goalService.getPendingContributions());
    }

    @PatchMapping("/trustee/contributions/{id}/decide")
    @PreAuthorize("hasRole('TRUSTEE')")
    public ResponseEntity<ContributionResponse> decideContribution(
            @PathVariable Long id,
            @RequestParam boolean approve,
            @AuthenticationPrincipal UserDetails principal) {
        return ResponseEntity.ok(goalService.decideContribution(id, approve, principal.getUsername()));
    }
}
