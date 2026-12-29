export interface LoginRequest {
  email: string;
  password: string;
}

/** Backend kayıtta rol her zaman INDIVIDUAL atanır; `role` gönderilse bile yok sayılır. */
export interface RegisterRequest {
  email: string;
  password: string;
  role?: 'INDIVIDUAL';
  gender?: string;
  firstName?: string;
  lastName?: string;
}

export interface AuthResponse {
  token: string;
  refreshToken: string;
  email: string;
  role: 'ADMIN' | 'CORPORATE' | 'INDIVIDUAL';
  firstName?: string;
  lastName?: string;
}
