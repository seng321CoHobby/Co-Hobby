import { screen, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import { GROUP_ID, jsonResponse, PROJECT_ID, renderApp } from '../test/renderApp.tsx'
import { signInForTest } from '../test/session.ts'

const SHARED = [
  {
    id: PROJECT_ID,
    groupId: GROUP_ID,
    title: 'First EP Recording',
    description: 'Four-track indie EP recorded over two weeks.',
    progressStage: 'COMPLETED',
    isShared: true,
  },
  {
    id: '1a2b3c4d-5e6f-4a7b-8c9d-0e1f2a3b4c5d',
    groupId: GROUP_ID,
    title: 'Son Vapur',
    progressStage: 'COMPLETED',
    isShared: true,
  },
]

const fetchMock = vi.fn<typeof fetch>()

function answerFeed(response: () => Response) {
  fetchMock.mockImplementation(async (url) => {
    if (url === '/api/v1/feed/projects') return response()
    throw new Error(`unexpected request: ${String(url)}`)
  })
}

beforeEach(() => {
  fetchMock.mockReset()
  vi.stubGlobal('fetch', fetchMock)
  sessionStorage.clear()
})

describe('Feed: public shared projects (US-07)', () => {
  it('lists the shared projects without a token', async () => {
    answerFeed(() => jsonResponse(SHARED))
    renderApp('/')

    const table = await screen.findByRole('table')
    const rows = within(table).getAllByRole('row').slice(1)
    expect(rows).toHaveLength(2)
    expect(rows[0]).toHaveTextContent('First EP Recording')
    expect(rows[0]).toHaveTextContent('Four-track indie EP recorded over two weeks.')
    expect(rows[0]).toHaveTextContent('COMPLETED')
    expect(rows[1]).toHaveTextContent('Son Vapur')

    const [, init] = fetchMock.mock.calls[0]
    expect(init?.method).toBe('GET')
    expect(new Headers(init?.headers).has('Authorization')).toBe(false)
  })

  it('does not send the token even when the user is signed in', async () => {
    signInForTest(PROJECT_ID)
    answerFeed(() => jsonResponse([]))
    renderApp('/')

    await screen.findByText('No shared projects yet')
    expect(new Headers(fetchMock.mock.calls[0][1]?.headers).has('Authorization')).toBe(false)
  })

  it('shows the empty state for an empty array', async () => {
    answerFeed(() => jsonResponse([]))
    renderApp('/')

    expect(await screen.findByText('No shared projects yet')).toBeInTheDocument()
    expect(screen.getByText('Completed projects appear here once their owners share them.')).toBeInTheDocument()
    expect(screen.queryByRole('table')).not.toBeInTheDocument()
  })

  it('shows the 400 problem as an error message', async () => {
    answerFeed(() => jsonResponse(
      { title: 'Invalid Request', status: 400, code: 'INVALID_INPUT', detail: 'The feed takes no query parameters.' },
      400, 'application/problem+json'))
    renderApp('/')

    const alert = await screen.findByRole('alert')
    expect(alert).toHaveTextContent('The feed takes no query parameters.')
    expect(alert).toHaveTextContent('400 · INVALID_INPUT')
  })

  it('links to group search and profile creation', async () => {
    answerFeed(() => jsonResponse([]))
    renderApp('/')

    const main = within(screen.getByRole('main'))
    expect(main.getByRole('link', { name: 'Find groups' })).toHaveAttribute('href', '/groups')
    expect(main.getByRole('link', { name: 'Create my profile' })).toHaveAttribute('href', '/profile/new')
    await screen.findByText('No shared projects yet')
  })
})

describe('Feed: table on phones (UX-03)', () => {
  it('writes out the table roles, which the phone layout would otherwise drop in some browsers', async () => {
    answerFeed(() => jsonResponse(SHARED))
    renderApp('/')

    const table = await screen.findByRole('table')
    expect(table).toHaveAttribute('role', 'table')
    for (const row of within(table).getAllByRole('row')) {
      expect(row).toHaveAttribute('role', 'row')
      for (const cell of row.children) {
        expect(cell.getAttribute('role')).toMatch(/^(columnheader|cell)$/)
      }
    }
  })
})

describe('Feed: error recovery (UX-03)', () => {
  it('loads the feed again after "Try again"', async () => {
    const user = userEvent.setup()
    let calls = 0
    answerFeed(() => (++calls === 1
      ? jsonResponse({ title: 'Service Unavailable', status: 503, code: 'SERVICE_UNAVAILABLE' }, 503, 'application/problem+json')
      : jsonResponse(SHARED)))
    renderApp('/')

    expect(await screen.findByRole('alert')).toHaveTextContent('Service Unavailable')
    await user.click(screen.getByRole('button', { name: 'Try again' }))

    expect(await screen.findByText('First EP Recording')).toBeInTheDocument()
    expect(screen.queryByRole('alert')).not.toBeInTheDocument()
    expect(fetchMock).toHaveBeenCalledTimes(2)
  })
})
