# Test Report

**Course:** SENG 321 Software Engineering
**Team:** 19
**Project:** Collabio (formerly Co-Hobby)
**Phase:** Final Submission
**Status:** Final figures of 2026-12-25, from the CI run on `develop` at `cbfed50`, with every user story (US-01 to US-09) included. Authored by @yigitozkaya07 (Issue #114, QA-04); contributor @bakicanerdogan; reviewer @sengProje64. §4 links the CI run. The Sprint 3 version of this report is in the [`sprint-3`](https://github.com/seng321CoHobby/Co-Hobby/blob/sprint-3/docs/12-test-report.md) tag.

## 1. Summary

| Measure | Result | Target |
|---|---|---|
| Backend line coverage, overall | **94.9%** (654/689) | 50% (assignment minimum, build gate) |
| Backend line coverage, `com.cohobby.service` | **99.0%** (283/286) | 70% (NFR-M-02, reported) |
| Frontend line coverage | **97.58%** (727/745) | no gate |
| Backend tests | 382 pass (308 unit and web, 74 integration), 0 skipped, 0 fail | 0 failures |
| Frontend tests | 234 pass, 0 fail | 0 failures |
| End-to-end tests | 9 pass, 0 fail | 0 failures |

No test is skipped: the 401 checks run on every secured operation of the contract and the 403 checks
on every OWNER-only one (§5).

### 1.1 With join requests (`v1.2.0`)

The figures in this report are those of `v1.0.0`. The redesigned UI (#155) and join requests (US-10, US-11,
#159) came later. The figures with both, from CI [run 52113467031](https://github.com/seng321CoHobby/Co-Hobby/actions/runs/52113467031):

| Measure | Result |
|---|---|
| Backend line coverage, overall | **95.6%** (778/814) |
| Backend line coverage, `com.cohobby.service` | **99.2%** (362/365) |
| Frontend line coverage | **97.71%** |
| Backend tests | 456 pass (353 unit and web, 103 integration), 0 skipped, 0 fail |
| Frontend tests | 253 pass, 0 fail |
| End-to-end tests | 10 pass, 0 fail |

Join requests are tested by `JoinRequestApiIT` (the rules against PostgreSQL), `JoinRequestApiMockMvcTest`,
the component tests of the screens, and `join-request.spec.ts` (an owner and two hobbyists in the browser).
The 401 and 403 checks of §5 cover the new operations too.

## 2. Test strategy

| Layer | Tools | What it checks | Runs in |
|---|---|---|---|
| Backend unit | JUnit 5, Mockito | Business rules in the services, the link validator, the error handler | `./mvnw test` (Surefire) |
| Backend web | `@WebMvcTest`, MockMvc | Status codes, validation, JSON and security of each endpoint, with mocked services | `./mvnw test` (Surefire) |
| Backend integration (`*IT`) | Spring Boot Test, Testcontainers PostgreSQL 16 | The whole application with the real schema and constraints | `./mvnw verify` (Failsafe) |
| Frontend component | Vitest, Testing Library | Screens as a user sees them, with a fake API | `npm test` |
| End-to-end | Playwright (Chromium), Docker Compose | The web app, nginx, the API and PostgreSQL together, used through the browser | `npm test` in `e2e/`, CI job `e2e` |

Rules that hold for the whole API are tested once, from `api/openapi.yaml` itself, so a new
operation in the contract is covered without a copied list. Shared helpers are in
`backend/src/test/java/com/cohobby/support/`: `TestTokens`, `TestData`, `ProblemAssertions`,
`OpenApiContract`, `AllControllersWebMvcTest` and `PostgresIntegrationTest`.

## 3. Number of tests per layer

| Layer | Test classes | Tests |
|---|---|---|
| Backend unit | `GroupServiceTest` (25), `ProfileServiceTest` (25), `GroupMembershipServiceTest` (11), `ProjectServiceTest` (24), `ProgressStageTest` (23), `RefreshTokenServiceTest` (11), `AccessTokenServiceTest` (4), `TagServiceTest` (1), `HttpUrlValidatorTest` (27), `GlobalExceptionHandlerTest` (3) | 154 |
| Backend web | `WriteEndpointAuthMatrixTest` (37), `ProfileApiMockMvcTest` (28), `GroupApiMockMvcTest` (22), `GroupMemberApiMockMvcTest` (15), `ProjectApiMockMvcTest` (34), `ProblemSchemaContractTest` (9), `SecurityBoundaryMockMvcTest` (7), `DemoSignInSwitchTest` (2) | 154 |
| Backend integration | `AuthApiIT` (22), `SecurityBoundaryIT` (15), `OwnerOnlyMatrixIT` (13), `ProfileApiIT` (9), `SchemaMigrationIT` (5), `GroupMemberApiIT` (4), `GroupApiIT` (3), `GroupSearchApiIT` (3) | 74 |
| Frontend component | 19 test files | 234 |
| End-to-end | `auth.spec.ts` (8), `group-project.spec.ts` (1) | 9 |
| **Total** | | **625** |

### 3.1 End-to-end tests

Nothing is mocked, except that two tests change a request or an answer on purpose, as the table says.
Every test creates its own accounts.

| Test | Stories | What it proves |
|---|---|---|
| Registers a new account | US-08, US-09 | The refresh token is in an `httpOnly`, `SameSite=Strict` cookie, and no token is in `localStorage`, `sessionStorage` or a readable cookie. The same e-mail cannot register twice. |
| Logs out and logs in again | US-08, US-09 | A wrong password gives 401 and no session; the right one signs in. |
| Protected page while signed out | US-09 | `/groups/new` leads to Login, and back to Create group after logging in. |
| Session after a reload | US-08, US-09 | The session is restored, and the refresh token is replaced. |
| Lost refresh answer | US-08, US-09 | A browser that still has the token replaced a moment ago stays signed in. |
| Rejected access token | US-09 | With a broken token on the first request: one refresh, then the request is repeated and succeeds (401, 200, 201). |
| Server failure during a refresh | US-09 | With a 503 as the answer of the refresh: the form and the session are kept, and sending the form again works. |
| Log out | US-08 | A copy of the old cookie cannot open the session again (401). |
| The whole flow | US-01 to US-07 | An owner, a member and a signed-out visitor: two profiles, a group with open roles, the search, the member assignment, every stage up to COMPLETED, sharing, and the public feed. |

## 4. Coverage

Backend figures are JaCoCo line coverage over the unit and integration tests together.

| Package | Line coverage |
|---|---|
| `com.cohobby.service` | 99.0% (283/286) |
| `com.cohobby.controller` | 100.0% (62/62) |
| `com.cohobby.config` | 100.0% (69/69) |
| `com.cohobby.domain` | 94.9% (167/176) |
| `com.cohobby.dto` | 90.9% (20/22) |
| `com.cohobby.error` | 73.2% (52/71) |
| `com.cohobby` (main class) | 33.3% (1/3) |
| **Overall** | **94.9% (654/689)** |

The build fails below 50% overall (`jacoco.line.minimum` in `backend/pom.xml`). A service-layer
figure below 70% only raises a warning.

**Where the figures come from.** All of them are from the CI run on `develop` at `cbfed50`, which is
green: [run 51799680627](https://github.com/seng321CoHobby/Co-Hobby/actions/runs/51799680627).
Its artifacts hold the full reports: `backend-coverage-report` (JaCoCo), `backend-test-reports`,
`frontend-coverage-report` and `playwright-report` (E2E).

## 5. Requirements covered by cross-cutting tests

| Requirement | Test | Status |
|---|---|---|
| NFR-S-01: secured operations answer 401 without a valid token | `WriteEndpointAuthMatrixTest` (6 operations × 5 bad tokens), `SecurityBoundaryIT` | ✅ All 6 operations |
| NFR-S-02: OWNER-only operations answer 403 to a member and to an unrelated user | `OwnerOnlyMatrixIT` | ✅ All 4 operations |
| US-08: registration, login, refresh, reuse of an old refresh token and logout | `AuthApiIT` (22 tests against PostgreSQL), `RefreshTokenServiceTest`, `auth.spec.ts` | ✅ All four operations |
| NFR-R-02: error responses match the `Problem` schema | `ProblemSchemaContractTest`, and `ProblemAssertions.problem(code)` in the two matrix tests | ✅ 400, 401, 403, 404, 405, 409, 415 |

Each matrix was also checked the other way round: with the security rule or the owner check
removed on purpose, the matching tests fail.

## 6. How to reproduce

```bash
cd backend && ./mvnw -B clean verify        # needs Docker; report: target/site/jacoco/index.html
cd frontend && npm ci && npm test -- --coverage
```

The E2E tests need the running stack, from the repository root ([`e2e/README.md`](../e2e/README.md)):

```bash
docker compose up -d --build --wait
cd e2e && npm ci && npx playwright install chromium && npm test
```

Without Docker the integration tests are skipped, so the coverage is lower. CI checks first that
Docker is available, so there they always run.

## 7. Known gaps

- `com.cohobby.error` has the lowest coverage of the larger packages (73.2%).
- The E2E tests run in Chromium only, at desktop size. Other browsers and phone sizes are not
  tested automatically.
- The E2E tests do not wait for a real access token to expire (15 minutes). They send a broken token
  instead, which the API rejects with the same 401.
- Checkstyle, SpotBugs and Schemathesis are planned in `07-nfr-quality-measures.md` but do not run
  in CI yet.
- On 2026-12-13 one local frontend run had 10 failing tests. The same code passed in CI and in 9
  repeated local runs, also under CPU load and after a clean install. The cause is not known.
- The backend CI job failed twice on `develop` before any test started, because the runner could not
  download Maven. Running the job again was enough.
