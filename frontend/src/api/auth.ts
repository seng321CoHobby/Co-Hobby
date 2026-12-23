import { apiRequest } from './client.ts'

/** The AuthResponse schema in api/openapi.yaml. */
export interface AuthResponse {
  accessToken: string
  tokenType: string
  userId: string
  expiresAt: string
}

export interface Credentials {
  email: string
  password: string
}

/** POST /auth/register: creates an account and signs in. 409 EMAIL_TAKEN if the email exists. */
export function registerAccount(credentials: Credentials): Promise<AuthResponse> {
  return apiRequest<AuthResponse>('/auth/register', { method: 'POST', body: credentials })
}

/** POST /auth/login. 401 BAD_CREDENTIALS for an unknown email or a wrong password. */
export function loginAccount(credentials: Credentials): Promise<AuthResponse> {
  return apiRequest<AuthResponse>('/auth/login', { method: 'POST', body: credentials })
}

/** POST /auth/refresh: the refresh token is the httpOnly cookie, so no body is sent. */
export function requestRefresh(): Promise<AuthResponse> {
  return apiRequest<AuthResponse>('/auth/refresh', { method: 'POST' })
}

/** POST /auth/logout: revokes the refresh tokens of this session. Always 204. */
export function requestLogout(): Promise<void> {
  return apiRequest<void>('/auth/logout', { method: 'POST' })
}
