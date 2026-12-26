import { useState, type FormEvent } from 'react'
import { Link } from 'react-router'
import { toApiError, type ApiError } from '../api/client.ts'
import { groupDetailState, type GroupListingResponse, type NewGroupListing } from '../api/groups.ts'
import { useTags } from '../api/tags.ts'
import { useApi } from '../api/useApi.ts'
import { useAuth } from '../auth/useAuth.ts'
import ProblemAlert from '../components/ProblemAlert.tsx'
import { focusFirstError } from '../focusFirstError.ts'
import './CreateGroupPage.css'

/** Screen 08 (docs/figma/08-create-group.png), US-02 / UC-02. */
export default function CreateGroupPage() {
  const { userId } = useAuth()

  return (
    <main className="page create-group-page">
      <div className="head">
        <div>
          <h1>Create a group</h1>
          <p className="lead">You become the group's owner. List the roles you still need so hobbyists can find you.</p>
        </div>
      </div>
      {userId ? (
        // The key gives every user an empty form.
        <CreateGroupForm key={userId} />
      ) : (
        <div className="alert info">
          <b>Sign in required</b>
          Sign in to create a group.
        </div>
      )}
    </main>
  )
}

/** Messages by field name (groupName, description, category, creatorSkillRole, neededRoles). */
type FieldErrors = Record<string, string>

const FIELDS = ['groupName', 'description', 'category', 'creatorSkillRole', 'neededRoles'] as const

/** Puts the messages of a 400 detail ("field message; field message") next to their fields. */
function fieldErrorsFrom(detail: string): FieldErrors {
  const errors: FieldErrors = {}
  for (const part of detail.split('; ')) {
    const field = FIELDS.find((name) => part.startsWith(name))
    if (field && !errors[field]) {
      errors[field] = part
    }
  }
  return errors
}

