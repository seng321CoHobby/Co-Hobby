import { act, screen, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import { GROUP_ID, jsonResponse, renderApp, USER_ID } from '../test/renderApp.tsx'
import { signInForTest } from '../test/session.ts'

const TAGS = [
  { category: 'Music', roles: ['Guitarist', 'Drummer', 'Vocalist', 'Bassist'] },
  { category: 'Short Film', roles: ['Director', 'Editor'] },
]

const CREATED = {
  id: GROUP_ID,
  groupName: 'Ankara Indie Collective',
  category: 'Music',
  creatorSkillRole: 'Guitarist',
  neededRoles: ['Drummer', 'Vocalist'],
  members: [{ userId: USER_ID, memberRole: 'OWNER', skillRole: 'Guitarist' }],
}

const fetchMock = vi.fn<typeof fetch>()

/** Answers getTags with TAGS and createGroup with the given response. */
function mockApi(createGroup?: () => Response) {
  fetchMock.mockImplementation(async (url) => {
    if (url === '/api/v1/tags') return jsonResponse(TAGS)
    if (url === '/api/v1/groups' && createGroup) return createGroup()
    if (url === '/api/v1/auth/refresh') return jsonResponse({ title: 'Unauthorized', status: 401, code: 'INVALID_REFRESH_TOKEN' }, 401, 'application/problem+json')
    throw new Error(`unexpected request: ${String(url)}`)
  })
}

function problem(status: number, code: string, detail: string, title = 'Invalid Request') {
  return () => jsonResponse({ title, status, code, detail }, status, 'application/problem+json')
}

function groupRequests() {
  return fetchMock.mock.calls.filter(([url]) => url === '/api/v1/groups')
}

async function openSignedIn() {
  signInForTest()
  const user = userEvent.setup()
  renderApp('/groups/new')
  await screen.findByRole('option', { name: 'Music' })
  return user
}

async function fillRequired(user: ReturnType<typeof userEvent.setup>) {
  await user.type(screen.getByLabelText(/Group name/), 'Ankara Indie Collective')
  await user.selectOptions(screen.getByLabelText(/Category/), 'Music')
  await user.selectOptions(screen.getByLabelText(/Your skill role/), 'Guitarist')
  await user.click(screen.getByRole('button', { name: 'Add Drummer' }))
  await user.click(screen.getByRole('button', { name: 'Add Vocalist' }))
}

const submit = (user: ReturnType<typeof userEvent.setup>) =>
  user.click(screen.getByRole('button', { name: 'Create group' }))

const neededRoles = () => within(screen.getByRole('list', { name: 'Needed roles' }))

beforeEach(() => {
  fetchMock.mockReset()
  vi.stubGlobal('fetch', fetchMock)
  sessionStorage.clear()
})

describe('Create Group', () => {
  it('sends a signed-out visitor to the Login page instead of showing the form', () => {
    renderApp('/groups/new')

    expect(screen.getByRole('heading', { level: 1, name: 'Log in' })).toBeInTheDocument()
    expect(screen.queryByRole('button', { name: 'Create group' })).not.toBeInTheDocument()
    expect(fetchMock).not.toHaveBeenCalled()
  })

  it('offers the roles of the category except the creator role', async () => {
    mockApi()
    const user = await openSignedIn()
    expect(screen.getByLabelText(/Your skill role/)).toBeDisabled()

    await user.selectOptions(screen.getByLabelText(/Category/), 'Music')
    await user.selectOptions(screen.getByLabelText(/Your skill role/), 'Guitarist')

    expect(screen.getByText('You fill this role as OWNER.')).toBeInTheDocument()
    expect(screen.queryByRole('button', { name: 'Add Guitarist' })).not.toBeInTheDocument()
    expect(screen.getByRole('button', { name: 'Add Drummer' })).toBeInTheDocument()
    expect(screen.getByRole('button', { name: 'Add Bassist' })).toBeInTheDocument()
  })

  it('adds and removes needed roles as chips', async () => {
    mockApi()
    const user = await openSignedIn()
    await fillRequired(user)

    expect(neededRoles().getAllByRole('listitem').map((chip) => chip.textContent)).toEqual(['Drummer✕', 'Vocalist✕'])
    expect(screen.queryByRole('button', { name: 'Add Drummer' })).not.toBeInTheDocument()

    await user.click(screen.getByRole('button', { name: 'Remove Drummer' }))
    expect(neededRoles().getAllByRole('listitem')).toHaveLength(1)
    expect(screen.getByRole('button', { name: 'Add Drummer' })).toBeInTheDocument()
  })

  it('drops a needed role when the creator picks it as their own role', async () => {
    mockApi()
    const user = await openSignedIn()
    await fillRequired(user)

    await user.selectOptions(screen.getByLabelText(/Your skill role/), 'Drummer')

    expect(neededRoles().getAllByRole('listitem').map((chip) => chip.textContent)).toEqual(['Vocalist✕'])
  })

  it('clears role choices when the category changes', async () => {
    mockApi()
    const user = await openSignedIn()
    await fillRequired(user)

    await user.selectOptions(screen.getByLabelText(/Category/), 'Short Film')

    expect(screen.getByLabelText(/Your skill role/)).toHaveValue('')
    expect(screen.getByText('No roles added')).toBeInTheDocument()
    expect(screen.queryByRole('list', { name: 'Needed roles' })).not.toBeInTheDocument()
    expect(screen.getByRole('button', { name: 'Add Editor' })).toBeInTheDocument()
  })

  it('shows field messages and sends nothing when required fields are missing', async () => {
    mockApi()
    const user = await openSignedIn()

    await submit(user)

    expect(screen.getByText('Enter a group name.')).toBeInTheDocument()
    expect(screen.getByText('Choose a category.')).toBeInTheDocument()
    expect(screen.getByText('Choose the role you fill.')).toBeInTheDocument()
    expect(screen.getByText('Add at least one role you are looking for.')).toBeInTheDocument()
    expect(screen.getByLabelText(/Group name/)).toHaveAttribute('aria-invalid', 'true')
    expect(screen.getByLabelText(/Group name/)).toHaveFocus()
    expect(groupRequests()).toHaveLength(0)
  })

  it('needs at least one needed role', async () => {
    mockApi()
    const user = await openSignedIn()
    await user.type(screen.getByLabelText(/Group name/), 'Band')
    await user.selectOptions(screen.getByLabelText(/Category/), 'Music')
    await user.selectOptions(screen.getByLabelText(/Your skill role/), 'Guitarist')

    await submit(user)

    expect(screen.getByText('Add at least one role you are looking for.')).toBeInTheDocument()
    expect(screen.getByRole('group', { name: 'Needed roles' })).toHaveFocus()
    expect(groupRequests()).toHaveLength(0)

    await user.click(screen.getByRole('button', { name: 'Add Drummer' }))
    expect(screen.queryByText('Add at least one role you are looking for.')).not.toBeInTheDocument()
  })

  it('creates the group with the Bearer token and shows the OWNER result', async () => {
    mockApi(() => jsonResponse(CREATED, 201))
    const user = await openSignedIn()
    await fillRequired(user)
    await user.type(screen.getByLabelText(/Description/), '  Weekend jams.  ')

    expect(within(screen.getByRole('region', { name: 'Group preview' })).getByText('Guitarist (owner)'))
      .toBeInTheDocument()
    await submit(user)

    expect(await screen.findByText('Group created')).toBeInTheDocument()
    expect(screen.getByRole('status')).toHaveTextContent('You are the OWNER (Guitarist)')
    expect(screen.getByRole('link', { name: 'Go to the group' })).toHaveAttribute('href', `/groups/${GROUP_ID}`)
    expect(screen.getByText('Vocalist')).toBeInTheDocument()

    const [, init] = groupRequests()[0]
    expect(init?.method).toBe('POST')
    expect((init?.headers as Record<string, string>).Authorization).toBe('Bearer dev-token')
    expect(JSON.parse(String(init?.body))).toEqual({
      groupName: 'Ankara Indie Collective',
      description: 'Weekend jams.',
      category: 'Music',
      creatorSkillRole: 'Guitarist',
      neededRoles: ['Drummer', 'Vocalist'],
    })
  })

  it('leaves out an empty description', async () => {
    mockApi(() => jsonResponse(CREATED, 201))
    const user = await openSignedIn()
    await fillRequired(user)

    await submit(user)
    await screen.findByText('Group created')

    const [, init] = groupRequests()[0]
    expect(JSON.parse(String(init?.body))).not.toHaveProperty('description')
  })

  it('shows a 400 Problem and puts its message next to the field', async () => {
    mockApi(problem(400, 'INVALID_INPUT', 'neededRoles: Editor is not a role of the category Music.'))
    const user = await openSignedIn()
    await fillRequired(user)

    await submit(user)

    const alert = await screen.findByRole('alert')
    expect(alert).toHaveTextContent('Invalid Request')
    expect(alert).toHaveTextContent('400 · INVALID_INPUT')
    expect(screen.getAllByText('neededRoles: Editor is not a role of the category Music.')).toHaveLength(2)
    expect(screen.getByRole('button', { name: 'Create group' })).toBeEnabled()
  })

  it('sends the user to the Login page when the token is rejected with 401', async () => {
    mockApi(problem(401, 'INVALID_TOKEN', 'The Bearer token is invalid or has expired.', 'Unauthorized'))
    const user = await openSignedIn()
    await fillRequired(user)

    await submit(user)

    expect(await screen.findByRole('heading', { level: 1, name: 'Log in' })).toBeInTheDocument()
    expect(screen.queryByRole('button', { name: 'Create group' })).not.toBeInTheDocument()
  })

  it('keeps the form and shows the error when the session cannot be renewed because the server is down', async () => {
    localStorage.setItem('cohobby.signed-in', '1')
    fetchMock.mockImplementation(async (url) => {
      if (url === '/api/v1/tags') return jsonResponse(TAGS)
      if (url === '/api/v1/groups') return problem(401, 'INVALID_TOKEN', 'The Bearer token has expired.', 'Unauthorized')()
      if (url === '/api/v1/auth/refresh') return problem(503, 'API_UNAVAILABLE', 'The API did not answer.', 'Cannot reach the server')()
      throw new Error(`unexpected request: ${String(url)}`)
    })
    const user = await openSignedIn()
    await fillRequired(user)

    await submit(user)

    expect(await screen.findByRole('alert')).toHaveTextContent('Cannot reach the server')
    expect(screen.queryByRole('heading', { name: 'Log in' })).not.toBeInTheDocument()
    expect(screen.getByLabelText(/Group name/)).toHaveValue('Ankara Indie Collective')
    expect(localStorage.getItem('cohobby.signed-in')).toBe('1')
    expect(screen.getByRole('button', { name: 'Create group' })).toBeEnabled()
  })

  it('leaves the next login alone when a refresh of the old session answers late', async () => {
    const NEXT = '9c0d1e2f-3a4b-4c5d-8e6f-7a8b9c0d1e2f'
    let answerRefresh: (response: Response) => void = () => {}
    fetchMock.mockImplementation(async (url) => {
      if (url === '/api/v1/tags') return jsonResponse(TAGS)
      if (url === '/api/v1/groups') return problem(401, 'INVALID_TOKEN', 'The Bearer token has expired.', 'Unauthorized')()
      if (url === '/api/v1/auth/refresh') return new Promise<Response>((resolve) => { answerRefresh = resolve })
      if (url === '/api/v1/auth/logout') return new Response(null, { status: 204 })
      if (url === '/api/v1/auth/login') {
        return jsonResponse({ accessToken: 'next-token', tokenType: 'Bearer', userId: NEXT, expiresAt: '2099-01-01T00:00:00Z' })
      }
      return jsonResponse([])
    })
    const user = await openSignedIn()
    await fillRequired(user)
    await submit(user)
    await user.click(screen.getByRole('button', { name: 'Log out' }))
    await user.click(await screen.findByRole('link', { name: 'Log in' }))
    await user.type(screen.getByLabelText('Email'), 'sam@example.com')
    await user.type(screen.getByLabelText('Password'), 'correct horse')
    await user.click(screen.getByRole('button', { name: 'Log in' }))
    await screen.findByText(`user ${NEXT.slice(0, 8)}…`)

    await act(async () => answerRefresh(problem(401, 'INVALID_REFRESH_TOKEN', 'Already used.', 'Unauthorized')()))

    expect(screen.getByText(`user ${NEXT.slice(0, 8)}…`)).toBeInTheDocument()
    expect(groupRequests()).toHaveLength(1)
  })

  it('does not save the group under another account that signed in in another tab', async () => {
    const OTHER = '9c0d1e2f-3a4b-4c5d-8e6f-7a8b9c0d1e2f'
    fetchMock.mockImplementation(async (url) => {
      if (url === '/api/v1/tags') return jsonResponse(TAGS)
      if (url === '/api/v1/groups') return problem(401, 'INVALID_TOKEN', 'The Bearer token has expired.', 'Unauthorized')()
      if (url === '/api/v1/auth/refresh') {
        return jsonResponse({ accessToken: 'sam-token', tokenType: 'Bearer', userId: OTHER, expiresAt: '2099-01-01T00:00:00Z' })
      }
      throw new Error(`unexpected request: ${String(url)}`)
    })
    const user = await openSignedIn()
    await fillRequired(user)

    await submit(user)

    expect(await screen.findByRole('alert')).toHaveTextContent('Your account changed')
    // The request was not repeated with the other account's token.
    expect(groupRequests()).toHaveLength(1)
    expect(screen.getByLabelText(/Group name/)).toHaveValue('Ankara Indie Collective')
    expect(screen.getByRole('alert')).toHaveTextContent('Reload the page')
    expect(screen.getByText(`user ${USER_ID.slice(0, 8)}…`)).toBeInTheDocument()
  })

  it('shows an error when the tags cannot be loaded', async () => {
    fetchMock.mockImplementation(async () =>
      problem(503, 'API_UNAVAILABLE', 'The API did not answer.', 'Cannot reach the server')())
    signInForTest()

    renderApp('/groups/new')

    expect(await screen.findByRole('alert')).toHaveTextContent('Cannot reach the server')
    expect(screen.getByLabelText(/Category/)).toBeDisabled()
  })

  it('loads the tags again after "Try again"', async () => {
    fetchMock.mockImplementationOnce(async () =>
      problem(503, 'API_UNAVAILABLE', 'The API did not answer.', 'Cannot reach the server')())
    signInForTest()
    const user = userEvent.setup()
    renderApp('/groups/new')
    await screen.findByRole('alert')
    mockApi()

    await user.click(screen.getByRole('button', { name: 'Try again' }))

    expect(await screen.findByRole('option', { name: 'Music' })).toBeInTheDocument()
    expect(screen.queryByRole('alert')).not.toBeInTheDocument()
    expect(screen.getByLabelText(/Category/)).toBeEnabled()
  })
})

describe('Create Group: keyboard (UX-03)', () => {
  it('keeps focus next to the role buttons, which disappear when they are pressed', async () => {
    mockApi()
    const user = await openSignedIn()
    await fillRequired(user)
    expect(screen.getByRole('group', { name: 'Music roles' })).toHaveFocus()

    await user.tab()
    expect(screen.getByRole('button', { name: 'Add Bassist' })).toHaveFocus()

    await user.click(screen.getByRole('button', { name: 'Remove Drummer' }))
    expect(screen.getByRole('list', { name: 'Needed roles' })).toHaveFocus()
  })
})

describe('Create Group: next steps (UX-03)', () => {
  it('opens the new group\'s page from "Go to the group" without a search first', async () => {
    mockApi(() => jsonResponse(CREATED, 201))
    const user = await openSignedIn()
    await fillRequired(user)
    await submit(user)

    await user.click(await screen.findByRole('link', { name: 'Go to the group' }))

    expect(screen.getByRole('heading', { level: 1, name: 'Ankara Indie Collective' })).toBeInTheDocument()
    expect(screen.queryByText('Open this group from the search')).not.toBeInTheDocument()
    expect(screen.getByText('Manage this group')).toBeInTheDocument()
  })
})
