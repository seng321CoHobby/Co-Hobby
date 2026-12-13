import { act, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import { jsonResponse, renderApp, USER_ID } from '../test/renderApp.tsx'

const fetchMock = vi.fn<typeof fetch>()

beforeEach(() => {
  fetchMock.mockReset()
  vi.stubGlobal('fetch', fetchMock)
})

/** Answers the dev token request; the feed on '/' gets an empty list. */
function answer(token: () => Response) {
  fetchMock.mockImplementation(async (url) => (url === '/api/v1/feed/projects' ? jsonResponse([]) : token()))
}

describe('dev sign-in', () => {
  it('signs in with a token from the local JWT stub and signs out again', async () => {
    const expiresAt = new Date(Date.now() + 8 * 60 * 60 * 1000).toISOString()
    answer(() => jsonResponse({
      accessToken: 'dev-token',
      tokenType: 'Bearer',
      userId: USER_ID,
      expiresAt,
    }))
    const user = userEvent.setup()
    renderApp('/')

    await user.click(screen.getByRole('button', { name: 'Dev sign-in' }))

    expect(await screen.findByText('user 3fa85f64…')).toBeInTheDocument()
    expect(fetchMock).toHaveBeenCalledWith('/api/v1/dev/token', expect.objectContaining({ method: 'POST' }))
    expect(JSON.parse(sessionStorage.getItem('cohobby.session') ?? 'null')).toEqual({
      token: 'dev-token', userId: USER_ID, expiresAt,
    })

    await user.click(screen.getByRole('button', { name: 'Sign out' }))

    expect(screen.getByRole('button', { name: 'Dev sign-in' })).toBeInTheDocument()
    expect(sessionStorage.getItem('cohobby.session')).toBeNull()
  })

  it('tells the user when the backend cannot be reached', async () => {
    answer(() => {
      throw new TypeError('Failed to fetch')
    })
    const user = userEvent.setup()
    renderApp('/')

    await user.click(screen.getByRole('button', { name: 'Dev sign-in' }))

    expect(await screen.findByRole('alert')).toHaveTextContent('Dev sign-in failed: Cannot reach the server')
  })

  it('is not offered in a production build by default', () => {
    vi.stubEnv('DEV', false)

    renderApp('/')

    expect(screen.queryByRole('button', { name: 'Dev sign-in' })).not.toBeInTheDocument()
    expect(screen.getByRole('button', { name: 'Sign in' })).toBeDisabled()
  })

  it('can be switched on in a production build with VITE_DEV_SIGN_IN', () => {
    vi.stubEnv('DEV', false)
    vi.stubEnv('VITE_DEV_SIGN_IN', 'true')

    renderApp('/')

    expect(screen.getByRole('button', { name: 'Dev sign-in' })).toBeInTheDocument()
  })

  it('keeps the session after a page reload', () => {
    const expiresAt = new Date(Date.now() + 60_000).toISOString()
    sessionStorage.setItem('cohobby.session', JSON.stringify({ token: 'dev-token', userId: USER_ID, expiresAt }))

    renderApp('/')

    expect(screen.getByText('user 3fa85f64…')).toBeInTheDocument()
  })

  it.each([
    ['expired', '2020-01-01T00:00:00Z'],
    ['missing', undefined],
    ['invalid', 'invalid date'],
  ])('clears the stored session when its expiration is %s', (_, expiresAt) => {
    sessionStorage.setItem('cohobby.session', JSON.stringify({ token: 'dev-token', userId: USER_ID, expiresAt }))

    renderApp('/')

    expect(screen.getByRole('button', { name: 'Dev sign-in' })).toBeInTheDocument()
    expect(sessionStorage.getItem('cohobby.session')).toBeNull()
  })

  it('signs out when the session expires while the app is open', () => {
    vi.useFakeTimers()
    try {
      const expiresAt = new Date(Date.now() + 1000).toISOString()
      sessionStorage.setItem('cohobby.session', JSON.stringify({ token: 'dev-token', userId: USER_ID, expiresAt }))
      renderApp('/')

      expect(screen.getByRole('button', { name: 'Sign out' })).toBeInTheDocument()
      act(() => { vi.advanceTimersByTime(1000) })

      expect(screen.getByRole('button', { name: 'Dev sign-in' })).toBeInTheDocument()
      expect(sessionStorage.getItem('cohobby.session')).toBeNull()
    } finally {
      vi.useRealTimers()
    }
  })
})
