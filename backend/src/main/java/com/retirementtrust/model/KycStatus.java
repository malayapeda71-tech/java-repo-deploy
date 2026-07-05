package com.retirementtrust.model;

/**
 * Tracks the Know-Your-Customer verification state for a user account.
 */
public enum KycStatus {
    NOT_SUBMITTED,
    PENDING,
    VERIFIED,
    REJECTED
}
