import { render } from '@testing-library/react'
import { MemoryRouter, type InitialEntry } from 'react-router'
import App from '../App.tsx'
import { AuthProvider } from '../auth/AuthProvider.tsx'
import { takeTestSession } from './session.ts'

/**
 * Renders the whole app at a given path, as the browser would after navigating there. Pass
 * `{ pathname, search, state }` to arrive with router state, as after clicking a Link. Call
 * signInForTest() first to start signed in.
 */
export function renderApp(path: InitialEntry = '/') {
  return render(
    <MemoryRouter initialEntries={[path]}>
      <AuthProvider initialSession={takeTestSession()}>
        <App />
      </AuthProvider>
    </MemoryRouter>,
  )
}

/** A fetch Response with a JSON body. */
export function jsonResponse(body: unknown, status = 200, contentType = 'application/json'): Response {
  return new Response(JSON.stringify(body), { status, headers: { 'Content-Type': contentType } })
}

/** A problem+json error response, as the API sends for 400, 401, 403, 404 and 409. */
export function problemResponse(status: number, code: string, title: string, detail?: string): Response {
  return jsonResponse({ title, status, code, detail }, status, 'application/problem+json')
}

export const GROUP_ID = '5b1c2d3e-4f50-4a6b-8c7d-9e0f1a2b3c4d'
export const PROJECT_ID = '0f9e8d7c-6b5a-4c3d-9e2f-1a0b9c8d7e6f'
export const USER_ID = '3fa85f64-5717-4562-b3fc-2c963f66afa6'
