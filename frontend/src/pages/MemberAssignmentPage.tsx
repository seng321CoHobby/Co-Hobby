import { useState, type FormEvent } from 'react'
import { Link, useLocation, useParams } from 'react-router'
import { toApiError, type ApiError } from '../api/client.ts'
import { groupDetailState, type AddMemberRequest, type GroupListingResponse, type GroupSearch, type GroupState } from '../api/groups.ts'
import { useApi } from '../api/useApi.ts'
import { useAuth } from '../auth/useAuth.ts'
import ProblemAlert from '../components/ProblemAlert.tsx'
import { focusFirstError } from '../focusFirstError.ts'
import './MemberAssignmentPage.css'

const UUID_PATTERN = /^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/i

/** Screen 05 (docs/figma/05-member-assignment.png), US-04 / UC-04. */
export default function MemberAssignmentPage() {
  const { groupId = '' } = useParams()
  const { userId } = useAuth()
  const { group, search } = (useLocation().state as GroupState | null) ?? {}

  return (
    <main className="page member-assignment-page">
      <div className="head">
        <div>
          <div className="crumb">
            {group ? group.groupName : <span className="mono">{groupId}</span>} / Assign member
          </div>
          <h1>Assign a member to an open role</h1>
          <p className="lead">Enter the hobbyist's user ID and choose the role they will fill.</p>
        </div>
      </div>
      {userId ? (
        // The key gives every user and group an empty form.
        <AssignMemberForm key={`${userId}:${groupId}`} groupId={groupId} initialGroup={group} search={search} />
      ) : (
        <div className="alert info">
          <b>Sign in required</b>
          Sign in as the group's owner to assign members.
        </div>
      )}
    </main>
  )
}

type FieldErrors = { userId?: string; skillRole?: string }

interface FormProps {
  groupId: string
  initialGroup?: GroupListingResponse
  search?: GroupSearch
}

