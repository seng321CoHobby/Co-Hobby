import { useState, type FormEvent } from 'react'
import { useParams } from 'react-router'
import { toApiError, type ApiError } from '../api/client.ts'
import { loadProject, saveProject, STAGES, type NewProject, type ProjectResponse } from '../api/projects.ts'
import { useApi } from '../api/useApi.ts'
import { useAuth } from '../auth/useAuth.ts'
import ProblemAlert from '../components/ProblemAlert.tsx'
import './MilestonesPage.css'

/** Screen 06 (docs/figma/06-milestones.png), US-05 / US-06 / UC-05. */
export default function MilestonesPage() {
  const { groupId = '' } = useParams()
  const { userId } = useAuth()
  // The key gives every group and user their own state.
  return <Milestones key={`${groupId}:${userId ?? ''}`} groupId={groupId} signedIn={Boolean(userId)} />
}

function Milestones({ groupId, signedIn }: { groupId: string; signedIn: boolean }) {
  const [project, setProject] = useState<ProjectResponse | null>(() => loadProject(groupId))

  function created(next: ProjectResponse) {
    saveProject(next)
    setProject(next)
  }

  return (
    <main className="page milestones-page">
      <div className="head">
        <div>
          <div className="caption">Group project</div>
          <h1>
            {project ? project.title : 'Project milestones'}
            {project && <span className="tag stage-tag">{project.progressStage}</span>}
          </h1>
          <p className="lead">
            {project?.description ?? 'Start the group project in PLANNING, then advance one stage at a time to COMPLETED.'}
          </p>
        </div>
      </div>

      <div className="two">
        <section>
          <Board project={project} />
        </section>
        <aside>
          {!project && (
            signedIn ? <StartProjectForm groupId={groupId} onCreated={created} /> : (
              <div className="alert info">
                <b>Sign in required</b>
                Sign in as the group's owner to start the project.
              </div>
            )
          )}
        </aside>
      </div>
    </main>
  )
}

const STAGE_NOTES: Record<string, string> = { COMPLETED: 'Unlocks sharing' }

/** The four stages; before the project exists every stage is still ahead. */
function Board({ project }: { project: ProjectResponse | null }) {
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
      <p className="hint board-note">
        {project
          ? 'Stages move forward one step at a time. Skipping or going back is not allowed.'
          : 'No project yet. The group owner starts it in PLANNING.'}
      </p>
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
