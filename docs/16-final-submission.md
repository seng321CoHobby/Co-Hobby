# SENG 321 Final Submission — Co-Hobby

> **Draft of 2026-12-24 (Issue #120, DOC-11).** Rows marked *pending* wait for the issue they name. Remove this note when no row is pending.

## Project Information
- **Project Name:** Co-Hobby
- **Team Number:** 19
- **GitHub Repository URL:** <https://github.com/seng321CoHobby/Co-Hobby>
- **Final Release and Tag:** `v1.0.0` on `main`, with its GitHub Release — *pending ([#121](https://github.com/seng321CoHobby/Co-Hobby/issues/121))*
- **Working system:** <https://cohobby-web.onrender.com> (API: <https://cohobby-api.onrender.com/api/v1>). On 2026-12-24 it ran a build of `develop`: the API has registration and login (US-08), and the web app still uses the demo sign-in. The final version — *pending ([#118](https://github.com/seng321CoHobby/Co-Hobby/issues/118))*. On Render's free plan the first request after a quiet period can take more than two minutes.
- **Run with Docker:** `docker compose up --build` from the repository root; see [`README.md`](../README.md#run-locally). Final instructions are in review in [#129](https://github.com/seng321CoHobby/Co-Hobby/pull/129) — *pending ([#113](https://github.com/seng321CoHobby/Co-Hobby/issues/113))*
- **CI run of the release on `main`:** *pending ([#121](https://github.com/seng321CoHobby/Co-Hobby/issues/121))*
- **Previous Releases:** [`sprint-1`](https://github.com/seng321CoHobby/Co-Hobby/releases/tag/sprint-1), [`sprint-2`](https://github.com/seng321CoHobby/Co-Hobby/releases/tag/sprint-2), [`sprint-3`](https://github.com/seng321CoHobby/Co-Hobby/releases/tag/sprint-3)

## Team Members

| Name | Student Number | GitHub Account | Role | Final-Phase Responsibilities |
|---|---|---|---|---|
| Yıldırım Beyazıt Köroğlu | 230201076 | [`@beyazitKRGL`](https://github.com/beyazitKRGL) | Product Owner | UI polish (#112); final acceptance check, demo and defense plan (#119) |
| Mete Dugan | 240204029 | [`@xa1res`](https://github.com/xa1res) | Scrum Master | Final plan and checklist (#108); this report (#120); final review sweep (#122) |
| Enes Alp Erkmen | 240201009 | [`@Bruhun`](https://github.com/Bruhun) | Architect | Registration and JWT authentication backend (#109); final architecture documents (#117); final deployment (#118) |
| Hüseyin Yiğit Özkaya | 240201052 | [`@yigitozkaya07`](https://github.com/yigitozkaya07) | QA Engineer | E2E tests and test reports (#114); Sonar fixes and technical debt report (#116) |
| Abdullah Şar | 240201019 | [`@sengProje64`](https://github.com/sengProje64) | DevOps Engineer | Docker Compose launch (#113); SonarQube in CI (#115); final release (#121) |
| Baki Can Erdoğan | 230201052 | [`@bakicanerdogan`](https://github.com/bakicanerdogan) | Implementation Engineer | Login and registration in the web app (#110); logo and brand assets (#111) |

Contributions in every phase, with issues, pull requests, reviews and commits: [`CONTRIBUTIONS.md`](../CONTRIBUTIONS.md). The final-phase section is added when the final pull requests are merged.

## 1 Required Deliverables

| # | Deliverable | Evidence | Issue(s) | Status |
|---|---|---|---|---|
| 1 | Completed system | [`backend/`](../backend/), [`frontend/`](../frontend/), [`api/openapi.yaml`](../api/openapi.yaml) | [#109](https://github.com/seng321CoHobby/Co-Hobby/issues/109)–[#112](https://github.com/seng321CoHobby/Co-Hobby/issues/112) | US-01 to US-07 released in Sprint 3; US-08 merged ([#127](https://github.com/seng321CoHobby/Co-Hobby/pull/127)); US-09 in review ([#128](https://github.com/seng321CoHobby/Co-Hobby/pull/128)) |
| 2 | Single-command Docker launch | [`docker-compose.yml`](../docker-compose.yml), [`README.md`](../README.md#run-locally) | [#113](https://github.com/seng321CoHobby/Co-Hobby/issues/113) | Works with the demo sign-in; health checks, demo accounts and the final instructions in review ([#129](https://github.com/seng321CoHobby/Co-Hobby/pull/129)) — *pending ([#113](https://github.com/seng321CoHobby/Co-Hobby/issues/113))* |
| 3 | Integration and E2E test reports | [`12-test-report.md`](12-test-report.md) | [#114](https://github.com/seng321CoHobby/Co-Hobby/issues/114) | Sprint 3 figures; final report *pending ([#114](https://github.com/seng321CoHobby/Co-Hobby/issues/114))* |
| 4 | SonarQube report | Sonar dashboard | [#115](https://github.com/seng321CoHobby/Co-Hobby/issues/115) | CI job in review ([#130](https://github.com/seng321CoHobby/Co-Hobby/pull/130)); first analysis *pending ([#115](https://github.com/seng321CoHobby/Co-Hobby/issues/115))* |
| 5 | Technical debt report | `docs/15-technical-debt-report.md` | [#116](https://github.com/seng321CoHobby/Co-Hobby/issues/116) | *pending ([#116](https://github.com/seng321CoHobby/Co-Hobby/issues/116))* |
| 6 | Final release and tag | `v1.0.0` | [#121](https://github.com/seng321CoHobby/Co-Hobby/issues/121) | *pending ([#121](https://github.com/seng321CoHobby/Co-Hobby/issues/121))* |
| 7 | Deployed system | <https://cohobby-web.onrender.com> | [#118](https://github.com/seng321CoHobby/Co-Hobby/issues/118) | A `develop` build with the US-08 API is live; final version *pending ([#118](https://github.com/seng321CoHobby/Co-Hobby/issues/118))* |

## 2 Functionality

| Story | Feature | Issue | Pull request(s) | Owner |
|---|---|---|---|---|
| US-01 | Hobby tags and profile creation | [#64](https://github.com/seng321CoHobby/Co-Hobby/issues/64) | [#79](https://github.com/seng321CoHobby/Co-Hobby/pull/79), [#86](https://github.com/seng321CoHobby/Co-Hobby/pull/86) | `@bakicanerdogan` |
| US-02 | Group creation with open roles | [#65](https://github.com/seng321CoHobby/Co-Hobby/issues/65) | [#81](https://github.com/seng321CoHobby/Co-Hobby/pull/81) | `@beyazitKRGL` |
| US-03 | Group search by category and role | [#66](https://github.com/seng321CoHobby/Co-Hobby/issues/66) | [#83](https://github.com/seng321CoHobby/Co-Hobby/pull/83) | `@yigitozkaya07` |
| US-04 | Owner-only member assignment | [#67](https://github.com/seng321CoHobby/Co-Hobby/issues/67) | [#85](https://github.com/seng321CoHobby/Co-Hobby/pull/85) | `@Bruhun` |
| US-05 | Group project creation | [#68](https://github.com/seng321CoHobby/Co-Hobby/issues/68) | [#87](https://github.com/seng321CoHobby/Co-Hobby/pull/87) | `@sengProje64` |
| US-06 | Sequential milestone stages | [#69](https://github.com/seng321CoHobby/Co-Hobby/issues/69) | [#88](https://github.com/seng321CoHobby/Co-Hobby/pull/88) | `@sengProje64` |
| US-07 | Sharing and the public feed | [#70](https://github.com/seng321CoHobby/Co-Hobby/issues/70) | [#91](https://github.com/seng321CoHobby/Co-Hobby/pull/91) | `@xa1res` |
| US-08 | Registration and JWT authentication with refresh tokens | [#109](https://github.com/seng321CoHobby/Co-Hobby/issues/109) | [#127](https://github.com/seng321CoHobby/Co-Hobby/pull/127) | `@Bruhun` |
| US-09 | Login, registration and token refresh in the web app | [#110](https://github.com/seng321CoHobby/Co-Hobby/issues/110) | [#128](https://github.com/seng321CoHobby/Co-Hobby/pull/128) (open) — *pending ([#110](https://github.com/seng321CoHobby/Co-Hobby/issues/110))* | `@bakicanerdogan` |

US-01 to US-07 passed all 50 API checks of the Sprint 3 acceptance check ([`13-mvp-acceptance.md`](13-mvp-acceptance.md)). The final check covers US-01 to US-09 on the compose stack and the live system — *pending ([#119](https://github.com/seng321CoHobby/Co-Hobby/issues/119))*.

## 3 Architecture

- Architecture document with the C4 models and design decisions: [`08-architecture.md`](08-architecture.md)
- UML diagrams: [`diagrams/`](diagrams/README.md)
- UI prototypes and user flows: [`09-ui-ux.md`](09-ui-ux.md); before and after screenshots of the final UI: [`screenshots/ux-03/`](screenshots/ux-03/README.md)

The system is a React single-page web app, a layered Spring Boot REST API that follows an OpenAPI 3.1 contract, and a PostgreSQL 16 database with Flyway migrations. The update to the final build, with the login and token refresh sequence — *pending ([#117](https://github.com/seng321CoHobby/Co-Hobby/issues/117))*.

## 4 Testing and CI

| Measure | Sprint 3 release | Final release |
|---|---|---|
| Backend tests | 342 pass | *pending ([#114](https://github.com/seng321CoHobby/Co-Hobby/issues/114))* |
| Frontend tests | 141 pass | *pending ([#114](https://github.com/seng321CoHobby/Co-Hobby/issues/114))* |
| E2E tests | none | *pending ([#114](https://github.com/seng321CoHobby/Co-Hobby/issues/114))* |
| Backend line coverage (gate: 50%) | 94.1% | *pending ([#114](https://github.com/seng321CoHobby/Co-Hobby/issues/114))* |
| Frontend line coverage | 97.25% | *pending ([#114](https://github.com/seng321CoHobby/Co-Hobby/issues/114))* |
| CI run on `main` | [run 49160619459](https://github.com/seng321CoHobby/Co-Hobby/actions/runs/49160619459) | *pending ([#121](https://github.com/seng321CoHobby/Co-Hobby/issues/121))* |

The pipeline is [`.github/workflows/ci.yml`](../.github/workflows/ci.yml). The `backend` and `frontend` jobs are required checks on `develop` and `main`.

## 5 Code Quality and Technical Debt

Sonar ratings, the quality gate, debt time and ratio, and the remaining debt — *pending ([#116](https://github.com/seng321CoHobby/Co-Hobby/issues/116))*.

## 6 Responsibilities and Evidence

Each issue names one Responsible member and one Reviewer.

| Issue | Work item | Responsible | Contributor | Reviewer | Pull request(s) |
|---|---|---|---|---|---|
| [#108](https://github.com/seng321CoHobby/Co-Hobby/issues/108) | PROC-03 Final plan and assessment checklist | `@xa1res` | — | `@Bruhun` | [#125](https://github.com/seng321CoHobby/Co-Hobby/pull/125) |
| [#109](https://github.com/seng321CoHobby/Co-Hobby/issues/109) | US-08 Registration and JWT authentication (backend) | `@Bruhun` | — | `@sengProje64` | [#127](https://github.com/seng321CoHobby/Co-Hobby/pull/127) |
| [#110](https://github.com/seng321CoHobby/Co-Hobby/issues/110) | US-09 Login, registration and token refresh (frontend) | `@bakicanerdogan` | `@Bruhun` | `@beyazitKRGL` | [#128](https://github.com/seng321CoHobby/Co-Hobby/pull/128) (open) |
| [#111](https://github.com/seng321CoHobby/Co-Hobby/issues/111) | UX-04 Logo and brand assets | `@bakicanerdogan` | `@beyazitKRGL` | `@xa1res` | *pending* |
| [#112](https://github.com/seng321CoHobby/Co-Hobby/issues/112) | UX-03 Web UI polish | `@beyazitKRGL` | `@bakicanerdogan` | `@xa1res` | [#123](https://github.com/seng321CoHobby/Co-Hobby/pull/123); the logo follows with [#111](https://github.com/seng321CoHobby/Co-Hobby/issues/111) |
| [#113](https://github.com/seng321CoHobby/Co-Hobby/issues/113) | OPS-08 Single-command Docker Compose launch | `@sengProje64` | — | `@Bruhun` | [#129](https://github.com/seng321CoHobby/Co-Hobby/pull/129) (open) |
| [#114](https://github.com/seng321CoHobby/Co-Hobby/issues/114) | QA-04 Playwright E2E tests and test reports | `@yigitozkaya07` | `@bakicanerdogan` | `@sengProje64` | *pending* |
| [#115](https://github.com/seng321CoHobby/Co-Hobby/issues/115) | OPS-09 SonarQube analysis in CI | `@sengProje64` | `@yigitozkaya07` | `@Bruhun` | [#130](https://github.com/seng321CoHobby/Co-Hobby/pull/130) (open) |
| [#116](https://github.com/seng321CoHobby/Co-Hobby/issues/116) | QA-06 Sonar fixes and technical debt report | `@yigitozkaya07` | `@Bruhun` | `@sengProje64` | *pending* |
| [#117](https://github.com/seng321CoHobby/Co-Hobby/issues/117) | ARCH-06 Final architecture documentation | `@Bruhun` | — | `@bakicanerdogan` | *pending* |
| [#118](https://github.com/seng321CoHobby/Co-Hobby/issues/118) | OPS-10 Final deployment | `@Bruhun` | `@sengProje64` | `@xa1res` | *pending* |
| [#119](https://github.com/seng321CoHobby/Co-Hobby/issues/119) | PO-02 Final acceptance check, demo and defense | `@beyazitKRGL` | `@xa1res` | `@yigitozkaya07` | [#124](https://github.com/seng321CoHobby/Co-Hobby/pull/124) (open), [#131](https://github.com/seng321CoHobby/Co-Hobby/pull/131) (open) |
| [#120](https://github.com/seng321CoHobby/Co-Hobby/issues/120) | DOC-11 Final report and contributions | `@xa1res` | `@beyazitKRGL` | `@Bruhun` | [#126](https://github.com/seng321CoHobby/Co-Hobby/pull/126) (draft) |
| [#121](https://github.com/seng321CoHobby/Co-Hobby/issues/121) | OPS-11 Final release `v1.0.0` | `@sengProje64` | `@xa1res` | `@Bruhun` | *pending* |
| [#122](https://github.com/seng321CoHobby/Co-Hobby/issues/122) | QA-07 Final review sweep | `@xa1res` | `@beyazitKRGL` | `@yigitozkaya07` | *pending* |

- All final issues: [Final Submission milestone](https://github.com/seng321CoHobby/Co-Hobby/issues?q=milestone%3A%22Final+Submission%22)
- All pull requests: [closed pull requests](https://github.com/seng321CoHobby/Co-Hobby/pulls?q=is%3Apr+is%3Aclosed)
- Commit history: [commits on `main`](https://github.com/seng321CoHobby/Co-Hobby/commits/main). No history on `main` or `develop` was rewritten.

## 7 Documentation

| Document | File |
|---|---|
| Project proposal, vision and boundary | [`01-project-proposal.md`](01-project-proposal.md), [`02-vision-and-boundary.md`](02-vision-and-boundary.md) |
| Roles and RACI matrix, Git-Flow policy | [`03-roles-and-raci.md`](03-roles-and-raci.md), [`04-git-flow-policy.md`](04-git-flow-policy.md) |
| Product backlog, SRS, quality measures | [`05-product-backlog.md`](05-product-backlog.md), [`06-srs.md`](06-srs.md), [`07-nfr-quality-measures.md`](07-nfr-quality-measures.md) |
| Backend and frontend guides | [`backend/README.md`](../backend/README.md), [`frontend/README.md`](../frontend/README.md) |
| Final assessment checklist | [`14-final-assessment-checklist.md`](14-final-assessment-checklist.md) |
| Demo and defense plan | `docs/17-demo-and-defense.md` ([#124](https://github.com/seng321CoHobby/Co-Hobby/pull/124)) |
| Earlier submissions | [Sprint 1](seng_321_sprint_1_submission.md), [Sprint 2](seng_321_sprint_2_submission.md), [Sprint 3](seng_321_sprint_3_submission.md) |

## 8 Known Limitations

- A page refresh on Group Detail needs the search again, because the contract has no operation for a single group.
- The owner adds a member by user ID; there is no invite or request flow.
- Render's free database expires about 30 days after it was created.
- Limitations of the final build are added from the technical debt report — *pending ([#116](https://github.com/seng321CoHobby/Co-Hobby/issues/116))*.
