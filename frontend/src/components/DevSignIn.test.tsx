import { screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import { jsonResponse, renderApp, USER_ID } from '../test/renderApp.tsx'

const fetchMock = vi.fn<typeof fetch>()

beforeEach(() => {
  fetchMock.mockReset()
  vi.stubGlobal('fetch', fetchMock)
})

describe('dev sign-in', () => {
  it('signs in with a token from the local JWT stub and signs out again', async () => {
    fetchMock.mockResolvedValue(jsonResponse({
      accessToken: 'dev-token',
      tokenType: 'Bearer',
      userId: USER_ID,
      expiresAt: '2026-12-07T08:00:00Z',
    }))
    const user = userEvent.setup()
    renderApp('/')

    await user.click(screen.getByRole('button', { name: 'Dev sign-in' }))

    expect(await screen.findByText('user 3fa85f64…')).toBeInTheDocument()
    expect(fetchMock).toHaveBeenCalledWith('/api/v1/dev/token', expect.objectContaining({ method: 'POST' }))
    expect(JSON.parse(sessionStorage.getItem('cohobby.session') ?? 'null')).toEqual({ token: 'dev-token', userId: USER_ID })

    await user.click(screen.getByRole('button', { name: 'Sign out' }))

    expect(screen.getByRole('button', { name: 'Dev sign-in' })).toBeInTheDocument()
    expect(sessionStorage.getItem('cohobby.session')).toBeNull()
  })

  it('tells the user when the backend cannot be reached', async () => {
    fetchMock.mockRejectedValue(new TypeError('Failed to fetch'))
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
    sessionStorage.setItem('cohobby.session', JSON.stringify({ token: 'dev-token', userId: USER_ID }))

    renderApp('/')

    expect(screen.getByText('user 3fa85f64…')).toBeInTheDocument()
  })
})
