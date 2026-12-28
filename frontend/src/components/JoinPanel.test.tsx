import { screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import type { GroupListingResponse } from '../api/groups.ts'
import { joinRequest } from '../test/joinRequests.ts'
import { GROUP_ID, jsonResponse, problemResponse, renderApp, USER_ID } from '../test/renderApp.tsx'
import { signInForTest } from '../test/session.ts'

const OWNER_ID = '7c9e6679-7425-40de-944b-e07fc1f90ae7'
const ASK_URL = `/api/v1/groups/${GROUP_ID}/join-requests`

const GROUP: GroupListingResponse = {
  id: GROUP_ID,
  groupName: 'Garage Riffs',
  category: 'Music',
  creatorSkillRole: 'Guitarist',
  neededRoles: ['Drummer', 'Vocalist'],
  members: [{ userId: OWNER_ID, memberRole: 'OWNER', skillRole: 'Guitarist' }],
}

const fetchMock = vi.fn<typeof fetch>()
let sent: unknown[]
let askAnswer: () => Response

function open(group = GROUP) {
  renderApp({ pathname: `/groups/${GROUP_ID}`, state: { group, search: { category: 'Music' } } })
  return userEvent.setup()
}

const askCalls = () => fetchMock.mock.calls.filter(([url]) => url === ASK_URL)

beforeEach(() => {
  sent = []
  askAnswer = () => jsonResponse(joinRequest(), 201)
  fetchMock.mockReset()
  fetchMock.mockImplementation(async (url) => {
    if (url === '/api/v1/join-requests/sent') return jsonResponse(sent)
    if (url === ASK_URL) return askAnswer()
    if (url === '/api/v1/auth/refresh') return problemResponse(401, 'INVALID_REFRESH_TOKEN', 'Unauthorized')
    throw new Error(`unexpected request: ${String(url)}`)
  })
  vi.stubGlobal('fetch', fetchMock)
})

describe('Join panel on Group Detail (US-10)', () => {
  it('sends a request with the role and the message, and says that it is waiting', async () => {
    signInForTest()
    const user = open()

    await user.click(screen.getByRole('radio', { name: 'Drummer' }))
    await user.type(screen.getByLabelText(/Message to the owner/), ' I have my own kit. ')
    await user.click(screen.getByRole('button', { name: 'Ask to join' }))

    expect(await screen.findByText('Request sent')).toBeInTheDocument()
    expect(JSON.parse(String(askCalls()[0][1]?.body))).toEqual({ skillRole: 'Drummer', message: 'I have my own kit.' })
    expect(screen.getByRole('link', { name: 'Your requests' })).toHaveAttribute('href', '/requests')
    // Only the other role is left to ask for.
    expect(screen.queryByRole('radio')).not.toBeInTheDocument()
    expect(screen.getByText(/^Open role:/)).toHaveTextContent('Open role: Vocalist')
    expect(screen.getByLabelText(/Message to the owner/)).toHaveValue('')
  })

  it('asks for a role before it sends anything', async () => {
    signInForTest()
    const user = open()

    await user.click(screen.getByRole('button', { name: 'Ask to join' }))

    expect(screen.getByText('Choose the role you want.')).toBeInTheDocument()
    const roles = screen.getByRole('group', { name: 'Role you want' })
    expect(roles).toHaveFocus()
    expect(roles).toHaveAccessibleDescription('Choose the role you want.')
    expect(askCalls()).toHaveLength(0)
  })

  it('needs no choice when one role is open', async () => {
    signInForTest()
    const user = open({ ...GROUP, neededRoles: ['Vocalist'] })

    await user.click(screen.getByRole('button', { name: 'Ask to join' }))

    expect(await screen.findByText('Request sent')).toBeInTheDocument()
    expect(JSON.parse(String(askCalls()[0][1]?.body))).toEqual({ skillRole: 'Vocalist' })
    expect(screen.queryByRole('button', { name: 'Ask to join' })).not.toBeInTheDocument()
  })

  it('remembers a pending request from an earlier visit, but not an answered one', async () => {
    sent = [joinRequest(), joinRequest({ id: 'r2', skillRole: 'Vocalist', status: 'DENIED' })]
    signInForTest()
    open()

    expect(await screen.findByText('Request sent')).toBeInTheDocument()
    expect(screen.getByRole('status')).toHaveTextContent('You asked for the Drummer role.')
    expect(screen.getByRole('button', { name: 'Ask to join' })).toBeInTheDocument()
  })

  it('sends a user without a profile to Create profile', async () => {
    askAnswer = () => problemResponse(409, 'PROFILE_REQUIRED', 'Profile Required')
    signInForTest()
    const user = open({ ...GROUP, neededRoles: ['Drummer'] })

    await user.click(screen.getByRole('button', { name: 'Ask to join' }))

    expect(await screen.findByRole('link', { name: 'Create my profile' })).toHaveAttribute('href', '/profile/new')
  })

  it('takes a role out of the choice when it was filled meanwhile', async () => {
    askAnswer = () => problemResponse(409, 'ROLE_SLOT_FULL', 'Role Vacancy Full')
    signInForTest()
    const user = open()

    await user.click(screen.getByRole('radio', { name: 'Drummer' }))
    await user.click(screen.getByRole('button', { name: 'Ask to join' }))

    expect(await screen.findByRole('alert')).toHaveTextContent('Role Vacancy Full')
    expect(screen.queryByRole('radio', { name: 'Drummer' })).not.toBeInTheDocument()
  })

  it('sends a signed-out visitor to Login and back to this group', async () => {
    const user = open()

    await user.click(screen.getByRole('link', { name: 'Log in to ask' }))

    expect(screen.getByRole('heading', { level: 1, name: 'Log in' })).toBeInTheDocument()
    expect(fetchMock).not.toHaveBeenCalled()
  })

  it('signs the user out when the session has ended', async () => {
    askAnswer = () => problemResponse(401, 'INVALID_TOKEN', 'Unauthorized')
    signInForTest()
    const user = open({ ...GROUP, neededRoles: ['Drummer'] })

    await user.click(screen.getByRole('button', { name: 'Ask to join' }))

    expect(await screen.findByRole('link', { name: 'Log in to ask' })).toBeInTheDocument()
  })

  it('offers no request to a member or when every role is filled', () => {
    signInForTest()
    open({ ...GROUP, members: [...GROUP.members, { userId: USER_ID, memberRole: 'MEMBER', skillRole: 'Drummer' }] })
    expect(screen.getByRole('heading', { name: 'You are in this group' })).toBeInTheDocument()
    expect(screen.queryByRole('button', { name: 'Ask to join' })).not.toBeInTheDocument()
  })

  it('says so when no role is open', () => {
    open({ ...GROUP, neededRoles: [] })
    expect(screen.getByRole('heading', { name: 'All roles are filled' })).toBeInTheDocument()
  })
})