function AssignMemberForm({ groupId, initialGroup, search }: FormProps) {
  const api = useApi()
  const { signOut } = useAuth()
  const [group, setGroup] = useState(initialGroup)
  const [memberId, setMemberId] = useState('')
  const [skillRole, setSkillRole] = useState('')
  const [fieldErrors, setFieldErrors] = useState<FieldErrors>({})
  const [error, setError] = useState<ApiError | null>(null)
  const [busy, setBusy] = useState(false)
  const [assigned, setAssigned] = useState<string | null>(null)
  /** Roles filled through this screen, or found filled by a 409 ROLE_SLOT_FULL. */
  const [filled, setFilled] = useState<string[]>([])

  // Open roles first, then the ones that were just filled, so they stay visible.
  const roleOptions = group ? [...group.neededRoles.filter((role) => !filled.includes(role)), ...filled] : []

  function validate(): FieldErrors {
    const errors: FieldErrors = {}
    if (!memberId.trim()) errors.userId = 'Enter the hobbyist\'s user ID.'
    else if (!UUID_PATTERN.test(memberId.trim())) errors.userId = 'The user ID must be a UUID.'
    if (!skillRole.trim()) errors.skillRole = 'Choose the role to fill.'
    return errors
  }

  async function handleSubmit(event: FormEvent) {
    event.preventDefault()
    setError(null)
    setAssigned(null)
    const errors = validate()
    setFieldErrors(errors)
    if (Object.keys(errors).length > 0) {
      focusFirstError(errors)
      return
    }

    const role = skillRole.trim()
    const body: AddMemberRequest = { userId: memberId.trim(), skillRole: role }
    setBusy(true)
    try {
      const updated = await api.post<GroupListingResponse>(`/groups/${groupId}/members`, body)
      setGroup(updated)
      setFilled((roles) => (roles.includes(role) ? roles : [...roles, role]))
      setAssigned(role)
      setMemberId('')
      setSkillRole('')
    } catch (caught) {
      const apiError = toApiError(caught)
      if (apiError.status === 401) {
        // The token is no longer accepted: show the sign-in notice instead of the form.
        signOut()
        return
      }
      if (apiError.code === 'ROLE_SLOT_FULL') {
        // The list was stale: mark the role filled.
        setFilled((roles) => (roles.includes(role) ? roles : [...roles, role]))
        setSkillRole('')
      }
      setError(apiError)
    } finally {
      setBusy(false)
    }
  }

  return (
    <div className="two">
      <section>
        <form onSubmit={handleSubmit} noValidate>
          {error && <div className="form-alert"><ProblemAlert error={error} /></div>}
          {assigned && (
            <div className="form-alert">
              <div className="alert ok" role="status">
                <b>Member assigned</b>
                {assigned} is now filled.
              </div>
            </div>
          )}

          <div className="field">
            <label htmlFor="userId">Hobbyist user ID <span className="req" aria-hidden="true">*</span></label>
            <input id="userId" className={fieldErrors.userId ? 'input mono error' : 'input mono'} value={memberId}
              required onChange={(e) => setMemberId(e.target.value)}
              aria-invalid={fieldErrors.userId ? true : undefined}
              aria-describedby={fieldErrors.userId ? 'userId-error' : 'userId-hint'} />
            {fieldErrors.userId
              ? <div className="field-error" id="userId-error">{fieldErrors.userId}</div>
              : <div className="hint" id="userId-hint">The hobbyist finds this ID on their profile after creating it.</div>}
          </div>

          {group ? (
            <fieldset id="skillRole" tabIndex={-1} className="field roles-box"
              aria-describedby={fieldErrors.skillRole ? 'skillRole-error' : 'skillRole-hint'}>
              <legend className="lbl">Role to fill <span className="req" aria-hidden="true">*</span></legend>
              {roleOptions.length === 0 && <div className="hint">This group has no open roles left.</div>}
              {roleOptions.map((role) => {
                const isFilled = filled.includes(role)
                const classes = ['role-option', skillRole === role ? 'selected' : '', isFilled ? 'disabled' : '']
                return (
                  <label key={role} className={classes.join(' ').trim()}>
                    <input type="radio" name="skillRole" value={role} checked={skillRole === role}
                      disabled={isFilled} onChange={() => setSkillRole(role)} />
                    {role}
                    <span className={isFilled ? 'status filled' : 'status open'}>
                      {isFilled ? 'Just filled' : 'Open'}
                    </span>
                  </label>
                )
              })}
              {fieldErrors.skillRole
                ? <div className="field-error" id="skillRole-error">{fieldErrors.skillRole}</div>
                : <div className="hint" id="skillRole-hint">Only roles from this group's <code>neededRoles</code> are listed.</div>}
            </fieldset>
          ) : (
            <div className="field">
              <label htmlFor="skillRole">Role to fill <span className="req" aria-hidden="true">*</span></label>
              <input id="skillRole" className={fieldErrors.skillRole ? 'input error' : 'input'} value={skillRole}
                required onChange={(e) => setSkillRole(e.target.value)}
                aria-invalid={fieldErrors.skillRole ? true : undefined}
                aria-describedby={fieldErrors.skillRole ? 'skillRole-error' : 'skillRole-hint'} />
              {fieldErrors.skillRole
                ? <div className="field-error" id="skillRole-error">{fieldErrors.skillRole}</div>
                : <div className="hint" id="skillRole-hint">One of the group's open roles, for example Drummer.</div>}
            </div>
          )}

          <div className="actions">
            <span className="hint member-note">The member joins with the MEMBER role.</span>
            {/* With the group, Screen 04 can show it (and the members just added) instead of asking for a search. */}
            <Link className="btn" to={`/groups/${groupId}`} state={group ? groupDetailState(group, search) : undefined}>
              {assigned ? 'Back to the group' : 'Cancel'}
            </Link>
            <button type="submit" className="btn primary" disabled={busy}>
              {busy ? 'Assigning…' : 'Assign member'}
            </button>
          </div>
        </form>
      </section>
    </div>
  )
}
