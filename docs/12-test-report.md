# Test Report

**Course:** SENG 321 Software Engineering
**Team:** 19
**Project:** Co-Hobby
**Sprint:** 3
**Status:** Interim figures of 2026-12-13, with US-01 to US-05 on `develop`. Authored by @yigitozkaya07 (Issue #71, QA-02); reviewer @sengProje64. §3 and §4 are to be updated from the release CI run once US-06 and US-07 are merged.

## 1. Summary

| Measure | Result | Target |
|---|---|---|
| Backend line coverage, overall | **93.8%** (468/499) | 50% (assignment minimum, build gate) |
| Backend line coverage, `com.cohobby.service` | **100.0%** (187/187) | 70% (NFR-M-02, reported) |
| Frontend line coverage | **98.3%** | no gate |
| Backend tests | 277: 271 pass, 6 skipped, 0 fail | 0 failures |
| Frontend tests | 118 pass, 0 fail | 0 failures |

The 6 skipped tests check the OWNER-only rule on operations that have no controller on `develop`
yet (US-06, US-07). They run without any change once those stories are merged (§5).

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
| Backend unit | `GroupServiceTest` (25), `ProfileServiceTest` (25), `GroupMembershipServiceTest` (11), `ProjectServiceTest` (4), `TagServiceTest` (1), `HttpUrlValidatorTest` (27), `GlobalExceptionHandlerTest` (3) | 96 |
| Backend web | `WriteEndpointAuthMatrixTest` (37), `ProfileApiMockMvcTest` (28), `GroupApiMockMvcTest` (22), `GroupMemberApiMockMvcTest` (15), `ProjectApiMockMvcTest` (12), `ProblemSchemaContractTest` (9), `SecurityBoundaryMockMvcTest` (6) | 129 |
| Backend integration | `SecurityBoundaryIT` (15), `OwnerOnlyMatrixIT` (13, of which 6 skipped), `ProfileApiIT` (9), `SchemaMigrationIT` (5), `GroupMemberApiIT` (4), `GroupApiIT` (3), `GroupSearchApiIT` (3) | 52 |
| Frontend component | 12 test files | 118 |
| **Total** | | **395** |

## 4. Coverage

Backend figures are JaCoCo line coverage over the unit and integration tests together.

| Package | Line coverage |
|---|---|
| `com.cohobby.service` | 100.0% (187/187) |
| `com.cohobby.controller` | 100.0% (27/27) |
| `com.cohobby.dto` | 100.0% (16/16) |
| `com.cohobby.config` | 95.3% (61/64) |
| `com.cohobby.domain` | 94.7% (126/133) |
| `com.cohobby.error` | 72.5% (50/69) |
| `com.cohobby` (main class) | 33.3% (1/3) |
| **Overall** | **93.8% (468/499)** |

The build fails below 50% overall (`jacoco.line.minimum` in `backend/pom.xml`). A service-layer
figure below 70% only raises a warning.

**Where the figures come from.** They were measured locally with `./mvnw -B clean verify` and
`npm test -- --coverage` on the branch of this report, whose application code is the same as
`develop` at `8d1dd93`. The CI run of that commit is green and passed the coverage gate:
[run 49141903984](https://github.com/seng321CoHobby/Co-Hobby/actions/runs/49141903984). Its
artifacts `backend-coverage-report` (JaCoCo), `backend-test-reports` and `frontend-coverage-report`
hold the full reports. That run has 13 integration tests fewer, because `OwnerOnlyMatrixIT` is
added together with this report.

## 5. Requirements covered by cross-cutting tests

| Requirement | Test | Status |
|---|---|---|
| NFR-S-01: secured operations answer 401 without a valid token | `WriteEndpointAuthMatrixTest` (6 operations × 5 bad tokens), `SecurityBoundaryIT` | ✅ All 6 operations |
| NFR-S-02: OWNER-only operations answer 403 to a member and to an unrelated user | `OwnerOnlyMatrixIT` | 🟡 `addGroupMember` and `createProject` checked; `updateProjectProgress` and `shareProject` are skipped until US-06 and US-07 are merged |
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
