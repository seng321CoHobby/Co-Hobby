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
function Probe({ onRefresh, onRefreshError, onLogout }: {
  onRefresh?: (token: string | null) => void
  onRefreshError?: (error: unknown) => void
  onLogout?: (done: boolean) => void
}) {
  const auth = useAuth()
  return (
    <div>
      <p data-testid="state">{auth.loading ? 'loading' : auth.userId ? `in:${auth.userId}` : 'out'}</p>
      <p data-testid="token">{auth.token ?? 'none'}</p>
      <p data-testid="check">{auth.checkError?.code ?? 'ok'}</p>
      <button onClick={() => void auth.login('ada@example.com', 'correct horse')}>login</button>
      <button onClick={() => void auth.logout().then(onLogout)}>logout</button>
      <button onClick={() => void auth.refresh().then(onRefresh, onRefreshError)}>refresh</button>
      <button onClick={() => auth.signOut()}>signOut</button>
      <button onClick={() => auth.retryCheck()}>retry</button>
    </div>
  )
}

function renderProbe(
  initialSession?: Session,
  onRefresh?: (token: string | null) => void,
  handlers: { onRefreshError?: (error: unknown) => void; onLogout?: (done: boolean) => void } = {},
) {
  return render(
    <AuthProvider initialSession={initialSession}><Probe onRefresh={onRefresh} {...handlers} /></AuthProvider>,
  )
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

  it('reports an unreachable server at start-up instead of looking signed out, and can try again', async () => {
    localStorage.setItem(HINT, '1')
    fetchMock.mockRejectedValueOnce(new TypeError('Failed to fetch'))
    fetchMock.mockResolvedValue(jsonResponse(AUTH))
    const user = userEvent.setup()

    renderProbe()

    await waitFor(() => expect(screen.getByTestId('check')).toHaveTextContent('NETWORK_ERROR'))
    expect(state()).toBe('out')
    expect(localStorage.getItem(HINT)).toBe('1')

    await user.click(screen.getByRole('button', { name: 'retry' }))

    await waitFor(() => expect(state()).toBe(`in:${USER_ID}`))
    expect(screen.getByTestId('check')).toHaveTextContent('ok')
  })

  it('forgets the start-up error once the user logs in, so it does not come back after logging out', async () => {
    localStorage.setItem(HINT, '1')
    fetchMock.mockRejectedValueOnce(new TypeError('Failed to fetch'))
    fetchMock.mockResolvedValueOnce(jsonResponse(AUTH))
    fetchMock.mockResolvedValueOnce(new Response(null, { status: 204 }))
    const user = userEvent.setup()
    renderProbe()
    await waitFor(() => expect(screen.getByTestId('check')).toHaveTextContent('NETWORK_ERROR'))

    await user.click(screen.getByRole('button', { name: 'login' }))
    await waitFor(() => expect(state()).toBe(`in:${USER_ID}`))
    await user.click(screen.getByRole('button', { name: 'logout' }))

    await waitFor(() => expect(state()).toBe('out'))
    expect(screen.getByTestId('check')).toHaveTextContent('ok')
  })

  it('treats a 503 at start-up as an unreachable server, not as a missing session', async () => {
    localStorage.setItem(HINT, '1')
    fetchMock.mockResolvedValue(problemResponse(503, 'API_UNAVAILABLE', 'Service Unavailable'))

    renderProbe()

    await waitFor(() => expect(screen.getByTestId('check')).toHaveTextContent('API_UNAVAILABLE'))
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

  it('stays signed in and reports it when the log out does not reach the server', async () => {
    localStorage.setItem(HINT, '1')
    fetchMock.mockRejectedValue(new TypeError('Failed to fetch'))
    const onLogout = vi.fn()
    const user = userEvent.setup()
    renderProbe({ token: 'access-1', userId: USER_ID }, undefined, { onLogout })

    await user.click(screen.getByRole('button', { name: 'logout' }))

    await waitFor(() => expect(onLogout).toHaveBeenCalledWith(false))
    expect(state()).toBe(`in:${USER_ID}`)
    expect(localStorage.getItem(HINT)).toBe('1')
  })

  it('does not let a refresh that was running restore a session the user just ended', async () => {
    localStorage.setItem(HINT, '1')
    let answerRefresh: (response: Response) => void = () => {}
    fetchMock.mockImplementation((url) =>
      url === '/api/v1/auth/refresh'
        ? new Promise<Response>((resolve) => { answerRefresh = resolve })
        : Promise.resolve(new Response(null, { status: 204 })))
    const onRefresh = vi.fn()
    const onRefreshError = vi.fn()
    const user = userEvent.setup()
    renderProbe({ token: 'access-1', userId: USER_ID }, onRefresh, { onRefreshError })

    await user.click(screen.getByRole('button', { name: 'refresh' }))
    await user.click(screen.getByRole('button', { name: 'logout' }))
    await waitFor(() => expect(state()).toBe('out'))
    await act(async () => answerRefresh(jsonResponse({ ...AUTH, accessToken: 'late' })))

    // The waiting request gets no token, so it is not sent.
    await waitFor(() => expect(onRefreshError).toHaveBeenCalledWith(expect.objectContaining({ code: 'SESSION_ENDED' })))
    expect(onRefresh).not.toHaveBeenCalled()
    expect(state()).toBe('out')
    expect(screen.getByTestId('token')).toHaveTextContent('none')
    expect(localStorage.getItem(HINT)).toBeNull()
  })

  it('does not let a refresh that was running undo signOut()', async () => {
    let answerRefresh: (response: Response) => void = () => {}
    fetchMock.mockImplementation(() => new Promise<Response>((resolve) => { answerRefresh = resolve }))
    const onRefreshError = vi.fn()
    const user = userEvent.setup()
    renderProbe({ token: 'access-1', userId: USER_ID }, undefined, { onRefreshError })

    await user.click(screen.getByRole('button', { name: 'refresh' }))
    await user.click(screen.getByRole('button', { name: 'signOut' }))
    await act(async () => answerRefresh(jsonResponse(AUTH)))

    await waitFor(() => expect(onRefreshError).toHaveBeenCalledWith(expect.objectContaining({ code: 'SESSION_ENDED' })))
    expect(state()).toBe('out')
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

  it('refresh() keeps the session and rejects with the error when the failure is not a 401', async () => {
    fetchMock.mockResolvedValue(problemResponse(503, 'API_UNAVAILABLE', 'Service Unavailable'))
    const onRefresh = vi.fn()
    const onRefreshError = vi.fn()
    const user = userEvent.setup()
    renderProbe({ token: 'access-1', userId: USER_ID }, onRefresh, { onRefreshError })

    await user.click(screen.getByRole('button', { name: 'refresh' }))

    await waitFor(() => expect(onRefreshError).toHaveBeenCalledWith(expect.objectContaining({ code: 'API_UNAVAILABLE' })))
    expect(onRefresh).not.toHaveBeenCalled()
    expect(state()).toBe(`in:${USER_ID}`)
  })

  it('refresh() refuses to carry on when the cookie now belongs to another account', async () => {
    const OTHER = '9c0d1e2f-3a4b-4c5d-8e6f-7a8b9c0d1e2f'
    fetchMock.mockResolvedValue(jsonResponse({ ...AUTH, accessToken: 'access-sam', userId: OTHER }))
    const onRefresh = vi.fn()
    const onRefreshError = vi.fn()
    const user = userEvent.setup()
    renderProbe({ token: 'access-1', userId: USER_ID }, onRefresh, { onRefreshError })

    await user.click(screen.getByRole('button', { name: 'refresh' }))

    await waitFor(() => expect(onRefreshError).toHaveBeenCalledWith(expect.objectContaining({ code: 'ACCOUNT_CHANGED' })))
    expect(onRefresh).not.toHaveBeenCalled()
    // The tab keeps its own session; a reload would pick up the other account.
    expect(state()).toBe(`in:${USER_ID}`)
    expect(screen.getByTestId('token')).toHaveTextContent('access-1')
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
