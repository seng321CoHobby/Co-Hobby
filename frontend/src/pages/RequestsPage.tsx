import { useEffect, useRef, useState } from 'react'
import { Link } from 'react-router'
import { toApiError, type ApiError } from '../api/client.ts'
import type { JoinRequest, JoinRequestStatus } from '../api/joinRequests.ts'
import { useApi } from '../api/useApi.ts'
import { useAuth } from '../auth/useAuth.ts'
import ProblemAlert from '../components/ProblemAlert.tsx'
import { useNewRequests } from '../joinRequests/newRequestsContext.ts'
import './RequestsPage.css'

interface Requests {
  received: JoinRequest[]
  sent: JoinRequest[]
}

const STATUS: Record<JoinRequestStatus, { label: string; className: string }> = {
  PENDING: { label: 'Waiting for the owner', className: 'status open' },
  APPROVED: { label: 'Approved, you are in', className: 'status done' },
  DENIED: { label: 'Denied', className: 'status' },
  CLOSED: { label: 'Closed, no longer open', className: 'status' },
}

function shortDate(iso: string) {
  return new Date(iso).toLocaleDateString('en-GB', { day: 'numeric', month: 'short', year: 'numeric' })
}

/** Requests to join: the ones the user has to answer (US-11) and the ones they sent (US-10). */
export default function RequestsPage() {
  const api = useApi()
  const { signOut } = useAuth()
  const { refresh: refreshCount } = useNewRequests()
  const [requests, setRequests] = useState<Requests | null>(null)
  const [error, setError] = useState<ApiError | null>(null)
  const [done, setDone] = useState<string | null>(null)
  const [busyId, setBusyId] = useState<string | null>(null)
  const [attempt, setAttempt] = useState(0)
  const receivedHeading = useRef<HTMLHeadingElement>(null)

  useEffect(() => {
    const controller = new AbortController()
    async function load() {
      const [received, sent] = await Promise.all([
        api.getPrivate<JoinRequest[]>('/join-requests/received', controller.signal),
        api.getPrivate<JoinRequest[]>('/join-requests/sent', controller.signal),
      ])
      if (controller.signal.aborted) return
      // Keep "New" on answers that were unread when the page opened, also after a reload of the list.
      setRequests((before) => {
        const shownAsNew = new Set(before?.sent.filter((request) => request.unread).map((request) => request.id))
        return { received, sent: sent.map((request) => (shownAsNew.has(request.id) ? { ...request, unread: true } : request)) }
      })
      if (sent.some((request) => request.unread)) {
        // If this fails, the answers only stay in the count until the next visit.
        await api.post('/join-requests/sent/read').then(refreshCount, () => {})
      }
    }
    load().catch((caught: unknown) => {
      if (!controller.signal.aborted) setError(toApiError(caught))
    })
    return () => controller.abort()
  }, [api, refreshCount, attempt])

  function reload() {
    setAttempt((n) => n + 1)
  }

  function retry() {
    setError(null)
    reload()
  }

  async function answer(request: JoinRequest, action: 'approve' | 'deny') {
    setError(null)
    setDone(null)
    setBusyId(request.id)
    try {
      await api.post<JoinRequest>(`/join-requests/${request.id}/${action}`)
      const name = request.requester.displayName
      setDone(action === 'approve'
        ? `${name} is now the ${request.skillRole} of ${request.groupName}.`
        : `You denied ${name}'s request for the ${request.skillRole} role of ${request.groupName}.`)
      setRequests((before) => before && {
        ...before, received: before.received.filter((other) => other.id !== request.id),
      })
      // The button that had the focus is gone.
      receivedHeading.current?.focus()
    } catch (caught) {
      const apiError = toApiError(caught)
      if (apiError.status === 401) {
        signOut()
        return
      }
      setError(apiError)
    } finally {
      setBusyId(null)
    }
    // An approval closes other requests, and a 409 means that this list was out of date.
    refreshCount()
    reload()
  }

  return (
    <main className="page requests-page">
      <div className="head">
        <div>
          <h1>Requests</h1>
          <p className="lead">Answer the people who want to join your groups, and see the answers to your own requests.</p>
        </div>
      </div>
      {error && <div className="notice"><ProblemAlert error={error} /></div>}
      {done && <div className="notice alert ok" role="status">{done}</div>}
      {!requests && !error && <p className="loading" role="status">Loading requests…</p>}
      {!requests && error && <button type="button" className="btn" onClick={retry}>Try again</button>}
      {requests && (
        <>
          <section aria-labelledby="received-heading">
            <h2 id="received-heading" ref={receivedHeading} tabIndex={-1}>For your groups</h2>
            {requests.received.length === 0 ? (
              <div className="empty"><p>Nobody is waiting for your answer.</p></div>
            ) : (
              <div className="list">
                {requests.received.map((request) => (
                  <ReceivedRequest key={request.id} request={request} busy={busyId !== null}
                    onAnswer={(action) => void answer(request, action)} />
                ))}
              </div>
            )}
          </section>
          <section aria-labelledby="sent-heading">
            <h2 id="sent-heading">Sent by you</h2>
            {requests.sent.length === 0 ? (
              <div className="empty">
                <p>You have not asked to join a group yet.</p>
                <p><Link to="/groups">Find a group</Link></p>
              </div>
            ) : (
              <ul className="list">
                {requests.sent.map((request) => <SentRequest key={request.id} request={request} />)}
              </ul>
            )}
          </section>
        </>
      )}
    </main>
  )
}

interface ReceivedProps {
  request: JoinRequest
  busy: boolean
  onAnswer: (action: 'approve' | 'deny') => void
}

function ReceivedRequest({ request, busy, onAnswer }: ReceivedProps) {
  const { requester } = request
  const headingId = `request-${request.id}`
  return (
    <article className="li" aria-labelledby={headingId}>
      <div>
        <h3 id={headingId}>{requester.displayName}</h3>
        <p>Wants to be the <b>{request.skillRole}</b> of <b>{request.groupName}</b></p>
        {request.message && <blockquote>{request.message}</blockquote>}
        <p className="small">
          Profile: {requester.skillRole}, {requester.primaryCategory}
          {requester.bio && <>. {requester.bio}</>}
        </p>
        {requester.mediaUrls && requester.mediaUrls.length > 0 && (
          <ul className="media" aria-label={`Links of ${requester.displayName}`}>
            {requester.mediaUrls.map((url) => (
              <li key={url}><a href={url} target="_blank" rel="noopener noreferrer">{url}</a></li>
            ))}
          </ul>
        )}
        <p className="small">Asked on {shortDate(request.createdAt)}</p>
      </div>
      <div className="answers">
        <button type="button" className="btn primary" disabled={busy} onClick={() => onAnswer('approve')}
          aria-label={`Approve ${requester.displayName} as ${request.skillRole}`}>Approve</button>
        <button type="button" className="btn" disabled={busy} onClick={() => onAnswer('deny')}
          aria-label={`Deny ${requester.displayName} as ${request.skillRole}`}>Deny</button>
      </div>
    </article>
  )
}

function SentRequest({ request }: { request: JoinRequest }) {
  const status = STATUS[request.status]
  return (
    <li className="li">
      <div>
        <b>{request.groupName}</b> {request.unread && <span className="tag">New</span>}
        <p className="small">{request.skillRole}, {request.category}. Asked on {shortDate(request.createdAt)}</p>
      </div>
      <span className={status.className}>{status.label}</span>
    </li>
  )
}
