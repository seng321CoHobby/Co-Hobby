import { screen, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import { jsonResponse, renderApp, USER_ID, problemResponse } from '../test/renderApp.tsx'
import { signInForTest } from '../test/session.ts'

const TAGS = [
  { category: 'Music', roles: ['Guitarist', 'Drummer'] },
  { category: 'Short Film', roles: ['Director'] },
]

const fetchMock = vi.fn<typeof fetch>()

/** Answers getTags with TAGS and createProfile with the given response. */
function mockApi(createProfile?: () => Response) {
  fetchMock.mockImplementation(async (url) => {
    if (url === '/api/v1/tags') return jsonResponse(TAGS)
    if (url === '/api/v1/profiles' && createProfile) return createProfile()
    throw new Error(`unexpected request: ${String(url)}`)
  })
}

function problem(status: number, code: string, detail: string, title = 'Invalid Request') {
  return () => jsonResponse({ title, status, code, detail }, status, 'application/problem+json')
}

function profileRequests() {
  return fetchMock.mock.calls.filter(([url]) => url === '/api/v1/profiles')
}

async function openSignedIn() {
  signInForTest()
  const user = userEvent.setup()
  renderApp('/profile/new')
  await screen.findByRole('option', { name: 'Music' })
  return user
}

async function fillRequired(user: ReturnType<typeof userEvent.setup>) {
  await user.type(screen.getByLabelText(/Display name/), 'Deniz Yılmaz')
  await user.selectOptions(screen.getByLabelText(/Primary category/), 'Music')
  await user.selectOptions(screen.getByLabelText(/Skill role/), 'Drummer')
}

const submit = (user: ReturnType<typeof userEvent.setup>) =>
  user.click(screen.getByRole('button', { name: 'Create profile' }))

beforeEach(() => {
  fetchMock.mockReset()
  vi.stubGlobal('fetch', fetchMock)
})

describe('Profile Creation', () => {
  it('sends a signed-out visitor to the Login page instead of showing the form', () => {
    renderApp('/profile/new')

    expect(screen.getByRole('heading', { level: 1, name: 'Log in' })).toBeInTheDocument()
    expect(screen.queryByRole('button', { name: 'Create profile' })).not.toBeInTheDocument()
    expect(fetchMock).not.toHaveBeenCalled()
  })

  it('offers the roles of the selected category', async () => {
    mockApi()
    const user = await openSignedIn()
    const role = screen.getByLabelText(/Skill role/)
    expect(role).toBeDisabled()

    await user.selectOptions(screen.getByLabelText(/Primary category/), 'Music')
    expect(within(role).getByRole('option', { name: 'Drummer' })).toBeInTheDocument()
    await user.selectOptions(role, 'Drummer')

    await user.selectOptions(screen.getByLabelText(/Primary category/), 'Short Film')
    expect(role).toHaveValue('')
    expect(within(role).getByRole('option', { name: 'Director' })).toBeInTheDocument()
    expect(within(role).queryByRole('option', { name: 'Drummer' })).not.toBeInTheDocument()
  })

  it('creates the profile and shows the user ID to share', async () => {
    mockApi(() => jsonResponse({ id: 'p1', userId: USER_ID }, 201))
    const user = await openSignedIn()

    await fillRequired(user)
    await user.type(screen.getByLabelText(/^Bio/), '  Drummer in Ankara.  ')
    await user.type(screen.getByLabelText('Media link 1'), 'https://example.com/drum-demo.mp4')
    await user.click(screen.getByRole('button', { name: '+ Add another link' }))
    await submit(user)

    expect(await screen.findByRole('status')).toHaveTextContent('Profile created')
    const [, init] = profileRequests()[0]
    expect(init?.method).toBe('POST')
    expect(init?.headers).toHaveProperty('Authorization', 'Bearer dev-token')
    expect(JSON.parse(init?.body as string)).toEqual({
      displayName: 'Deniz Yılmaz',
      primaryCategory: 'Music',
      skillRole: 'Drummer',
      bio: 'Drummer in Ankara.',
      mediaUrls: ['https://example.com/drum-demo.mp4'],
    })
    expect(screen.getByText(USER_ID)).toBeInTheDocument()

    await user.click(screen.getByRole('button', { name: 'Copy' }))
    expect(await screen.findByRole('button', { name: 'Copied' })).toBeInTheDocument()
    await expect(navigator.clipboard.readText()).resolves.toBe(USER_ID)
  })

  it('leaves optional fields out of the request when they are empty', async () => {
    mockApi(() => jsonResponse({ id: 'p1', userId: USER_ID }, 201))
    const user = await openSignedIn()

    await fillRequired(user)
    await submit(user)

    await screen.findByRole('status')
    expect(JSON.parse(profileRequests()[0][1]?.body as string)).toEqual({
      displayName: 'Deniz Yılmaz', primaryCategory: 'Music', skillRole: 'Drummer',
    })
  })

  it('points out missing required fields without calling the API', async () => {
    mockApi()
    const user = await openSignedIn()

    await submit(user)

    expect(screen.getByText('Enter your display name.')).toBeInTheDocument()
    expect(screen.getByText('Choose a category.')).toBeInTheDocument()
    expect(screen.getByText('Choose a skill role.')).toBeInTheDocument()
    expect(screen.getByLabelText(/Display name/)).toHaveAttribute('aria-invalid', 'true')
    expect(profileRequests()).toHaveLength(0)
  })

  it.each(['youtube deniz kayit', 'ftp://example.com/demo.mp4', 'https://'])(
    'rejects the media link "%s" before sending it', async (link) => {
      mockApi()
      const user = await openSignedIn()

      await fillRequired(user)
      await user.type(screen.getByLabelText('Media link 1'), link)
      await submit(user)

      expect(screen.getByLabelText('Media link 1')).toHaveAttribute('aria-invalid', 'true')
      expect(screen.getByLabelText('Media link 1')).toHaveFocus()
      expect(screen.getByText('Enter a full URL starting with https:// or http://')).toBeInTheDocument()
      expect(profileRequests()).toHaveLength(0)
    })

  it('rejects a media link that is listed twice', async () => {
    mockApi()
    const user = await openSignedIn()

    await fillRequired(user)
    await user.type(screen.getByLabelText('Media link 1'), 'https://example.com/a')
    await user.click(screen.getByRole('button', { name: '+ Add another link' }))
    await user.type(screen.getByLabelText('Media link 2'), 'https://example.com/a')
    await submit(user)

    expect(screen.getByText('This link is already in the list.')).toBeInTheDocument()
    expect(profileRequests()).toHaveLength(0)
  })

  it('removes a media link and always keeps one row', async () => {
    mockApi()
    const user = await openSignedIn()

    await user.type(screen.getByLabelText('Media link 1'), 'https://example.com/a')
    await user.click(screen.getByRole('button', { name: '+ Add another link' }))
    await user.type(screen.getByLabelText('Media link 2'), 'https://example.com/b')
    await user.click(screen.getByRole('button', { name: 'Remove media link 1' }))

    expect(screen.getByLabelText('Media link 1')).toHaveValue('https://example.com/b')
    expect(screen.queryByLabelText('Media link 2')).not.toBeInTheDocument()
    expect(screen.getByRole('button', { name: '+ Add another link' })).toHaveFocus()
    await user.click(screen.getByRole('button', { name: 'Remove media link 1' }))
    expect(screen.getByLabelText('Media link 1')).toHaveValue('')
    expect(screen.getByRole('button', { name: '+ Add another link' })).toHaveFocus()
  })

  it('shows a 400 Problem and marks the fields it names', async () => {
    mockApi(problem(400, 'INVALID_INPUT', 'displayName is required; mediaUrls[0] must be a full http or https URL'))
    const user = await openSignedIn()

    await fillRequired(user)
    // The first row stays empty, so the API's mediaUrls[0] is the second row.
    await user.click(screen.getByRole('button', { name: '+ Add another link' }))
    await user.type(screen.getByLabelText('Media link 2'), 'https://example.com/a')
    await submit(user)

    expect(await screen.findByRole('alert')).toHaveTextContent('400 · INVALID_INPUT')
    expect(screen.getByLabelText(/Display name/)).toHaveAttribute('aria-invalid', 'true')
    expect(screen.getByLabelText('Media link 2')).toHaveAttribute('aria-invalid', 'true')
    expect(screen.getByLabelText('Media link 1')).not.toHaveAttribute('aria-invalid')
  })

  it('tells the user when they already have a profile', async () => {
    mockApi(problem(400, 'PROFILE_EXISTS', 'You already have a profile.', 'Profile Already Exists'))
    const user = await openSignedIn()

    await fillRequired(user)
    await submit(user)

    const alert = await screen.findByRole('alert')
    expect(alert).toHaveTextContent('You already have a profile.')
    expect(screen.getByLabelText(/Display name/)).toHaveValue('Deniz Yılmaz')
  })

  it('sends the user to the Login page when a 401 cannot be fixed by a refresh', async () => {
    fetchMock.mockImplementation(async (url) => {
      if (url === '/api/v1/tags') return jsonResponse(TAGS)
      if (url === '/api/v1/auth/refresh') return problemResponse(401, 'INVALID_REFRESH_TOKEN', 'Unauthorized')
      return problemResponse(401, 'INVALID_TOKEN', 'Unauthorized')
    })
    const user = await openSignedIn()

    await fillRequired(user)
    await submit(user)

    expect(await screen.findByRole('heading', { level: 1, name: 'Log in' })).toBeInTheDocument()
  })

  it('renews the session after a 401 and repeats the request with the new token', async () => {
    let posts = 0
    fetchMock.mockImplementation(async (url) => {
      if (url === '/api/v1/tags') return jsonResponse(TAGS)
      if (url === '/api/v1/auth/refresh') {
        return jsonResponse({ accessToken: 'fresh-token', tokenType: 'Bearer', userId: USER_ID, expiresAt: '2099-01-01T00:00:00Z' })
      }
      posts += 1
      return posts === 1
        ? problemResponse(401, 'INVALID_TOKEN', 'Unauthorized')
        : jsonResponse({ id: 'p1', userId: USER_ID }, 201)
    })
    const user = await openSignedIn()

    await fillRequired(user)
    await submit(user)

    expect(await screen.findByRole('status')).toHaveTextContent('Profile created')
    expect(profileRequests().map(([, init]) => new Headers(init?.headers).get('Authorization')))
      .toEqual(['Bearer dev-token', 'Bearer fresh-token'])
  })

  it('shows an error when the tags cannot be loaded', async () => {
    fetchMock.mockRejectedValue(new TypeError('Failed to fetch'))
    signInForTest()

    renderApp('/profile/new')

    expect(await screen.findByRole('alert')).toHaveTextContent('Cannot reach the server')
    expect(screen.getByLabelText(/Primary category/)).toBeDisabled()
  })

  it('loads the tags again when the user presses Try again', async () => {
    fetchMock.mockRejectedValueOnce(new TypeError('Failed to fetch'))
    mockApi()
    signInForTest()
    const user = userEvent.setup()
    renderApp('/profile/new')

    await user.click(await screen.findByRole('button', { name: 'Try again' }))

    expect(await screen.findByRole('option', { name: 'Music' })).toBeInTheDocument()
    expect(screen.getByLabelText(/Primary category/)).toBeEnabled()
    expect(screen.queryByRole('alert')).not.toBeInTheDocument()
  })

  it('accepts links with an international host or an underscore', async () => {
    mockApi(() => jsonResponse({ id: 'a8bea085-e3d3-41c0-8261-ea01419d1a70', userId: USER_ID }, 201))
    const user = await openSignedIn()
    await fillRequired(user)
    await user.type(screen.getByLabelText('Media link 1'), 'https://bücher.de/my_band')

    await submit(user)

    expect(profileRequests()).toHaveLength(1)
  })

  it('clears the skill role and offers the new roles when the category changes', async () => {
    mockApi()
    const user = await openSignedIn()

    await fillRequired(user)
    const preview = screen.getByRole('region', { name: 'Profile preview' })
    expect(within(preview).getByText('Drummer')).toBeInTheDocument()

    await user.selectOptions(screen.getByLabelText(/Primary category/), 'Short Film')

    const roleSelect = screen.getByLabelText(/Skill role/)
    expect(roleSelect).toHaveValue('')
    expect(within(roleSelect).getAllByRole('option').map((option) => option.textContent))
      .toEqual(['Select a role', 'Director'])
    expect(within(preview).queryByText('Drummer')).not.toBeInTheDocument()
    expect(within(preview).getByText('Short Film')).toBeInTheDocument()
  })

  it('shows the profile preview as the user types', async () => {
    mockApi()
    const user = await openSignedIn()

    const preview = screen.getByRole('region', { name: 'Profile preview' })
    expect(within(preview).getByText('Your name')).toBeInTheDocument()

    await user.type(screen.getByLabelText(/Display name/), '  deniz   yılmaz kaya ')
    await user.type(screen.getByLabelText(/^Bio/), 'Drums')
    await user.type(screen.getByLabelText('Media link 1'), '  https://example.com/a  ')

    expect(within(preview).getByText('DY')).toBeInTheDocument()
    expect(within(preview).getByText('Drums')).toBeInTheDocument()
    expect(within(preview).getByText('https://example.com/a')).toBeInTheDocument()
  })

  it('trims media links and leaves empty rows out of the request', async () => {
    mockApi(() => jsonResponse({ id: 'p1', userId: USER_ID }, 201))
    const user = await openSignedIn()

    await fillRequired(user)
    await user.type(screen.getByLabelText('Media link 1'), '   ')
    await user.click(screen.getByRole('button', { name: '+ Add another link' }))
    await user.type(screen.getByLabelText('Media link 2'), '  https://example.com/b  ')
    await user.click(screen.getByRole('button', { name: '+ Add another link' }))
    await user.type(screen.getByLabelText('Media link 3'), 'HTTP://Example.com/C')
    await submit(user)

    await screen.findByRole('status')
    expect(JSON.parse(profileRequests()[0][1]?.body as string).mediaUrls)
      .toEqual(['https://example.com/b', 'HTTP://Example.com/C'])
  })

  it('sends one request while the first one is still running', async () => {
    let answer: (response: Response) => void = () => {}
    fetchMock.mockImplementation(async (url) => {
      if (url === '/api/v1/tags') return jsonResponse(TAGS)
      return new Promise<Response>((resolve) => { answer = resolve })
    })
    const user = await openSignedIn()

    await fillRequired(user)
    await submit(user)
    const busy = screen.getByRole('button', { name: 'Creating…' })
    expect(busy).toBeDisabled()
    await user.click(busy)

    answer(jsonResponse({ id: 'p1', userId: USER_ID }, 201))
    expect(await screen.findByRole('status')).toHaveTextContent('Profile created')
    expect(profileRequests()).toHaveLength(1)
  })

  it('keeps the form when the server cannot be reached and lets the user try again', async () => {
    let calls = 0
    fetchMock.mockImplementation(async (url) => {
      if (url === '/api/v1/tags') return jsonResponse(TAGS)
      calls += 1
      if (calls === 1) throw new TypeError('Failed to fetch')
      return jsonResponse({ id: 'p1', userId: USER_ID }, 201)
    })
    const user = await openSignedIn()

    await fillRequired(user)
    await submit(user)

    expect(await screen.findByRole('alert')).toHaveTextContent('Cannot reach the server')
    expect(screen.getByLabelText(/Display name/)).toHaveValue('Deniz Yılmaz')
    expect(screen.getByLabelText(/Skill role/)).toHaveValue('Drummer')

    await submit(user)
    expect(await screen.findByRole('status')).toHaveTextContent('Profile created')
    expect(screen.queryByText('Cannot reach the server')).not.toBeInTheDocument()
  })

  it('marks the skill role when the API says it is not in the category', async () => {
    mockApi(problem(400, 'INVALID_INPUT', 'skillRole Drummer is not a role of the category Music.'))
    const user = await openSignedIn()

    await fillRequired(user)
    await submit(user)

    await screen.findByRole('alert')
    expect(screen.getByLabelText(/Skill role/)).toHaveAttribute('aria-invalid', 'true')
    expect(screen.getByText('skillRole Drummer is not a role of the category Music.', { selector: '.field-error' }))
      .toBeInTheDocument()
  })

  it('clears old field errors once the user fixes them', async () => {
    mockApi(() => jsonResponse({ id: 'p1', userId: USER_ID }, 201))
    const user = await openSignedIn()

    await submit(user)
    expect(screen.getByText('Enter your display name.')).toBeInTheDocument()

    await fillRequired(user)
    await submit(user)

    expect(await screen.findByRole('status')).toHaveTextContent('Profile created')
    expect(screen.queryByText('Enter your display name.')).not.toBeInTheDocument()
  })
})
