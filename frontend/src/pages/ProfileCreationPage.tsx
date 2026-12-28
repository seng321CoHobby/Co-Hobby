import { useRef, useState, type FormEvent } from 'react'
import { Link } from 'react-router'
import { toApiError, type ApiError } from '../api/client.ts'
import type { NewProfile, ProfileResponse } from '../api/profiles.ts'
import { useTags } from '../api/tags.ts'
import { useApi } from '../api/useApi.ts'
import { useAuth } from '../auth/useAuth.ts'
import ProblemAlert from '../components/ProblemAlert.tsx'
import { focusFirstError } from '../focusFirstError.ts'
import './ProfileCreationPage.css'

/** Screen 02 (docs/figma/02-profile-creation.png), US-01 / UC-01. */
export default function ProfileCreationPage() {
  const { userId } = useAuth()

  return (
    <main className="page profile-page">
      <div className="head">
        <div>
          <h1>Create your hobbyist profile</h1>
          <p className="lead">Group owners look at your category, skill role and media links when they fill open roles.</p>
        </div>
      </div>
      {userId ? (
        // The key gives every user an empty form.
        <ProfileForm key={userId} />
      ) : (
        <div className="alert info">
          <b>Sign in required</b>
          Sign in to create your profile.
        </div>
      )}
    </main>
  )
}

interface LinkRow {
  key: number
  value: string
}

/** Messages by field name; media link rows use `link-<row key>`. */
type FieldErrors = Record<string, string>

const URL_HINT = 'Enter a full URL starting with https:// or http://'