function CreateGroupForm() {
  const api = useApi()
  const { signOut } = useAuth()
  const { tags, error: tagsError, retry: retryTags } = useTags()
  const [groupName, setGroupName] = useState('')
  const [description, setDescription] = useState('')
  const [category, setCategory] = useState('')
  const [creatorSkillRole, setCreatorSkillRole] = useState('')
  const [neededRoles, setNeededRoles] = useState<string[]>([])
  const [fieldErrors, setFieldErrors] = useState<FieldErrors>({})
  const [error, setError] = useState<ApiError | null>(null)
  const [busy, setBusy] = useState(false)
  const [created, setCreated] = useState<GroupListingResponse | null>(null)

  const roles = tags?.find((tag) => tag.category === category)?.roles ?? []
  // The prototype offers the roles the creator does not fill and has not added yet.
  const addableRoles = roles.filter((role) => role !== creatorSkillRole && !neededRoles.includes(role))

  function changeCategory(value: string) {
    setCategory(value)
    setCreatorSkillRole('')
    setNeededRoles([])
  }

  function changeCreatorRole(value: string) {
    setCreatorSkillRole(value)
    setNeededRoles(neededRoles.filter((role) => role !== value))
  }

  function addRole(role: string) {
    setNeededRoles([...neededRoles, role])
    if (fieldErrors.neededRoles) {
      setFieldErrors({ ...fieldErrors, neededRoles: '' })
    }
    // The pressed button disappears, so keyboard focus moves to the group it was in.
    document.getElementById('roleOptions')?.focus()
  }

  function removeRole(role: string) {
    setNeededRoles(neededRoles.filter((needed) => needed !== role))
    document.getElementById('neededRoles')?.focus()
  }

  function validate() {
    const errors: FieldErrors = {}
    if (!groupName.trim()) errors.groupName = 'Enter a group name.'
    if (!category) errors.category = 'Choose a category.'
    if (!creatorSkillRole) errors.creatorSkillRole = 'Choose the role you fill.'
    if (neededRoles.length === 0) errors.neededRoles = 'Add at least one role you are looking for.'
    return errors
  }

  async function handleSubmit(event: FormEvent) {
    event.preventDefault()
    setError(null)
    const errors = validate()
    setFieldErrors(errors)
    if (Object.keys(errors).length > 0) {
      focusFirstError(errors)
      return
    }

    const body: NewGroupListing = {
      groupName: groupName.trim(),
      description: description.trim() || undefined,
      category,
      creatorSkillRole,
      neededRoles,
    }
    setBusy(true)
    try {
      setCreated(await api.post<GroupListingResponse>('/groups', body))
    } catch (caught) {
      const apiError = toApiError(caught)
      if (apiError.status === 401) {
        // The token is no longer accepted: show the sign-in notice instead of the form.
        signOut()
        return
      }
      setError(apiError)
      setFieldErrors(fieldErrorsFrom(apiError.detail ?? ''))
    } finally {
      setBusy(false)
    }
  }

  /** Marks an input as invalid and links it to its message. */
  function invalid(field: string) {
    return fieldErrors[field]
      ? { 'aria-invalid': true, 'aria-describedby': `${field}-error` }
      : {}
  }

  function message(field: string) {
    return fieldErrors[field] && (
      <div className="field-error" id={`${field}-error`}>{fieldErrors[field]}</div>
    )
  }

  function inputClass(base: string, field: string) {
    return fieldErrors[field] ? `${base} error` : base
  }

  if (created) {
    return <Created group={created} />
  }

  return (
    <div className="two">
      <section>
        <form onSubmit={handleSubmit} noValidate>
          {error && <div className="form-alert"><ProblemAlert error={error} /></div>}
          {tagsError && (
            <div className="form-alert">
              <ProblemAlert error={tagsError} />
              <button type="button" className="btn link retry" onClick={retryTags}>Try again</button>
            </div>
          )}

          <div className="field">
            <label htmlFor="groupName">Group name <span className="req" aria-hidden="true">*</span></label>
            <input id="groupName" className={inputClass('input', 'groupName')} value={groupName}
              maxLength={120} required onChange={(e) => setGroupName(e.target.value)} {...invalid('groupName')} />
            {message('groupName')}
          </div>

          <div className="field">
            <label htmlFor="description">Description <span className="opt">optional</span></label>
            <textarea id="description" className={inputClass('textarea', 'description')} value={description}
              maxLength={2000} onChange={(e) => setDescription(e.target.value)} {...invalid('description')} />
            {message('description')}
          </div>

          <div className="pair field">
            <div>
              <label className="lbl" htmlFor="category">Category <span className="req" aria-hidden="true">*</span></label>
              <select id="category" className={inputClass('select', 'category')} value={category}
                required disabled={!tags} onChange={(e) => changeCategory(e.target.value)} {...invalid('category')}>
                <option value="">{tags || tagsError ? 'Select a category' : 'Loading…'}</option>
                {tags?.map((tag) => <option key={tag.category}>{tag.category}</option>)}
              </select>
              {message('category')}
            </div>
            <div>
              <label className="lbl" htmlFor="creatorSkillRole">Your skill role <span className="req" aria-hidden="true">*</span></label>
              <select id="creatorSkillRole" className={inputClass('select', 'creatorSkillRole')} value={creatorSkillRole}
                required disabled={!category} onChange={(e) => changeCreatorRole(e.target.value)}
                aria-describedby={fieldErrors.creatorSkillRole ? 'creatorSkillRole-error' : 'creatorSkillRole-hint'}
                aria-invalid={fieldErrors.creatorSkillRole ? true : undefined}>
                <option value="">Select a role</option>
                {roles.map((role) => <option key={role}>{role}</option>)}
              </select>
              {message('creatorSkillRole') || <div className="hint" id="creatorSkillRole-hint">You fill this role as OWNER.</div>}
            </div>
          </div>

          <fieldset className="field roles-box">
            <legend className="lbl">
              Needed roles <span className="req" aria-hidden="true">*</span> <span className="opt">at least one</span>
            </legend>
            {/* A list must have items, so the empty box is a plain group. */}
            <div id="neededRoles" tabIndex={-1} className={inputClass('tagbox', 'neededRoles')}
              aria-label="Needed roles" role={neededRoles.length > 0 ? 'list' : 'group'}
              aria-describedby={fieldErrors.neededRoles ? 'neededRoles-error' : undefined}>
              {neededRoles.length === 0 && <span className="tagbox-empty">No roles added</span>}
              {neededRoles.map((role) => (
                <span key={role} className="chip" role="listitem">
                  {role}
                  <button type="button" className="x" aria-label={`Remove ${role}`} onClick={() => removeRole(role)}>✕</button>
                </span>
              ))}
            </div>
            {message('neededRoles')}
            {category && (
              <div id="roleOptions" tabIndex={-1} className="row role-options" role="group" aria-label={`${category} roles`}>
                <span className="hint">{category} roles:</span>
                {addableRoles.map((role) => (
                  <button key={role} type="button" className="btn sm" onClick={() => addRole(role)}
                    aria-label={`Add ${role}`}>+ {role}</button>
                ))}
                {addableRoles.length === 0 && <span className="hint">all added</span>}
              </div>
            )}
          </fieldset>

          <div className="actions">
            <span className="hint required-note"><span className="req">*</span> Required</span>
            <Link className="btn" to="/">Cancel</Link>
            <button type="submit" className="btn primary" disabled={busy}>
              {busy ? 'Creating…' : 'Create group'}
            </button>
          </div>
        </form>
      </section>

      <aside>
        <div className="caption">Preview</div>
        <div className="panel" aria-label="Group preview" role="region">
          <b>{groupName.trim() || 'Your group'}</b>
          {category && <div className="row next"><span className="tag">{category}</span></div>}
          <RoleLegend owner={creatorSkillRole} open={neededRoles} />
        </div>
      </aside>
    </div>
  )
}

/** Owner role in green, open roles in ochre, as in the prototype legend. */
function RoleLegend({ owner, open }: { owner: string; open: string[] }) {
  if (!owner && open.length === 0) {
    return null
  }
  return (
    <div className="row legend">
      {owner && <span className="status filled">{owner} (owner)</span>}
      {open.map((role) => <span key={role} className="status open">{role}</span>)}
    </div>
  )
}

/** The 201 state: the creator is the OWNER; next they assign members on the group's page. */
function Created({ group }: { group: GroupListingResponse }) {
  return (
    <div className="two">
      <section>
        <div className="alert ok" role="status">
          <b>Group created</b>
          You are the OWNER ({group.creatorSkillRole}). Next: assign members to the open roles.
        </div>
        <RoleLegend owner={group.creatorSkillRole} open={group.neededRoles} />
        <div className="actions">
          <Link className="btn" to={`/groups/${group.id}`} state={groupDetailState(group)}>Go to the group</Link>
          <Link className="btn primary" to={`/groups/${group.id}/members/new`} state={groupDetailState(group)}>Assign members</Link>
        </div>
      </section>
    </div>
  )
}
