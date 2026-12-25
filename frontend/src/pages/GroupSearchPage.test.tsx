import { screen, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import type { GroupListingResponse } from '../api/groups.ts'
import { GROUP_ID, jsonResponse, renderApp, USER_ID } from '../test/renderApp.tsx'

const TAGS = [
  { category: 'Music', roles: ['Guitarist', 'Drummer', 'Vocalist'] },
  { category: 'Short Film', roles: ['Director', 'Editor', 'Actor'] },
]

const ANKARA: GroupListingResponse = {
  id: GROUP_ID,
  groupName: 'Ankara Indie Collective',
  description: 'Indie rock band recording a first EP.',
  category: 'Music',
  creatorSkillRole: 'Guitarist',
  neededRoles: ['Drummer', 'Vocalist'],
  members: [{ userId: USER_ID, memberRole: 'OWNER', skillRole: 'Guitarist' }],
}

const fetchMock = vi.fn<typeof fetch>()

/** Answers getTags with TAGS and every listAvailableGroups request with `groups`. */
function mockApi(groups: () => Response) {
  fetchMock.mockImplementation(async (url) => {
    if (url === '/api/v1/tags') return jsonResponse(TAGS)
    if (String(url).startsWith('/api/v1/groups?')) return groups()
    throw new Error(`unexpected request: ${String(url)}`)
  })
}

function groupRequests() {
  return fetchMock.mock.calls.map(([url]) => String(url)).filter((url) => url.startsWith('/api/v1/groups'))
}

beforeEach(() => {
  fetchMock.mockReset()
  vi.stubGlobal('fetch', fetchMock)
})

describe('Group Search', () => {
  it('searches by category and role and lists the matching groups', async () => {
    mockApi(() => jsonResponse([ANKARA]))
    const user = userEvent.setup()
    renderApp('/groups')

    await user.selectOptions(await screen.findByLabelText(/Category/), 'Music')
    await user.selectOptions(screen.getByLabelText(/Role you play/), 'Drummer')
    await user.click(screen.getByRole('button', { name: 'Search groups' }))

    expect(await screen.findByRole('heading', { name: '1 open group needs a Drummer' })).toBeInTheDocument()
    expect(groupRequests()).toEqual(['/api/v1/groups?category=Music&seekingRole=Drummer'])
    const item = screen.getByRole('article', { name: 'Ankara Indie Collective' })
    expect(within(item).getByText('Indie rock band recording a first EP.')).toBeInTheDocument()
    expect(within(item).getByText('Drummer')).toHaveClass('status', 'open')
    expect(within(item).getByText('Guitarist (owner)')).toHaveClass('status', 'filled')
    expect(within(item).getByText('1 member · 2 open roles')).toBeInTheDocument()
    expect(within(item).getByRole('link', { name: 'View group Ankara Indie Collective' }))
      .toHaveAttribute('href', `/groups/${GROUP_ID}`)
  })

  it('asks the server again when the same search is repeated', async () => {
    let listed = [ANKARA]
    mockApi(() => jsonResponse(listed))
    const user = userEvent.setup()
    renderApp('/groups?category=Music&seekingRole=Drummer')
    expect(await screen.findByRole('heading', { name: 'Ankara Indie Collective' })).toBeInTheDocument()

    // Meanwhile the owner fills the Drummer role.
    listed = []
    await user.click(screen.getByRole('button', { name: 'Search groups' }))

    expect(await screen.findByText('No open groups match')).toBeInTheDocument()
    expect(groupRequests()).toEqual([
      '/api/v1/groups?category=Music&seekingRole=Drummer',
      '/api/v1/groups?category=Music&seekingRole=Drummer',
    ])
  })

  it('sends no token, because the search is public', async () => {
    sessionStorage.setItem('cohobby.session', JSON.stringify({
      token: 'dev-token', userId: USER_ID, expiresAt: new Date(Date.now() + 60_000).toISOString(),
    }))
    mockApi(() => jsonResponse([ANKARA]))
    renderApp('/groups?category=Music')

    expect(await screen.findByRole('heading', { name: '1 open group in Music' })).toBeInTheDocument()
    const [, init] = fetchMock.mock.calls.find(([url]) => String(url).startsWith('/api/v1/groups'))!
    expect(new Headers(init?.headers).has('Authorization')).toBe(false)
    sessionStorage.clear()
  })

  it('runs the search in the URL when the page opens', async () => {
    mockApi(() => jsonResponse([ANKARA]))
    renderApp('/groups?category=Music&seekingRole=Vocalist')

    expect(await screen.findByRole('heading', { name: '1 open group needs a Vocalist' })).toBeInTheDocument()
    expect(screen.getByLabelText(/Category/)).toHaveValue('Music')
    expect(screen.getByLabelText(/Role you play/)).toHaveValue('Vocalist')
  })

  it('asks for a category instead of searching without one', async () => {
    mockApi(() => jsonResponse([]))
    const user = userEvent.setup()
    renderApp('/groups')
    await screen.findByRole('option', { name: 'Music' })

    await user.click(screen.getByRole('button', { name: 'Search groups' }))

    expect(screen.getByText('Choose a category to search.')).toBeInTheDocument()
    expect(screen.getByLabelText(/Category/)).toHaveAttribute('aria-invalid', 'true')
    expect(groupRequests()).toEqual([])
  })

  it('shows the empty state and can clear the role filter', async () => {
    mockApi(() => jsonResponse([]))
    const user = userEvent.setup()
    renderApp('/groups?category=Short+Film&seekingRole=Actor')

    expect(await screen.findByText('No open groups match')).toBeInTheDocument()
    expect(screen.getByText(/No Short Film group is looking for an Actor right now/)).toBeInTheDocument()
    expect(screen.getByRole('link', { name: 'Create a group' })).toHaveAttribute('href', '/groups/new')

    await user.click(screen.getByRole('button', { name: 'Clear role filter' }))

    expect(await screen.findByText(/No Short Film group has an open role right now/)).toBeInTheDocument()
    expect(groupRequests()).toEqual([
      '/api/v1/groups?category=Short+Film&seekingRole=Actor',
      '/api/v1/groups?category=Short+Film',
    ])
  })

  it('shows the Problem message when the server rejects the search', async () => {
    mockApi(() => jsonResponse({
      title: 'Invalid Request', status: 400, code: 'INVALID_INPUT',
      detail: 'category Painting is not a known category.',
    }, 400, 'application/problem+json'))
    renderApp('/groups?category=Painting')

    expect(await screen.findByRole('alert')).toHaveTextContent('category Painting is not a known category.')
  })

  it('opens the group detail with the chosen listing', async () => {
    mockApi(() => jsonResponse([ANKARA]))
    const user = userEvent.setup()
    renderApp('/groups?category=Music&seekingRole=Drummer')

    await user.click(await screen.findByRole('link', { name: 'View group Ankara Indie Collective' }))

    expect(screen.getByRole('heading', { level: 1, name: 'Ankara Indie Collective' })).toBeInTheDocument()
    expect(screen.getByText('2 of 3 roles open')).toBeInTheDocument()
    expect(screen.getByRole('link', { name: 'Music, Drummer' }))
      .toHaveAttribute('href', '/groups?category=Music&seekingRole=Drummer')
  })
})

describe('Group Search: error recovery (UX-03)', () => {
  it('runs the same search again after "Try again"', async () => {
    let calls = 0
    mockApi(() => (++calls === 1
      ? jsonResponse({ title: 'Service Unavailable', status: 503, code: 'SERVICE_UNAVAILABLE' }, 503, 'application/problem+json')
      : jsonResponse([ANKARA])))
    const user = userEvent.setup()
    renderApp('/groups?category=Music')

    expect(await screen.findByRole('alert')).toHaveTextContent('Service Unavailable')
    await user.click(screen.getByRole('button', { name: 'Try again' }))

    expect(await screen.findByRole('heading', { name: 'Ankara Indie Collective' })).toBeInTheDocument()
    expect(groupRequests()).toEqual(['/api/v1/groups?category=Music', '/api/v1/groups?category=Music'])
  })
})
