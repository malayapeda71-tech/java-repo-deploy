package com.retirementtrust.service;

import com.retirementtrust.dto.BankKycRequest;
import com.retirementtrust.dto.BankKycResponse;
import com.retirementtrust.model.BankKycDetails;
import com.retirementtrust.model.KycStatus;
import com.retirementtrust.model.User;
import com.retirementtrust.repository.BankKycDetailsRepository;
import com.retirementtrust.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Manage KYC/bank details submission. Submission moves the status to PENDING.
 * Approval/rejection is handled by an admin-level call that updates verificationStatus
 * and mirrors it onto User.kycStatus.
 */
@Service
public class BankKycService {

    private final BankKycDetailsRepository bankKycRepo;
    private final UserRepository userRepository;

    public BankKycService(BankKycDetailsRepository bankKycRepo, UserRepository userRepository) {
        this.bankKycRepo = bankKycRepo;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public BankKycResponse getDetails(String email) {
        User user = getUser(email);
        return bankKycRepo.findByUser(user).map(this::toDto).orElse(null);
    }

    @Transactional
    public BankKycResponse submitDetails(String email, BankKycRequest req) {
        User user = getUser(email);
        BankKycDetails details = bankKycRepo.findByUser(user)
                .orElse(BankKycDetails.builder().user(user).build());

        details.setAadhaarNo(req.aadhaarNo());
        details.setPanCard(req.panCard());
        details.setBankName(req.bankName());
        details.setAccountNumber(req.accountNumber());
        details.setIfscCode(req.ifscCode());
        details.setAccountHolderName(req.accountHolderName());
        details.setNomineeName(req.nomineeName());
        details.setNomineeRelationship(req.nomineeRelationship());
        details.setNomineeDob(req.nomineeDob());
        details.setUsPersonFatca(req.usPersonFatca());
        details.setTaxResidencyCountry(req.taxResidencyCountry());
        details.setForeignTaxId(req.foreignTaxId());
        details.setVerificationStatus(KycStatus.PENDING);

        bankKycRepo.save(details);

        // Reflect status on User entity.
        user.setKycStatus(KycStatus.PENDING);
        userRepository.save(user);

        return toDto(details);
    }

    @Transactional
    public BankKycResponse updateVerificationStatus(Long userId, KycStatus status) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        BankKycDetails details = bankKycRepo.findByUser(user)
                .orElseThrow(() -> new IllegalArgumentException("KYC details not found"));

        details.setVerificationStatus(status);
        bankKycRepo.save(details);
        user.setKycStatus(status);
        userRepository.save(user);

        return toDto(details);
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    private BankKycResponse toDto(BankKycDetails d) {
        return new BankKycResponse(
                d.getId(),
                d.getUser().getId(),
                d.getAadhaarNo(),
                d.getPanCard(),
                d.getBankName(),
                d.getAccountNumber(),
                d.getIfscCode(),
                d.getAccountHolderName(),
                d.getNomineeName(),
                d.getNomineeRelationship(),
                d.getNomineeDob(),
                d.isUsPersonFatca(),
                d.getTaxResidencyCountry(),
                d.getForeignTaxId(),
                d.getVerificationStatus().name()
        );
    }
}
