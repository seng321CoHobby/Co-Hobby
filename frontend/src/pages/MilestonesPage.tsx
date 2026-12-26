import { useState, type FormEvent, type ReactNode } from 'react'
import { Link, useLocation, useParams } from 'react-router'
import { toApiError, type ApiError } from '../api/client.ts'
import {
  forgetProject, loadProject, saveProject, STAGES, type NewProject, type ProgressStage, type ProjectResponse,
} from '../api/projects.ts'
import { groupDetailState, type GroupState } from '../api/groups.ts'
import { useApi } from '../api/useApi.ts'
import { useAuth } from '../auth/useAuth.ts'
import ProblemAlert from '../components/ProblemAlert.tsx'
import { focusFirstError } from '../focusFirstError.ts'
import './MilestonesPage.css'

/** Screen 06 (docs/figma/06-milestones.png), US-05 / US-06 / UC-05. */
export default function MilestonesPage() {
  const { groupId = '' } = useParams()
  const { userId } = useAuth()
  const state = useLocation().state as GroupState | null
  // Known when the page was opened from Screen 04: the breadcrumb then leads back to the group.
  const group = state?.group?.id === groupId ? state.group : undefined
  const crumb = group ? (
    <nav className="crumb" aria-label="Breadcrumb">
      <Link to={`/groups/${groupId}`} state={groupDetailState(group, state?.search)}>{group.groupName}</Link> / Project
    </nav>
  ) : <div className="caption">Group project</div>
  // The key gives every group and user their own state.
  return <Milestones key={`${groupId}:${userId ?? ''}`} groupId={groupId} signedIn={Boolean(userId)} crumb={crumb} />
}

interface MilestonesProps {
  groupId: string
  signedIn: boolean
  crumb: ReactNode
}

function Milestones({ groupId, signedIn, crumb }: MilestonesProps) {
  const location = useLocation()
  const [project, setProject] = useState<ProjectResponse | null>(() => loadProject(groupId))
  const [notice, setNotice] = useState<ApiError | null>(null)

  function changed(next: ProjectResponse) {
    saveProject(next)
    setProject(next)
  }

  /** The remembered project no longer exists on the server: start again from the empty state. */
  function gone(error: ApiError) {
    forgetProject(groupId)
    setProject(null)
    setNotice(error)
  }

  return (
    <main className="page milestones-page">
      <div className="head">
        <div>
          {crumb}
          <h1>
            {project ? project.title : 'Project milestones'}
            {project && <span className="tag stage-tag">{project.progressStage}</span>}
          </h1>
          <p className="lead">
            {project?.description ?? 'Start the group project in PLANNING, then advance one stage at a time to COMPLETED.'}
          </p>
        </div>
        {/* Offered in every stage, so the 409 rule stays visible (Screen 07 prototype notes). */}
        {project && signedIn && !project.isShared && (
          <Link className={project.progressStage === 'COMPLETED' ? 'btn primary' : 'btn'} to={`/projects/${project.id}/share`}>
            Share project
          </Link>
        )}
        {project?.isShared && <span className="status done">Shared on the feed</span>}
      </div>

      <div className="two">
        <section>
          {notice && <div className="form-alert"><ProblemAlert error={notice} /></div>}
          <Board project={project} signedIn={signedIn} onAdvanced={changed} onGone={gone} />
        </section>
        <aside>
          {!project && (
            signedIn ? <StartProjectForm groupId={groupId} onCreated={(next) => { setNotice(null); changed(next) }} /> : (
              <div className="alert info">
                <b>Sign in required</b>
                <Link to="/login" state={{ from: location }}>Log in</Link> as the group's owner to start the project.
              </div>
            )
          )}
        </aside>
      </div>
    </main>
  )
}

const STAGE_NOTES: Record<string, string> = { COMPLETED: 'Unlocks sharing' }

interface BoardProps {
  project: ProjectResponse | null
  signedIn: boolean
  onAdvanced: (project: ProjectResponse) => void
  onGone: (error: ApiError) => void
}

/** The four stages; before the project exists every stage is still ahead. */
function Board({ project, signedIn, onAdvanced, onGone }: BoardProps) {
  const current = project ? STAGES.indexOf(project.progressStage) : -1
  return (
    <div className="panel white board">
      <h2>Milestones</h2>
      <ol className="stages" aria-label="Milestone stages">
        {STAGES.map((stage, index) => {
          const state = index < current ? 'done' : index === current ? 'current' : index === current + 1 && project ? 'next' : 'todo'
          const label = { done: 'Done', current: 'Current stage', next: 'Next', todo: STAGE_NOTES[stage] ?? '' }[state]
          return (
            <li key={stage} className={`stage ${state}`} aria-current={state === 'current' ? 'step' : undefined}>
              <span className="dot" aria-hidden="true" />
              <b>{stage}</b>
              <span className="hint">{label}</span>
            </li>
          )
        })}
      </ol>
      {project ? (
        <AdvanceStage key={project.progressStage} project={project} signedIn={signedIn}
          onAdvanced={onAdvanced} onGone={onGone} />
      ) : (
        <p className="hint board-note">No project yet. The group owner starts it in PLANNING.</p>
      )}
    </div>
  )
}

