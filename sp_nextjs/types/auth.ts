export type UserRole = "super_admin" | "admin" | "viewer";

export interface User {
  id: string;
  email: string;
  fullName: string;
  role: UserRole;
  isActive: boolean;
  mfaEnabled: boolean;
}

export interface AuthState {
  user: User | null;
  isAuthenticated: boolean;
  isLoading: boolean;
}

export interface LoginCredentials {
  email: string;
}

export interface OtpVerification {
  email: string;
  otp: string;
}

export interface AuthResponse {
  token: string;
  user: User;
  requiresMfa: boolean;
  message?: string;
}
