import { useState, type FormEvent } from 'react'
import { Link, Navigate, useLocation } from 'react-router'
import { toApiError, type ApiError } from '../api/client.ts'
import { redirectTarget } from '../auth/redirect.ts'
import { useAuth } from '../auth/useAuth.ts'
import ProblemAlert from '../components/ProblemAlert.tsx'
import TextField from '../components/TextField.tsx'
import { focusFirstError } from '../focusFirstError.ts'
import { emailError } from './accountFields.ts'
import './AuthPages.css'

type FieldErrors = { email?: string; password?: string }

/** Sign in with an account (US-09). Brings the user back to the page that asked for a login. */
export default function LoginPage() {
  const { userId, loading, login } = useAuth()
  const location = useLocation()
  const target = redirectTarget(location.state)
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [fieldErrors, setFieldErrors] = useState<FieldErrors>({})
  const [error, setError] = useState<ApiError | null>(null)
  const [busy, setBusy] = useState(false)

  if (loading) {
    return (
      <main className="page auth-page">
        <p className="loading" role="status">Checking your session…</p>
      </main>
    )
  }
  if (userId) {
    return <Navigate to={target?.to ?? '/'} state={target?.state} replace />
  }

  async function handleSubmit(event: FormEvent) {
    event.preventDefault()
    setError(null)
    const errors: FieldErrors = {
      email: emailError(email),
      password: password ? undefined : 'Enter your password.',
    }
    setFieldErrors(errors)
    if (errors.email || errors.password) {
      focusFirstError(errors)
      return
    }
    setBusy(true)
    try {
      // On success the user is set and this page redirects.
      await login(email.trim(), password)
    } catch (caught) {
      setError(toApiError(caught))
    } finally {
      setBusy(false)
    }
  }

  return (
    <main className="page auth-page">
      <div className="head">
        <div>
          <h1>Log in</h1>
          <p className="lead">Use your Collabio account to create a profile, start groups and follow projects.</p>
        </div>
      </div>
      <form className="auth-form" onSubmit={handleSubmit} noValidate>
        {error && <div className="form-alert"><ProblemAlert error={error} /></div>}
        <TextField id="email" label="Email" type="email" autoComplete="email" value={email}
          onChange={setEmail} error={fieldErrors.email} />
        <TextField id="password" label="Password" type="password" autoComplete="current-password" value={password}
          onChange={setPassword} error={fieldErrors.password} />
        <div className="actions">
          <span className="hint auth-switch">
            No account yet? <Link to="/register" state={location.state}>Create one</Link>
          </span>
          <button type="submit" className="btn primary" disabled={busy}>
            {busy ? 'Logging in…' : 'Log in'}
          </button>
        </div>
      </form>
    </main>
  )
}