/** The next stage, or null when the project is COMPLETED (terminal). */
function nextStage(stage: ProgressStage): ProgressStage | null {
  return STAGES[STAGES.indexOf(stage) + 1] ?? null
}

/** US-06: the UI offers only the next stage, as the prototype notes say. */
function AdvanceStage({ project, signedIn, onAdvanced, onGone }: BoardProps & { project: ProjectResponse }) {
  const api = useApi()
  const { signOut } = useAuth()
  const [error, setError] = useState<ApiError | null>(null)
  const [busy, setBusy] = useState(false)
  const next = nextStage(project.progressStage)

  async function advance() {
    if (!next) return
    setError(null)
    setBusy(true)
    try {
      onAdvanced(await api.patch<ProjectResponse>(`/projects/${project.id}/progress`, { progressStage: next }))
    } catch (caught) {
      const apiError = toApiError(caught)
      setBusy(false)
      if (apiError.status === 401) {
        signOut()
      } else if (apiError.status === 404) {
        onGone(apiError)
      } else {
        setError(apiError)
      }
    }
  }

  return (
    <div className="board-note">
      <div className="advance">
        <p className="hint">
          {next
            ? 'Stages move forward one step at a time. Skipping or going back is not allowed.'
            : 'The project is COMPLETED. It can now be shared to the public feed.'}
        </p>
        {next && signedIn && (
          <button type="button" className="btn primary" disabled={busy} onClick={advance}>
            {busy ? 'Saving…' : `Advance to ${next}`}
          </button>
        )}
      </div>
      {error && (
        <div className="form-alert">
          <ProblemAlert error={error} />
          {error.status === 409 && (
            <p className="hint">The stage shown here may be out of date, for example after a change in another tab.</p>
          )}
        </div>
      )}
    </div>
  )
}

function StartProjectForm({ groupId, onCreated }: { groupId: string; onCreated: (project: ProjectResponse) => void }) {
  const api = useApi()
  const { signOut } = useAuth()
  const [title, setTitle] = useState('')
  const [description, setDescription] = useState('')
  const [titleError, setTitleError] = useState('')
  const [error, setError] = useState<ApiError | null>(null)
  const [busy, setBusy] = useState(false)

  async function handleSubmit(event: FormEvent) {
    event.preventDefault()
    setError(null)
    if (!title.trim()) {
      setTitleError('Enter a project title.')
      focusFirstError({ title: 'Enter a project title.' })
      return
    }
    setTitleError('')

    const body: NewProject = { groupId, title: title.trim(), description: description.trim() || undefined }
    setBusy(true)
    try {
      onCreated(await api.post<ProjectResponse>('/projects', body))
    } catch (caught) {
      const apiError = toApiError(caught)
      if (apiError.status === 401) {
        // The token is no longer accepted: show the sign-in notice instead of the form.
        signOut()
        return
      }
      setError(apiError)
      if (apiError.status === 400 && apiError.detail?.startsWith('title')) {
        setTitleError(apiError.detail)
      }
    } finally {
      setBusy(false)
    }
  }

  return (
    <form className="panel" onSubmit={handleSubmit} noValidate aria-label="Start the group project">
      <h2>Start the group project</h2>
      {error && <div className="form-alert"><ProblemAlert error={error} /></div>}
      <div className="field">
        <label htmlFor="title">Title <span className="req" aria-hidden="true">*</span></label>
        <input id="title" className={titleError ? 'input error' : 'input'} value={title} maxLength={160} required
          onChange={(e) => setTitle(e.target.value)}
          aria-invalid={titleError ? true : undefined} aria-describedby={titleError ? 'title-error' : undefined} />
        {titleError && <div className="field-error" id="title-error">{titleError}</div>}
      </div>
      <div className="field">
        <label htmlFor="description">Description <span className="opt">optional</span></label>
        <textarea id="description" className="textarea" value={description} maxLength={2000}
          onChange={(e) => setDescription(e.target.value)} />
      </div>
      <button type="submit" className="btn primary block" disabled={busy}>
        {busy ? 'Creating…' : 'Create project in PLANNING'}
      </button>
    </form>
  )
}
