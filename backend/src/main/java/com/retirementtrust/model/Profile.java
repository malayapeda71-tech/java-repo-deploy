package com.retirementtrust.model;

import jakarta.persistence.*;
import lombok.*;

/**
 * Extended personal details for a USER account.
 * One-to-one with {@link User}.
 */
@Entity
@Table(name = "profiles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Profile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    private String mobile;

    private String maritalStatus;

    @Column(name = "num_dependents")
    private Integer numDependents;

    private String nationality;

    @Column(name = "address_line1")
    private String addressLine1;

    @Column(name = "address_line2")
    private String addressLine2;

    private String city;

    private String state;

    private String country;

    @Column(name = "postal_code")
    private String postalCode;
}
