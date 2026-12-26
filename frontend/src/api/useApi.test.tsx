import { renderHook } from '@testing-library/react'
import type { ReactNode } from 'react'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import { AuthProvider } from '../auth/AuthProvider.tsx'
import { jsonResponse, problemResponse, USER_ID } from '../test/renderApp.tsx'
import { useApi } from './useApi.ts'

const fetchMock = vi.fn<typeof fetch>()

function wrapper({ children }: { children: ReactNode }) {
  return <AuthProvider initialSession={{ token: 'dev-token', userId: USER_ID }}>{children}</AuthProvider>
}

const authorizations = () => fetchMock.mock.calls.map(([, init]) => (init?.headers as Record<string, string>).Authorization)

beforeEach(() => {
  fetchMock.mockReset()
  vi.stubGlobal('fetch', fetchMock)
})

describe('useApi', () => {
  it('attaches the signed-in user token to write requests only', async () => {
    fetchMock.mockImplementation(async () => jsonResponse({}))
    const { result } = renderHook(() => useApi(), { wrapper })

    await result.current.get('/tags')
    await result.current.post('/profiles', { displayName: 'Deniz' })
    await result.current.patch('/projects/p1/progress', { progressStage: 'WEEK_1' })

    const headers = fetchMock.mock.calls.map(([, init]) => init?.headers as Record<string, string>)
    expect(headers[0]).not.toHaveProperty('Authorization')
    expect(headers[1]).toHaveProperty('Authorization', 'Bearer dev-token')
    expect(headers[2]).toHaveProperty('Authorization', 'Bearer dev-token')
  })

  it('renews the session after a 401 and repeats the write with the new token', async () => {
    fetchMock.mockImplementation(async (url, init) => {
      if (url === '/api/v1/auth/refresh') {
        return jsonResponse({ accessToken: 'fresh', tokenType: 'Bearer', userId: USER_ID, expiresAt: '2099-01-01T00:00:00Z' })
      }
      const bearer = (init?.headers as Record<string, string>).Authorization
      return bearer === 'Bearer fresh' ? jsonResponse({ id: 'p1' }, 201) : problemResponse(401, 'INVALID_TOKEN', 'Unauthorized')
    })
    const { result } = renderHook(() => useApi(), { wrapper })

    await expect(result.current.post('/profiles', {})).resolves.toEqual({ id: 'p1' })

    expect(authorizations()).toEqual(['Bearer dev-token', undefined, 'Bearer fresh'])
  })

  it('runs one refresh when two writes are rejected at the same time', async () => {
    let refreshes = 0
    fetchMock.mockImplementation(async (url, init) => {
      if (url === '/api/v1/auth/refresh') {
        refreshes += 1
        return jsonResponse({ accessToken: 'fresh', tokenType: 'Bearer', userId: USER_ID, expiresAt: '2099-01-01T00:00:00Z' })
      }
      const bearer = (init?.headers as Record<string, string>).Authorization
      return bearer === 'Bearer fresh' ? jsonResponse({}, 201) : problemResponse(401, 'INVALID_TOKEN', 'Unauthorized')
    })
    const { result } = renderHook(() => useApi(), { wrapper })

    await Promise.all([result.current.post('/profiles', {}), result.current.post('/groups', {})])

    expect(refreshes).toBe(1)
  })

  it('throws the 401 when the session cannot be renewed', async () => {
    fetchMock.mockImplementation(async (url) => (url === '/api/v1/auth/refresh'
      ? problemResponse(401, 'INVALID_REFRESH_TOKEN', 'Unauthorized')
      : problemResponse(401, 'INVALID_TOKEN', 'Unauthorized')))
    const { result } = renderHook(() => useApi(), { wrapper })

    await expect(result.current.post('/profiles', {})).rejects.toMatchObject({ status: 401, code: 'INVALID_TOKEN' })
  })
})
