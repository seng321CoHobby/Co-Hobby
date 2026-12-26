import { useMemo } from 'react'
import { useAuth } from '../auth/useAuth.ts'
import { apiRequest } from './client.ts'

/**
 * The API client bound to the signed-in user: write requests get the Bearer token
 * automatically, and a 401 triggers one session refresh and one retry before it reaches the screen.
 * Use it in screens, e.g. `const api = useApi(); await api.post('/profiles', body)`.
 */
export function useApi() {
  const { token, refresh } = useAuth()
  return useMemo(
    () => ({
      get: <T>(path: string, signal?: AbortSignal) => apiRequest<T>(path, { signal }),
      post: <T>(path: string, body?: unknown) =>
        apiRequest<T>(path, { method: 'POST', body, token, onUnauthorized: refresh }),
      patch: <T>(path: string, body?: unknown) =>
        apiRequest<T>(path, { method: 'PATCH', body, token, onUnauthorized: refresh }),
    }),
    [token, refresh],
  )
}
