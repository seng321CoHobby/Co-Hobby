import { requestRefresh, type AuthResponse } from '../api/auth.ts'

const LOCK_NAME = 'cohobby-refresh'

let inFlight: Promise<AuthResponse> | null = null

/**
 * Exchanges the refresh cookie for a new access token (POST /auth/refresh).
 *
 * The backend lets a refresh token work once and treats a second use as theft, which signs the user
 * out everywhere. So two refreshes must never run at the same time:
 * - in this tab, callers that arrive while a refresh is running share its result;
 * - across tabs, the request runs inside a Web Lock, so another tab waits and then sends the new
 *   cookie the first tab received.
 */
export function refreshSession(): Promise<AuthResponse> {
  if (!inFlight) {
    inFlight = withLock(requestRefresh).finally(() => {
      inFlight = null
    })
  }
  return inFlight
}

function withLock<T>(task: () => Promise<T>): Promise<T> {
  // Browsers that have no Web Locks (or an insecure page) refresh without the cross-tab lock.
  return navigator.locks ? navigator.locks.request(LOCK_NAME, task) : task()
}
