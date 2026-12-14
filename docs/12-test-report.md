# Test Report

**Course:** SENG 321 Software Engineering
**Team:** 19
**Project:** Co-Hobby
**Sprint:** 3
**Status:** Figures of 2026-12-13, with all stories (US-01 to US-07) and the deployment (#72): the code released to `main` with PR #97 (`de7ede7`). Authored by @yigitozkaya07 (Issue #71, QA-02); reviewer @sengProje64. §4 links the release CI run.

## 1. Summary

| Measure | Result | Target |
|---|---|---|
| Backend line coverage, overall | **94.1%** (512/544) | 50% (assignment minimum, build gate) |
| Backend line coverage, `com.cohobby.service` | **100.0%** (207/207) | 70% (NFR-M-02, reported) |
| Frontend line coverage | **97.25%** | no gate |
| Backend tests | 342 pass, 0 skipped, 0 fail | 0 failures |
| Frontend tests | 141 pass, 0 fail | 0 failures |

No test is skipped: the 401 checks run on every secured operation of the contract and the 403 checks
on every OWNER-only one (§5).

## 2. Test strategy

| Layer | Tools | What it checks | Runs in |
|---|---|---|---|
| Backend unit | JUnit 5, Mockito | Business rules in the services, the link validator, the error handler | `./mvnw test` (Surefire) |
| Backend web | `@WebMvcTest`, MockMvc | Status codes, validation, JSON and security of each endpoint, with mocked services | `./mvnw test` (Surefire) |
| Backend integration (`*IT`) | Spring Boot Test, Testcontainers PostgreSQL 16 | The whole application with the real schema and constraints | `./mvnw verify` (Failsafe) |
| Frontend component | Vitest, Testing Library | Screens as a user sees them, with a fake API | `npm test` |

Rules that hold for the whole API are tested once, from `api/openapi.yaml` itself, so a new
operation in the contract is covered without a copied list. Shared helpers are in
`backend/src/test/java/com/cohobby/support/`: `TestTokens`, `TestData`, `ProblemAssertions`,
`OpenApiContract`, `AllControllersWebMvcTest` and `PostgresIntegrationTest`.

## 3. Number of tests per layer

| Layer | Test classes | Tests |
|---|---|---|
| Backend unit | `GroupServiceTest` (25), `ProfileServiceTest` (25), `GroupMembershipServiceTest` (11), `ProjectServiceTest` (24), `ProgressStageTest` (23), `TagServiceTest` (1), `HttpUrlValidatorTest` (27), `GlobalExceptionHandlerTest` (3) | 139 |
| Backend web | `WriteEndpointAuthMatrixTest` (37), `ProfileApiMockMvcTest` (28), `GroupApiMockMvcTest` (22), `GroupMemberApiMockMvcTest` (15), `ProjectApiMockMvcTest` (34), `ProblemSchemaContractTest` (9), `SecurityBoundaryMockMvcTest` (6) | 151 |
| Backend integration | `SecurityBoundaryIT` (15), `OwnerOnlyMatrixIT` (13), `ProfileApiIT` (9), `SchemaMigrationIT` (5), `GroupMemberApiIT` (4), `GroupApiIT` (3), `GroupSearchApiIT` (3) | 52 |
| Frontend component | 14 test files | 141 |
| **Total** | | **483** |

## 4. Coverage

Backend figures are JaCoCo line coverage over the unit and integration tests together.

| Package | Line coverage |
|---|---|
| `com.cohobby.service` | 100.0% (207/207) |
| `com.cohobby.controller` | 100.0% (34/34) |
| `com.cohobby.dto` | 100.0% (17/17) |
| `com.cohobby.config` | 95.3% (61/64) |
| `com.cohobby.domain` | 94.7% (142/150) |
| `com.cohobby.error` | 72.5% (50/69) |
| `com.cohobby` (main class) | 33.3% (1/3) |
| **Overall** | **94.1% (512/544)** |

The build fails below 50% overall (`jacoco.line.minimum` in `backend/pom.xml`). A service-layer
figure below 70% only raises a warning.

**Where the figures come from.** They were measured locally with `./mvnw -B clean verify` and
`npm test -- --coverage` on `develop` at `a9cd344`, which has the same content as `main`
after the release merge (`de7ede7`). The CI run on `main` is green, has the same test counts and
frontend coverage, and passed the backend coverage gate:
[run 49160619459](https://github.com/seng321CoHobby/Co-Hobby/actions/runs/49160619459). Its
artifacts `backend-coverage-report` (JaCoCo), `backend-test-reports` and `frontend-coverage-report`
hold the full reports.

## 5. Requirements covered by cross-cutting tests

| Requirement | Test | Status |
|---|---|---|
| NFR-S-01: secured operations answer 401 without a valid token | `WriteEndpointAuthMatrixTest` (6 operations × 5 bad tokens), `SecurityBoundaryIT` | ✅ All 6 operations |
| NFR-S-02: OWNER-only operations answer 403 to a member and to an unrelated user | `OwnerOnlyMatrixIT` | ✅ All 4 operations |
| NFR-R-02: error responses match the `Problem` schema | `ProblemSchemaContractTest`, and `ProblemAssertions.problem(code)` in the two matrix tests | ✅ 400, 401, 403, 404, 405, 409, 415 |

Each matrix was also checked the other way round: with the security rule or the owner check
removed on purpose, the matching tests fail.

## 6. How to reproduce

```bash
cd backend && ./mvnw -B clean verify        # needs Docker; report: target/site/jacoco/index.html
cd frontend && npm ci && npm test -- --coverage
```

Without Docker the integration tests are skipped, so the coverage is lower. CI checks first that
Docker is available, so there they always run.

## 7. Known gaps

- `com.cohobby.error` has the lowest coverage of the larger packages (72.5%).
- There is no automated end-to-end browser test. The flow through the UI is checked by hand in the
  MVP acceptance check (#73).
- Checkstyle, SpotBugs and Schemathesis are planned in `07-nfr-quality-measures.md` but do not run
  in CI yet.
- On 2026-12-13 one local frontend run had 10 failing tests. The same code passed in CI and in 9
  repeated local runs, also under CPU load and after a clean install. The cause is not known.
- The backend CI job failed twice on `develop` before any test started, because the runner could not
  download Maven. Running the job again was enough.
