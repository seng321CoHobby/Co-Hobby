# SENG 321 Sprint 3 Submission — MVP

## Project Information
- **Project Name:** Co-Hobby
- **Team Number:** 19
- **GitHub Repository URL:** <https://github.com/seng321CoHobby/Co-Hobby>
- **Sprint 3 Release Tag:** [`sprint-3`](https://github.com/seng321CoHobby/Co-Hobby/releases/tag/sprint-3), an annotated tag on `main` at `de7ede7`. It was published by OPS-07 ([#74](https://github.com/seng321CoHobby/Co-Hobby/issues/74)) through release PR [#97](https://github.com/seng321CoHobby/Co-Hobby/pull/97). The GitHub Release attaches the JaCoCo coverage report, the backend test reports and the frontend coverage report.
- **Working system (live demo):** <https://cohobby-web.onrender.com> (API: <https://cohobby-api.onrender.com/api/v1>). Sign in with the "Demo sign-in" button (§2). On Render's free tier, the first load can take up to a minute while the service wakes up.
- **CI run of the release on `main`:** [run 49160619459](https://github.com/seng321CoHobby/Co-Hobby/actions/runs/49160619459) (green)
- **Test report:** [`docs/12-test-report.md`](12-test-report.md)
- **MVP acceptance check and demo script:** [`docs/13-mvp-acceptance.md`](13-mvp-acceptance.md)
- **OpenAPI Specification File:** [`api/openapi.yaml`](../api/openapi.yaml)
- **Assessment Checklist:** [`docs/11-sprint-3-assessment-checklist.md`](11-sprint-3-assessment-checklist.md). No official rubric was shared, so this checklist is the team's reference for Sprint 3.
- **Previous Release:** [`sprint-2`](https://github.com/seng321CoHobby/Co-Hobby/releases/tag/sprint-2)

## Team Members

| Name | Student Number | GitHub Account | Role | Primary Sprint 3 Ownership |
|---|---|---|---|---|
| Yıldırım Beyazıt Köroğlu | 230201076 | [`@beyazitKRGL`](https://github.com/beyazitKRGL) | Product Owner | US-02 group creation (#65); MVP acceptance check and demo script (#73) |
| Mete Dugan | 240204029 | [`@xa1res`](https://github.com/xa1res) | Scrum Master | Sprint 3 plan and assessment checklist (#60); US-07 sharing and public feed (#70); submission report (#75) |
| Enes Alp Erkmen | 240201009 | [`@Bruhun`](https://github.com/Bruhun) | Architect | Backend skeleton (#61); US-04 member assignment (#67); deployment and live demo (#72) |
| Hüseyin Yiğit Özkaya | 240201052 | [`@yigitozkaya07`](https://github.com/yigitozkaya07) | QA Engineer | US-03 group search (#66); test fixtures, role-matrix tests and test report (#71); CI pipeline implementation (PR #82); final QA sweep (#76) |
| Abdullah Şar | 240201019 | [`@sengProje64`](https://github.com/sengProje64) | DevOps Engineer | CI pipeline (#63); US-05 project creation (#68); US-06 stage transitions (#69); Sprint 3 release (#74) |
| Baki Can Erdoğan | 230201052 | [`@bakicanerdogan`](https://github.com/bakicanerdogan) | Implementation Engineer | Frontend skeleton (#62); US-01 tags and profile creation (#64) |

## Sprint 3 Deliverables at a Glance

| # | Required deliverable | Evidence | Issue(s) | Pull request(s) |
|---|---|---|---|---|
| 1 | Working MVP (US-01 to US-07) | `backend/`, `frontend/`, [`13-mvp-acceptance.md`](13-mvp-acceptance.md), [live demo](https://cohobby-web.onrender.com) | [#61](https://github.com/seng321CoHobby/Co-Hobby/issues/61)–[#70](https://github.com/seng321CoHobby/Co-Hobby/issues/70), [#72](https://github.com/seng321CoHobby/Co-Hobby/issues/72), [#73](https://github.com/seng321CoHobby/Co-Hobby/issues/73) | [#77](https://github.com/seng321CoHobby/Co-Hobby/pull/77)–[#79](https://github.com/seng321CoHobby/Co-Hobby/pull/79), [#81](https://github.com/seng321CoHobby/Co-Hobby/pull/81), [#83](https://github.com/seng321CoHobby/Co-Hobby/pull/83), [#85](https://github.com/seng321CoHobby/Co-Hobby/pull/85)–[#89](https://github.com/seng321CoHobby/Co-Hobby/pull/89), [#91](https://github.com/seng321CoHobby/Co-Hobby/pull/91), [#93](https://github.com/seng321CoHobby/Co-Hobby/pull/93), [#94](https://github.com/seng321CoHobby/Co-Hobby/pull/94), [#96](https://github.com/seng321CoHobby/Co-Hobby/pull/96), [#98](https://github.com/seng321CoHobby/Co-Hobby/pull/98) |
| 2 | CI pipeline with GitHub Actions | [`.github/workflows/ci.yml`](../.github/workflows/ci.yml), [release CI run](https://github.com/seng321CoHobby/Co-Hobby/actions/runs/49160619459) | [#63](https://github.com/seng321CoHobby/Co-Hobby/issues/63) | [#82](https://github.com/seng321CoHobby/Co-Hobby/pull/82) |
| 3 | Unit tests with at least 50% coverage | [`12-test-report.md`](12-test-report.md): backend 94.1%, frontend 97.25% | [#71](https://github.com/seng321CoHobby/Co-Hobby/issues/71), story issues #64–#70 | [#84](https://github.com/seng321CoHobby/Co-Hobby/pull/84), [#90](https://github.com/seng321CoHobby/Co-Hobby/pull/90), [#92](https://github.com/seng321CoHobby/Co-Hobby/pull/92), [#99](https://github.com/seng321CoHobby/Co-Hobby/pull/99) and the story PRs |

The MVP stays inside the first-release scope from Sprint 1 and Sprint 2: user stories US-01 to US-07 and the API contract in [`api/openapi.yaml`](../api/openapi.yaml). No story, actor or endpoint was added in Sprint 3.

---

## 1 MVP Functionality

The MVP follows the architecture from Sprint 2 ([`docs/08-architecture.md`](08-architecture.md)):
- a **Spring Boot 3 REST API** (Java 21) that implements `api/openapi.yaml`: layered controllers, services and repositories, Flyway migrations, `application/problem+json` errors, and JWT authentication with a local stub (DD-01 to DD-04);
- a **React single-page web app** with one route per Figma screen (DD-05);
- a **PostgreSQL 16** database that only the API can access.

How to build, test and run each part: [`backend/README.md`](../backend/README.md), [`frontend/README.md`](../frontend/README.md), and "Run locally" in [`README.md`](../README.md).

### 1.1 Implemented user stories

Every story was merged into `develop` through a reviewed pull request and released to `main` with the `sprint-3` tag. "Acceptance" is the result of the check against the running system in [`13-mvp-acceptance.md`](13-mvp-acceptance.md) §3.

| Story | Feature | API operations | Screens | Issue | PR(s) | Owner / Reviewer | Acceptance |
|---|---|---|---|---|---|---|---|
| US-01 | Hobby tags and profile creation | `getTags`, `createProfile` | Profile creation | [#64](https://github.com/seng321CoHobby/Co-Hobby/issues/64) | [#79](https://github.com/seng321CoHobby/Co-Hobby/pull/79), [#86](https://github.com/seng321CoHobby/Co-Hobby/pull/86) | `@bakicanerdogan` / `@yigitozkaya07` | ✅ 8/8 |
| US-02 | Group creation with open roles | `createGroup` | Group creation | [#65](https://github.com/seng321CoHobby/Co-Hobby/issues/65) | [#81](https://github.com/seng321CoHobby/Co-Hobby/pull/81) | `@beyazitKRGL` / `@Bruhun` | ✅ 5/5 |
| US-03 | Group search by category and role | `listAvailableGroups` | Group search, group detail | [#66](https://github.com/seng321CoHobby/Co-Hobby/issues/66) | [#83](https://github.com/seng321CoHobby/Co-Hobby/pull/83) | `@yigitozkaya07` / `@beyazitKRGL` | ✅ 5/5 |
| US-04 | Owner-only member assignment to open roles | `addGroupMember` | Member assignment | [#67](https://github.com/seng321CoHobby/Co-Hobby/issues/67) | [#85](https://github.com/seng321CoHobby/Co-Hobby/pull/85) | `@Bruhun` / `@bakicanerdogan` | ✅ 9/9 |
| US-05 | Group project creation in the `PLANNING` stage | `createProject` | Milestone board | [#68](https://github.com/seng321CoHobby/Co-Hobby/issues/68) | [#87](https://github.com/seng321CoHobby/Co-Hobby/pull/87) | `@sengProje64` / `@xa1res` | ✅ 6/6 |
| US-06 | Sequential stage transitions `PLANNING → WEEK_1 → WEEK_2 → COMPLETED` | `updateProjectProgress` | Milestone board | [#69](https://github.com/seng321CoHobby/Co-Hobby/issues/69) | [#88](https://github.com/seng321CoHobby/Co-Hobby/pull/88) | `@sengProje64` / `@Bruhun` | ✅ 10/10 |
| US-07 | Sharing completed projects to the public feed | `shareProject`, `getSharedProjectsFeed` | Share project, landing feed | [#70](https://github.com/seng321CoHobby/Co-Hobby/issues/70) | [#91](https://github.com/seng321CoHobby/Co-Hobby/pull/91) | `@xa1res` / `@beyazitKRGL` | ✅ 7/7 |

The rules from the SRS are enforced in the service layer and checked by tests:
- write operations need a valid JWT (`401` otherwise);
- `OWNER`-only operations return `403` to other users;
- a filled role or a duplicate member returns `409 ROLE_SLOT_FULL`;
- a skipped or backward stage returns `409`;
- only a `COMPLETED` project can be shared (`409 PROJECT_NOT_COMPLETED` otherwise).

### 1.2 Skeletons and shared work

| Work item | Issue | PR(s) | Owner / Reviewer |
|---|---|---|---|
| Spring Boot backend skeleton: packages, Flyway schema, error handler, JWT stub, JaCoCo | [#61](https://github.com/seng321CoHobby/Co-Hobby/issues/61) | [#77](https://github.com/seng321CoHobby/Co-Hobby/pull/77) | `@Bruhun` / `@bakicanerdogan` |
| React frontend skeleton: one route per Figma screen, dev sign-in | [#62](https://github.com/seng321CoHobby/Co-Hobby/issues/62) | [#78](https://github.com/seng321CoHobby/Co-Hobby/pull/78) | `@bakicanerdogan` / `@Bruhun` |
| MVP acceptance check and 5-minute demo script | [#73](https://github.com/seng321CoHobby/Co-Hobby/issues/73) | [#89](https://github.com/seng321CoHobby/Co-Hobby/pull/89), [#93](https://github.com/seng321CoHobby/Co-Hobby/pull/93), [#98](https://github.com/seng321CoHobby/Co-Hobby/pull/98) | `@beyazitKRGL` / `@yigitozkaya07` |

## 2 Working System

**Live URL:** <https://cohobby-web.onrender.com> (API: <https://cohobby-api.onrender.com/api/v1>, for example [`/feed/projects`](https://cohobby-api.onrender.com/api/v1/feed/projects)). Deployed by OPS-06 ([#72](https://github.com/seng321CoHobby/Co-Hobby/issues/72), PRs [#94](https://github.com/seng321CoHobby/Co-Hobby/pull/94) and [#96](https://github.com/seng321CoHobby/Co-Hobby/pull/96)), owner `@Bruhun`, reviewer `@sengProje64`.

- The system runs on Render's free plan from the `render.yaml` blueprint: the REST API as a Docker service, PostgreSQL 16, and the web app as a static site, all over HTTPS. Secrets live in Render's environment settings, and none are committed (NFR-S-04).
- **Demo sign-in:** the deployed build uses the local JWT stub (DD-03) behind a clearly labelled "Demo sign-in" button. It creates a test user without a password. This is a course-demo limitation; a real release would use an external identity provider.
- Demo seed data adds three groups, four profiles and one completed, shared project, so the feed is not empty.
- Free instances sleep after about 15 minutes without traffic. The first request after that can take up to a minute.
- The whole MVP also runs locally with `docker compose up --build` (see `README.md`).

The demo script for the review is in [`13-mvp-acceptance.md`](13-mvp-acceptance.md).

## 3 CI Pipeline

**Workflow:** [`.github/workflows/ci.yml`](../.github/workflows/ci.yml), from OPS-05 ([#63](https://github.com/seng321CoHobby/Co-Hobby/issues/63), PR [#82](https://github.com/seng321CoHobby/Co-Hobby/pull/82)). It was planned for `@sengProje64`; `@yigitozkaya07` implemented it and `@sengProje64` reviewed it.

| Job | Steps | Artifacts |
|---|---|---|
| `backend` | Temurin 21; check that Docker is available; `./mvnw -B verify` (unit, MockMvc and Testcontainers integration tests, then the JaCoCo check); coverage summary in the job summary | `backend-test-reports`, `backend-coverage-report` |
| `frontend` | Node 24; `npm ci`; `npm run lint`; `npm test -- --coverage`; `npm run build`; coverage summary in the job summary | `frontend-coverage-report` |

- The workflow runs on every `push` and `pull_request` to `develop` and `main`.
- The build fails when backend line coverage is below 50% (`jacoco.line.minimum` in `backend/pom.xml`). PR #82 shows the build failing when the minimum is set above the measured coverage.
- The Redocly OpenAPI lint from Sprint 2 (`validate-openapi.yml`) still runs when the contract changes.
- `README.md` shows the CI badge for `develop`.
- **Release run:** [run 49160619459](https://github.com/seng321CoHobby/Co-Hobby/actions/runs/49160619459) on `main` at `de7ede7` is green. All runs: [Actions tab](https://github.com/seng321CoHobby/Co-Hobby/actions/workflows/ci.yml).

## 4 Unit Tests and Coverage

**Full document:** [`docs/12-test-report.md`](12-test-report.md), authored by `@yigitozkaya07`, reviewed by `@sengProje64` (Issue #71, PRs #84, #90, #92, #99). Each story PR also added the tests for its own acceptance criteria.

| Measure | Result | Target |
|---|---|---|
| Backend line coverage, overall | **94.1%** (512/544) | 50% (assignment minimum, build gate) |
| Backend line coverage, `com.cohobby.service` | **100.0%** (207/207) | 70% (NFR-M-02) |
| Frontend line coverage | **97.25%** (531/546) | no gate |
| Backend tests | 342 pass, 0 fail, 0 skipped | 0 failures |
| Frontend tests | 141 pass, 0 fail | 0 failures |

| Layer | Tools | Tests |
|---|---|---|
| Backend unit | JUnit 5, Mockito | 139 |
| Backend web | `@WebMvcTest`, MockMvc | 151 |
| Backend integration | Spring Boot Test, Testcontainers PostgreSQL 16 | 52 |
| Frontend component | Vitest, Testing Library | 141 |

Some tests cover rules that hold for the whole API, so they are generated from `api/openapi.yaml`:
- `WriteEndpointAuthMatrixTest`: `401` on every secured operation (NFR-S-01).
- `OwnerOnlyMatrixIT`: `403` on every `OWNER`-only operation (NFR-S-02).
- `ProblemSchemaContractTest`: every error response matches the `Problem` schema (NFR-R-02).

**Coverage reports:** the `backend-coverage-report` (JaCoCo HTML), `backend-test-reports` and `frontend-coverage-report` artifacts of the [release CI run](https://github.com/seng321CoHobby/Co-Hobby/actions/runs/49160619459). The same files are attached to the [`sprint-3` GitHub Release](https://github.com/seng321CoHobby/Co-Hobby/releases/tag/sprint-3).

## 5 Team Roles and Sprint 3 Responsibilities

Roles are unchanged from Sprint 1 ([`docs/03-roles-and-raci.md`](03-roles-and-raci.md)). Sprint 3 work was split into one issue per work item. Each issue names one **Responsible** owner and one **Reviewer**, plus any **Contributors**.

| Issue | Work item | Responsible | Contributor | Reviewer |
|---|---|---|---|---|
| #60 | PROC-02 Sprint 3 plan and assessment checklist | `@xa1res` | — | `@Bruhun` |
| #61 | ARCH-04 Spring Boot backend skeleton | `@Bruhun` | — | `@bakicanerdogan` |
| #62 | ARCH-05 React web frontend skeleton | `@bakicanerdogan` | — | `@Bruhun` |
| #63 | OPS-05 GitHub Actions CI pipeline with a coverage gate | `@sengProje64` | `@yigitozkaya07` (implemented PR #82) | `@sengProje64` (approved PR #82) |
| #64 | US-01 Hobby tags and profile creation | `@bakicanerdogan` | `@Bruhun` (tests, PR #86) | `@yigitozkaya07` |
| #65 | US-02 Group creation with open roles | `@beyazitKRGL` | — | `@Bruhun` |
| #66 | US-03 Group search by category and role | `@yigitozkaya07` | — | `@beyazitKRGL` |
| #67 | US-04 Owner-only member assignment | `@Bruhun` | — | `@bakicanerdogan` |
| #68 | US-05 Group project creation | `@sengProje64` | — | `@xa1res` |
| #69 | US-06 Sequential stage transitions | `@sengProje64` | — | `@Bruhun` |
| #70 | US-07 Sharing and public feed | `@xa1res` | — | `@beyazitKRGL` |
| #71 | QA-02 Test fixtures, role-matrix tests and test report | `@yigitozkaya07` | — | `@sengProje64` |
| #72 | OPS-06 Deployment and working-system link | `@Bruhun` | — | `@sengProje64` |
| #73 | PO-01 MVP acceptance check and demo script | `@beyazitKRGL` | — | `@yigitozkaya07` |
| #74 | OPS-07 Sprint 3 release | `@sengProje64` | `@xa1res` | `@Bruhun` |
| #75 | DOC-10 Submission report and contributions | `@xa1res` | `@yigitozkaya07` | `@Bruhun` |
| #76 | QA-03 Final review sweep | `@yigitozkaya07` | `@xa1res` | `@beyazitKRGL` |

Every member is Responsible for at least one implementation or delivery issue and reviewed at least one pull request (checklist §7). Per-member evidence (issues, authored PRs, reviews, commits) is in [`CONTRIBUTIONS.md`](../CONTRIBUTIONS.md#sprint-3--individual-contributions).

## 6 Git-Flow Workflow in Sprint 3

The policy from Sprint 1 ([`docs/04-git-flow-policy.md`](04-git-flow-policy.md)) was applied to every Sprint 3 change:

- **Branches:** each issue was developed on `feature/<ID>-<short-name>` from `develop`, for example `feature/US-07-share-feed`. Dependent stories were stacked on the branch of the story before them and merged in dependency order.
- **Pull requests:** every PR targets `develop` and references its issue (`Refs #N`). The only exceptions are release PR #97, which merges `develop` into `main`, and the post-release documentation merges #103 and #105, which bring the final checklist and report updates from `develop` into `main`. All 23 merged PRs from #77 to #99 had at least one approval before merge. Direct pushes to `main` and `develop` are blocked by the "Direct Push Prevention" ruleset.
- **Commits:** Conventional Commits (`feat:`, `fix:`, `test:`, `docs:`, `ci:`, `ops:`) with the issue reference. Between `sprint-2` and `sprint-3` there are 38 non-merge commits. Every commit author email is linked to the member's GitHub account (see "Note on Commit Author Identities" in `CONTRIBUTIONS.md`).
- **Review comments led to changes before merge.** Examples:
  - The US-07 PR was updated with `develop` after its base stories merged, then approved again (PR #91).
  - The live demo PR added review follow-ups (PR #96).
- **CI:** from PR #82 on, every PR runs the `backend` and `frontend` jobs. Since 2026-12-14, both are required status checks on `develop` and `main`, so a PR with red CI cannot be merged (checklist D2.5).
- **Milestone and labels:** all Sprint 3 issues (#60–#76) belong to the **Sprint 3** milestone (due 2026-12-14) and carry the `sprint-3` label and an area label.
- **Release:** all story PRs were merged into `develop` with CI green. Then reviewed release PR #97 merged `develop` into `main` with a merge commit, CI was green on `main`, and the `sprint-3` tag and GitHub Release were published (#74).
- **History:** no history on `main` or `develop` was rewritten.

## 7 Submission Traceability and GitHub Evidence

Checklist IDs refer to [`docs/11-sprint-3-assessment-checklist.md`](11-sprint-3-assessment-checklist.md).

| Deliverable / evidence | Issue | Pull request(s) | Responsible | Reviewer | Files | Checklist items |
|---|---|---|---|---|---|---|
| Sprint 3 plan and assessment checklist | [#60](https://github.com/seng321CoHobby/Co-Hobby/issues/60) | [#80](https://github.com/seng321CoHobby/Co-Hobby/pull/80), [#95](https://github.com/seng321CoHobby/Co-Hobby/pull/95) | `@xa1res` | `@Bruhun` | `docs/11-sprint-3-assessment-checklist.md` | §1–§8 |
| Backend skeleton | [#61](https://github.com/seng321CoHobby/Co-Hobby/issues/61) | [#77](https://github.com/seng321CoHobby/Co-Hobby/pull/77) | `@Bruhun` | `@bakicanerdogan` | `backend/` | D1.0a |
| Frontend skeleton | [#62](https://github.com/seng321CoHobby/Co-Hobby/issues/62) | [#78](https://github.com/seng321CoHobby/Co-Hobby/pull/78) | `@bakicanerdogan` | `@Bruhun` | `frontend/` | D1.0b |
| User stories US-01 to US-07 | [#64](https://github.com/seng321CoHobby/Co-Hobby/issues/64)–[#70](https://github.com/seng321CoHobby/Co-Hobby/issues/70) | §1.1 | Story owners | Story reviewers | `backend/src`, `frontend/src` | D1.1–D1.7, D3.2 |
| MVP acceptance and demo script | [#73](https://github.com/seng321CoHobby/Co-Hobby/issues/73) | [#89](https://github.com/seng321CoHobby/Co-Hobby/pull/89), [#93](https://github.com/seng321CoHobby/Co-Hobby/pull/93), [#98](https://github.com/seng321CoHobby/Co-Hobby/pull/98) | `@beyazitKRGL` | `@yigitozkaya07` | `docs/13-mvp-acceptance.md` | D1.8, E1 |
| Deployment and live demo | [#72](https://github.com/seng321CoHobby/Co-Hobby/issues/72) | [#94](https://github.com/seng321CoHobby/Co-Hobby/pull/94), [#96](https://github.com/seng321CoHobby/Co-Hobby/pull/96) | `@Bruhun` | `@sengProje64` | `Dockerfile`s, `docker-compose.yml`, `render.yaml`, `README.md` | D1.9, S6 |
| CI pipeline and coverage gate | [#63](https://github.com/seng321CoHobby/Co-Hobby/issues/63) | [#82](https://github.com/seng321CoHobby/Co-Hobby/pull/82) | `@sengProje64` (implemented by `@yigitozkaya07`) | `@sengProje64` | `.github/workflows/ci.yml`, `backend/pom.xml` | D2.1–D2.6, D3.1, E2 |
| Test fixtures, role-matrix tests, test report | [#71](https://github.com/seng321CoHobby/Co-Hobby/issues/71) | [#84](https://github.com/seng321CoHobby/Co-Hobby/pull/84), [#90](https://github.com/seng321CoHobby/Co-Hobby/pull/90), [#92](https://github.com/seng321CoHobby/Co-Hobby/pull/92) | `@yigitozkaya07` | `@sengProje64` | `backend/src/test`, `docs/12-test-report.md` | D3.3–D3.5, E3 |
| Sprint 3 release | [#74](https://github.com/seng321CoHobby/Co-Hobby/issues/74) | [#97](https://github.com/seng321CoHobby/Co-Hobby/pull/97) | `@sengProje64`, `@xa1res` | `@Bruhun` | [`sprint-3` tag](https://github.com/seng321CoHobby/Co-Hobby/releases/tag/sprint-3), GitHub Release | S3, S7, P8 |
| Submission report and contributions | [#75](https://github.com/seng321CoHobby/Co-Hobby/issues/75) | [#100](https://github.com/seng321CoHobby/Co-Hobby/pull/100), [#101](https://github.com/seng321CoHobby/Co-Hobby/pull/101) | `@xa1res`, `@yigitozkaya07` | `@Bruhun` | this file, `CONTRIBUTIONS.md`, `README.md` | S1, S2, S4, S5, E6 |
| Final QA sweep | [#76](https://github.com/seng321CoHobby/Co-Hobby/issues/76) | [#95](https://github.com/seng321CoHobby/Co-Hobby/pull/95), [#99](https://github.com/seng321CoHobby/Co-Hobby/pull/99) | `@yigitozkaya07`, `@xa1res` | `@beyazitKRGL` | checklist QA column | S8 |
| All Sprint 3 issues | Sprint 3 milestone | [Milestone issues](https://github.com/seng321CoHobby/Co-Hobby/issues?q=milestone%3A%22Sprint+3%22) | All members | — | — | P5, P9 |
| All Sprint 3 pull requests | — | [Closed PRs](https://github.com/seng321CoHobby/Co-Hobby/pulls?q=is%3Apr+is%3Aclosed) | All members | — | — | P2, E5 |
| Commit history | — | [Commits on `develop`](https://github.com/seng321CoHobby/Co-Hobby/commits/develop), [`sprint-2...sprint-3`](https://github.com/seng321CoHobby/Co-Hobby/compare/sprint-2...sprint-3) | All members | — | — | P1, P3, P6, E4 |

## 8 Known Limitations

- **PRs without a CI run:** PRs #79, #81 and #86 were merged before the CI workflow existed; `develop` with their changes is green.
- **Demo sign-in:** the live demo uses the JWT stub instead of an external identity provider (§2). The free Render database expires about 30 days after it was created.
- **Planned tools not in CI yet:** Checkstyle, SpotBugs, Schemathesis, load tests and Lighthouse. They are Sprint 4 validation targets in `07-nfr-quality-measures.md`.
- **No end-to-end browser test:** the UI flow is checked by hand in the MVP acceptance check (#73).

## References
- Sprint 3 assignment text, SENG 321 Microsoft Teams (MVP, GitHub Actions CI, unit tests with at least 50% coverage).
- Sprint 2 submission: [`docs/seng_321_sprint_2_submission.md`](seng_321_sprint_2_submission.md).
- Sprint 1 submission: [`docs/seng_321_sprint_1_submission.md`](seng_321_sprint_1_submission.md).
- GitHub Actions: <https://docs.github.com/en/actions>
- JaCoCo: <https://www.jacoco.org/jacoco/>
- Testcontainers: <https://testcontainers.com/>
