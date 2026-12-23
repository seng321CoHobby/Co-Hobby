import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { jsonResponse, problemResponse, USER_ID } from '../test/renderApp.tsx'
import { refreshSession } from './refresh.ts'

const AUTH = { accessToken: 'access-2', tokenType: 'Bearer', userId: USER_ID, expiresAt: '2099-01-01T00:00:00Z' }
const fetchMock = vi.fn<typeof fetch>()

beforeEach(() => {
  fetchMock.mockReset()
  vi.stubGlobal('fetch', fetchMock)
})

afterEach(() => {
  Reflect.deleteProperty(navigator, 'locks')
})

describe('refreshSession', () => {
  it('posts to /auth/refresh without a body or a token', async () => {
    fetchMock.mockResolvedValue(jsonResponse(AUTH))

    await expect(refreshSession()).resolves.toEqual(AUTH)

    const [url, init] = fetchMock.mock.calls[0]
    expect(url).toBe('/api/v1/auth/refresh')
    expect(init?.method).toBe('POST')
    expect(init?.body).toBeUndefined()
    expect(init?.headers).not.toHaveProperty('Authorization')
  })

  it('sends one request when several callers ask at the same time', async () => {
    let answer: (response: Response) => void = () => {}
    fetchMock.mockImplementation(() => new Promise<Response>((resolve) => { answer = resolve }))

    const first = refreshSession()
    const second = refreshSession()
    const third = refreshSession()
    answer(jsonResponse(AUTH))

    await expect(Promise.all([first, second, third])).resolves.toEqual([AUTH, AUTH, AUTH])
    expect(fetchMock).toHaveBeenCalledTimes(1)
  })

  it('allows the next refresh once the first one is over, also after a failure', async () => {
    fetchMock.mockResolvedValueOnce(problemResponse(401, 'INVALID_REFRESH_TOKEN', 'Unauthorized'))
    fetchMock.mockResolvedValueOnce(jsonResponse(AUTH))

    await expect(refreshSession()).rejects.toMatchObject({ status: 401, code: 'INVALID_REFRESH_TOKEN' })
    await expect(refreshSession()).resolves.toEqual(AUTH)
    expect(fetchMock).toHaveBeenCalledTimes(2)
  })

  it('runs inside a Web Lock, so two tabs never refresh at the same time', async () => {
    fetchMock.mockResolvedValue(jsonResponse(AUTH))
    const request = vi.fn(async (_name: string, task: () => Promise<unknown>) => task())
    Object.defineProperty(navigator, 'locks', { value: { request }, configurable: true })

    await refreshSession()

    expect(request).toHaveBeenCalledTimes(1)
    expect(request.mock.calls[0][0]).toBe('cohobby-refresh')
    expect(fetchMock).toHaveBeenCalledTimes(1)
  })

  it('does not send the request before the lock is granted', async () => {
    fetchMock.mockResolvedValue(jsonResponse(AUTH))
    let grant: () => void = () => {}
    const request = vi.fn((_name: string, task: () => Promise<unknown>) =>
      new Promise((resolve) => { grant = () => resolve(task()) }))
    Object.defineProperty(navigator, 'locks', { value: { request }, configurable: true })

    const refreshing = refreshSession()
    await Promise.resolve()
    expect(fetchMock).not.toHaveBeenCalled()

    grant()
    await refreshing
    expect(fetchMock).toHaveBeenCalledTimes(1)
  })

  it('still refreshes in a browser without Web Locks', async () => {
    fetchMock.mockResolvedValue(jsonResponse(AUTH))
    expect(navigator.locks).toBeUndefined()

    await expect(refreshSession()).resolves.toEqual(AUTH)
  })
})
