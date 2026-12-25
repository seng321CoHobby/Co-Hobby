import { screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import { GROUP_ID, jsonResponse, PROJECT_ID, renderApp } from '../test/renderApp.tsx'
import { signInForTest } from '../test/session.ts'

const COMPLETED = {
  id: PROJECT_ID,
  groupId: GROUP_ID,
  title: 'First EP Recording',
  description: 'Four-track indie EP recorded over two weeks.',
  progressStage: 'COMPLETED',
  isShared: false,
}

const fetchMock = vi.fn<typeof fetch>()

function answerShare(response: () => Response) {
  fetchMock.mockImplementation(async (url) => {
    if (url === `/api/v1/projects/${PROJECT_ID}/share`) return response()
    if (url === '/api/v1/auth/refresh') return jsonResponse({ title: 'Unauthorized', status: 401, code: 'INVALID_REFRESH_TOKEN' }, 401, 'application/problem+json')
    throw new Error(`unexpected request: ${String(url)}`)
  })
}

function problem(status: number, code: string, title: string, detail?: string) {
  return () => jsonResponse({ title, status, code, detail }, status, 'application/problem+json')
}

function signIn() {
  signInForTest()
}

/** The project as the Milestones screen of this browser remembers it. */
function rememberProject(progressStage = 'COMPLETED', isShared = false) {
  localStorage.setItem(`cohobby.project.${GROUP_ID}`, JSON.stringify({ ...COMPLETED, progressStage, isShared }))
}

function openShare() {
  const user = userEvent.setup()
  renderApp(`/projects/${PROJECT_ID}/share`)
  return user
}

const shareButton = () => screen.getByRole('button', { name: 'Share project' })

beforeEach(() => {
  fetchMock.mockReset()
  vi.stubGlobal('fetch', fetchMock)
  sessionStorage.clear()
  localStorage.clear()
})

describe('Share project (US-07)', () => {
  it('sends a signed-out visitor to the Login page instead of offering the button', () => {
    rememberProject()
    openShare()

    expect(screen.getByRole('heading', { level: 1, name: 'Log in' })).toBeInTheDocument()
    expect(screen.queryByRole('button', { name: 'Share project' })).not.toBeInTheDocument()
    expect(fetchMock).not.toHaveBeenCalled()
  })

  it('shows the remembered project and its stage', () => {
    signIn()
    rememberProject('WEEK_2')
    openShare()

    expect(screen.getByText('First EP Recording')).toBeInTheDocument()
    expect(screen.getByText('WEEK_2', { selector: '.status' })).toBeInTheDocument()
    expect(screen.getByText('WEEK_2', { selector: 'li' })).toHaveAttribute('aria-current', 'step')
    expect(screen.getByRole('link', { name: 'Cancel' })).toHaveAttribute('href', `/groups/${GROUP_ID}/project`)
  })

  it('shares the project with the Bearer token and no body', async () => {
    signIn()
    rememberProject()
    answerShare(() => jsonResponse({ ...COMPLETED, isShared: true }))
    const user = openShare()

    await user.click(shareButton())

    expect(await screen.findByText('Project shared')).toBeInTheDocument()
    expect(screen.getByRole('link', { name: 'View the feed' })).toHaveAttribute('href', '/')
    expect(screen.queryByRole('button', { name: 'Share project' })).not.toBeInTheDocument()

    const [, init] = fetchMock.mock.calls[0]
    expect(init?.method).toBe('POST')
    expect(init?.body).toBeUndefined()
    expect(new Headers(init?.headers).get('Authorization')).toBe('Bearer dev-token')
    expect(JSON.parse(localStorage.getItem(`cohobby.project.${GROUP_ID}`) ?? '{}').isShared).toBe(true)
  })

  it('can share a project this browser does not know', async () => {
    signIn()
    answerShare(() => jsonResponse({ ...COMPLETED, isShared: true }))
    const user = openShare()

    expect(screen.getByText(PROJECT_ID)).toBeInTheDocument()
    await user.click(shareButton())

    expect(await screen.findByText('Project shared')).toBeInTheDocument()
    expect(screen.getByText('First EP Recording')).toBeInTheDocument()
  })

  it('explains the 409 when the project is not COMPLETED', async () => {
    signIn()
    rememberProject('WEEK_2')
    answerShare(problem(409, 'PROJECT_NOT_COMPLETED', 'Project is not COMPLETED',
      'Finish all milestones before sharing. Current stage: WEEK_2.'))
    const user = openShare()

    await user.click(shareButton())

    const alert = await screen.findByRole('alert')
    expect(alert).toHaveTextContent('Project is not COMPLETED')
    expect(alert).toHaveTextContent('Finish all milestones before sharing. Current stage: WEEK_2.')
    expect(alert).toHaveTextContent('409 · PROJECT_NOT_COMPLETED')
    expect(shareButton()).toBeEnabled()
  })

  it('shows the 403 warning when the caller is not the owner', async () => {
    signIn()
    rememberProject()
    answerShare(problem(403, 'FORBIDDEN', 'Forbidden', 'Only the Project Owner of this group can share the project.'))
    const user = openShare()

    await user.click(shareButton())

    const alert = await screen.findByRole('alert')
    expect(alert).toHaveClass('warn')
    expect(alert).toHaveTextContent('403 · FORBIDDEN')
  })

  it('shows the 404 error for an unknown project', async () => {
    signIn()
    answerShare(problem(404, 'NOT_FOUND', 'Not Found', `Project ${PROJECT_ID} does not exist.`))
    const user = openShare()

    await user.click(shareButton())

    expect(await screen.findByRole('alert')).toHaveTextContent('404 · NOT_FOUND')
  })

  it('sends the user to the Login page when the token is rejected', async () => {
    signIn()
    rememberProject()
    answerShare(problem(401, 'INVALID_TOKEN', 'Unauthorized'))
    const user = openShare()

    await user.click(shareButton())

    expect(await screen.findByRole('heading', { level: 1, name: 'Log in' })).toBeInTheDocument()
  })

  it('does not offer sharing again for a project that is already shared', () => {
    signIn()
    rememberProject('COMPLETED', true)
    openShare()

    expect(screen.getByText('Project shared')).toBeInTheDocument()
    expect(screen.queryByRole('button', { name: 'Share project' })).not.toBeInTheDocument()
  })
})
