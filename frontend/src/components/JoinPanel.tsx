import { useEffect, useState, type FormEvent } from 'react'
import { Link, useLocation } from 'react-router'
import { toApiError, type ApiError } from '../api/client.ts'
import type { GroupListingResponse } from '../api/groups.ts'
import { MAX_MESSAGE_LENGTH, type JoinRequest, type NewJoinRequest } from '../api/joinRequests.ts'
import { useApi } from '../api/useApi.ts'
import { useAuth } from '../auth/useAuth.ts'
import { focusFirstError } from '../focusFirstError.ts'
import ProblemAlert from './ProblemAlert.tsx'
import UserIdBox from './UserIdBox.tsx'

/** Side panel of Screen 04 for everyone but the owner: ask for an open role (US-10). */
export default function JoinPanel({ group }: { group: GroupListingResponse }) {
  const { userId, loading } = useAuth()
  const location = useLocation()
  const membership = group.members.find((member) => member.userId === userId)

  if (membership) {
    return (
      <div className="panel">
        <h3>You are in this group</h3>
        <p className="small">Your role is {membership.skillRole}.</p>
      </div>
    )
  }
  if (group.neededRoles.length === 0) {
    return (
      <div className="panel">
        <h3>All roles are filled</h3>
        <p className="small"><Link to="/groups">Find another group</Link> that needs your role.</p>
      </div>
    )
  }
  return (
    <div className="panel">
      <h3>Ask to join</h3>
      {loading && <p className="loading" role="status">Checking your session…</p>}
      {!loading && !userId && (
        <>
          <p className="small">Choose an open role and the group owner answers you here.</p>
          <Link className="btn primary block" to="/login" state={{ from: location }}>Log in to ask</Link>
        </>
      )}
      {userId && <JoinForm key={`${userId}:${group.id}`} group={group} userId={userId} />}
    </div>
  )
}

function JoinForm({ group, userId }: { group: GroupListingResponse; userId: string }) {
  const api = useApi()
  const { signOut } = useAuth()
  const [pendingRoles, setPendingRoles] = useState<string[]>([])
  const [filledRoles, setFilledRoles] = useState<string[]>([])
  const [chosenRole, setChosenRole] = useState('')
  const [message, setMessage] = useState('')
  const [roleError, setRoleError] = useState(false)
  const [error, setError] = useState<ApiError | null>(null)
  const [busy, setBusy] = useState(false)

  // Roles this user already asked for. If this fails, the API still refuses a second request.
  useEffect(() => {
    const controller = new AbortController()
    api.getPrivate<JoinRequest[]>('/join-requests/sent', controller.signal)
      .then((sent) => {
        if (controller.signal.aborted) return
        const pending = sent.filter((request) => request.groupId === group.id && request.status === 'PENDING')
        setPendingRoles(pending.map((request) => request.skillRole))
      })
      .catch(() => {})
    return () => controller.abort()
  }, [api, group.id])

  const waiting = group.neededRoles.filter((role) => pendingRoles.includes(role))
  const choices = group.neededRoles.filter((role) => !pendingRoles.includes(role) && !filledRoles.includes(role))
  // A single open role needs no choice.
  const role = choices.length === 1 ? choices[0] : choices.find((choice) => choice === chosenRole)

  async function handleSubmit(event: FormEvent) {
    event.preventDefault()
    setError(null)
    setRoleError(!role)
    if (!role) {
      focusFirstError({ joinRole: 'Choose the role you want.' })
      return
    }
    const body: NewJoinRequest = { skillRole: role, message: message.trim() || undefined }
    setBusy(true)
    try {
      await api.post<JoinRequest>(`/groups/${group.id}/join-requests`, body)
      setPendingRoles((roles) => [...roles, role])
      setMessage('')
    } catch (caught) {
      const apiError = toApiError(caught)
      if (apiError.status === 401) {
        signOut()
        return
      }
      if (apiError.code === 'REQUEST_PENDING') setPendingRoles((roles) => [...roles, role])
      if (apiError.code === 'ROLE_SLOT_FULL') setFilledRoles((roles) => [...roles, role])
      setError(apiError)
    } finally {
      setBusy(false)
    }
  }

  return (
    <>
      {waiting.length > 0 && (
        <div className="alert ok" role="status">
          <b>Request sent</b>
          You asked for the {waiting.join(' and ')} role. <Link to="/requests">Your requests</Link> shows the
          owner's answer.
        </div>
      )}
      {error?.code === 'PROFILE_REQUIRED' ? (
        <div className="alert info" role="alert">
          <b>Create your profile first</b>
          The owner decides with it. <Link to="/profile/new">Create my profile</Link>
        </div>
      ) : error && <ProblemAlert error={error} />}
      {choices.length > 0 && (
        <form onSubmit={handleSubmit} noValidate>
          {choices.length === 1 ? (
            <p>Open role: <b>{choices[0]}</b></p>
          ) : (
            <fieldset id="joinRole" tabIndex={-1} className="roles" aria-describedby={roleError && !role ? 'join-role-error' : undefined}>
              <legend className="lbl">{waiting.length > 0 ? 'Ask for another role' : 'Role you want'}</legend>
              {choices.map((choice) => (
                <label key={choice}>
                  <input type="radio" name="joinRole" value={choice} checked={role === choice}
                    onChange={() => setChosenRole(choice)} />
                  {choice}
                </label>
              ))}
              {roleError && !role && <div className="field-error" id="join-role-error">Choose the role you want.</div>}
            </fieldset>
          )}
          <div className="field">
            <label htmlFor="joinMessage">Message to the owner <span className="opt">(optional)</span></label>
            <textarea id="joinMessage" className="textarea" value={message} maxLength={MAX_MESSAGE_LENGTH}
              aria-describedby="joinMessage-hint" onChange={(e) => setMessage(e.target.value)} />
            <div className="hint" id="joinMessage-hint">The owner also sees your profile.</div>
          </div>
          <button type="submit" className="btn primary block" disabled={busy}>{busy ? 'Sending…' : 'Ask to join'}</button>
        </form>
      )}
      <details>
        <summary className="small">Already in touch with the owner?</summary>
        <p className="small">They can also add you with your Collabio user ID.</p>
        <UserIdBox userId={userId} />
      </details>
    </>
  )
}