/** Same rule as HttpUrlValidator on the server; keep the two in step. */
function isWebUrl(value: string) {
  return /^https?:\/\/[^\s\p{Cc}/?#][^\s\p{Cc}]*$/iu.test(value)
}

function initials(name: string) {
  return name.trim().split(/\s+/).slice(0, 2).map((word) => word.charAt(0).toUpperCase()).join('')
}

/** Puts the messages of a 400 detail ("field message; field message") next to their fields. */
function fieldErrorsFrom(detail: string, sentLinks: LinkRow[]): FieldErrors {
  const errors: FieldErrors = {}
  for (const part of detail.split('; ')) {
    const match = /^(displayName|bio|primaryCategory|skillRole|mediaUrls\[(\d+)\])/.exec(part)
    if (!match) {
      continue
    }
    const link = match[2] === undefined ? undefined : sentLinks[Number(match[2])]
    if (link) {
      errors[`link-${link.key}`] = URL_HINT
    } else if (match[2] === undefined) {
      errors[match[1]] = part
    }
  }
  return errors
}

function ProfileForm() {
  const api = useApi()
  const { signOut } = useAuth()
  const { tags, error: tagsError, retry: retryTags } = useTags()
  const [displayName, setDisplayName] = useState('')
  const [category, setCategory] = useState('')
  const [skillRole, setSkillRole] = useState('')
  const [bio, setBio] = useState('')
  const [links, setLinks] = useState<LinkRow[]>([{ key: 0, value: '' }])
  const nextKey = useRef(1)
  const addButton = useRef<HTMLButtonElement>(null)
  const [fieldErrors, setFieldErrors] = useState<FieldErrors>({})
  const [error, setError] = useState<ApiError | null>(null)
  const [busy, setBusy] = useState(false)
  const [created, setCreated] = useState<ProfileResponse | null>(null)

  const roles = tags?.find((tag) => tag.category === category)?.roles ?? []
  const filledLinks = links
    .map((link) => ({ key: link.key, value: link.value.trim() }))
    .filter((link) => link.value !== '')

  function validate() {
    const errors: FieldErrors = {}
    if (!displayName.trim()) errors.displayName = 'Enter your display name.'
    if (!category) errors.primaryCategory = 'Choose a category.'
    if (!skillRole) errors.skillRole = 'Choose a skill role.'
    const seen = new Set<string>()
    for (const link of filledLinks) {
      if (!isWebUrl(link.value)) errors[`link-${link.key}`] = URL_HINT
      else if (seen.has(link.value)) errors[`link-${link.key}`] = 'This link is already in the list.'
      seen.add(link.value)
    }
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

    const body: NewProfile = {
      displayName: displayName.trim(),
      primaryCategory: category,
      skillRole,
      bio: bio.trim() || undefined,
      mediaUrls: filledLinks.length > 0 ? filledLinks.map((link) => link.value) : undefined,
    }
    setBusy(true)
    try {
      setCreated(await api.post<ProfileResponse>('/profiles', body))
    } catch (caught) {
      const apiError = toApiError(caught)
      if (apiError.status === 401) {
        // The token is no longer accepted: show the sign-in notice instead of the form.
        signOut()
        return
      }
      setError(apiError)
      setFieldErrors(fieldErrorsFrom(apiError.detail ?? '', filledLinks))
    } finally {
      setBusy(false)
    }
  }

  function changeLink(key: number, value: string) {
    setLinks(links.map((link) => (link.key === key ? { key, value } : link)))
  }

  function addLink() {
    setLinks([...links, { key: nextKey.current++, value: '' }])
  }

  function removeLink(key: number) {
    // One empty row always stays on the form.
    setLinks(links.length === 1 ? [{ key: nextKey.current++, value: '' }] : links.filter((link) => link.key !== key))
    // The pressed button disappears with its row, so keyboard focus moves to a button that stays.
    addButton.current?.focus()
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

  return (
    <div className="two">
      <section>
        {created ? (
          <Created profile={created} />
        ) : (
          <form onSubmit={handleSubmit} noValidate>
            {error && <div className="form-alert"><ProblemAlert error={error} /></div>}
            {tagsError && (
              <div className="form-alert">
                <ProblemAlert error={tagsError} />
                <button type="button" className="btn link retry" onClick={retryTags}>Try again</button>
              </div>
            )}

            <div className="field">
              <label htmlFor="displayName">Display name <span className="req" aria-hidden="true">*</span></label>
              <input id="displayName" className={inputClass('input', 'displayName')} value={displayName}
                maxLength={100} required onChange={(e) => setDisplayName(e.target.value)} {...invalid('displayName')} />
              {message('displayName')}
            </div>

            <div className="pair field">
              <div>
                <label className="lbl" htmlFor="primaryCategory">Primary category <span className="req" aria-hidden="true">*</span></label>
                <select id="primaryCategory" className={inputClass('select', 'primaryCategory')} value={category}
                  required disabled={!tags}
                  onChange={(e) => { setCategory(e.target.value); setSkillRole('') }} {...invalid('primaryCategory')}>
                  <option value="">{tags || tagsError ? 'Select a category' : 'Loading…'}</option>
                  {tags?.map((tag) => <option key={tag.category}>{tag.category}</option>)}
                </select>
                {message('primaryCategory')}
              </div>
              <div>
                <label className="lbl" htmlFor="skillRole">Skill role <span className="req" aria-hidden="true">*</span></label>
                <select id="skillRole" className={inputClass('select', 'skillRole')} value={skillRole}
                  required disabled={!category} onChange={(e) => setSkillRole(e.target.value)} {...invalid('skillRole')}>
                  <option value="">Select a role</option>
                  {roles.map((role) => <option key={role}>{role}</option>)}
                </select>
                {message('skillRole')}
              </div>
            </div>

            <div className="field">
              <label htmlFor="bio">Bio <span className="opt">optional</span></label>
              <textarea id="bio" className={inputClass('textarea', 'bio')} value={bio} maxLength={1000}
                onChange={(e) => setBio(e.target.value)} {...invalid('bio')} />
              {message('bio')}
            </div>

            <fieldset className="field links">
              <legend className="lbl">Media links <span className="opt">optional, links to your work on external sites</span></legend>
              {links.map((link, index) => (
                <div key={link.key}>
                  <div className="urlrow">
                    <input type="url" id={`link-${link.key}`} className={inputClass('input', `link-${link.key}`)} value={link.value}
                      maxLength={2048} aria-label={`Media link ${index + 1}`} placeholder="https://"
                      onChange={(e) => changeLink(link.key, e.target.value)} {...invalid(`link-${link.key}`)} />
                    <button type="button" className="rm" aria-label={`Remove media link ${index + 1}`}
                      onClick={() => removeLink(link.key)}>✕</button>
                  </div>
                  {message(`link-${link.key}`)}
                </div>
              ))}
              <button type="button" className="btn link" ref={addButton} onClick={addLink}>+ Add another link</button>
            </fieldset>

            <div className="actions">
              <span className="hint required-note"><span className="req">*</span> Required</span>
              <Link className="btn" to="/">Cancel</Link>
              <button type="submit" className="btn primary" disabled={busy}>
                {busy ? 'Creating…' : 'Create profile'}
              </button>
            </div>
          </form>
        )}
      </section>

      <aside>
        <div className="caption">Preview</div>
        <div className="panel" aria-label="Profile preview" role="region">
          <div className="who">
            <span className="avatar" aria-hidden="true">{initials(displayName)}</span>
            <div>
              <b>{displayName.trim() || 'Your name'}</b>
              <div className="row">
                {category && <span className="tag">{category}</span>}
                {skillRole && <span className="tag plain">{skillRole}</span>}
              </div>
            </div>
          </div>
          {bio.trim() && <p>{bio.trim()}</p>}
          {filledLinks.map((link) => <div key={link.key} className="preview-link">{link.value}</div>)}
        </div>
      </aside>
    </div>
  )
}

/** The 201 state. An owner can add the hobbyist with this user ID (US-04), without a join request. */
function Created({ profile }: { profile: ProfileResponse }) {
  const [copied, setCopied] = useState(false)

  async function copy() {
    try {
      await navigator.clipboard.writeText(profile.userId)
      setCopied(true)
    } catch {
      // No clipboard access: the ID stays on screen to select by hand.
    }
  }

  return (
    <>
      <div className="alert ok" role="status">
        <b>Profile created</b>
        <Link to="/groups">Find a group</Link> and ask to join it. A group owner you already know can also add you
        with this user ID:
      </div>
      <div className="idbox">
        <span className="mono">{profile.userId}</span>
        <button type="button" className="btn link" onClick={copy}>{copied ? 'Copied' : 'Copy'}</button>
      </div>
    </>
  )
}
