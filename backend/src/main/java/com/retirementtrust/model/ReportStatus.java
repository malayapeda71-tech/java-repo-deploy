package com.retirementtrust.model;

/** Lifecycle of an asset manager's submitted report through audit and trustee review. */
public enum ReportStatus {
    SUBMITTED,
    UNDER_AUDIT,
    APPROVED,
    FLAGGED
}
