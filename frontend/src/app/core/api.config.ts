/** Base URL of the Spring Boot backend API. */
export const API_BASE = 'http://localhost:8080/api';

/**
 * Maps a backend role name to the frontend route segment for its module.
 * Used after login to send each account to the correct dashboard.
 */
export const ROLE_HOME: Record<string, string> = {
  USER: '/app/user',
  ADMIN: '/app/admin',
  TRUSTEE: '/app/trustee',
  ASSET_MANAGER: '/app/asset-manager',
  AUDITOR: '/app/auditor',
};
