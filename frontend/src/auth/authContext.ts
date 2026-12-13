import { createContext } from 'react'

export interface AuthState {
  /** Bearer token for write requests, or null when signed out. */
  token: string | null
  /** The signed-in user's ID (the token's `sub` claim), or null when signed out. */
  userId: string | null
  signIn: (token: string, userId: string, expiresAt: string) => void
  signOut: () => void
}

export const AuthContext = createContext<AuthState | null>(null)
