import { screen, waitFor, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import { GROUP_ID, jsonResponse, PROJECT_ID, renderApp, USER_ID } from '../test/renderApp.tsx'
import { signInForTest } from '../test/session.ts'
import { activeTab } from './activeTab.ts'

describe('AppShell', () => {
  beforeEach(() => signInForTest())

  it.each([
    ['/', 'Feed'],
    ['/groups', 'Find groups'],
    [`/groups/${GROUP_ID}`, 'Find groups'],
    [`/groups/${GROUP_ID}/members/new`, 'Find groups'],
    ['/groups/new', 'Create group'],
    [`/groups/${GROUP_ID}/project`, 'My project'],
    [`/projects/${PROJECT_ID}/share`, 'My project'],
    ['/requests', 'Requests'],
  ])('marks the current tab on %s', (path, label) => {
    renderApp(path)
    const nav = screen.getByRole('navigation', { name: 'Main' })
    expect(within(nav).getByText(label)).toHaveAttribute('aria-current', 'page')
    expect(nav.querySelectorAll('[aria-current="page"]')).toHaveLength(1)
  })

  it('marks no tab on profile creation', () => {
    renderApp('/profile/new')
    const nav = screen.getByRole('navigation', { name: 'Main' })
    expect(nav.querySelectorAll('[aria-current="page"]')).toHaveLength(0)
  })

  it('links the logo and tabs to their screens', () => {
    renderApp('/groups')
    expect(screen.getByRole('link', { name: 'Collabio' })).toHaveAttribute('href', '/')
    expect(screen.getByRole('link', { name: 'Find groups' })).toHaveAttribute('href', '/groups')
    expect(screen.getByRole('link', { name: 'Create group' })).toHaveAttribute('href', '/groups/new')
  })
})

describe('AppShell accessibility (UX-03)', () => {
  beforeEach(() => signInForTest())

  it.each([
    ['/', 'Feed · Collabio'],
    ['/groups', 'Find a group · Collabio'],
    ['/groups/new', 'Create a group · Collabio'],
    [`/groups/${GROUP_ID}`, 'Group detail · Collabio'],
    [`/groups/${GROUP_ID}/project`, 'Project milestones · Collabio'],
    ['/nowhere', 'Page not found · Collabio'],
  ])('gives %s its own tab title', async (path, title) => {
    renderApp(path)
    await waitFor(() => expect(document.title).toBe(title))
  })

  it('moves keyboard focus past the top bar with "Skip to content"', async () => {
    const user = userEvent.setup()
    renderApp('/groups')

    await user.tab()
    expect(screen.getByRole('link', { name: 'Skip to content' })).toHaveFocus()
    await user.keyboard('{Enter}')
    expect(document.getElementById('content')).toHaveFocus()
  })
})

describe('AppShell user area (US-09)', () => {
  const fetchMock = vi.fn<typeof fetch>()

  beforeEach(() => {
    fetchMock.mockReset()
    fetchMock.mockImplementation(async () => jsonResponse([]))
    vi.stubGlobal('fetch', fetchMock)
  })

  it('offers Log in and Register to a signed-out visitor', () => {
    renderApp('/')

    expect(screen.getByRole('link', { name: 'Log in' })).toHaveAttribute('href', '/login')
    expect(screen.getByRole('link', { name: 'Register' })).toHaveAttribute('href', '/register')
    expect(screen.queryByRole('button', { name: 'Log out' })).not.toBeInTheDocument()
    expect(screen.queryByRole('link', { name: 'Requests' })).not.toBeInTheDocument()
  })

  it('offers no demo sign-in in a normal build', () => {
    renderApp('/')

    expect(screen.queryByRole('button', { name: /sign-in/ })).not.toBeInTheDocument()
  })

  it('shows the user and Log out to a signed-in user', () => {
    signInForTest()
    renderApp('/')

    expect(screen.getByText(`user ${USER_ID.slice(0, 8)}…`)).toBeInTheDocument()
    expect(screen.getByRole('button', { name: 'Log out' })).toBeInTheDocument()
    expect(screen.queryByRole('link', { name: 'Log in' })).not.toBeInTheDocument()
  })

  it('logs out on the server, forgets the session and returns to the feed', async () => {
    signInForTest()
    const user = userEvent.setup()
    renderApp('/profile/new')

    await user.click(screen.getByRole('button', { name: 'Log out' }))

    expect(await screen.findByRole('heading', { level: 1, name: 'Find a group for your hobby' })).toBeInTheDocument()
    expect(screen.getByRole('link', { name: 'Log in' })).toBeInTheDocument()
    expect(fetchMock).toHaveBeenCalledWith('/api/v1/auth/logout', expect.objectContaining({ method: 'POST' }))
  })

  it('says so and keeps the user signed in when the log out does not reach the server', async () => {
    signInForTest()
    fetchMock.mockImplementation(async (url) => {
      if (url === '/api/v1/auth/logout') throw new TypeError('Failed to fetch')
      return jsonResponse([])
    })
    const user = userEvent.setup()
    renderApp('/')

    await user.click(screen.getByRole('button', { name: 'Log out' }))

    expect(await screen.findByRole('alert')).toHaveTextContent('Log out did not reach the server')
    expect(screen.getByRole('alert')).toHaveTextContent('still signed in')
    expect(screen.getByRole('button', { name: 'Log out' })).toBeInTheDocument()
    expect(screen.queryByRole('link', { name: 'Log in' })).not.toBeInTheDocument()

    await user.click(screen.getByRole('button', { name: 'Dismiss' }))
    expect(screen.queryByRole('alert')).not.toBeInTheDocument()
  })

  it('takes the log out message away once logging out works', async () => {
    signInForTest()
    let up = false
    fetchMock.mockImplementation(async (url) => {
      if (url !== '/api/v1/auth/logout') return jsonResponse([])
      if (!up) throw new TypeError('Failed to fetch')
      return new Response(null, { status: 204 })
    })
    const user = userEvent.setup()
    renderApp('/')
    await user.click(screen.getByRole('button', { name: 'Log out' }))
    await screen.findByRole('alert')

    up = true
    await user.click(screen.getByRole('button', { name: 'Log out' }))

    expect(await screen.findByRole('link', { name: 'Log in' })).toBeInTheDocument()
    expect(screen.queryByRole('alert')).not.toBeInTheDocument()
  })

  it('shows the demo sign-in only in a build made with VITE_DEV_SIGN_IN=true', () => {
    vi.stubEnv('VITE_DEV_SIGN_IN', 'true')

    renderApp('/')

    expect(screen.getByRole('button', { name: /sign-in/ })).toBeInTheDocument()
    expect(screen.getByRole('link', { name: 'Log in' })).toBeInTheDocument()
  })
})

describe('activeTab', () => {
  it('ignores a trailing slash', () => {
    expect(activeTab('/groups/')).toBe('groups')
    expect(activeTab(`/groups/${GROUP_ID}/project/`)).toBe('project')
  })

  it('returns null for paths outside the tabs', () => {
    expect(activeTab('/profile/new')).toBeNull()
    expect(activeTab('/nowhere')).toBeNull()
  })
})
