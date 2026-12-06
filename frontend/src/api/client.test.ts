import { beforeEach, describe, expect, it, vi } from 'vitest'
import { jsonResponse } from '../test/renderApp.tsx'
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

  it('never sends the token on GET requests', async () => {
    fetchMock.mockResolvedValue(jsonResponse([]))

    await apiRequest('/groups?category=Music', { token: 'secret' })

    expect(lastHeaders()).not.toHaveProperty('Authorization')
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
