import type { ApiError } from '../api/client.ts'

/**
 * Shows an API error the way the prototypes do (docs/figma): title, detail, and status · code.
 * 401 uses the neutral sign-in style and 403 the warning style, as on Screens 02, 05 and 07.
 */
export default function ProblemAlert({ error }: { error: ApiError }) {
  const tone = error.code === 'BAD_CREDENTIALS' ? 'err' : error.status === 401 ? 'info' : error.status === 403 ? 'warn' : 'err'
  const code = error.status > 0 ? `${error.status} · ${error.code}` : error.code
  return (
    <div className={`alert ${tone}`} role="alert">
      <b>{error.title}</b>
      {error.detail}
      <div className="code">{code}</div>
    </div>
  )
}
