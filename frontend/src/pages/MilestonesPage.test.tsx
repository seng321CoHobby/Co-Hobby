import { screen, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import { GROUP_ID, jsonResponse, PROJECT_ID, renderApp, USER_ID } from '../test/renderApp.tsx'

const CREATED = {
  id: PROJECT_ID,
  groupId: GROUP_ID,
  title: 'First EP Recording',
  description: 'Four-track indie EP recorded over two weeks.',
  progressStage: 'PLANNING',
  isShared: false,
}

const fetchMock = vi.fn<typeof fetch>()

function answerCreate(response: () => Response) {
  fetchMock.mockImplementation(async (url) => {
    if (url === '/api/v1/projects') return response()
    throw new Error(`unexpected request: ${String(url)}`)
  })
}

function problem(status: number, code: string, title: string, detail?: string) {
  return () => jsonResponse({ title, status, code, detail }, status, 'application/problem+json')
}

function signIn() {
  const expiresAt = new Date(Date.now() + 60_000).toISOString()
  sessionStorage.setItem('cohobby.session', JSON.stringify({ token: 'dev-token', userId: USER_ID, expiresAt }))
}

function openMilestones() {
  const user = userEvent.setup()
  renderApp(`/groups/${GROUP_ID}/project`)
  return user
}

const stages = () => within(screen.getByRole('list', { name: 'Milestone stages' }))
const createButton = () => screen.getByRole('button', { name: 'Create project in PLANNING' })

beforeEach(() => {
  fetchMock.mockReset()
  vi.stubGlobal('fetch', fetchMock)
  sessionStorage.clear()
  localStorage.clear()
})

describe('Milestones: start the project (US-05)', () => {
  it('asks a signed-out visitor to sign in instead of showing the form', () => {
    openMilestones()

    expect(screen.getByText('Sign in required')).toBeInTheDocument()
    expect(screen.queryByRole('button', { name: 'Create project in PLANNING' })).not.toBeInTheDocument()
    expect(fetchMock).not.toHaveBeenCalled()
  })

  it('shows the empty state with all four stages ahead', () => {
    signIn()
    openMilestones()

    expect(screen.getByText('No project yet. The group owner starts it in PLANNING.')).toBeInTheDocument()
    expect(stages().getAllByRole('listitem')).toHaveLength(4)
    expect(stages().queryByText('Current stage')).not.toBeInTheDocument()
  })

  it('requires a title before sending anything', async () => {
    signIn()
    const user = openMilestones()

    await user.click(createButton())

    expect(screen.getByText('Enter a project title.')).toBeInTheDocument()
    expect(screen.getByLabelText(/Title/)).toHaveAttribute('aria-invalid', 'true')
    expect(fetchMock).not.toHaveBeenCalled()
  })

  it('creates the project in PLANNING and shows it on the board', async () => {
    signIn()
    answerCreate(() => jsonResponse(CREATED, 201))
    const user = openMilestones()

    await user.type(screen.getByLabelText(/Title/), '  First EP Recording ')
    await user.type(screen.getByLabelText(/Description/), 'Four-track indie EP recorded over two weeks.')
    await user.click(createButton())

    expect(await screen.findByRole('heading', { name: /First EP Recording/ })).toBeInTheDocument()
    expect(stages().getByText('PLANNING').closest('li')).toHaveAttribute('aria-current', 'step')
    expect(stages().getByText('Current stage')).toBeInTheDocument()
    expect(screen.queryByRole('form', { name: 'Start the group project' })).not.toBeInTheDocument()

    const [url, init] = fetchMock.mock.calls[0]
    expect(url).toBe('/api/v1/projects')
    expect(init?.method).toBe('POST')
    expect(new Headers(init?.headers).get('Authorization')).toBe('Bearer dev-token')
    expect(JSON.parse(String(init?.body))).toEqual({
      groupId: GROUP_ID,
      title: 'First EP Recording',
      description: 'Four-track indie EP recorded over two weeks.',
    })
  })

  it('remembers the created project when the screen is opened again', async () => {
    signIn()
    answerCreate(() => jsonResponse(CREATED, 201))
    const user = userEvent.setup()
    const first = renderApp(`/groups/${GROUP_ID}/project`)
    await user.type(screen.getByLabelText(/Title/), 'First EP Recording')
    await user.click(createButton())
    await screen.findByRole('heading', { name: /First EP Recording/ })

    first.unmount()
    openMilestones()

    expect(screen.getByRole('heading', { name: /First EP Recording/ })).toBeInTheDocument()
    expect(screen.queryByRole('button', { name: 'Create project in PLANNING' })).not.toBeInTheDocument()
  })

  it('shows the 403 warning when the caller is not the owner', async () => {
    signIn()
    answerCreate(problem(403, 'FORBIDDEN', 'Forbidden', 'Only the Project Owner of this group can create a project.'))
    const user = openMilestones()

    await user.type(screen.getByLabelText(/Title/), 'EP')
    await user.click(createButton())

    const alert = await screen.findByRole('alert')
    expect(alert).toHaveTextContent('Only the Project Owner of this group can create a project.')
    expect(alert).toHaveTextContent('403 · FORBIDDEN')
    expect(createButton()).toBeEnabled()
  })

  it('shows the 404 error for an unknown group', async () => {
    signIn()
    answerCreate(problem(404, 'NOT_FOUND', 'Not Found', `Group ${GROUP_ID} does not exist.`))
    const user = openMilestones()

    await user.type(screen.getByLabelText(/Title/), 'EP')
    await user.click(createButton())

    expect(await screen.findByRole('alert')).toHaveTextContent('404 · NOT_FOUND')
  })

  it('signs the user out when the token is rejected', async () => {
    signIn()
    answerCreate(problem(401, 'INVALID_TOKEN', 'Unauthorized'))
    const user = openMilestones()

    await user.type(screen.getByLabelText(/Title/), 'EP')
    await user.click(createButton())

    expect(await screen.findByText('Sign in required')).toBeInTheDocument()
  })
})
