package com.retirementtrust.dto;

public record BankKycRequest(
        // Identity
        String aadhaarNo,
        String panCard,
        // Bank
        String bankName,
        String accountNumber,
        String ifscCode,
        String accountHolderName,
        // Nominee
        String nomineeName,
        String nomineeRelationship,
        String nomineeDob,
        // FATCA
        boolean usPersonFatca,
        String taxResidencyCountry,
        String foreignTaxId
) {}
