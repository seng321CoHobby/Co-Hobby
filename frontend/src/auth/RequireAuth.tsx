import type { ReactNode } from 'react'
import { Navigate, useLocation } from 'react-router'
import { useAuth } from './useAuth.ts'

/**
 * Shows its children to a signed-in user and sends everybody else to the Login page, which brings
 * them back here after signing in. While the app checks after a page load whether the refresh
 * cookie still holds a session, it shows a loading note instead of redirecting too early.
 */
export default function RequireAuth({ children }: { children: ReactNode }) {
  const { userId, loading } = useAuth()
  const location = useLocation()

  if (loading) {
    return (
      <main className="page">
        <p className="loading" role="status">Checking your session…</p>
      </main>
    )
  }
  if (!userId) {
    return <Navigate to="/login" replace state={{ from: location }} />
  }
  return children
}
