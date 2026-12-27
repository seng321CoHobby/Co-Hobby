# Collabio web app (frontend)

The Web Frontend container from [`docs/08-architecture.md`](../docs/08-architecture.md) §3.2 and
DD-05: a single-page app that renders the first-release screens from
[`docs/09-ui-ux.md`](../docs/09-ui-ux.md) and calls the REST API in [`backend/`](../backend/).
Issue: [#62 ARCH-05](https://github.com/seng321CoHobby/Co-Hobby/issues/62).

| | |
|---|---|
| Language / build | TypeScript, Vite |
| UI | React, React Router |
| Tests | Vitest, React Testing Library (jsdom) |
| Lint | ESLint (typescript-eslint, react-hooks, react-refresh) |
| Styles | Plain CSS in `src/styles/app.css`; colours and fonts are described in `docs/brand/README.md` |

## Prerequisites

- Node.js 22.22+ or 24.15+ (`node -v`; Node 24 LTS recommended). Node 20 is not supported by
  Vitest and jsdom.
- For pages that call the API: the backend running locally (see [backend/README.md](../backend/README.md))

## Commands

Run them inside `frontend/`:

```bash
npm ci            # install the exact versions from package-lock.json
npm run dev       # dev server on http://localhost:5173
npm run lint      # ESLint
npm test          # Vitest, once (npm run test:watch to keep it running)
npm test -- --coverage   # same, plus a coverage report in coverage/ (text, HTML, json-summary)
npm run build     # type-check, then production build into dist/
npm run preview   # serve the production build locally
```

## Running with the backend

`npm run dev` forwards every `/api` request to `http://localhost:8080`, so the app calls
`/api/v1/...` on its own origin and no CORS setup is needed. Start the backend first:

```bash
cd backend
docker compose up -d
SPRING_PROFILES_ACTIVE=dev ./mvnw spring-boot:run   # Windows: $env:SPRING_PROFILES_ACTIVE="dev"; .\mvnw.cmd spring-boot:run
```

| Variable | Default | Purpose |
|---|---|---|
| `VITE_API_BASE_URL` | `/api/v1` | Base URL of the REST API, e.g. the deployed API's URL in a production build |
| `VITE_DEV_SIGN_IN` | unset | `true` adds a "Demo sign-in" button without an account next to Log in (only for the course demo, #72) |

Both are read when the app is built, so set them before `npm run build`.

## Signing in

The top bar offers **Log in** and **Register** (`/login`, `/register`). Both call the account API
(`POST /api/v1/auth/login` and `/auth/register`, US-08) and sign the user in. A new account continues
to Create profile.

- The access token (15 minutes) lives in memory only. It is never written to `localStorage` or
  `sessionStorage`.
- The refresh token is an `httpOnly` cookie that scripts cannot read. After a page reload, the app
  restores the session with `POST /auth/refresh`. A flag in `localStorage` (`cohobby.signed-in`,
  not a secret) tells it whether to try, so a visitor who never signed in sends no request.
- A write request, or a read of the user's own data, that gets a `401` renews the session once and repeats itself
  (`src/api/client.ts`, `src/auth/refresh.ts`). Refreshes never overlap: callers in one tab share a
  single request, and a Web Lock keeps two tabs from refreshing at the same time, because the API
  treats a refresh token that comes back later than 30 seconds after its use as stolen.
- Screens that write something (create profile, create group, assign a member, share a project) and the Requests page
  send a signed-out visitor to Login and bring them back afterwards (`requiresAuth` in
  `src/screens.ts`).
- **Log out** revokes the refresh token and clears the session. If the request does not reach the
  server, the user stays signed in and the page says so, because the cookie would still be valid.
- When the server cannot be reached, the user is not signed out: after a page load a screen that
  needs a login offers **Try again**, and a write request shows the error and keeps the form. The
  refresh request gives up after 10 seconds, so a silent server cannot hold the Web Lock for every
  tab. Only a `401` from `/auth/refresh` ends the session.
- A refresh that was running when the user logged out is cancelled, and a refresh that returns a
  different user than this tab's (another tab of the same browser signed in as someone else) does not
  repeat the request. The page asks the user to reload.
- Reloading the page while a refresh is running can lose the new cookie. The API therefore accepts
  the replaced token for another 30 seconds, so the next page load still finds the session.

The cookie is sent with same-origin requests only, so the app and the API must share one address:
the proxy of `npm run dev` and the nginx of the Docker image both do that. For `npm run dev` the
backend runs with the `dev` profile (see above).

**Course demo only.** A build made with `VITE_DEV_SIGN_IN=true` adds a **Demo sign-in** button that
needs no account. It requires the backend's `demo` profile with `COHOBBY_DEMO_SIGN_IN_ENABLED=true`
(see [`backend/README.md`](../backend/README.md)), signs in as a new random user, and is lost on
reload. Anyone who can reach that backend can get a token for any user ID without a registered
account and act as that user, including as a group owner. Use this setup only for the course demo
(#72) with demo data. For a real deployment, leave `VITE_DEV_SIGN_IN` unset.

## Screens and routes

| Route | Screen (Figma frame) | Story / Use case | Built in |
|---|---|---|---|
| `/` | 01 Feed | US-07 / UC-05 | [#70](https://github.com/seng321CoHobby/Co-Hobby/issues/70) |
| `/profile/new` | 02 Profile Creation | US-01 / UC-01 | [#64](https://github.com/seng321CoHobby/Co-Hobby/issues/64) |
| `/groups` | 03 Group Search | US-03 / UC-03 | [#66](https://github.com/seng321CoHobby/Co-Hobby/issues/66) |
| `/groups/:groupId` | 04 Group Detail | US-03 / UC-03 | [#66](https://github.com/seng321CoHobby/Co-Hobby/issues/66) |
| `/groups/:groupId/members/new` | 05 Member Assignment | US-04 / UC-04 | [#67](https://github.com/seng321CoHobby/Co-Hobby/issues/67) |
| `/groups/:groupId/project` | 06 Milestones | US-05, US-06 / UC-05 | [#68](https://github.com/seng321CoHobby/Co-Hobby/issues/68), [#69](https://github.com/seng321CoHobby/Co-Hobby/issues/69) |
| `/projects/:projectId/share` | 07 Share Project | US-07 / UC-05 | [#70](https://github.com/seng321CoHobby/Co-Hobby/issues/70) |
| `/groups/new` | 08 Create Group | US-02 / UC-02 | [#65](https://github.com/seng321CoHobby/Co-Hobby/issues/65) |
| `/requests` | Requests to join (no Figma frame) | US-10, US-11 / UC-07 | [#159](https://github.com/seng321CoHobby/Co-Hobby/issues/159) |
| `/login` | Login (no Figma frame) | US-09 | [#110](https://github.com/seng321CoHobby/Co-Hobby/issues/110) |
| `/register` | Register (no Figma frame) | US-09 | [#110](https://github.com/seng321CoHobby/Co-Hobby/issues/110) |

The routes are a starting point: if a flow needs another one (for example a project page by ID for
US-06), add it to `src/screens.ts` and to this table.

- The API has no single-group endpoint, so Group Detail gets the group selected on Group Search,
  e.g. through React Router state: ``navigate(`/groups/${id}`, { state: group })``.
- The number next to **Requests** is loaded when the user opens a page or comes back to the browser
  tab. There is no polling and no push.
- `updateProjectProgress` and `shareProject` need the project ID, which `createProject` returns.

## Code layout

```
src/
├── api/          client.ts (fetch wrapper, ApiError), auth.ts (account calls), useApi.ts (client bound to the signed-in user)
├── auth/         AuthProvider, useAuth, refresh (one refresh at a time), RequireAuth, demo token request
├── joinRequests/ the number of new requests and answers for the top bar
├── components/   JoinPanel, UserIdBox, ProblemAlert, TextField, DevSignIn, ScreenPlaceholder
├── layout/       AppShell (top bar + tabs), UserMenu
├── pages/        one component per screen
├── styles/       app.css
├── test/         test setup and helpers
├── screens.ts    route table (path, Figma frame, page)
└── App.tsx       routes
```

## Building a screen

1. Replace the placeholder in `src/pages/<Screen>Page.tsx`. Start from the prototype HTML in
   `docs/figma/src/` for the structure, not the colours: the class names (`btn`, `field`, `alert`, `status`, `tbl` and so on) exist in
   `src/styles/app.css`.
2. Call the API through `useApi()`:

   ```tsx
   const api = useApi()
   const [error, setError] = useState<ApiError | null>(null)

   async function submit(body: NewProfile) {  // NewProfile: type for the schema in api/openapi.yaml
     try {
       await api.post('/profiles', body)       // Bearer token added for you
     } catch (e) {
       setError(toApiError(e))                 // show it with <ProblemAlert error={error} />
     }
   }
   ```

   `api.get` never sends the token, because most read operations (`getTags`, `listAvailableGroups`,
   `getSharedProjectsFeed`) are public. Use `api.getPrivate` for the user's own join requests.
3. If the screen writes data, set `requiresAuth: true` for its route in `src/screens.ts`: a signed-out
   visitor is then sent to Login and brought back afterwards. A `401` from `useApi()` is already
   handled (one session refresh, one retry); a screen only needs to react when the user was signed out.
4. Add a component test next to the page (`<Screen>Page.test.tsx`) and keep `npm run lint`,
   `npm test` and `npm run build` passing. To start a test signed in, call `signInForTest()` from
   `src/test/session.ts` before `renderApp()`.

The TypeScript settings use `erasableSyntaxOnly`, so `enum` and constructor parameter properties
do not compile. Use string unions instead, e.g. `type ProgressStage = 'PLANNING' | 'WEEK_1' | 'WEEK_2' | 'COMPLETED'`.

## Deploying

`npm run build` writes static files to `dist/`. The app uses browser routes, so the web server must
answer unknown paths such as `/groups/new` with `dist/index.html` (single-page app fallback);
otherwise a page reload returns 404. `npm run preview` already does this.

## Versions

TypeScript is pinned to 6.0 because typescript-eslint does not support TypeScript 7 yet. Move to 7
when it does.
