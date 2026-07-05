export type Role = 'USER' | 'ADMIN' | 'TRUSTEE' | 'ASSET_MANAGER' | 'AUDITOR';

export interface RegisterRequest {
  fullName: string;
  email: string;
  password: string;
  role: Role;
}

export interface LoginRequest {
  email: string;
  password: string;
}

/** Shape of the backend's AuthResponse. */
export interface AuthResponse {
  token: string;
  userId: number;
  fullName: string;
  email: string;
  role: Role;
}

/** The authenticated user we keep in memory / localStorage. */
export interface AuthUser {
  userId: number;
  fullName: string;
  email: string;
  role: Role;
}
