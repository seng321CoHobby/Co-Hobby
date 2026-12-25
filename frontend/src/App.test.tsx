import { screen, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import { authScreens, screens } from './screens.ts'
import { GROUP_ID, jsonResponse, PROJECT_ID, renderApp, USER_ID } from './test/renderApp.tsx'
import { signInForTest } from './test/session.ts'

describe('routes', () => {
  beforeEach(() => signInForTest())

  it.each([
    ['/', 'Find a group for your hobby'],
    ['/profile/new', 'Create your hobbyist profile'],
    ['/groups', 'Find a group'],
    [`/groups/${GROUP_ID}`, 'Group detail'],
    [`/groups/${GROUP_ID}/members/new`, 'Assign a member to an open role'],
    [`/groups/${GROUP_ID}/project`, 'Project milestones'],
    [`/projects/${PROJECT_ID}/share`, 'Share project'],
    ['/groups/new', 'Create a group'],
    ['/login', 'Log in'],
    ['/register', 'Create an account'],
  ])('%s shows "%s"', (path, heading) => {
    renderApp(path)
    // A signed-in user opening Login or Register is sent on to the feed, so those two are checked
    // in the account tests below.
    if (path === '/login' || path === '/register') {
      expect(screen.getByRole('heading', { level: 1, name: 'Find a group for your hobby' })).toBeInTheDocument()
    } else {
      expect(screen.getByRole('heading', { level: 1, name: heading })).toBeInTheDocument()
    }
  })

  it('has one route for each of the eight prototype frames', () => {
    expect(screens.map((s) => s.frame)).toEqual([
      '01 Feed',
      '02 Profile Creation',
      '03 Group Search',
      '04 Group Detail',
      '05 Member Assignment',
      '06 Milestones',
      '07 Share Project',
      '08 Create Group',
    ])
  })

  it('passes route parameters to the page', () => {
    renderApp(`/groups/${GROUP_ID}`)
    expect(screen.getByText(GROUP_ID)).toBeInTheDocument()
  })

  it('shows the not-found page for an unknown path', () => {
    renderApp('/nowhere')
    expect(screen.getByRole('heading', { level: 1, name: 'Page not found' })).toBeInTheDocument()
    expect(screen.getByRole('link', { name: 'Go to the feed' })).toHaveAttribute('href', '/')
  })
})

const AUTH = { accessToken: 'access-1', tokenType: 'Bearer', userId: USER_ID, expiresAt: '2099-01-01T00:00:00Z' }
const fetchMock = vi.fn<typeof fetch>()

describe('route protection (US-09)', () => {
  beforeEach(() => {
    fetchMock.mockReset()
    fetchMock.mockImplementation(async (url) => (url === '/api/v1/auth/login' ? jsonResponse(AUTH) : jsonResponse([])))
    vi.stubGlobal('fetch', fetchMock)
  })

  it('has a Login and a Register page', () => {
    expect(authScreens.map((s) => s.path)).toEqual(['/login', '/register'])
  })

  it.each([
    '/profile/new',
    '/groups/new',
    `/groups/${GROUP_ID}/members/new`,
    `/projects/${PROJECT_ID}/share`,
  ])('%s sends a signed-out visitor to Login', (path) => {
    renderApp(path)

    expect(screen.getByRole('heading', { level: 1, name: 'Log in' })).toBeInTheDocument()
  })

  it.each([
    ['/', 'Find a group for your hobby'],
    ['/groups', 'Find a group'],
    [`/groups/${GROUP_ID}`, 'Group detail'],
    [`/groups/${GROUP_ID}/project`, 'Project milestones'],
    ['/login', 'Log in'],
    ['/register', 'Create an account'],
  ])('%s stays open to a signed-out visitor', (path, heading) => {
    renderApp(path)

    expect(screen.getByRole('heading', { level: 1, name: heading })).toBeInTheDocument()
  })

  it('sends a signed-in user who opens Login on to the feed', () => {
    signInForTest()
    renderApp('/login')

    expect(screen.getByRole('heading', { level: 1, name: 'Find a group for your hobby' })).toBeInTheDocument()
  })

  it('brings the user back to the page they asked for after logging in', async () => {
    const user = userEvent.setup()
    renderApp('/profile/new')

    await user.type(screen.getByLabelText('Email'), 'ada@example.com')
    await user.type(screen.getByLabelText('Password'), 'correct horse')
    await user.click(screen.getByRole('button', { name: 'Log in' }))

    expect(await screen.findByRole('heading', { level: 1, name: 'Create your hobbyist profile' })).toBeInTheDocument()
  })

  it('does not redirect while it checks whether the refresh cookie still holds a session', async () => {
    localStorage.setItem('cohobby.signed-in', '1')
    let answerRefresh: (response: Response) => void = () => {}
    fetchMock.mockImplementation(async (url) => {
      if (url === '/api/v1/auth/refresh') return new Promise<Response>((resolve) => { answerRefresh = resolve })
      return jsonResponse([])
    })

    renderApp('/profile/new')

    expect(screen.getByRole('status')).toHaveTextContent('Checking your session')
    expect(screen.queryByRole('heading', { name: 'Log in' })).not.toBeInTheDocument()

    answerRefresh(jsonResponse(AUTH))
    expect(await screen.findByRole('heading', { level: 1, name: 'Create your hobbyist profile' })).toBeInTheDocument()
  })

  it('does not look signed out when the server cannot be reached after a page load, and can try again', async () => {
    localStorage.setItem('cohobby.signed-in', '1')
    let up = false
    fetchMock.mockImplementation(async (url) => {
      if (url !== '/api/v1/auth/refresh') return jsonResponse([])
      return up
        ? jsonResponse(AUTH)
        : jsonResponse({ title: 'Cannot reach the server', status: 503, code: 'API_UNAVAILABLE' }, 503, 'application/problem+json')
    })
    const user = userEvent.setup()

    renderApp('/groups/new')

    expect(await screen.findByRole('heading', { level: 1, name: 'We could not check your login' })).toBeInTheDocument()
    expect(screen.getByRole('alert')).toHaveTextContent('Cannot reach the server')
    expect(screen.queryByRole('heading', { name: 'Log in' })).not.toBeInTheDocument()
    expect(localStorage.getItem('cohobby.signed-in')).toBe('1')

    up = true
    await user.click(screen.getByRole('button', { name: 'Try again' }))

    expect(await screen.findByRole('heading', { level: 1, name: 'Create a group' })).toBeInTheDocument()
  })

  it('goes to Login when the refresh cookie no longer holds a session', async () => {
    localStorage.setItem('cohobby.signed-in', '1')
    fetchMock.mockImplementation(async (url) => (url === '/api/v1/auth/refresh'
      ? jsonResponse({ title: 'Unauthorized', status: 401, code: 'INVALID_REFRESH_TOKEN' }, 401, 'application/problem+json')
      : jsonResponse([])))

    renderApp('/groups/new')

    expect(await screen.findByRole('heading', { level: 1, name: 'Log in' })).toBeInTheDocument()
    await waitFor(() => expect(localStorage.getItem('cohobby.signed-in')).toBeNull())
  })
})
