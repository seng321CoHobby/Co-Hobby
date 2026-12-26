import { useState } from 'react'
import { toApiError, type ApiError } from '../api/client.ts'
import { requestDevToken } from '../auth/devToken.ts'
import { useAuth } from '../auth/useAuth.ts'

/**
 * Demo sign-in, for the course demo only: gets a test token without an account from the backend's
 * demo sign-in (DD-03). UserMenu shows it only in a build made with VITE_DEV_SIGN_IN=true. In a
 * built app (the public demo, issue #72) it is labelled "Demo sign-in", so nobody mistakes it for
 * a real account. The token has no refresh cookie behind it, so it is lost on reload.
 */
const LABEL = import.meta.env.DEV ? 'Dev sign-in' : 'Demo sign-in'

export default function DevSignIn() {
  const { signIn } = useAuth()
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState<ApiError | null>(null)

  async function handleClick() {
    setBusy(true)
    setError(null)
    try {
      const token = await requestDevToken()
      signIn(token.accessToken, token.userId)
    } catch (caught) {
      setError(toApiError(caught))
    } finally {
      setBusy(false)
    }
  }

  return (
    <>
      {error && (
        <span className="field-error" role="alert" title={error.detail}>
          {LABEL} failed: {error.title}
        </span>
      )}
      <button
        type="button"
        className="btn sm"
        onClick={handleClick}
        disabled={busy}
        title="Demo only: signs you in as a new test user, no account or password needed"
      >
        {busy ? 'Signing in…' : LABEL}
      </button>
    </>
  )
}
