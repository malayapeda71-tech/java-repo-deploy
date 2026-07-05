package com.retirementtrust.service;

import com.retirementtrust.dto.AllocationRequest;
import com.retirementtrust.dto.AllocationResponse;
import com.retirementtrust.model.Allocation;
import com.retirementtrust.model.AllocationStatus;
import com.retirementtrust.model.Role;
import com.retirementtrust.model.User;
import com.retirementtrust.repository.AllocationRepository;
import com.retirementtrust.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

/**
 * Trustee allocates capital to an Asset Manager for a given category.
 */
@Service
public class AllocationService {

    private final AllocationRepository allocationRepo;
    private final UserRepository userRepository;

    public AllocationService(AllocationRepository allocationRepo, UserRepository userRepository) {
        this.allocationRepo = allocationRepo;
        this.userRepository = userRepository;
    }

    @Transactional
    public AllocationResponse createAllocation(String trusteeEmail, AllocationRequest req) {
        User trustee = getUser(trusteeEmail);
        User assetManager = userRepository.findById(req.assetManagerId())
                .orElseThrow(() -> new IllegalArgumentException("Asset manager not found"));

        if (assetManager.getRole() != Role.ASSET_MANAGER) {
            throw new IllegalArgumentException("Target user is not an ASSET_MANAGER");
        }

        Allocation allocation = Allocation.builder()
                .trustee(trustee)
                .assetManager(assetManager)
                .category(req.category())
                .amount(req.amount())
                .build();

        allocationRepo.save(allocation);
        return toDto(allocation);
    }

    @Transactional(readOnly = true)
    public List<AllocationResponse> getAllAllocations() {
        return allocationRepo.findByStatusOrderByCreatedAtDesc(AllocationStatus.ACTIVE)
                .stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<AllocationResponse> getManagerAllocations(String email) {
        User manager = getUser(email);
        return allocationRepo.findByAssetManagerAndStatusOrderByCreatedAtDesc(manager, AllocationStatus.ACTIVE)
                .stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getAssetManagerList() {
        return userRepository.findByRole(Role.ASSET_MANAGER).stream()
                .filter(User::isEnabled)
                .map(u -> Map.<String, Object>of("id", u.getId(), "fullName", u.getFullName(), "email", u.getEmail()))
                .toList();
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    public AllocationResponse toDto(Allocation a) {
        return new AllocationResponse(
                a.getId(),
                a.getAssetManager().getId(),
                a.getAssetManager().getFullName(),
                a.getCategory().name(),
                a.getAmount(),
                a.getStatus().name(),
                a.getCreatedAt());
    }
}
