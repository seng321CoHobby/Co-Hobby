# End-to-end tests

Playwright tests (#114) that use the web app in a real browser (Chromium) against the whole
Docker Compose stack: nginx, the API and PostgreSQL. Nothing is mocked.

| File | What it covers |
|---|---|
| `tests/auth.spec.ts` | US-08, US-09: register, log in, wrong password, return to the requested page after login, session restore after a reload, token refresh after a `401`, a lost refresh answer, a server failure during a refresh, log out |
| `tests/group-project.spec.ts` | US-01 to US-07 in one flow with an owner, a member and a signed-out visitor: profiles, group, search, member assignment, stages, sharing, public feed |
| `tests/join-request.spec.ts` | US-10, US-11: two hobbyists ask for the same role, the owner approves one and the other is closed, the numbers in the top bar, a denial |

## Run

From the repository root, start the stack and wait until it is healthy:

```bash
docker compose up -d --build --wait
```

Then, in `e2e/` (Node.js 22 or later):

```bash
npm ci
npx playwright install chromium
npm test
npm run report
```

- Set `E2E_BASE_URL` to test another address than `http://localhost:3000`. Do not point it at the
  public demo: the tests create accounts, groups and a shared project.
- Every test creates its own accounts and names, so the tests can run again on the same database.
  `docker compose down -v` removes their data.

In CI, the `e2e` job runs the same steps and uploads the `playwright-report` artifact (HTML report,
JUnit XML, and a trace and screenshot for a failed test). To read it, unzip it and run
`npx playwright show-report playwright-report`.
