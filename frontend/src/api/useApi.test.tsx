import { renderHook } from '@testing-library/react'
import type { ReactNode } from 'react'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import { AuthProvider } from '../auth/AuthProvider.tsx'
import { jsonResponse, USER_ID } from '../test/renderApp.tsx'
import { useApi } from './useApi.ts'

const fetchMock = vi.fn<typeof fetch>()

function wrapper({ children }: { children: ReactNode }) {
  return <AuthProvider>{children}</AuthProvider>
}

beforeEach(() => {
  fetchMock.mockReset()
  vi.stubGlobal('fetch', fetchMock)
})

describe('useApi', () => {
  it('attaches the signed-in user token to write requests only', async () => {
    const expiresAt = new Date(Date.now() + 60_000).toISOString()
    sessionStorage.setItem('cohobby.session', JSON.stringify({ token: 'dev-token', userId: USER_ID, expiresAt }))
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
})
