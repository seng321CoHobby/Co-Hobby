import { createContext } from 'react'
import type { ApiError } from '../api/client.ts'

export interface AuthState {
  /** Access token for write requests and private reads, or null when signed out. It lives in memory only. */
  token: string | null
  /** The signed-in user's ID (the token's `sub` claim), or null when signed out. */
  userId: string | null
  /** True while the app checks after a page load whether the refresh cookie still gives a session. */
  loading: boolean
  /**
   * Set when that check could not reach the server (not when the cookie holds no session). The user
   * may well still be signed in, so screens that need a login offer retryCheck instead of Login.
   */
  checkError: ApiError | null
  /** Repeats the check after a page load. */
  retryCheck: () => void
  /** Signs in with an account. Rejects with an ApiError, e.g. 401 BAD_CREDENTIALS. */
  login: (email: string, password: string) => Promise<void>
  /** Creates an account and signs in. Rejects with an ApiError, e.g. 409 EMAIL_TAKEN. */
  register: (email: string, password: string) => Promise<void>
  /**
   * Ends the session on the server and here. Returns false when the request did not get through:
   * the refresh cookie is then still valid, so the user stays signed in and should try again.
   */
  logout: () => Promise<boolean>
  /**
   * Gets a new access token with the refresh cookie. Returns it, or null if the cookie is no longer
   * valid (the user is then signed out). Rejects with an ApiError when the server could not be
   * reached (the session is kept), when the cookie now belongs to another account (ACCOUNT_CHANGED)
   * or when the user logged out meanwhile (SESSION_ENDED), so the caller does not repeat its request.
   */
  refresh: () => Promise<string | null>
  /** Signs in with a token that did not come from login, i.e. the demo sign-in. */
  signIn: (token: string, userId: string) => void
  /** Forgets the session in this tab, e.g. after a 401 that a refresh could not fix. */
  signOut: () => void
}

export const AuthContext = createContext<AuthState | null>(null)
