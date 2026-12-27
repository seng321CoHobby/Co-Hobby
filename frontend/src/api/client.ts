/**
 * Shared client for the Co-Hobby REST API (api/openapi.yaml, served under /api/v1).
 *
 * - Write requests (POST, PATCH, PUT, DELETE) carry the Bearer token when one is given. GET requests
 *   do so only when they are marked as private, because most read operations are public.
 * - Error responses use the Problem schema (application/problem+json). They are thrown as
 *   ApiError, so screens can show title, detail and code without parsing anything.
 */

import { withoutTrailingSlashes } from '../trailingSlashes.ts'

export const API_BASE_URL = withoutTrailingSlashes(import.meta.env.VITE_API_BASE_URL ?? '/api/v1')

export type HttpMethod = 'GET' | 'POST' | 'PATCH' | 'PUT' | 'DELETE'

/** The Problem schema from api/openapi.yaml. */
export interface Problem {
  title: string
  status: number
  code: string
  detail?: string
}

export class ApiError extends Error implements Problem {
  readonly title: string
  readonly status: number
  readonly code: string
  readonly detail?: string

  constructor(problem: Problem) {
    super(problem.detail ?? problem.title)
    this.name = 'ApiError'
    this.title = problem.title
    this.status = problem.status
    this.code = problem.code
    this.detail = problem.detail
  }
}

export interface RequestOptions {
  method?: HttpMethod
  body?: unknown
  /** Bearer token; sent on write requests and private GET requests only. */
  token?: string | null
  /** Marks a GET request for the user's own data, such as their join requests. */
  isPrivate?: boolean
  /**
   * Called once when a request that carried a token gets a 401, normally to refresh the
   * session. Return a new token to repeat the request with it, or null to give up and throw the 401.
   */
  onUnauthorized?: () => Promise<string | null>
  signal?: AbortSignal
}

/** Whether the request carries the token, if there is one. */
function needsToken({ method = 'GET', isPrivate = false }: RequestOptions): boolean {
  return method !== 'GET' || isPrivate
}

export async function apiRequest<T>(path: string, options: RequestOptions = {}): Promise<T> {
  try {
    return await send<T>(path, options, options.token)
  } catch (error) {
    if (error instanceof ApiError && error.status === 401 && needsToken(options) && options.token && options.onUnauthorized) {
      const freshToken = await options.onUnauthorized()
      if (freshToken) {
        // Only one retry: a second 401 is final.
        return await send<T>(path, options, freshToken)
      }
    }
    throw error
  }
}

async function send<T>(path: string, options: RequestOptions, token: string | null | undefined): Promise<T> {
  const method = options.method ?? 'GET'
  const headers: Record<string, string> = { Accept: 'application/json, application/problem+json' }
  if (options.body !== undefined) {
    headers['Content-Type'] = 'application/json'
  }
  if (needsToken(options) && token) {
    headers.Authorization = `Bearer ${token}`
  }

  let response: Response
  try {
    response = await fetch(`${API_BASE_URL}${path}`, {
      method,
      headers,
      body: options.body === undefined ? undefined : JSON.stringify(options.body),
      signal: options.signal,
    })
  } catch (error) {
    if (error instanceof DOMException && error.name === 'AbortError') {
      throw error
    }
    throw new ApiError({
      title: 'Cannot reach the server',
      status: 0,
      code: 'NETWORK_ERROR',
      detail: 'Check your connection and that the API is running, then try again.',
    })
  }

  if (!response.ok) {
    throw await toProblemError(response)
  }
  if (response.status === 204) {
    return undefined as T
  }
  return (await response.json()) as T
}

async function toProblemError(response: Response): Promise<ApiError> {
  const contentType = response.headers.get('Content-Type') ?? ''
  if (contentType.includes('json')) {
    try {
      const body = (await response.json()) as Partial<Problem>
      if (typeof body.title === 'string' && typeof body.code === 'string') {
        return new ApiError({
          title: body.title,
          status: typeof body.status === 'number' ? body.status : response.status,
          code: body.code,
          detail: typeof body.detail === 'string' ? body.detail : undefined,
        })
      }
    } catch {
      // Not valid JSON: fall through to the generic errors below.
    }
  }
  // A gateway answered instead of the API, e.g. the dev server proxy while the backend is down.
  if (response.status === 502 || response.status === 503 || response.status === 504) {
    return new ApiError({
      title: 'Cannot reach the server',
      status: response.status,
      code: 'API_UNAVAILABLE',
      detail: 'The API did not answer. Check that the backend is running, then try again.',
    })
  }
  return new ApiError({
    title: response.statusText || 'Request failed',
    status: response.status,
    code: `HTTP_${response.status}`,
  })
}

/** Turns anything caught from a request into an ApiError, for code that only shows errors. */
export function toApiError(error: unknown): ApiError {
  if (error instanceof ApiError) {
    return error
  }
  return new ApiError({
    title: 'Something went wrong',
    status: 0,
    code: 'UNEXPECTED_ERROR',
    detail: error instanceof Error ? error.message : undefined,
  })
}
