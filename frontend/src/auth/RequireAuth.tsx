import type { ReactNode } from 'react'
import { Navigate, useLocation } from 'react-router'
import ProblemAlert from '../components/ProblemAlert.tsx'
import { useAuth } from './useAuth.ts'

/**
 * Shows its children to a signed-in user and sends everybody else to the Login page, which brings
 * them back here after signing in. While the app checks after a page load whether the refresh
 * cookie still holds a session, it shows a loading note instead of redirecting too early. If that
 * check could not reach the server, the user may still be signed in, so the page says so and offers
 * to try again instead of sending them to Login.
 */
export default function RequireAuth({ children }: { children: ReactNode }) {
  const { userId, loading, checkError, retryCheck } = useAuth()
  const location = useLocation()

  if (loading) {
    return (
      <main className="page">
        <p className="loading" role="status">Checking your session…</p>
      </main>
    )
  }
  if (!userId && checkError) {
    return (
      <main className="page session-check">
        <h1>We could not check your login</h1>
        <ProblemAlert error={checkError} />
        <p>You may still be signed in. Try again in a moment.</p>
        <button type="button" className="btn primary" onClick={retryCheck}>Try again</button>
      </main>
    )
  }
  if (!userId) {
    return <Navigate to="/login" replace state={{ from: location }} />
  }
  return children
}
