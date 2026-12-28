import { useEffect, useState } from 'react'
import { Link } from 'react-router'
import { toApiError, type ApiError } from '../api/client.ts'
import type { ProjectResponse } from '../api/projects.ts'
import { useApi } from '../api/useApi.ts'
import ProblemAlert from '../components/ProblemAlert.tsx'
import './FeedPage.css'

const STEPS = [
  { title: 'Create a profile', text: 'Pick your category and skill role.' },
  { title: 'Find a group', text: 'Filter by category and open role.' },
  { title: 'Track milestones', text: 'PLANNING, WEEK_1, WEEK_2, COMPLETED.' },
]

type FeedState = { status: 'loading' } | { status: 'ready'; projects: ProjectResponse[] } | { status: 'error'; error: ApiError }

/** Screen 01 (docs/figma/01-feed.png): landing page and public feed, US-07 / UC-05. No sign-in needed. */
export default function FeedPage() {
  const api = useApi()
  const [feed, setFeed] = useState<FeedState>({ status: 'loading' })
  const [attempt, setAttempt] = useState(0)

  useEffect(() => {
    const controller = new AbortController()
    api.get<ProjectResponse[]>('/feed/projects', controller.signal)
      .then((projects) => setFeed({ status: 'ready', projects }))
      .catch((caught: unknown) => {
        if (!controller.signal.aborted) setFeed({ status: 'error', error: toApiError(caught) })
      })
    return () => controller.abort()
  }, [api, attempt])

  function retry() {
    setFeed({ status: 'loading' })
    setAttempt((n) => n + 1)
  }

  return (
    <main className="page feed-page">
      <h1>Find a group for your hobby</h1>
      <p className="lead">
        Search groups by hobby category and the skill role they still need. The group owner adds you to an
        open role, and the group tracks its project week by week.
      </p>
      <div className="row cta">
        <Link className="btn primary" to="/groups">Find groups</Link>
        <Link className="btn" to="/profile/new">Create my profile</Link>
      </div>

      <ol className="steps">
        {STEPS.map((step, index) => (
          <li key={step.title} className="panel">
            <span className="num" aria-hidden="true">{index + 1}</span>
            <div>
              <b>{step.title}</b>
              <p className="hint">{step.text}</p>
            </div>
          </li>
        ))}
      </ol>

      <section aria-labelledby="shared-heading">
        <h2 id="shared-heading">Shared projects</h2>
        <p className="small">Completed projects that groups chose to share. No sign-in needed.</p>
        <SharedProjects feed={feed} onRetry={retry} />
      </section>
    </main>
  )
}

function SharedProjects({ feed, onRetry }: { feed: FeedState; onRetry: () => void }) {
  if (feed.status === 'loading') {
    return <p className="loading" role="status">Loading shared projects…</p>
  }
  if (feed.status === 'error') {
    return (
      <div className="feed-alert">
        <ProblemAlert error={feed.error} />
        <button type="button" className="btn link retry" onClick={onRetry}>Try again</button>
      </div>
    )
  }
  if (feed.projects.length === 0) {
    return (
      <div className="empty">
        <b>No shared projects yet</b>
        <p className="hint">Completed projects appear here once their owners share them.</p>
      </div>
    )
  }
  return (
    // On phones the CSS turns the rows into blocks. Some browsers (Safari) then stop announcing a
    // table, unless the roles are written out. The cells are NOSONAR: rule S6843 takes a <td> for an
    // interactive element, but "cell" is its own role.
    <table className="tbl" role="table">
      <thead>
        <tr role="row">
          <th scope="col" role="columnheader">Project</th>
          <th scope="col" role="columnheader">Description</th>
          <th scope="col" role="columnheader">Stage</th>
        </tr>
      </thead>
      <tbody>
        {feed.projects.map((project) => (
          <tr key={project.id} role="row">
            <td role="cell"><b>{project.title}</b></td>{/* NOSONAR */}
            <td role="cell">{project.description}</td>{/* NOSONAR */}
            <td role="cell"><span className="status done">{project.progressStage}</span></td>{/* NOSONAR */}
          </tr>
        ))}
      </tbody>
    </table>
  )
}
