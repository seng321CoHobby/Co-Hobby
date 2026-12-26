import { screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import { jsonResponse, renderApp, USER_ID } from '../test/renderApp.tsx'

const fetchMock = vi.fn<typeof fetch>()

beforeEach(() => {
  fetchMock.mockReset()
  vi.stubGlobal('fetch', fetchMock)
  // The demo sign-in exists only in a build made for the course demo.
  vi.stubEnv('VITE_DEV_SIGN_IN', 'true')
})

describe('demo sign-in', () => {
  it('signs in with a token from the demo endpoint and logs out again', async () => {
    fetchMock.mockImplementation(async (url) => (url === '/api/v1/dev/token'
      ? jsonResponse({
        accessToken: 'demo-token',
        tokenType: 'Bearer',
        userId: USER_ID,
        expiresAt: new Date(Date.now() + 8 * 60 * 60 * 1000).toISOString(),
      })
      : url === '/api/v1/auth/logout' ? new Response(null, { status: 204 }) : jsonResponse([])))
    const user = userEvent.setup()
    renderApp('/')

    await user.click(screen.getByRole('button', { name: /sign-in/ }))

    expect(await screen.findByText('user 3fa85f64…')).toBeInTheDocument()
    expect(fetchMock).toHaveBeenCalledWith('/api/v1/dev/token', expect.objectContaining({ method: 'POST' }))
    // A demo token has no refresh cookie behind it, so the browser does not try to restore it.
    expect(JSON.stringify({ ...localStorage, ...sessionStorage })).not.toContain('demo-token')
    expect(localStorage.getItem('cohobby.signed-in')).toBeNull()

    await user.click(screen.getByRole('button', { name: 'Log out' }))

    expect(await screen.findByRole('link', { name: 'Log in' })).toBeInTheDocument()
  })

  it('tells the user when the backend cannot be reached', async () => {
    fetchMock.mockRejectedValue(new TypeError('Failed to fetch'))
    const user = userEvent.setup()
    renderApp('/')

    await user.click(screen.getByRole('button', { name: /sign-in/ }))

    expect(await screen.findByText(/failed: Cannot reach the server/)).toBeInTheDocument()
  })

  it('is not offered in a normal build', () => {
    vi.stubEnv('VITE_DEV_SIGN_IN', '')

    renderApp('/')

    expect(screen.queryByRole('button', { name: /sign-in/ })).not.toBeInTheDocument()
    expect(screen.getByRole('link', { name: 'Log in' })).toBeInTheDocument()
  })
})
