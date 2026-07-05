package com.retirementtrust.model;

import jakarta.persistence.*;
import lombok.*;

/**
 * Bank account, KYC document references, nominee, and FATCA details for a USER.
 * verificationStatus tracks the admin/trustee KYC approval lifecycle.
 */
@Entity
@Table(name = "bank_kyc_details")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BankKycDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    // --- Identity ---
    @Column(name = "aadhaar_no")
    private String aadhaarNo;

    @Column(name = "pan_card")
    private String panCard;

    // --- Bank ---
    @Column(name = "bank_name")
    private String bankName;

    @Column(name = "account_number")
    private String accountNumber;

    @Column(name = "ifsc_code")
    private String ifscCode;

    @Column(name = "account_holder_name")
    private String accountHolderName;

    // --- Nominee ---
    @Column(name = "nominee_name")
    private String nomineeName;

    @Column(name = "nominee_relationship")
    private String nomineeRelationship;

    @Column(name = "nominee_dob")
    private String nomineeDob;

    // --- FATCA ---
    @Column(name = "is_us_person")
    @Builder.Default
    private boolean usPersonFatca = false;

    @Column(name = "tax_residency_country")
    private String taxResidencyCountry;

    @Column(name = "foreign_tax_id")
    private String foreignTaxId;

    @Enumerated(EnumType.STRING)
    @Column(name = "verification_status", nullable = false)
    @Builder.Default
    private KycStatus verificationStatus = KycStatus.NOT_SUBMITTED;
}
