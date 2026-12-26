import type { Session } from '../auth/AuthProvider.tsx'

let pending: Session | undefined

export const TEST_USER_ID = '3fa85f64-5717-4562-b3fc-2c963f66afa6'

/**
 * Makes the next renderApp start signed in, as a user who logged in earlier. The token is the one
 * the tests look for in the Authorization header.
 */
export function signInForTest(userId: string = TEST_USER_ID, token = 'dev-token') {
  pending = { token, userId }
}

/** The session set by signInForTest, handed over once. */
export function takeTestSession(): Session | undefined {
  const session = pending
  pending = undefined
  return session
}
