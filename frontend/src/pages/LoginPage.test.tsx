import { screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import { jsonResponse, problemResponse, renderApp, USER_ID } from '../test/renderApp.tsx'

const AUTH = { accessToken: 'access-1', tokenType: 'Bearer', userId: USER_ID, expiresAt: '2099-01-01T00:00:00Z' }
const fetchMock = vi.fn<typeof fetch>()

function answerLogin(response: () => Response | Promise<Response>) {
  fetchMock.mockImplementation(async (url) => {
    if (url === '/api/v1/auth/login') return response()
    return jsonResponse([])
  })
}

async function fillAndSubmit(user: ReturnType<typeof userEvent.setup>, email = 'ada@example.com', password = 'correct horse') {
  if (email) await user.type(screen.getByLabelText('Email'), email)
  if (password) await user.type(screen.getByLabelText('Password'), password)
  await user.click(screen.getByRole('button', { name: 'Log in' }))
}

const loginCalls = () => fetchMock.mock.calls.filter(([url]) => url === '/api/v1/auth/login')

beforeEach(() => {
  fetchMock.mockReset()
  vi.stubGlobal('fetch', fetchMock)
})

describe('Login', () => {
  it('asks for an email and a password before calling the API', async () => {
    answerLogin(() => jsonResponse(AUTH))
    const user = userEvent.setup()
    renderApp('/login')

    await fillAndSubmit(user, '', '')

    expect(screen.getByText('Enter your email address.')).toBeInTheDocument()
    expect(screen.getByText('Enter your password.')).toBeInTheDocument()
    expect(screen.getByLabelText('Email')).toHaveAttribute('aria-invalid', 'true')
    expect(screen.getByLabelText('Email')).toHaveFocus()
    expect(loginCalls()).toHaveLength(0)
  })

  it('moves focus past a correct email to the missing password', async () => {
    const user = userEvent.setup()
    renderApp('/login')

    await fillAndSubmit(user, 'ada@example.com', '')

    expect(screen.getByLabelText('Password')).toHaveFocus()
  })

  it('rejects an email that is not an address', async () => {
    answerLogin(() => jsonResponse(AUTH))
    const user = userEvent.setup()
    renderApp('/login')

    await fillAndSubmit(user, 'ada.example.com')

    expect(screen.getByText('Enter a valid email address.')).toBeInTheDocument()
    expect(loginCalls()).toHaveLength(0)
  })

  it('logs in, goes to the feed and shows the user', async () => {
    answerLogin(() => jsonResponse(AUTH))
    const user = userEvent.setup()
    renderApp('/login')

    await fillAndSubmit(user, '  ada@example.com  ')

    expect(await screen.findByRole('heading', { level: 1, name: 'Find a group for your hobby' })).toBeInTheDocument()
    expect(screen.getByRole('button', { name: 'Log out' })).toBeInTheDocument()
    const [, init] = loginCalls()[0]
    expect(init?.method).toBe('POST')
    expect(JSON.parse(init?.body as string)).toEqual({ email: 'ada@example.com', password: 'correct horse' })
  })

  it('keeps the access token out of both kinds of browser storage', async () => {
    answerLogin(() => jsonResponse(AUTH))
    const user = userEvent.setup()
    renderApp('/login')

    await fillAndSubmit(user)

    await screen.findByRole('button', { name: 'Log out' })
    const stored = JSON.stringify({ ...localStorage, ...sessionStorage })
    expect(stored).not.toContain('access-1')
    expect(localStorage.getItem('cohobby.signed-in')).toBe('1')
  })

  it('shows wrong credentials as an error and keeps the form', async () => {
    answerLogin(() => problemResponse(401, 'BAD_CREDENTIALS', 'Unauthorized', 'The email or password is incorrect.'))
    const user = userEvent.setup()
    renderApp('/login')

    await fillAndSubmit(user)

    const alert = await screen.findByRole('alert')
    expect(alert).toHaveClass('err')
    expect(alert).toHaveTextContent('The email or password is incorrect.')
    expect(alert).toHaveTextContent('401 · BAD_CREDENTIALS')
    expect(screen.getByLabelText('Email')).toHaveValue('ada@example.com')
    expect(screen.queryByRole('button', { name: 'Log out' })).not.toBeInTheDocument()
  })

  it('says so when the server cannot be reached', async () => {
    answerLogin(() => { throw new TypeError('Failed to fetch') })
    const user = userEvent.setup()
    renderApp('/login')

    await fillAndSubmit(user)

    expect(await screen.findByRole('alert')).toHaveTextContent('Cannot reach the server')
  })

  it('sends one request while the first one is running', async () => {
    let answer: (response: Response) => void = () => {}
    answerLogin(() => new Promise<Response>((resolve) => { answer = resolve }))
    const user = userEvent.setup()
    renderApp('/login')

    await fillAndSubmit(user)
    const busy = screen.getByRole('button', { name: 'Logging in…' })
    expect(busy).toBeDisabled()
    await user.click(busy)

    answer(jsonResponse(AUTH))
    await screen.findByRole('button', { name: 'Log out' })
    expect(loginCalls()).toHaveLength(1)
  })

  it('links to Register', () => {
    renderApp('/login')

    expect(screen.getByRole('link', { name: 'Create one' })).toHaveAttribute('href', '/register')
  })
})
