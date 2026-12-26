import { useState, type FormEvent } from 'react'
import { Link, Navigate, useLocation, useNavigate } from 'react-router'
import { toApiError, type ApiError } from '../api/client.ts'
import { redirectTarget } from '../auth/redirect.ts'
import { useAuth } from '../auth/useAuth.ts'
import ProblemAlert from '../components/ProblemAlert.tsx'
import TextField from '../components/TextField.tsx'
import { focusFirstError } from '../focusFirstError.ts'
import { emailError, MAX_PASSWORD_BYTES, MIN_PASSWORD_LENGTH, passwordTooLong } from './accountFields.ts'
import './AuthPages.css'

type FieldErrors = { email?: string; password?: string; confirm?: string }

/** Create an account (US-09). A new account has no profile yet, so it continues to Create profile. */
export default function RegisterPage() {
  const { userId, loading, register } = useAuth()
  const location = useLocation()
  const navigate = useNavigate()
  const target = redirectTarget(location.state)
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [confirm, setConfirm] = useState('')
  const [fieldErrors, setFieldErrors] = useState<FieldErrors>({})
  const [error, setError] = useState<ApiError | null>(null)
  const [busy, setBusy] = useState(false)
  // Set before the request and kept after it: the user appears while register() is still finishing,
  // and that must not send a new account to the page meant for people who were already signed in.
  const [registering, setRegistering] = useState(false)

  if (loading) {
    return (
      <main className="page auth-page">
        <p className="loading" role="status">Checking your session…</p>
      </main>
    )
  }
  if (userId && !registering) {
    return <Navigate to={target?.to ?? '/'} state={target?.state} replace />
  }

  async function handleSubmit(event: FormEvent) {
    event.preventDefault()
    setError(null)
    const errors: FieldErrors = { email: emailError(email) }
    if (password.length < MIN_PASSWORD_LENGTH) {
      errors.password = `Use at least ${MIN_PASSWORD_LENGTH} characters.`
    } else if (passwordTooLong(password)) {
      errors.password = `The password is too long: at most ${MAX_PASSWORD_BYTES} bytes.`
    }
    if (confirm !== password) {
      errors.confirm = 'The passwords do not match.'
    }
    setFieldErrors(errors)
    if (errors.email || errors.password || errors.confirm) {
      focusFirstError(errors)
      return
    }
    setBusy(true)
    setRegistering(true)
    try {
      await register(email.trim(), password)
      navigate(target?.to ?? '/profile/new', { replace: true, state: target?.state })
    } catch (caught) {
      setRegistering(false)
      setError(toApiError(caught))
    } finally {
      setBusy(false)
    }
  }

  return (
    <main className="page auth-page">
      <div className="head">
        <div>
          <h1>Create an account</h1>
          <p className="lead">One account to find a group, start one, and keep track of your projects.</p>
        </div>
      </div>
      <form className="auth-form" onSubmit={handleSubmit} noValidate>
        {error && (
          <div className="form-alert">
            <ProblemAlert error={error} />
            {error.code === 'EMAIL_TAKEN' && <Link to="/login" state={location.state}>Log in instead</Link>}
          </div>
        )}
        <TextField id="email" label="Email" type="email" autoComplete="email" value={email}
          onChange={setEmail} error={fieldErrors.email} />
        <TextField id="password" label="Password" type="password" autoComplete="new-password" value={password}
          onChange={setPassword} error={fieldErrors.password}
          hint={`At least ${MIN_PASSWORD_LENGTH} characters.`} />
        <TextField id="confirm" label="Confirm password" type="password" autoComplete="new-password" value={confirm}
          onChange={setConfirm} error={fieldErrors.confirm} />
        <div className="actions">
          <span className="hint auth-switch">
            Already have an account? <Link to="/login" state={location.state}>Log in</Link>
          </span>
          <button type="submit" className="btn primary" disabled={busy}>
            {busy ? 'Creating account…' : 'Create account'}
          </button>
        </div>
      </form>
    </main>
  )
}
