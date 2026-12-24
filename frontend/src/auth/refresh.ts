import { requestRefresh, type AuthResponse } from '../api/auth.ts'

const LOCK_NAME = 'cohobby-refresh'

let inFlight: Promise<AuthResponse> | null = null
let abort = new AbortController()

/**
 * Exchanges the refresh cookie for a new access token (POST /auth/refresh).
 *
 * The backend lets a refresh token work once. A second use is accepted for a few seconds only (a
 * reload can lose the answer) and then treated as theft, which ends the session. So two refreshes
 * must never run at the same time:
 * - in this tab, callers that arrive while a refresh is running share its result;
 * - across tabs, the request runs inside a Web Lock, so another tab waits and then sends the new
 *   cookie the first tab received.
 */
export function refreshSession(): Promise<AuthResponse> {
  if (!inFlight) {
    const { signal } = (abort = new AbortController())
    inFlight = withLock(() => requestRefresh(signal)).finally(() => {
      inFlight = null
    })
  }
  return inFlight
}

/**
 * Cancels the refresh that is running, if any. For a log out: a late answer would put the old
 * cookie back, even over the cookie of the next login.
 */
export function cancelRefresh(): void {
  abort.abort()
}

function withLock<T>(task: () => Promise<T>): Promise<T> {
  // Browsers that have no Web Locks (or an insecure page) refresh without the cross-tab lock.
  return navigator.locks ? navigator.locks.request(LOCK_NAME, task) : task()
}
