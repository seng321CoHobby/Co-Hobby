import { useState } from 'react'
import { Link, useParams } from 'react-router'
import { toApiError, type ApiError } from '../api/client.ts'
import { findProject, saveProject, STAGES, type ProjectResponse } from '../api/projects.ts'
import { useApi } from '../api/useApi.ts'
import { useAuth } from '../auth/useAuth.ts'
import ProblemAlert from '../components/ProblemAlert.tsx'
import './ShareProjectPage.css'

/** Screen 07 (docs/figma/07-share-project.png), US-07 / UC-05: confirm sharing to the public feed. */
export default function ShareProjectPage() {
  const { projectId = '' } = useParams()
  const { userId } = useAuth()
  // The key gives every project and user their own state.
  return <ShareProject key={`${projectId}:${userId ?? ''}`} projectId={projectId} signedIn={Boolean(userId)} />
}

function ShareProject({ projectId, signedIn }: { projectId: string; signedIn: boolean }) {
  const api = useApi()
  const { signOut } = useAuth()
  // The API has no "get project" operation: the project is known only if this browser created it.
  const [project, setProject] = useState<ProjectResponse | null>(() => findProject(projectId))
  const [error, setError] = useState<ApiError | null>(null)
  const [busy, setBusy] = useState(false)
  const shared = project?.isShared ?? false
  const back = project ? `/groups/${project.groupId}/project` : '/'

  async function share() {
    setError(null)
    setBusy(true)
    try {
      const next = await api.post<ProjectResponse>(`/projects/${projectId}/share`)
      saveProject(next)
      setProject(next)
    } catch (caught) {
      const apiError = toApiError(caught)
      if (apiError.status === 401) {
        // The token is no longer accepted: show the sign-in notice instead of the button.
        signOut()
        return
      }
      setError(apiError)
    } finally {
      setBusy(false)
    }
  }

  return (
    <main className="page share-page">
      <div className="caption">Group project</div>
      <h1>Share project</h1>

      <section className="panel white share-box" aria-labelledby="share-heading">
        <h2 id="share-heading">Share to the public feed?</h2>
        <p className="small">Anyone can see shared projects on the feed, without signing in.</p>
        <ol className="stage-row" aria-label="Milestone stages">
          {STAGES.map((stage) => (
            <li key={stage} className="tag" aria-current={project?.progressStage === stage ? 'step' : undefined}>
              {stage}
            </li>
          ))}
        </ol>
        <div className="project-card">
          {project ? (
            <>
              <div className="spread">
                <b>{project.title}</b>
                <span className={project.progressStage === 'COMPLETED' ? 'status done' : 'status open'}>
                  {project.progressStage}
                </span>
              </div>
              {project.description && <p className="hint">{project.description}</p>}
            </>
          ) : (
            <p className="hint">Project <span className="mono">{projectId}</span></p>
          )}
        </div>

        {shared && (
          <div className="alert ok" role="status">
            <b>Project shared</b>
            It now appears on the public feed (<span className="mono">isShared: true</span>).{' '}
            <Link to="/">View the feed</Link>
          </div>
        )}
        {error && <div className="share-alert"><ProblemAlert error={error} /></div>}
        {!signedIn && (
          <div className="alert info">
            <b>Sign in required</b>
            Sign in as the group's owner to share the project.
          </div>
        )}

        <div className="actions">
          <Link className="btn" to={back}>{shared ? 'Back' : 'Cancel'}</Link>
          {signedIn && !shared && (
            <button type="button" className="btn primary" disabled={busy} onClick={share}>
              {busy ? 'Sharing…' : 'Share project'}
            </button>
          )}
        </div>
      </section>
    </main>
  )
}
