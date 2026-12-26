import { screen, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import { jsonResponse, problemResponse, renderApp, USER_ID } from '../test/renderApp.tsx'

const AUTH = { accessToken: 'access-1', tokenType: 'Bearer', userId: USER_ID, expiresAt: '2099-01-01T00:00:00Z' }
const fetchMock = vi.fn<typeof fetch>()

function answerRegister(response: () => Response) {
  fetchMock.mockImplementation(async (url) => {
    if (url === '/api/v1/auth/register') return response()
    return jsonResponse([])
  })
}

type User = ReturnType<typeof userEvent.setup>

async function fill(user: User, email: string, password: string, confirm = password) {
  if (email) await user.type(screen.getByLabelText('Email'), email)
  if (password) await user.type(screen.getByLabelText('Password'), password)
  if (confirm) await user.type(screen.getByLabelText('Confirm password'), confirm)
}

const submit = (user: User) => user.click(screen.getByRole('button', { name: 'Create account' }))
const registerCalls = () => fetchMock.mock.calls.filter(([url]) => url === '/api/v1/auth/register')

beforeEach(() => {
  fetchMock.mockReset()
  vi.stubGlobal('fetch', fetchMock)
})

describe('Register', () => {
  it('asks for every field before calling the API', async () => {
    answerRegister(() => jsonResponse(AUTH, 201))
    const user = userEvent.setup()
    renderApp('/register')

    await submit(user)

    expect(screen.getByText('Enter your email address.')).toBeInTheDocument()
    expect(screen.getByText('Use at least 8 characters.')).toBeInTheDocument()
    expect(registerCalls()).toHaveLength(0)
  })

  it('rejects a short password and two passwords that differ', async () => {
    answerRegister(() => jsonResponse(AUTH, 201))
    const user = userEvent.setup()
    renderApp('/register')

    await fill(user, 'ada@example.com', 'short', 'shorter')
    await submit(user)

    expect(screen.getByText('Use at least 8 characters.')).toBeInTheDocument()
    expect(screen.getByText('The passwords do not match.')).toBeInTheDocument()
    expect(screen.getByLabelText('Password')).toHaveAttribute('aria-invalid', 'true')
    expect(screen.getByLabelText('Password')).toHaveFocus()
    expect(registerCalls()).toHaveLength(0)
  })

  it('rejects a password the API would cut off at 72 bytes', async () => {
    answerRegister(() => jsonResponse(AUTH, 201))
    const user = userEvent.setup()
    renderApp('/register')

    // 37 letters, but 74 bytes in UTF-8.
    await fill(user, 'ada@example.com', 'é'.repeat(37))
    await submit(user)

    expect(screen.getByText('The password is too long: at most 72 bytes.')).toBeInTheDocument()
    expect(registerCalls()).toHaveLength(0)
  })

  it('creates the account and continues to Create profile', async () => {
    answerRegister(() => jsonResponse(AUTH, 201))
    const user = userEvent.setup()
    renderApp('/register')

    await fill(user, ' ada@example.com ', 'correct horse')
    await submit(user)

    expect(await screen.findByRole('heading', { level: 1, name: 'Create your hobbyist profile' })).toBeInTheDocument()
    expect(screen.getByRole('button', { name: 'Log out' })).toBeInTheDocument()
    const [, init] = registerCalls()[0]
    expect(JSON.parse(init?.body as string)).toEqual({ email: 'ada@example.com', password: 'correct horse' })
  })

  it('continues to the page that asked for a login, when there was one', async () => {
    answerRegister(() => jsonResponse(AUTH, 201))
    const user = userEvent.setup()
    renderApp({ pathname: '/register', state: { from: { pathname: '/groups/new' } } })

    await fill(user, 'ada@example.com', 'correct horse')
    await submit(user)

    expect(await screen.findByRole('heading', { level: 1, name: 'Create a group' })).toBeInTheDocument()
  })

  it('tells the user the email is taken and offers Log in', async () => {
    answerRegister(() => problemResponse(409, 'EMAIL_TAKEN', 'Email Already Registered', 'An account with this email already exists.'))
    const user = userEvent.setup()
    renderApp('/register')

    await fill(user, 'ada@example.com', 'correct horse')
    await submit(user)

    const alert = await screen.findByRole('alert')
    expect(alert).toHaveTextContent('An account with this email already exists.')
    expect(alert).toHaveTextContent('409 · EMAIL_TAKEN')
    expect(screen.getByRole('link', { name: 'Log in instead' })).toHaveAttribute('href', '/login')
    expect(screen.getByLabelText('Email')).toHaveValue('ada@example.com')
    expect(screen.queryByRole('button', { name: 'Log out' })).not.toBeInTheDocument()
  })

  it('shows the validation message of the API', async () => {
    answerRegister(() => problemResponse(400, 'INVALID_INPUT', 'Invalid Request', 'email must be a valid email address'))
    const user = userEvent.setup()
    renderApp('/register')

    await fill(user, 'ada@example.com', 'correct horse')
    await submit(user)

    expect(await screen.findByRole('alert')).toHaveTextContent('email must be a valid email address')
  })

  it('links to Login', () => {
    renderApp('/register')

    expect(within(screen.getByRole('main')).getByRole('link', { name: 'Log in' })).toHaveAttribute('href', '/login')
  })
})
