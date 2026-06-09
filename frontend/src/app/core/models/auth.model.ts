export interface AuthRequest {
  username?: string;
  email: string;
  password: string;
}

export interface AuthResponse {
  token: string;
  username: string;
  email: string;
  roles: string[];
}

export interface AuthSession extends AuthResponse {}
