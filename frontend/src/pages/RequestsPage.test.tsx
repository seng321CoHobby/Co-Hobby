import { render, screen, waitFor, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter } from 'react-router'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import type { JoinRequest } from '../api/joinRequests.ts'
import App from '../App.tsx'
import { AuthProvider } from '../auth/AuthProvider.tsx'
import NewRequestsProvider from '../joinRequests/NewRequestsProvider.tsx'
import { joinRequest } from '../test/joinRequests.ts'
import { jsonResponse, problemResponse, renderApp } from '../test/renderApp.tsx'
import { signInForTest, takeTestSession } from '../test/session.ts'

const BORA = joinRequest({
  message: 'I have my own kit.',
  requester: { ...joinRequest().requester, bio: 'Rock and funk.', mediaUrls: ['https://example.com/solo'] },
})

/** A small stand-in for the API that keeps the requests. */
let received: JoinRequest[]
let sent: JoinRequest[]
let answerWith: (() => Response) | null
let listWith: (() => Response) | null
const fetchMock = vi.fn<typeof fetch>()

const paths = () => fetchMock.mock.calls.map(([url]) => String(url).replace('/api/v1', ''))

/** The app as main.tsx builds it, with the number in the top bar. */
function openRequests() {
  signInForTest()
  render(
    <MemoryRouter initialEntries={['/requests']}>
      <AuthProvider initialSession={takeTestSession()}>
        <NewRequestsProvider><App /></NewRequestsProvider>
      </AuthProvider>
    </MemoryRouter>,
  )
  return userEvent.setup()
}

const tab = () => within(screen.getByRole('navigation', { name: 'Main' })).getByRole('link', { name: /Requests/ })

beforeEach(() => {
  received = [BORA]
  sent = []
  answerWith = null
  listWith = null
  fetchMock.mockReset()
  fetchMock.mockImplementation(async (url) => {
    const path = String(url).replace('/api/v1/join-requests/', '')
    if (path === 'received') return listWith ? listWith() : jsonResponse(received)
    if (path === 'sent') return jsonResponse(sent)
    if (path === 'summary') {
      return jsonResponse({ pendingReceived: received.length, unreadAnswers: sent.filter((r) => r.unread).length })
    }
    if (path === 'sent/read') {
      sent = sent.map((request) => ({ ...request, unread: false }))
      return new Response(null, { status: 204 })
    }
    if (path === `${BORA.id}/approve` || path === `${BORA.id}/deny`) {
      if (answerWith) return answerWith()
      received = []
      return jsonResponse({ ...BORA, status: path.endsWith('approve') ? 'APPROVED' : 'DENIED' })
    }
    if (String(url) === '/api/v1/auth/refresh') return problemResponse(401, 'INVALID_REFRESH_TOKEN', 'Unauthorized')
    throw new Error(`unexpected request: ${String(url)}`)
  })
  vi.stubGlobal('fetch', fetchMock)
})

describe('Requests page', () => {
  it('sends a signed-out visitor to Login', () => {
    renderApp('/requests')
    expect(screen.getByRole('heading', { level: 1, name: 'Log in' })).toBeInTheDocument()
  })

  it('shows the owner who is asking, with the profile, and the number in the top bar', async () => {
    openRequests()

    const card = await screen.findByRole('article', { name: 'Bora' })
    expect(card).toHaveTextContent('Wants to be the Drummer of Garage Riffs')
    expect(card).toHaveTextContent('I have my own kit.')
    expect(card).toHaveTextContent('Profile: Drummer, Music. Rock and funk.')
    expect(within(card).getByRole('link', { name: 'https://example.com/solo' }))
      .toHaveAttribute('rel', 'noopener noreferrer')
    await waitFor(() => expect(tab()).toHaveAccessibleName('Requests 1 new'))
  })

  it.each([
    ['Approve', 'Bora is now the Drummer of Garage Riffs.'],
    ['Deny', "You denied Bora's request for the Drummer role of Garage Riffs."],
  ])('%s answers the request and clears the number', async (button, message) => {
    const user = openRequests()

    await user.click(await screen.findByRole('button', { name: `${button} Bora as Drummer` }))

    expect(await screen.findByText(message)).toBeInTheDocument()
    expect(screen.getByText('Nobody is waiting for your answer.')).toBeInTheDocument()
    expect(screen.getByRole('heading', { name: 'For your groups' })).toHaveFocus()
    expect(paths()).toContain(`/join-requests/${BORA.id}/${button.toLowerCase()}`)
    await waitFor(() => expect(tab()).toHaveAccessibleName('Requests'))
  })

  it('shows a 409 and loads the list again when the request was already answered', async () => {
    answerWith = () => {
      received = []
      return problemResponse(409, 'REQUEST_ANSWERED', 'Request Already Answered', 'This request is no longer pending.')
    }
    const user = openRequests()

    await user.click(await screen.findByRole('button', { name: 'Approve Bora as Drummer' }))

    expect(await screen.findByRole('alert')).toHaveTextContent('409 · REQUEST_ANSWERED')
    expect(await screen.findByText('Nobody is waiting for your answer.')).toBeInTheDocument()
  })

  it('shows the user their own requests and marks the answers as read', async () => {
    received = []
    sent = [
      joinRequest({ id: 'r1', groupName: 'Lo-fi Sessions', status: 'APPROVED', unread: true }),
      joinRequest({ id: 'r2', groupName: 'Campus Shorts' }),
    ]
    openRequests()

    const rows = within(await screen.findByRole('region', { name: 'Sent by you' })).getAllByRole('listitem')
    expect(rows[0]).toHaveTextContent('Lo-fi Sessions New')
    expect(rows[0]).toHaveTextContent('Approved, you are in')
    expect(rows[1]).toHaveTextContent('Waiting for the owner')
    await waitFor(() => expect(paths()).toContain('/join-requests/sent/read'))
    await waitFor(() => expect(tab()).toHaveAccessibleName('Requests'))
  })

  it('offers to try again when the requests cannot be loaded', async () => {
    listWith = () => problemResponse(503, 'MAINTENANCE', 'Service Unavailable')
    const user = openRequests()
    expect(await screen.findByRole('alert')).toHaveTextContent('Service Unavailable')

    listWith = null
    await user.click(screen.getByRole('button', { name: 'Try again' }))

    expect(await screen.findByRole('article', { name: 'Bora' })).toBeInTheDocument()
    expect(screen.queryByRole('alert')).not.toBeInTheDocument()
  })

  it('asks for the number again when the user comes back to the browser tab', async () => {
    received = []
    openRequests()
    await screen.findByText('Nobody is waiting for your answer.')

    received = [BORA]
    window.dispatchEvent(new Event('focus'))

    await waitFor(() => expect(tab()).toHaveAccessibleName('Requests 1 new'))
  })
})
