import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter } from 'react-router'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import App from '../App.tsx'
import { AuthProvider } from '../auth/AuthProvider.tsx'
import { GROUP_ID, jsonResponse, renderApp, USER_ID } from '../test/renderApp.tsx'
import { signInForTest, takeTestSession } from '../test/session.ts'

const MEMBER_ID = '7c9e6679-7425-40de-944b-e07fc1f90ae7'
const MEMBERS_URL = `/api/v1/groups/${GROUP_ID}/members`

const GROUP = {
  id: GROUP_ID,
  groupName: 'Ankara Indie Collective',
  category: 'Music',
  creatorSkillRole: 'Guitarist',
  neededRoles: ['Drummer', 'Vocalist'],
  members: [{ userId: USER_ID, memberRole: 'OWNER', skillRole: 'Guitarist' }],
}

const UPDATED = {
  ...GROUP,
  neededRoles: ['Vocalist'],
  members: [...GROUP.members, { userId: MEMBER_ID, memberRole: 'MEMBER', skillRole: 'Drummer' }],
}

const fetchMock = vi.fn<typeof fetch>()

function answer(response: () => Response) {
  fetchMock.mockImplementation(async (url) => {
    if (url === MEMBERS_URL) return response()
    if (url === '/api/v1/auth/refresh') return jsonResponse({ title: 'Unauthorized', status: 401, code: 'INVALID_REFRESH_TOKEN' }, 401, 'application/problem+json')
    throw new Error(`unexpected request: ${String(url)}`)
  })
}

function problem(status: number, code: string, title: string, detail: string) {
  return () => jsonResponse({ title, status, code, detail }, status, 'application/problem+json')
}

function signIn() {
  signInForTest()
}

/** Opens Screen 05 the way Create Group's "Assign members" link does: with the group in router state. */
function openWithGroup() {
  signIn()
  render(
    <MemoryRouter initialEntries={[{ pathname: `/groups/${GROUP_ID}/members/new`, state: { group: GROUP } }]}>
      <AuthProvider initialSession={takeTestSession()}>
        <App />
      </AuthProvider>
    </MemoryRouter>,
  )
  return userEvent.setup()
}

const submit = (user: ReturnType<typeof userEvent.setup>) =>
  user.click(screen.getByRole('button', { name: 'Assign member' }))

beforeEach(() => {
  fetchMock.mockReset()
  vi.stubGlobal('fetch', fetchMock)
  sessionStorage.clear()
})

