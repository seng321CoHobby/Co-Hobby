import { useCallback, useEffect, useMemo, useState, type ReactNode } from 'react'
import { AuthContext, type AuthState } from './authContext.ts'

const STORAGE_KEY = 'cohobby.session'

interface Session {
  token: string
  userId: string
  expiresAt: string
}

// The session lives in sessionStorage so a page reload keeps it, and closing the tab ends it.
// Storage can be unavailable (private mode, blocked site data): then it stays in memory only.
function readSession(): Session | null {
  try {
    const raw = sessionStorage.getItem(STORAGE_KEY)
    if (!raw) {
      return null
    }
    const parsed: unknown = JSON.parse(raw)
    if (
      typeof parsed === 'object' && parsed !== null
      && typeof (parsed as Session).token === 'string'
      && typeof (parsed as Session).userId === 'string'
      && typeof (parsed as Session).expiresAt === 'string'
      && Date.parse((parsed as Session).expiresAt) > Date.now()
    ) {
      return parsed as Session
    }
    return null
  } catch {
    return null
  }
}

function writeSession(session: Session | null): void {
  try {
    if (session) {
      sessionStorage.setItem(STORAGE_KEY, JSON.stringify(session))
    } else {
      sessionStorage.removeItem(STORAGE_KEY)
    }
  } catch {
    // Storage unavailable: the session still works until the page is reloaded.
  }
}

export function AuthProvider({ children }: { children: ReactNode }) {
  const [session, setSession] = useState<Session | null>(readSession)

  const signIn = useCallback((token: string, userId: string, expiresAt: string) => {
    setSession(Date.parse(expiresAt) > Date.now() ? { token, userId, expiresAt } : null)
  }, [])

  const signOut = useCallback(() => {
    setSession(null)
  }, [])

  useEffect(() => {
    writeSession(session)
    if (!session) {
      return
    }

    const delay = Date.parse(session.expiresAt) - Date.now()
    const timeout = window.setTimeout(() => {
      setSession((current) => current === session ? null : current)
    }, delay)
    return () => window.clearTimeout(timeout)
  }, [session])

  const value = useMemo<AuthState>(
    () => ({ token: session?.token ?? null, userId: session?.userId ?? null, signIn, signOut }),
    [session, signIn, signOut],
  )

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}
