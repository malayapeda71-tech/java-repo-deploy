package com.retirementtrust.controller;

import com.retirementtrust.dto.TransactionResponse;
import com.retirementtrust.model.Transaction;
import com.retirementtrust.model.User;
import com.retirementtrust.repository.TransactionRepository;
import com.retirementtrust.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/user/transactions")
public class TransactionController {

    private final TransactionRepository transactionRepo;
    private final UserRepository userRepository;

    public TransactionController(TransactionRepository transactionRepo,
                                  UserRepository userRepository) {
        this.transactionRepo = transactionRepo;
        this.userRepository = userRepository;
    }

    @GetMapping
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<TransactionResponse>> getTransactions(
            @AuthenticationPrincipal UserDetails principal) {
        User user = userRepository.findByEmail(principal.getUsername())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        List<TransactionResponse> result = transactionRepo.findByUserOrderByCreatedAtDesc(user)
                .stream().map(this::toDto).toList();
        return ResponseEntity.ok(result);
    }

    private TransactionResponse toDto(Transaction t) {
        return new TransactionResponse(
                t.getId(),
                t.getTransactionType().name(),
                t.getAmount(),
                t.getBalanceAfter(),
                t.getReference(),
                t.getGoal() != null ? t.getGoal().getId() : null,
                t.getGoal() != null ? t.getGoal().getName() : null,
                t.getCreatedAt()
        );
    }
}
