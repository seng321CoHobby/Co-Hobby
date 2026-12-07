import { useAuth } from '../auth/useAuth.ts'
import DevSignIn from '../components/DevSignIn.tsx'

/** Right side of the top bar: the signed-in user, or a way to sign in. */
export default function UserMenu() {
  const { userId, signOut } = useAuth()

  if (userId) {
    return (
      <div className="user">
        <span className="mono" title={userId}>user {userId.slice(0, 8)}…</span>
        <button type="button" className="btn sm" onClick={signOut}>Sign out</button>
      </div>
    )
  }

  // The local JWT stub (DD-03) is offered in `npm run dev`. A production build leaves it out
  // unless it is built with VITE_DEV_SIGN_IN=true.
  const showDevSignIn = import.meta.env.DEV || import.meta.env.VITE_DEV_SIGN_IN === 'true'

  return (
    <div className="user">
      {showDevSignIn ? (
        <DevSignIn />
      ) : (
        <button type="button" className="btn sm" disabled title="Sign-in happens at the external identity provider">
          Sign in
        </button>
      )}
    </div>
  )
}
