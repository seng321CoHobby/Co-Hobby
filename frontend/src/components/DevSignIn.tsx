import { useState } from 'react'
import { toApiError, type ApiError } from '../api/client.ts'
import { requestDevToken } from '../auth/devToken.ts'
import { useAuth } from '../auth/useAuth.ts'

/**
 * Sign-in for development: gets a test token from the backend's local JWT stub (DD-03).
 * UserMenu decides when it is shown.
 */
export default function DevSignIn() {
  const { signIn } = useAuth()
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState<ApiError | null>(null)

  async function handleClick() {
    setBusy(true)
    setError(null)
    try {
      const token = await requestDevToken()
      signIn(token.accessToken, token.userId, token.expiresAt)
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
          Dev sign-in failed: {error.title}
        </span>
      )}
      <button type="button" className="btn sm" onClick={handleClick} disabled={busy}>
        {busy ? 'Signing in…' : 'Dev sign-in'}
      </button>
    </>
  )
}
