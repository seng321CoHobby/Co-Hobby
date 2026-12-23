import { act, render, screen, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import { jsonResponse, problemResponse, USER_ID } from '../test/renderApp.tsx'
import { AuthProvider, type Session } from './AuthProvider.tsx'
import { useAuth } from './useAuth.ts'

const AUTH = { accessToken: 'access-1', tokenType: 'Bearer', userId: USER_ID, expiresAt: '2099-01-01T00:00:00Z' }
const HINT = 'cohobby.signed-in'
const fetchMock = vi.fn<typeof fetch>()

/** Shows the auth state and offers a button for each action. */
function Probe({ onRefresh }: { onRefresh?: (token: string | null) => void }) {
  const auth = useAuth()
  return (
    <div>
      <p data-testid="state">{auth.loading ? 'loading' : auth.userId ? `in:${auth.userId}` : 'out'}</p>
      <p data-testid="token">{auth.token ?? 'none'}</p>
      <button onClick={() => void auth.login('ada@example.com', 'correct horse')}>login</button>
      <button onClick={() => void auth.logout()}>logout</button>
      <button onClick={() => void auth.refresh().then(onRefresh)}>refresh</button>
      <button onClick={() => auth.signOut()}>signOut</button>
    </div>
  )
}

function renderProbe(initialSession?: Session, onRefresh?: (token: string | null) => void) {
  return render(<AuthProvider initialSession={initialSession}><Probe onRefresh={onRefresh} /></AuthProvider>)
}

const state = () => screen.getByTestId('state').textContent
const calls = (path: string) => fetchMock.mock.calls.filter(([url]) => url === `/api/v1${path}`)

beforeEach(() => {
  fetchMock.mockReset()
  vi.stubGlobal('fetch', fetchMock)
})

describe('AuthProvider', () => {
  it('starts signed out and does not call the API when this browser never signed in', () => {
    renderProbe()

    expect(state()).toBe('out')
    expect(fetchMock).not.toHaveBeenCalled()
  })

  it('restores the session with the refresh cookie when this browser signed in before', async () => {
    localStorage.setItem(HINT, '1')
    fetchMock.mockResolvedValue(jsonResponse(AUTH))

    renderProbe()

    expect(state()).toBe('loading')
    await waitFor(() => expect(state()).toBe(`in:${USER_ID}`))
    expect(screen.getByTestId('token')).toHaveTextContent('access-1')
    expect(calls('/auth/refresh')).toHaveLength(1)
  })

  it('ends up signed out and forgets the hint when the cookie is no longer valid', async () => {
    localStorage.setItem(HINT, '1')
    fetchMock.mockResolvedValue(problemResponse(401, 'INVALID_REFRESH_TOKEN', 'Unauthorized'))

    renderProbe()

    await waitFor(() => expect(state()).toBe('out'))
    expect(localStorage.getItem(HINT)).toBeNull()
  })

  it('stays signed out but keeps the hint when the server cannot be reached at start-up', async () => {
    localStorage.setItem(HINT, '1')
    fetchMock.mockRejectedValue(new TypeError('Failed to fetch'))

    renderProbe()

    await waitFor(() => expect(state()).toBe('out'))
    expect(localStorage.getItem(HINT)).toBe('1')
  })

  it('logs in, keeps the token in memory only and sets the hint', async () => {
    fetchMock.mockResolvedValue(jsonResponse(AUTH))
    const user = userEvent.setup()
    renderProbe()

    await user.click(screen.getByRole('button', { name: 'login' }))

    await waitFor(() => expect(state()).toBe(`in:${USER_ID}`))
    expect(JSON.stringify({ ...localStorage, ...sessionStorage })).not.toContain('access-1')
    expect(localStorage.getItem(HINT)).toBe('1')
  })

  it('logs out on the server and clears the session and the hint', async () => {
    localStorage.setItem(HINT, '1')
    fetchMock.mockResolvedValue(new Response(null, { status: 204 }))
    const user = userEvent.setup()
    renderProbe({ token: 'access-1', userId: USER_ID })

    await user.click(screen.getByRole('button', { name: 'logout' }))

    await waitFor(() => expect(state()).toBe('out'))
    expect(calls('/auth/logout')).toHaveLength(1)
    expect(localStorage.getItem(HINT)).toBeNull()
  })

  it('logs out locally even when the server cannot be reached', async () => {
    fetchMock.mockRejectedValue(new TypeError('Failed to fetch'))
    const user = userEvent.setup()
    renderProbe({ token: 'access-1', userId: USER_ID })

    await user.click(screen.getByRole('button', { name: 'logout' }))

    await waitFor(() => expect(state()).toBe('out'))
  })

  it('refresh() swaps in the new token and returns it', async () => {
    fetchMock.mockResolvedValue(jsonResponse({ ...AUTH, accessToken: 'access-2' }))
    const onRefresh = vi.fn()
    const user = userEvent.setup()
    renderProbe({ token: 'access-1', userId: USER_ID }, onRefresh)

    await user.click(screen.getByRole('button', { name: 'refresh' }))

    await waitFor(() => expect(onRefresh).toHaveBeenCalledWith('access-2'))
    expect(screen.getByTestId('token')).toHaveTextContent('access-2')
  })

  it('refresh() signs out when the server says the cookie is no longer valid', async () => {
    localStorage.setItem(HINT, '1')
    fetchMock.mockResolvedValue(problemResponse(401, 'INVALID_REFRESH_TOKEN', 'Unauthorized'))
    const onRefresh = vi.fn()
    const user = userEvent.setup()
    renderProbe({ token: 'access-1', userId: USER_ID }, onRefresh)

    await user.click(screen.getByRole('button', { name: 'refresh' }))

    await waitFor(() => expect(onRefresh).toHaveBeenCalledWith(null))
    expect(state()).toBe('out')
    expect(localStorage.getItem(HINT)).toBeNull()
  })

  it('refresh() keeps the session when the failure is not a 401', async () => {
    fetchMock.mockRejectedValue(new TypeError('Failed to fetch'))
    const onRefresh = vi.fn()
    const user = userEvent.setup()
    renderProbe({ token: 'access-1', userId: USER_ID }, onRefresh)

    await user.click(screen.getByRole('button', { name: 'refresh' }))

    await waitFor(() => expect(onRefresh).toHaveBeenCalledWith(null))
    expect(state()).toBe(`in:${USER_ID}`)
  })

  it('shares one refresh request between callers that ask at the same time', async () => {
    let answer: (response: Response) => void = () => {}
    fetchMock.mockImplementation(() => new Promise<Response>((resolve) => { answer = resolve }))
    const user = userEvent.setup()
    renderProbe({ token: 'access-1', userId: USER_ID })

    await user.click(screen.getByRole('button', { name: 'refresh' }))
    await user.click(screen.getByRole('button', { name: 'refresh' }))
    await act(async () => answer(jsonResponse(AUTH)))

    expect(calls('/auth/refresh')).toHaveLength(1)
  })

  it('signOut() only forgets the session in this tab', async () => {
    const user = userEvent.setup()
    renderProbe({ token: 'access-1', userId: USER_ID })

    await user.click(screen.getByRole('button', { name: 'signOut' }))

    expect(state()).toBe('out')
    expect(fetchMock).not.toHaveBeenCalled()
  })
})
