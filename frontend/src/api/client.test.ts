import { beforeEach, describe, expect, it, vi } from 'vitest'
import { jsonResponse, problemResponse } from '../test/renderApp.tsx'
import { ApiError, apiRequest, toApiError } from './client.ts'

const fetchMock = vi.fn<typeof fetch>()

function lastHeaders(): Record<string, string> {
  return fetchMock.mock.calls.at(-1)?.[1]?.headers as Record<string, string>
}

beforeEach(() => {
  fetchMock.mockReset()
  vi.stubGlobal('fetch', fetchMock)
})

describe('apiRequest', () => {
  it('calls the API under /api/v1 and returns the JSON body', async () => {
    const tags = [{ category: 'Music', roles: ['Guitarist', 'Drummer', 'Vocalist'] }]
    fetchMock.mockResolvedValue(jsonResponse(tags))

    await expect(apiRequest('/tags')).resolves.toEqual(tags)
    expect(fetchMock).toHaveBeenCalledWith('/api/v1/tags', expect.objectContaining({ method: 'GET' }))
  })

  it('sends no token on a GET request, unless it is private', async () => {
    fetchMock.mockImplementation(async () => jsonResponse([]))

    await apiRequest('/groups?category=Music', { token: 'secret' })
    expect(lastHeaders()).not.toHaveProperty('Authorization')

    await apiRequest('/join-requests/sent', { token: 'secret', isPrivate: true })
    expect(lastHeaders()).toHaveProperty('Authorization', 'Bearer secret')
  })

  it('sends the Bearer token and a JSON body on write requests', async () => {
    fetchMock.mockResolvedValue(jsonResponse({ id: 'p1' }, 201))

    await apiRequest('/profiles', { method: 'POST', body: { displayName: 'Deniz' }, token: 'secret' })

    const init = fetchMock.mock.calls[0][1]
    expect(init?.method).toBe('POST')
    expect(init?.body).toBe('{"displayName":"Deniz"}')
    expect(lastHeaders()).toMatchObject({ Authorization: 'Bearer secret', 'Content-Type': 'application/json' })
  })

  it('omits the Authorization header when signed out', async () => {
    fetchMock.mockResolvedValue(jsonResponse({}, 201))

    await apiRequest('/profiles', { method: 'POST', body: {}, token: null })

    expect(lastHeaders()).not.toHaveProperty('Authorization')
  })

  it('throws the Problem body of an error response as an ApiError', async () => {
    fetchMock.mockResolvedValue(jsonResponse(
      { title: 'Role Vacancy Full', status: 409, code: 'ROLE_SLOT_FULL', detail: 'The Drummer vacancy has already been filled.' },
      409,
      'application/problem+json',
    ))

    const error = await apiRequest('/groups/g1/members', { method: 'POST', body: {}, token: 't' }).catch((e: unknown) => e)

    expect(error).toBeInstanceOf(ApiError)
    expect(error).toMatchObject({
      title: 'Role Vacancy Full',
      status: 409,
      code: 'ROLE_SLOT_FULL',
      detail: 'The Drummer vacancy has already been filled.',
    })
  })

  it('falls back to the HTTP status when the error body is not a Problem', async () => {
    fetchMock.mockResolvedValue(new Response('<html>error</html>', {
      status: 500,
      statusText: 'Internal Server Error',
      headers: { 'Content-Type': 'text/html' },
    }))

    await expect(apiRequest('/feed/projects')).rejects.toMatchObject({
      title: 'Internal Server Error',
      status: 500,
      code: 'HTTP_500',
    })
  })

  it.each([502, 503, 504])('reports a %i from a gateway as the API being unreachable', async (status) => {
    fetchMock.mockResolvedValue(new Response('', { status, statusText: 'Bad Gateway' }))

    await expect(apiRequest('/dev/token', { method: 'POST' })).rejects.toMatchObject({
      title: 'Cannot reach the server',
      status,
      code: 'API_UNAVAILABLE',
    })
  })

  it('keeps the API\'s own Problem body on a 503', async () => {
    fetchMock.mockResolvedValue(jsonResponse(
      { title: 'Service Unavailable', status: 503, code: 'MAINTENANCE' },
      503,
      'application/problem+json',
    ))

    await expect(apiRequest('/tags')).rejects.toMatchObject({ title: 'Service Unavailable', code: 'MAINTENANCE' })
  })

  it('reports a network failure as NETWORK_ERROR', async () => {
    fetchMock.mockRejectedValue(new TypeError('Failed to fetch'))

    await expect(apiRequest('/tags')).rejects.toMatchObject({ status: 0, code: 'NETWORK_ERROR' })
  })

  it('returns the shared project from the share endpoint', async () => {
    const project = {
      id: '3fa85f64-5717-4562-b3fc-2c963f66afa6',
      groupId: 'a8bea085-e3d3-41c0-8261-ea01419d1a70',
      title: 'First EP Recording',
      progressStage: 'COMPLETED',
      isShared: true,
    }
    fetchMock.mockResolvedValue(jsonResponse(project, 200))

    await expect(apiRequest(`/projects/${project.id}/share`, { method: 'POST', token: 't' })).resolves.toEqual(project)
  })

  it('returns undefined for 204 No Content', async () => {
    fetchMock.mockResolvedValue(new Response(null, { status: 204 }))

    await expect(apiRequest('/resource', { method: 'DELETE', token: 't' })).resolves.toBeUndefined()
  })
})

