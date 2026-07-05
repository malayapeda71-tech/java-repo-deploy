package com.retirementtrust.dto;

public record ProfileRequest(
        String mobile,
        String maritalStatus,
        Integer numDependents,
        String nationality,
        String addressLine1,
        String addressLine2,
        String city,
        String state,
        String country,
        String postalCode
) {}
