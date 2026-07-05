package com.retirementtrust.dto;

/**
 * Returned by login/register: the JWT plus the essentials the frontend needs to
 * route the user to the right module.
 */
public record AuthResponse(
        String token,
        Long userId,
        String fullName,
        String email,
        String role
) {
}
