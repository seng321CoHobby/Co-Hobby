# Co-Hobby web app (frontend)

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
| Styles | Plain CSS ported from the prototypes (`docs/figma/src/styles.css`) |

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
| `VITE_DEV_SIGN_IN` | unset | `true` keeps the dev sign-in in a production build (for the course demo, #72) |

Both are read when the app is built, so set them before `npm run build`.

## Signing in during development

The top bar shows a **Dev sign-in** button in `npm run dev`. It gets a test token from the
backend's demo sign-in (`POST /api/v1/dev/token`, see the profiles in
[`backend/README.md`](../backend/README.md) for how to switch it on) and keeps it in
`sessionStorage` until the token expires, you choose **Sign out**, or you close the tab. Each click
signs in as a new random user. Production builds leave the button out unless `VITE_DEV_SIGN_IN=true`
is set.

**Course demo only.** `VITE_DEV_SIGN_IN=true` requires the backend's `demo` profile with
`COHOBBY_DEMO_SIGN_IN_ENABLED=true`. Anyone who can reach that backend can get a token for any user
ID without a registered account and act as that user, including as a group owner. Use this setup only for the course demo (#72) with demo data. For a real
deployment, use the backend's `prod` profile and leave `VITE_DEV_SIGN_IN` unset.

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

Each route shows a placeholder page until its story replaces it. The routes are a starting point:
if a flow needs another one (for example a project page by ID for US-06), add it to `src/screens.ts`
and to this table.

- The API has no single-group endpoint, so Group Detail gets the group selected on Group Search,
  e.g. through React Router state: ``navigate(`/groups/${id}`, { state: group })``.
- `updateProjectProgress` and `shareProject` need the project ID, which `createProject` returns.

## Code layout

```
src/
├── api/          client.ts (fetch wrapper, ApiError), useApi.ts (client bound to the signed-in user)
├── auth/         AuthProvider, useAuth, dev token request
├── components/   ProblemAlert, DevSignIn, ScreenPlaceholder
├── layout/       AppShell (top bar + tabs), UserMenu
├── pages/        one component per screen
├── styles/       app.css
├── test/         test setup and helpers
├── screens.ts    route table (path, Figma frame, page)
└── App.tsx       routes
```

## Building a screen

1. Replace the placeholder in `src/pages/<Screen>Page.tsx`. Start from the prototype HTML in
   `docs/figma/src/`: the class names (`btn`, `field`, `alert`, `status`, `tbl` and so on) exist in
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

   GET requests never send the token: the read operations (`getTags`, `listAvailableGroups`,
   `getSharedProjectsFeed`) are public.
3. Add a component test next to the page (`<Screen>Page.test.tsx`) and keep `npm run lint`,
   `npm test` and `npm run build` passing.

The TypeScript settings use `erasableSyntaxOnly`, so `enum` and constructor parameter properties
do not compile. Use string unions instead, e.g. `type ProgressStage = 'PLANNING' | 'WEEK_1' | 'WEEK_2' | 'COMPLETED'`.

## Deploying

`npm run build` writes static files to `dist/`. The app uses browser routes, so the web server must
answer unknown paths such as `/groups/new` with `dist/index.html` (single-page app fallback);
otherwise a page reload returns 404. `npm run preview` already does this.

## Versions

TypeScript is pinned to 6.0 because typescript-eslint does not support TypeScript 7 yet. Move to 7
when it does.
