import type { ApiError } from '../api/client.ts'

function toneFor({ code, status }: ApiError): 'err' | 'info' | 'warn' {
  if (code === 'BAD_CREDENTIALS') return 'err'
  if (status === 401) return 'info'
  return status === 403 ? 'warn' : 'err'
}

/**
 * Shows an API error the way the prototypes do (docs/figma): title, detail, and status · code.
 * 401 uses the neutral sign-in style and 403 the warning style, as on Screens 02, 05 and 07.
 */
export default function ProblemAlert({ error }: { error: ApiError }) {
  const code = error.status > 0 ? `${error.status} · ${error.code}` : error.code
  return (
    <div className={`alert ${toneFor(error)}`} role="alert">
      <b>{error.title}</b>
      {error.detail}
      <div className="code">{code}</div>
    </div>
  )
}
