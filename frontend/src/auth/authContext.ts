import { createContext } from 'react'

export interface AuthState {
  /** Access token for write requests, or null when signed out. It lives in memory only. */
  token: string | null
  /** The signed-in user's ID (the token's `sub` claim), or null when signed out. */
  userId: string | null
  /** True while the app checks after a page load whether the refresh cookie still gives a session. */
  loading: boolean
  /** Signs in with an account. Rejects with an ApiError, e.g. 401 BAD_CREDENTIALS. */
  login: (email: string, password: string) => Promise<void>
  /** Creates an account and signs in. Rejects with an ApiError, e.g. 409 EMAIL_TAKEN. */
  register: (email: string, password: string) => Promise<void>
  /** Ends the session on the server and here. Never rejects. */
  logout: () => Promise<void>
  /**
   * Gets a new access token with the refresh cookie. Returns it, or null if the session could not
   * be renewed (the user is signed out when the server says the cookie is no longer valid).
   */
  refresh: () => Promise<string | null>
  /** Signs in with a token that did not come from login, i.e. the demo sign-in. */
  signIn: (token: string, userId: string) => void
  /** Forgets the session in this tab, e.g. after a 401 that a refresh could not fix. */
  signOut: () => void
}

export const AuthContext = createContext<AuthState | null>(null)