describe('Member Assignment', () => {
  it('sends a signed-out visitor to the Login page instead of showing the form', () => {
    renderApp(`/groups/${GROUP_ID}/members/new`)

    expect(screen.getByRole('heading', { level: 1, name: 'Log in' })).toBeInTheDocument()
    expect(screen.queryByRole('button', { name: 'Assign member' })).not.toBeInTheDocument()
  })

  it('lists the open roles of the group', () => {
    openWithGroup()

    expect(screen.getByText(/Ankara Indie Collective/)).toBeInTheDocument()
    expect(screen.getByRole('radio', { name: /Drummer/ })).toBeEnabled()
    expect(screen.getByRole('radio', { name: /Vocalist/ })).toBeEnabled()
  })

  it('checks the user ID and role before sending anything', async () => {
    const user = openWithGroup()

    await submit(user)
    expect(screen.getByText("Enter the hobbyist's user ID.")).toBeInTheDocument()
    expect(screen.getByText('Choose the role to fill.')).toBeInTheDocument()

    await user.type(screen.getByLabelText(/Hobbyist user ID/), 'not-a-uuid')
    await submit(user)
    expect(screen.getByText('The user ID must be a UUID.')).toBeInTheDocument()
    expect(screen.getByLabelText(/Hobbyist user ID/)).toHaveFocus()
    expect(fetchMock).not.toHaveBeenCalled()
  })

  it('moves focus to the roles and reads out their message when only the role is missing', async () => {
    const user = openWithGroup()
    const roles = screen.getByRole('group', { name: /Role to fill/ })
    expect(roles).toHaveAccessibleDescription(/Only roles from this group/)

    await user.type(screen.getByLabelText(/Hobbyist user ID/), MEMBER_ID)
    await submit(user)

    expect(roles).toHaveFocus()
    expect(roles).toHaveAccessibleDescription('Choose the role to fill.')
  })

  it('sends addGroupMember with the token and marks the role filled on 200', async () => {
    answer(() => jsonResponse(UPDATED))
    const user = openWithGroup()

    await user.type(screen.getByLabelText(/Hobbyist user ID/), MEMBER_ID)
    await user.click(screen.getByRole('radio', { name: /Drummer/ }))
    await submit(user)

    expect(await screen.findByText('Member assigned')).toBeInTheDocument()
    const [, init] = fetchMock.mock.calls[0]
    expect(init?.method).toBe('POST')
    expect((init?.headers as Record<string, string>).Authorization).toBe('Bearer dev-token')
    expect(JSON.parse(String(init?.body))).toEqual({ userId: MEMBER_ID, skillRole: 'Drummer' })
    expect(screen.getByRole('radio', { name: /Drummer/ })).toBeDisabled()
    expect(screen.getByText('Just filled')).toBeInTheDocument()
    expect(screen.getByLabelText(/Hobbyist user ID/)).toHaveValue('')
  })

  it('shows 409 ROLE_SLOT_FULL at the top and marks the stale role filled', async () => {
    answer(problem(409, 'ROLE_SLOT_FULL', 'Role Vacancy Full', 'The Drummer vacancy has already been filled.'))
    const user = openWithGroup()

    await user.type(screen.getByLabelText(/Hobbyist user ID/), MEMBER_ID)
    await user.click(screen.getByRole('radio', { name: /Drummer/ }))
    await submit(user)

    const alert = await screen.findByRole('alert')
    expect(alert).toHaveTextContent('Role Vacancy Full')
    expect(alert).toHaveTextContent('409 · ROLE_SLOT_FULL')
    expect(screen.getByRole('radio', { name: /Drummer/ })).toBeDisabled()
  })

  it.each([
    [403, 'FORBIDDEN', 'Forbidden', 'Only the Project Owner of this group can add members.'],
    [404, 'NOT_FOUND', 'Not Found', 'User 7c9e6679 does not exist.'],
    [409, 'ALREADY_MEMBER', 'Already a Member', 'This user is already a member of the group.'],
  ])('shows the %i %s problem from the API', async (status, code, title, detail) => {
    answer(problem(status, code, title, detail))
    const user = openWithGroup()

    await user.type(screen.getByLabelText(/Hobbyist user ID/), MEMBER_ID)
    await user.click(screen.getByRole('radio', { name: /Vocalist/ }))
    await submit(user)

    const alert = await screen.findByRole('alert')
    expect(alert).toHaveTextContent(title)
    expect(alert).toHaveTextContent(detail)
    expect(alert).toHaveTextContent(`${status} · ${code}`)
    expect(screen.getByRole('radio', { name: /Vocalist/ })).toBeEnabled()
  })

  it('sends the user to the Login page on 401', async () => {
    answer(problem(401, 'INVALID_TOKEN', 'Unauthorized', 'The token is invalid.'))
    const user = openWithGroup()

    await user.type(screen.getByLabelText(/Hobbyist user ID/), MEMBER_ID)
    await user.click(screen.getByRole('radio', { name: /Drummer/ }))
    await submit(user)

    expect(await screen.findByRole('heading', { level: 1, name: 'Log in' })).toBeInTheDocument()
  })

  it('takes the role as text when opened without the group', async () => {
    answer(() => jsonResponse(UPDATED))
    signIn()
    const user = userEvent.setup()
    renderApp(`/groups/${GROUP_ID}/members/new`)

    await user.type(screen.getByLabelText(/Hobbyist user ID/), MEMBER_ID)
    await user.type(screen.getByLabelText(/Role to fill/), ' Drummer ')
    await submit(user)

    expect(await screen.findByText('Member assigned')).toBeInTheDocument()
    expect(JSON.parse(String(fetchMock.mock.calls[0][1]?.body))).toEqual({ userId: MEMBER_ID, skillRole: 'Drummer' })
  })
})

describe('Member Assignment: way back (UX-03)', () => {
  it('goes back to the group page with the members just added', async () => {
    answer(() => jsonResponse(UPDATED))
    const user = openWithGroup()
    await user.type(screen.getByLabelText(/Hobbyist user ID/), MEMBER_ID)
    await user.click(screen.getByLabelText(/Drummer/))
    await submit(user)
    await screen.findByText('Member assigned')

    await user.click(screen.getByRole('link', { name: 'Back to the group' }))

    expect(screen.getByRole('heading', { level: 1, name: 'Ankara Indie Collective' })).toBeInTheDocument()
    expect(screen.getByText('1 of 3 roles open')).toBeInTheDocument()
  })
})
