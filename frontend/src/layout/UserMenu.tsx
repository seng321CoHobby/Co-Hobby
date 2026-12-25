import { Link, useNavigate } from 'react-router'
import { useAuth } from '../auth/useAuth.ts'
import DevSignIn from '../components/DevSignIn.tsx'

/**
 * Right side of the top bar: the signed-in user with Log out, or the links to Log in and Register.
 * `onLogout` hears whether the last log out failed to reach the server, so the shell can say so.
 */
export default function UserMenu({ onLogout }: { onLogout: (failed: boolean) => void }) {
  const { userId, loading, logout } = useAuth()
  const navigate = useNavigate()

  async function handleLogout() {
    // Leave first: on a page that needs a login, the redirect to Login would win the race otherwise.
    // If the log out then fails, the user is still signed in and sees a message on the feed.
    navigate('/')
    onLogout(false)
    const done = await logout()
    onLogout(!done)
  }

  // After a page load the cookie is still being checked; the pages below say so themselves.
  if (loading) {
    return <div className="user" aria-busy="true" />
  }

  if (userId) {
    return (
      <div className="user">
        <span className="mono" title={userId}>user {userId.slice(0, 8)}…</span>
        <button type="button" className="btn sm" onClick={() => void handleLogout()}>Log out</button>
      </div>
    )
  }

  // The demo sign-in (no account, no password) exists only in a build made for the course demo
  // with VITE_DEV_SIGN_IN=true. Every other build offers the real login only.
  const showDemoSignIn = import.meta.env.VITE_DEV_SIGN_IN === 'true'

  return (
    <div className="user">
      {showDemoSignIn && <DevSignIn />}
      <Link className="btn sm" to="/login">Log in</Link>
      <Link className="btn sm primary" to="/register">Register</Link>
    </div>
  )
}
