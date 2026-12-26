import { useCallback, useEffect, useMemo, useRef, useState, type ReactNode } from 'react'
import { loginAccount, registerAccount, requestLogout, type AuthResponse } from '../api/auth.ts'
import { ApiError, toApiError } from '../api/client.ts'
import { AuthContext, type AuthState } from './authContext.ts'
import { cancelRefresh, refreshSession } from './refresh.ts'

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
 * For a request whose session ended while it waited for a new token. Not a 401: the pages answer a
 * 401 with signOut(), which would end the session the user may have started in the meantime.
 */
function sessionEnded(): ApiError {
  return new ApiError({
    title: 'You are no longer signed in',
    status: 0,
    code: 'SESSION_ENDED',
    detail: 'The session ended while this was being sent, so it was not saved. Log in and try again.',
  })
}

/**
 * The access token is kept in memory only (React state), so a script injected into the page cannot
 * read it from storage. The refresh token is an httpOnly cookie that JavaScript never sees.
 */
export function AuthProvider({ children, initialSession }: Props) {
  const [session, setSession] = useState<Session | null>(initialSession ?? null)
  const [loading, setLoading] = useState(() => !initialSession && hasHint())
  const [checkError, setCheckError] = useState<ApiError | null>(null)
  // Counts the times the user (or a login) changed the session. A refresh that was already running
  // when that happened is out of date: its answer must not bring back a session that was just ended.
  const generation = useRef(0)
  // The user of the session in this tab, readable inside callbacks without rerendering them.
  const userIdRef = useRef<string | null>(initialSession?.userId ?? null)

  const applyResponse = useCallback((response: AuthResponse) => {
    userIdRef.current = response.userId
    setSession({ token: response.accessToken, userId: response.userId })
    setCheckError(null)
    setHint(true)
  }, [])

  const clearSession = useCallback(() => {
    userIdRef.current = null
    setSession(null)
    setCheckError(null)
    setHint(false)
  }, [])

  /** Ends the session because the user (or a 401 on a page) said so: running refreshes are dropped. */
  const endSession = useCallback(() => {
    generation.current += 1
    cancelRefresh()
    clearSession()
  }, [clearSession])

  const refresh = useCallback(async () => {
    const started = generation.current
    let response: AuthResponse
    try {
      response = await refreshSession()
    } catch (error) {
      if (generation.current !== started) {
        throw sessionEnded()
      }
      if (error instanceof ApiError && error.status === 401) {
        // The cookie is missing, expired or was already used: this session is over.
        clearSession()
        return null
      }
      // Server down or no answer: keep the session and let the caller show this error. Returning
      // null here would make the original 401 reach the page, which signs the user out.
      throw error
    }
    if (generation.current !== started) {
      throw sessionEnded()
    }
    if (userIdRef.current && userIdRef.current !== response.userId) {
      // Another tab of this browser signed in as someone else, and the cookie is shared. Repeating
      // the request would save the user's work under that other account. This tab keeps its own
      // session untouched, so the page (and the form the user filled in) stays as it is.
      throw new ApiError({
        title: 'Your account changed',
        status: 0,
        code: 'ACCOUNT_CHANGED',
        detail:
          'Another tab of this browser signed in as a different user, so this was not saved. ' +
          'Reload the page to continue as that user.',
      })
    }
    applyResponse(response)
    return response.accessToken
  }, [applyResponse, clearSession])

  // After a page load there is no token in memory, but the cookie may still hold a session.
  useEffect(() => {
    if (!loading) {
      return
    }
    let cancelled = false
    const started = generation.current
    refreshSession()
      .then((response) => {
        if (!cancelled && generation.current === started) {
          applyResponse(response)
        }
      })
      .catch((error: unknown) => {
        if (cancelled || generation.current !== started) {
          return
        }
        if (error instanceof ApiError && error.status === 401) {
          // The cookie holds no session.
          clearSession()
        } else {
          // Server down or no answer: the cookie may still be good, so keep the hint and let the
          // user try again instead of looking signed out.
          setCheckError(toApiError(error))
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

  const retryCheck = useCallback(() => {
    setCheckError(null)
    setLoading(true)
  }, [])

  const login = useCallback(async (email: string, password: string) => {
    const response = await loginAccount({ email, password })
    generation.current += 1
    applyResponse(response)
  }, [applyResponse])

  const register = useCallback(async (email: string, password: string) => {
    const response = await registerAccount({ email, password })
    generation.current += 1
    applyResponse(response)
  }, [applyResponse])

  const logout = useCallback(async () => {
    // From here on, a refresh that is still running must not restore the session.
    generation.current += 1
    cancelRefresh()
    try {
      await requestLogout()
    } catch {
      // The refresh cookie stays valid on the server, so the user is not shown as signed out.
      return false
    }
    clearSession()
    return true
  }, [clearSession])

  const signIn = useCallback((token: string, userId: string) => {
    generation.current += 1
    userIdRef.current = userId
    setSession({ token, userId })
    // No hint: a demo token has no refresh cookie behind it.
  }, [])

  const value = useMemo<AuthState>(
    () => ({
      token: session?.token ?? null,
      userId: session?.userId ?? null,
      loading,
      checkError,
      retryCheck,
      login,
      register,
      logout,
      refresh,
      signIn,
      signOut: endSession,
    }),
    [session, loading, checkError, retryCheck, login, register, logout, refresh, signIn, endSession],
  )

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}
