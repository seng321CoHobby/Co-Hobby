/** Where Login and Register send the user after signing in: the page RequireAuth took them from. */
export interface RedirectTarget {
  to: string
  state: unknown
}

export function redirectTarget(locationState: unknown): RedirectTarget | null {
  const from = (locationState as { from?: { pathname?: unknown; search?: unknown; hash?: unknown; state?: unknown } } | null)?.from
  if (!from || typeof from.pathname !== 'string' || !from.pathname.startsWith('/')) {
    return null
  }
  const search = typeof from.search === 'string' ? from.search : ''
  const hash = typeof from.hash === 'string' ? from.hash : ''
  return { to: `${from.pathname}${search}${hash}`, state: from.state }
}
