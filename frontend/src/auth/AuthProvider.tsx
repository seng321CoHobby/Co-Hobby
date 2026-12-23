import { useCallback, useEffect, useMemo, useState, type ReactNode } from 'react'
import { loginAccount, registerAccount, requestLogout, type AuthResponse } from '../api/auth.ts'
import { ApiError } from '../api/client.ts'
import { AuthContext, type AuthState } from './authContext.ts'
import { refreshSession } from './refresh.ts'

/**
 * Only a flag is kept in localStorage, never a token: it says "this browser has signed in", so a
 * page load tries to restore the session with the refresh cookie. Without it, a visitor who never
 * signed in would send a refresh request (and get a 401) on every page load.
 */
const SIGNED_IN_HINT = 'cohobby.signed-in'

export interface Session {
  token: string
  userId: string
}

function hasHint(): boolean {
  try {
    return localStorage.getItem(SIGNED_IN_HINT) === '1'
  } catch {
    return false
  }
}

function setHint(on: boolean): void {
  try {
    if (on) {
      localStorage.setItem(SIGNED_IN_HINT, '1')
    } else {
      localStorage.removeItem(SIGNED_IN_HINT)
    }
  } catch {
    // Storage unavailable: a reload then starts signed out.
  }
}

interface Props {
  children: ReactNode
  /** Starts with this session instead of looking for one (used by tests). */
  initialSession?: Session
}

/**
 * The access token is kept in memory only (React state), so a script injected into the page cannot
 * read it from storage. The refresh token is an httpOnly cookie that JavaScript never sees.
 */
export function AuthProvider({ children, initialSession }: Props) {
  const [session, setSession] = useState<Session | null>(initialSession ?? null)
  const [loading, setLoading] = useState(() => !initialSession && hasHint())

  const applyResponse = useCallback((response: AuthResponse) => {
    setSession({ token: response.accessToken, userId: response.userId })
    setHint(true)
  }, [])

  const clearSession = useCallback(() => {
    setSession(null)
    setHint(false)
  }, [])

  const refresh = useCallback(async () => {
    try {
      const response = await refreshSession()
      applyResponse(response)
      return response.accessToken
    } catch (error) {
      if (error instanceof ApiError && error.status === 401) {
        // The cookie is missing, expired or was already used: this session is over.
        clearSession()
      }
      // Any other failure (server down, network): keep the session so the user can try again.
      return null
    }
  }, [applyResponse, clearSession])

  // After a page load there is no token in memory, but the cookie may still hold a session.
  useEffect(() => {
    if (!loading) {
      return
    }
    let cancelled = false
    refreshSession()
      .then(applyResponse)
      .catch((error: unknown) => {
        // A 401 means the cookie holds no session. Any other failure leaves the hint for the next try.
        if (error instanceof ApiError && error.status === 401) {
          clearSession()
        }
      })
      .finally(() => {
        if (!cancelled) {
          setLoading(false)
        }
      })
    return () => {
      cancelled = true
    }
  }, [loading, applyResponse, clearSession])

  const login = useCallback(async (email: string, password: string) => {
    applyResponse(await loginAccount({ email, password }))
  }, [applyResponse])

  const register = useCallback(async (email: string, password: string) => {
    applyResponse(await registerAccount({ email, password }))
  }, [applyResponse])

  const logout = useCallback(async () => {
    try {
      await requestLogout()
    } catch {
      // The cookie may stay valid until it expires; the user is signed out in this tab anyway.
    } finally {
      clearSession()
    }
  }, [clearSession])

  const signIn = useCallback((token: string, userId: string) => {
    setSession({ token, userId })
    // No hint: a demo token has no refresh cookie behind it.
  }, [])

  const value = useMemo<AuthState>(
    () => ({
      token: session?.token ?? null,
      userId: session?.userId ?? null,
      loading,
      login,
      register,
      logout,
      refresh,
      signIn,
      signOut: clearSession,
    }),
    [session, loading, login, register, logout, refresh, signIn, clearSession],
  )

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}
