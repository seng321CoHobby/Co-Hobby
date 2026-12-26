import { screen, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import { GROUP_ID, jsonResponse, PROJECT_ID, renderApp, USER_ID } from '../test/renderApp.tsx'
import { signInForTest } from '../test/session.ts'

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
    expect(within(screen.getByRole('main')).getByRole('link', { name: 'Log in' })).toHaveAttribute('href', '/login')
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
    expect(screen.getByLabelText(/Title/)).toHaveFocus()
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

  it('does not offer the advance action before a project exists', () => {
    signIn()
    openMilestones()

    expect(screen.queryByRole('button', { name: /Advance to/ })).not.toBeInTheDocument()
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

describe('Milestones: advance stages (US-06)', () => {
  /** A project this browser already created, now in the given stage. */
  function rememberProject(progressStage: string) {
    localStorage.setItem(`cohobby.project.${GROUP_ID}`, JSON.stringify({ ...CREATED, progressStage }))
  }

  function answerAdvance(response: (stage: string) => Response) {
    fetchMock.mockImplementation(async (url, init) => {
      if (url === `/api/v1/projects/${PROJECT_ID}/progress`) {
        return response(JSON.parse(String(init?.body)).progressStage)
      }
      if (url === '/api/v1/auth/refresh') return jsonResponse({ title: 'Unauthorized', status: 401, code: 'INVALID_REFRESH_TOKEN' }, 401, 'application/problem+json')
      throw new Error(`unexpected request: ${String(url)}`)
    })
  }

  it('offers only the next stage and walks to COMPLETED one step at a time', async () => {
    signIn()
    rememberProject('PLANNING')
    answerAdvance((stage) => jsonResponse({ ...CREATED, progressStage: stage }))
    const user = openMilestones()

    await user.click(screen.getByRole('button', { name: 'Advance to WEEK_1' }))
    await user.click(await screen.findByRole('button', { name: 'Advance to WEEK_2' }))
    await user.click(await screen.findByRole('button', { name: 'Advance to COMPLETED' }))

    expect(await screen.findByText('The project is COMPLETED. It can now be shared to the public feed.')).toBeInTheDocument()
    expect(screen.queryByRole('button', { name: /Advance to/ })).not.toBeInTheDocument()
    expect(stages().getByText('COMPLETED').closest('li')).toHaveAttribute('aria-current', 'step')
    expect(stages().getAllByText('Done')).toHaveLength(3)

    const sent = fetchMock.mock.calls.map(([, init]) => {
      expect(init?.method).toBe('PATCH')
      expect(new Headers(init?.headers).get('Authorization')).toBe('Bearer dev-token')
      return JSON.parse(String(init?.body))
    })
    expect(sent).toEqual([{ progressStage: 'WEEK_1' }, { progressStage: 'WEEK_2' }, { progressStage: 'COMPLETED' }])
    expect(JSON.parse(localStorage.getItem(`cohobby.project.${GROUP_ID}`) ?? '{}').progressStage).toBe('COMPLETED')
  })

  it('shows the 409 problem and keeps the current stage when the stage is out of date', async () => {
    signIn()
    rememberProject('WEEK_1')
    answerAdvance(problem(409, 'STAGE_NOT_SEQUENTIAL', 'Stage Skipped or Moved Backward',
      'This project is in WEEK_2; it can only advance to COMPLETED, not to WEEK_2.'))
    const user = openMilestones()

    await user.click(screen.getByRole('button', { name: 'Advance to WEEK_2' }))

    const alert = await screen.findByRole('alert')
    expect(alert).toHaveTextContent('Stage Skipped or Moved Backward')
    expect(alert).toHaveTextContent('409 · STAGE_NOT_SEQUENTIAL')
    expect(stages().getByText('WEEK_1').closest('li')).toHaveAttribute('aria-current', 'step')
    expect(screen.getByRole('button', { name: 'Advance to WEEK_2' })).toBeEnabled()
  })

  it('shows the 403 warning to a signed-in user who is not the owner', async () => {
    signIn()
    rememberProject('PLANNING')
    answerAdvance(problem(403, 'FORBIDDEN', 'Forbidden',
      'Only the Project Owner of this group can advance the project progress stage.'))
    const user = openMilestones()

    await user.click(screen.getByRole('button', { name: 'Advance to WEEK_1' }))

    expect(await screen.findByRole('alert')).toHaveTextContent('403 · FORBIDDEN')
    expect(stages().getByText('PLANNING').closest('li')).toHaveAttribute('aria-current', 'step')
  })

  it('goes back to the empty state when the project no longer exists', async () => {
    signIn()
    rememberProject('WEEK_1')
    answerAdvance(problem(404, 'NOT_FOUND', 'Project not found', 'It may have been removed.'))
    const user = openMilestones()

    await user.click(screen.getByRole('button', { name: 'Advance to WEEK_2' }))

    expect(await screen.findByRole('alert')).toHaveTextContent('404 · NOT_FOUND')
    expect(screen.getByRole('button', { name: 'Create project in PLANNING' })).toBeInTheDocument()
    expect(localStorage.getItem(`cohobby.project.${GROUP_ID}`)).toBeNull()
  })

  it('shows the board but no advance action to a signed-out visitor', () => {
    rememberProject('WEEK_1')
    openMilestones()

    expect(stages().getByText('WEEK_1').closest('li')).toHaveAttribute('aria-current', 'step')
    expect(screen.queryByRole('button', { name: /Advance to/ })).not.toBeInTheDocument()
  })
})

describe('Milestones: share action (US-07)', () => {
  function rememberProject(progressStage: string, isShared = false) {
    localStorage.setItem(`cohobby.project.${GROUP_ID}`, JSON.stringify({ ...CREATED, progressStage, isShared }))
  }

  it('links to the share screen in every stage, so the 409 rule stays visible', () => {
    signIn()
    rememberProject('WEEK_1')
    openMilestones()

    expect(screen.getByRole('link', { name: 'Share project' })).toHaveAttribute('href', `/projects/${PROJECT_ID}/share`)
  })

  it('shows a shared project as shared instead of offering the link', () => {
    signIn()
    rememberProject('COMPLETED', true)
    openMilestones()

    expect(screen.getByText('Shared on the feed')).toBeInTheDocument()
    expect(screen.queryByRole('link', { name: 'Share project' })).not.toBeInTheDocument()
  })

  it('does not offer sharing to a signed-out visitor', () => {
    rememberProject('COMPLETED')
    openMilestones()

    expect(screen.queryByRole('link', { name: 'Share project' })).not.toBeInTheDocument()
  })
})

describe('Milestones: breadcrumb (UX-03)', () => {
  const GROUP = {
    id: GROUP_ID,
    groupName: 'Ankara Indie Collective',
    category: 'Music',
    creatorSkillRole: 'Guitarist',
    neededRoles: ['Drummer'],
    members: [{ userId: USER_ID, memberRole: 'OWNER' as const, skillRole: 'Guitarist' }],
  }

  it('links back to the group when opened from the group page', async () => {
    signIn()
    const user = userEvent.setup()
    renderApp({ pathname: `/groups/${GROUP_ID}/project`, state: { group: GROUP, search: { category: 'Music' } } })

    const crumb = screen.getByRole('navigation', { name: 'Breadcrumb' })
    await user.click(within(crumb).getByRole('link', { name: 'Ankara Indie Collective' }))

    expect(screen.getByRole('heading', { level: 1, name: 'Ankara Indie Collective' })).toBeInTheDocument()
    expect(screen.getByText('Manage this group')).toBeInTheDocument()
  })

  it('shows a plain caption when opened directly', () => {
    signIn()
    openMilestones()

    expect(screen.queryByRole('navigation', { name: 'Breadcrumb' })).not.toBeInTheDocument()
    expect(screen.getByText('Group project')).toBeInTheDocument()
  })
})