describe('toApiError', () => {
  it('keeps an ApiError and wraps anything else', () => {
    const apiError = new ApiError({ title: 'Not Found', status: 404, code: 'NOT_FOUND' })
    expect(toApiError(apiError)).toBe(apiError)
    expect(toApiError(new Error('boom'))).toMatchObject({ code: 'UNEXPECTED_ERROR', detail: 'boom' })
  })
})

describe('apiRequest after a 401 (onUnauthorized)', () => {
  const unauthorized = () => problemResponse(401, 'INVALID_TOKEN', 'Unauthorized')

  it('asks for a new token once and repeats the request with it', async () => {
    fetchMock.mockResolvedValueOnce(unauthorized()).mockResolvedValueOnce(jsonResponse({ id: 'p1' }, 201))
    const onUnauthorized = vi.fn(async () => 'fresh')

    const result = await apiRequest('/profiles', { method: 'POST', body: {}, token: 'old', onUnauthorized })

    expect(result).toEqual({ id: 'p1' })
    expect(onUnauthorized).toHaveBeenCalledTimes(1)
    expect(fetchMock).toHaveBeenCalledTimes(2)
    const sent = fetchMock.mock.calls.map(([, init]) => (init?.headers as Record<string, string>).Authorization)
    expect(sent).toEqual(['Bearer old', 'Bearer fresh'])
  })

  it('throws the 401 when no new token can be had', async () => {
    fetchMock.mockResolvedValue(unauthorized())

    await expect(apiRequest('/profiles', { method: 'POST', token: 'old', onUnauthorized: async () => null }))
      .rejects.toMatchObject({ status: 401, code: 'INVALID_TOKEN' })
    expect(fetchMock).toHaveBeenCalledTimes(1)
  })

  it('does not try a second time when the repeated request is rejected again', async () => {
    fetchMock.mockResolvedValue(unauthorized())
    const onUnauthorized = vi.fn(async () => 'fresh')

    await expect(apiRequest('/profiles', { method: 'POST', token: 'old', onUnauthorized }))
      .rejects.toMatchObject({ status: 401 })
    expect(onUnauthorized).toHaveBeenCalledTimes(1)
    expect(fetchMock).toHaveBeenCalledTimes(2)
  })

  it('leaves other errors alone', async () => {
    fetchMock.mockResolvedValue(problemResponse(403, 'FORBIDDEN', 'Forbidden'))
    const onUnauthorized = vi.fn(async () => 'fresh')

    await expect(apiRequest('/groups/g1/members', { method: 'POST', token: 'old', onUnauthorized }))
      .rejects.toMatchObject({ status: 403 })
    expect(onUnauthorized).not.toHaveBeenCalled()
  })

  it('does nothing for a request that carried no token, such as a failed login', async () => {
    fetchMock.mockResolvedValue(problemResponse(401, 'BAD_CREDENTIALS', 'Unauthorized'))
    const onUnauthorized = vi.fn(async () => 'fresh')

    await expect(apiRequest('/auth/login', { method: 'POST', body: {}, onUnauthorized }))
      .rejects.toMatchObject({ code: 'BAD_CREDENTIALS' })
    expect(onUnauthorized).not.toHaveBeenCalled()
    expect(fetchMock).toHaveBeenCalledTimes(1)
  })

  it('renews the session for a private GET request too', async () => {
    fetchMock.mockResolvedValueOnce(unauthorized()).mockResolvedValueOnce(jsonResponse([]))

    await expect(apiRequest('/join-requests/sent', { token: 'old', isPrivate: true, onUnauthorized: async () => 'fresh' }))
      .resolves.toEqual([])
    expect(lastHeaders()).toHaveProperty('Authorization', 'Bearer fresh')
  })

  it('does nothing for public GET requests, which carry no token', async () => {
    fetchMock.mockResolvedValue(unauthorized())
    const onUnauthorized = vi.fn(async () => 'fresh')

    await expect(apiRequest('/tags', { token: 'old', onUnauthorized })).rejects.toMatchObject({ status: 401 })
    expect(onUnauthorized).not.toHaveBeenCalled()
  })
})
