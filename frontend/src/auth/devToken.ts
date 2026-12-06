import { apiRequest } from '../api/client.ts'

/** Response of POST /dev/token (backend dev profile only, not part of api/openapi.yaml). */
export interface DevToken {
  accessToken: string
  tokenType: string
  userId: string
  expiresAt: string
}

/**
 * Asks the local JWT stub (DD-03) for a test token. Without a user ID the backend picks a new
 * random user; pass one to act as the same user again, e.g. a group's OWNER.
 */
export function requestDevToken(userId?: string): Promise<DevToken> {
  return apiRequest<DevToken>('/dev/token', {
    method: 'POST',
    body: userId ? { userId } : undefined,
  })
}
