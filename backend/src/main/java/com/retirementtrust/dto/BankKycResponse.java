package com.retirementtrust.dto;

public record BankKycResponse(
        Long id,
        Long userId,
        String aadhaarNo,
        String panCard,
        String bankName,
        String accountNumber,
        String ifscCode,
        String accountHolderName,
        String nomineeName,
        String nomineeRelationship,
        String nomineeDob,
        boolean usPersonFatca,
        String taxResidencyCountry,
        String foreignTaxId,
        String verificationStatus
) {}
