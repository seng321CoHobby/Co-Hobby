import { useCallback, useEffect, useMemo, useState, type ReactNode } from 'react'
import { useLocation } from 'react-router'
import type { JoinRequestSummary } from '../api/joinRequests.ts'
import { useApi } from '../api/useApi.ts'
import { useAuth } from '../auth/useAuth.ts'
import { NewRequestsContext } from './newRequestsContext.ts'

/**
 * Keeps the number next to "Requests" in the top bar (FR-2.8). It asks the server when the user
 * opens a page or comes back to the browser tab. A failure keeps the old number: it is only a hint,
 * and the Requests page shows its own errors.
 */
export default function NewRequestsProvider({ children }: { children: ReactNode }) {
  const api = useApi()
  const { userId } = useAuth()
  const { pathname } = useLocation()
  const [known, setKnown] = useState<{ userId: string; count: number } | null>(null)
  const [asked, setAsked] = useState(0)
  const refresh = useCallback(() => setAsked((n) => n + 1), [])

  useEffect(() => {
    window.addEventListener('focus', refresh)
    return () => window.removeEventListener('focus', refresh)
  }, [refresh])

  useEffect(() => {
    if (!userId) return
    const controller = new AbortController()
    api.getPrivate<JoinRequestSummary>('/join-requests/summary', controller.signal)
      .then(({ pendingReceived, unreadAnswers }) => {
        if (!controller.signal.aborted) setKnown({ userId, count: pendingReceived + unreadAnswers })
      })
      .catch(() => {})
    return () => controller.abort()
  }, [api, userId, pathname, asked])

  // A number that belongs to another account is not shown.
  const count = known && known.userId === userId ? known.count : 0
  const value = useMemo(() => ({ count, refresh }), [count, refresh])
  return <NewRequestsContext value={value}>{children}</NewRequestsContext>
}
