package com.retirementtrust.model;

/**
 * The five roles in the Retirement Trust platform. Each role maps to its own
 * module/dashboard on the frontend and to authority-based access on the backend.
 */
public enum Role {
    USER,
    ADMIN,
    TRUSTEE,
    ASSET_MANAGER,
    AUDITOR
}
