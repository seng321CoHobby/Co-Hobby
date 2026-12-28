import { screen, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import type { GroupDetailState, GroupListingResponse } from '../api/groups.ts'
import { GROUP_ID, jsonResponse, renderApp, USER_ID } from '../test/renderApp.tsx'
import { signInForTest } from '../test/session.ts'

const OWNER_ID = '7c9e6679-7425-40de-944b-e07fc1f90ae7'
const MEMBER_ID = '9b2f3a1c-0d4e-4f5a-8b6c-7d8e9f0a1b2c'

const GROUP: GroupListingResponse = {
  id: GROUP_ID,
  groupName: 'Kadikoy Garage Band',
  description: 'Garage rock covers and originals.',
  category: 'Music',
  creatorSkillRole: 'Bassist',
  neededRoles: ['Drummer', 'Vocalist'],
  members: [
    { userId: OWNER_ID, memberRole: 'OWNER', skillRole: 'Bassist' },
    { userId: MEMBER_ID, memberRole: 'MEMBER', skillRole: 'Guitarist' },
  ],
}

function signIn(userId: string) {
  signInForTest(userId)
}

function openDetail(group: GroupListingResponse = GROUP) {
  const state: GroupDetailState = { group, search: { category: 'Music', seekingRole: 'Drummer' } }
  renderApp({ pathname: `/groups/${group.id}`, state })
}

beforeEach(() => vi.stubGlobal('fetch', vi.fn(async () => jsonResponse([]))))

afterEach(() => sessionStorage.clear())

describe('Group Detail', () => {
  it('lists the filled roles with their members and the open roles', () => {
    openDetail()

    expect(screen.getByRole('heading', { level: 1, name: 'Kadikoy Garage Band' })).toBeInTheDocument()
    expect(screen.getByText('Garage rock covers and originals.')).toBeInTheDocument()
    expect(screen.getByText('2 of 4 roles open')).toBeInTheDocument()

    const rows = within(screen.getByRole('table')).getAllByRole('row').slice(1)
    expect(rows.map((row) => row.textContent)).toEqual([
      "BassistCreator's roleFilledOWNERuser 7c9e6679…",
      'GuitaristNeeded roleFilledMEMBERuser 9b2f3a1c…',
      'DrummerNeeded roleOpenNo member yet',
      'VocalistNeeded roleOpenNo member yet',
    ])
  })

  it('offers a hobbyist to ask for an open role', () => {
    signIn(USER_ID)
    openDetail()

    expect(screen.getByRole('heading', { name: 'Ask to join' })).toBeInTheDocument()
    expect(screen.getByRole('radio', { name: 'Drummer' })).toBeInTheDocument()
    expect(screen.getByRole('radio', { name: 'Vocalist' })).toBeInTheDocument()
    expect(screen.queryByText('Manage this group')).not.toBeInTheDocument()
  })

  it('brings a signed-out visitor back to the group after logging in, ready to ask for a role', async () => {
    vi.stubGlobal('fetch', vi.fn(async (url: string) => jsonResponse(url.endsWith('/auth/login')
      ? { accessToken: 'access-1', tokenType: 'Bearer', userId: USER_ID, expiresAt: '2099-01-01T00:00:00Z' }
      : [])))
    const user = userEvent.setup()
    openDetail()
    expect(screen.queryByRole('button', { name: 'Ask to join' })).not.toBeInTheDocument()

    await user.click(screen.getByRole('link', { name: 'Log in to ask' }))
    await user.type(screen.getByLabelText('Email'), 'ada@example.com')
    await user.type(screen.getByLabelText('Password'), 'correct horse')
    await user.click(screen.getByRole('button', { name: 'Log in' }))

    expect(await screen.findByRole('heading', { level: 1, name: 'Kadikoy Garage Band' })).toBeInTheDocument()
    expect(screen.getByRole('button', { name: 'Ask to join' })).toBeInTheDocument()
  })

  it('shows the owner actions only to the OWNER', () => {
    signIn(OWNER_ID)
    openDetail()

    expect(screen.getByRole('heading', { name: 'Manage this group' })).toBeInTheDocument()
    expect(screen.getByRole('link', { name: 'Assign a member to an open role' }))
      .toHaveAttribute('href', `/groups/${GROUP_ID}/members/new`)
    expect(screen.getByRole('link', { name: 'Start the group project' }))
      .toHaveAttribute('href', `/groups/${GROUP_ID}/project`)
    expect(screen.queryByRole('heading', { name: 'Ask to join' })).not.toBeInTheDocument()
  })

  it('links the breadcrumb back to the search', () => {
    openDetail()

    const crumb = screen.getByRole('navigation', { name: 'Breadcrumb' })
    expect(within(crumb).getByRole('link', { name: 'Find groups' })).toHaveAttribute('href', '/groups')
    expect(within(crumb).getByRole('link', { name: 'Music, Drummer' }))
      .toHaveAttribute('href', '/groups?category=Music&seekingRole=Drummer')
  })

  it('sends the user to the search when opened without a listing', () => {
    renderApp(`/groups/${GROUP_ID}`)

    const main = screen.getByRole('main')
    expect(within(main).getByText('Open this group from the search')).toBeInTheDocument()
    expect(within(main).getByRole('link', { name: 'Find groups' })).toHaveAttribute('href', '/groups')
  })
})
