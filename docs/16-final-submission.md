# SENG 321 Final Submission — Collabio

> **Final version of 2026-12-27 (Issue #120, DOC-11).** Completed after `v1.0.0` and updated for `v1.2.0`, the submitted version. `v1.2.0` is `v1.0.0` with the redesigned web UI ([#156](https://github.com/seng321CoHobby/Co-Hobby/pull/156)) and join requests ([#160](https://github.com/seng321CoHobby/Co-Hobby/pull/160) to [#164](https://github.com/seng321CoHobby/Co-Hobby/pull/164)); the copy of this file inside the `v1.0.0` tag still has open rows.

## Project Information
- **Project Name:** Collabio (formerly Co-Hobby; the repository and the API address keep the earlier name)
- **Team Number:** 19
- **GitHub Repository URL:** <https://github.com/seng321CoHobby/Co-Hobby>
- **Final Release and Tag:** [`v1.2.0`](https://github.com/seng321CoHobby/Co-Hobby/releases/tag/v1.2.0) on `main`. The test, coverage and technical debt reports are attached to the GitHub Release of [`v1.0.0`](https://github.com/seng321CoHobby/Co-Hobby/releases/tag/v1.0.0) (commit `9ed020f`); the test and coverage reports with join requests are the artifacts of CI [run 52113467031](https://github.com/seng321CoHobby/Co-Hobby/actions/runs/52113467031)
- **Working system:** <https://collabio-hobby.onrender.com> (API: <https://cohobby-api.onrender.com/api/v1>). The earlier address, <https://cohobby-web.onrender.com>, serves the same app. It runs the build of `develop` with US-01 to US-11, and the passwordless demo sign-in is switched off ([#138](https://github.com/seng321CoHobby/Co-Hobby/pull/138)). Render deploys from `develop`, which has the redesigned UI and the join requests of `v1.2.0`. On Render's free plan the first request after a quiet period can take more than two minutes.
- **Run with Docker:** `docker compose up --build` from the repository root; prerequisites and demo accounts are in [`README.md`](../README.md#run-with-docker).
- **CI run of `v1.0.0` on `main`:** [run 52001278009](https://github.com/seng321CoHobby/Co-Hobby/actions/runs/52001278009), green in `backend`, `frontend`, `docker` and `e2e`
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

Contributions in every phase, with issues, pull requests, reviews and commits: [`CONTRIBUTIONS.md`](../CONTRIBUTIONS.md). The final-phase section counts the pull requests up to #152.

## 1 Required Deliverables

| # | Deliverable | Evidence | Issue(s) | Status |
|---|---|---|---|---|
| 1 | Completed system | [`backend/`](../backend/), [`frontend/`](../frontend/), [`api/openapi.yaml`](../api/openapi.yaml) | [#109](https://github.com/seng321CoHobby/Co-Hobby/issues/109)–[#112](https://github.com/seng321CoHobby/Co-Hobby/issues/112) | US-01 to US-07 released in Sprint 3; US-08 ([#127](https://github.com/seng321CoHobby/Co-Hobby/pull/127)), US-09 ([#128](https://github.com/seng321CoHobby/Co-Hobby/pull/128)), the UI polish ([#123](https://github.com/seng321CoHobby/Co-Hobby/pull/123), [#135](https://github.com/seng321CoHobby/Co-Hobby/pull/135)), the logo ([#137](https://github.com/seng321CoHobby/Co-Hobby/pull/137)) the redesigned UI ([#156](https://github.com/seng321CoHobby/Co-Hobby/pull/156)) and join requests (US-10 and US-11, [#160](https://github.com/seng321CoHobby/Co-Hobby/pull/160) to [#164](https://github.com/seng321CoHobby/Co-Hobby/pull/164)) merged |
| 2 | Single-command Docker launch | [`docker-compose.yml`](../docker-compose.yml), [`README.md`](../README.md#run-with-docker) | [#113](https://github.com/seng321CoHobby/Co-Hobby/issues/113) | Done ([#129](https://github.com/seng321CoHobby/Co-Hobby/pull/129)): health checks, demo accounts and instructions. The final acceptance check ran on a fresh clone with this command (§2) |
| 3 | Integration and E2E test reports | [`12-test-report.md`](12-test-report.md) | [#114](https://github.com/seng321CoHobby/Co-Hobby/issues/114) | Done ([#136](https://github.com/seng321CoHobby/Co-Hobby/pull/136), [#140](https://github.com/seng321CoHobby/Co-Hobby/pull/140)): 625 tests at `v1.0.0` and 719 with join requests, all pass; figures in §4 |
| 4 | SonarQube report | [SonarQube Cloud dashboard](https://sonarcloud.io/project/overview?id=seng321CoHobby_Co-Hobby), [`15-technical-debt-report.md`](15-technical-debt-report.md) §1 | [#115](https://github.com/seng321CoHobby/Co-Hobby/issues/115) | Done ([#130](https://github.com/seng321CoHobby/Co-Hobby/pull/130), [#132](https://github.com/seng321CoHobby/Co-Hobby/pull/132)): quality gate passed; ratings in §5 |
| 5 | Technical debt report | [`15-technical-debt-report.md`](15-technical-debt-report.md) | [#116](https://github.com/seng321CoHobby/Co-Hobby/issues/116) | Done ([#134](https://github.com/seng321CoHobby/Co-Hobby/pull/134), [#140](https://github.com/seng321CoHobby/Co-Hobby/pull/140)): all Sonar findings fixed, 11 remaining items listed with their reasons |
| 6 | Final release and tag | [`v1.2.0`](https://github.com/seng321CoHobby/Co-Hobby/releases/tag/v1.2.0) | [#121](https://github.com/seng321CoHobby/Co-Hobby/issues/121), [#155](https://github.com/seng321CoHobby/Co-Hobby/issues/155), [#159](https://github.com/seng321CoHobby/Co-Hobby/issues/159) | `v1.0.0` published on 2026-12-26 ([#150](https://github.com/seng321CoHobby/Co-Hobby/pull/150)), an annotated tag and a GitHub Release; `v1.2.0` follows on 2026-12-27 with the redesigned UI and join requests |
| 7 | Deployed system | <https://collabio-hobby.onrender.com> | [#118](https://github.com/seng321CoHobby/Co-Hobby/issues/118) | Done: the build of `develop`, with the redesigned UI and join requests, is live ([#133](https://github.com/seng321CoHobby/Co-Hobby/pull/133), [#138](https://github.com/seng321CoHobby/Co-Hobby/pull/138), [#141](https://github.com/seng321CoHobby/Co-Hobby/pull/141), [#143](https://github.com/seng321CoHobby/Co-Hobby/pull/143)) |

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
| US-09 | Login, registration and token refresh in the web app | [#110](https://github.com/seng321CoHobby/Co-Hobby/issues/110) | [#128](https://github.com/seng321CoHobby/Co-Hobby/pull/128) | `@bakicanerdogan` |
| US-10 | Asking to join a group and seeing the answer | [#159](https://github.com/seng321CoHobby/Co-Hobby/issues/159) | [#160](https://github.com/seng321CoHobby/Co-Hobby/pull/160), [#161](https://github.com/seng321CoHobby/Co-Hobby/pull/161), [#162](https://github.com/seng321CoHobby/Co-Hobby/pull/162), [#163](https://github.com/seng321CoHobby/Co-Hobby/pull/163) | `@Bruhun` |
| US-11 | Approving and denying join requests | [#159](https://github.com/seng321CoHobby/Co-Hobby/issues/159) | [#160](https://github.com/seng321CoHobby/Co-Hobby/pull/160), [#161](https://github.com/seng321CoHobby/Co-Hobby/pull/161), [#162](https://github.com/seng321CoHobby/Co-Hobby/pull/162), [#163](https://github.com/seng321CoHobby/Co-Hobby/pull/163) | `@Bruhun` |

US-01 to US-07 passed all 50 API checks of the Sprint 3 acceptance check. The final check covers US-01 to US-09 on the compose stack and the live system; the results are in [`13-mvp-acceptance.md`](13-mvp-acceptance.md) §8:

- **Compose, 2026-12-25:** everything that ran passed, on a fresh clone of `develop` at `d45a4a7`: the 50 API calls, every check of US-08 and US-09, and the demo script ([report](https://github.com/seng321CoHobby/Co-Hobby/issues/119#issuecomment-8074655095)).
- **Live, without an account, 2026-12-25 and 2026-12-26:** passed.
- **Live, with accounts, 2026-12-26:** no check failed. 49 of the 50 API calls passed and one was not recorded; the few checks of US-08 and US-09 that were not run, or only partly, are marked in the tables ([#151](https://github.com/seng321CoHobby/Co-Hobby/pull/151)).
- **Product Owner's decision, 2026-12-26:** the final build is ready to tag `v1.0.0`.

These checks ran before the redesign and the join requests, and do not cover US-10 and US-11. `@yigitozkaya07` ran the 50 API calls again on the compose stack with both, on 2026-12-27, and all passed ([review](https://github.com/seng321CoHobby/Co-Hobby/pull/163#pullrequestreview-6521625654)). The automated tests cover both stories: the API against PostgreSQL, the screens, and the whole flow in a browser with an owner and two hobbyists (CI [run 52113467031](https://github.com/seng321CoHobby/Co-Hobby/actions/runs/52113467031)).

The redesign changes no route, text or API call, and the 234 frontend and 9 E2E tests pass with it ([CI run](https://github.com/seng321CoHobby/Co-Hobby/actions/runs/52077285350)).

## 3 Architecture

- Architecture document with the C4 models and design decisions: [`08-architecture.md`](08-architecture.md)
- UML diagrams: [`diagrams/`](diagrams/README.md)
- UI prototypes, user flows and the final UI: [`09-ui-ux.md`](09-ui-ux.md); screenshots of every screen in the final UI: [`screenshots/ux-05/`](screenshots/ux-05/README.md); the join request screens: [`screenshots/us-10/`](screenshots/us-10/README.md); the UI polish before the redesign: [`screenshots/ux-03/`](screenshots/ux-03/README.md)

The system is a React single-page web app, a layered Spring Boot REST API that follows an OpenAPI 3.1 contract, and a PostgreSQL 16 database with Flyway migrations. The architecture documents are updated to the final build, with the login and token refresh sequences, in [#144](https://github.com/seng321CoHobby/Co-Hobby/pull/144), and with join requests in [#164](https://github.com/seng321CoHobby/Co-Hobby/pull/164).

## 4 Testing and CI

| Measure | Sprint 3 release | `v1.0.0` | With join requests (`v1.2.0`) |
|---|---|---|---|
| Backend tests | 342 pass | 382 pass | 456 pass |
| Frontend tests | 141 pass | 234 pass | 253 pass |
| E2E tests | none | 9 pass (Playwright) | 10 pass |
| Backend line coverage (gate: 50%) | 94.1% | 94.9% | 95.6% |
| Frontend line coverage | 97.25% | 97.58% | 97.71% |
| CI run on `main`, unless noted | [run 49160619459](https://github.com/seng321CoHobby/Co-Hobby/actions/runs/49160619459) | [run 52001278009](https://github.com/seng321CoHobby/Co-Hobby/actions/runs/52001278009) | [run 52113467031](https://github.com/seng321CoHobby/Co-Hobby/actions/runs/52113467031), on [#164](https://github.com/seng321CoHobby/Co-Hobby/pull/164) before the merge |

The figures of `v1.0.0` are from the CI run on `develop` at `cbfed50` ([run 51799680627](https://github.com/seng321CoHobby/Co-Hobby/actions/runs/51799680627)), whose artifacts hold the full reports. After [#141](https://github.com/seng321CoHobby/Co-Hobby/pull/141) the number of tests and the backend coverage are the same. Tests per layer, coverage per package and known gaps: [`12-test-report.md`](12-test-report.md).

The pipeline is [`.github/workflows/ci.yml`](../.github/workflows/ci.yml), with the jobs `backend`, `frontend`, `docker`, `e2e` and `sonar`. The `backend` and `frontend` jobs are required checks on `develop` and `main`.

## 5 Code Quality and Technical Debt

SonarQube Cloud analyses the backend and the frontend as one project, on every pull request and every push to `develop` ([dashboard](https://sonarcloud.io/project/overview?id=seng321CoHobby_Co-Hobby)).

| Measure | First analysis (`ca065bc`) | Final build (`cbfed50`) |
|---|---|---|
| Quality gate | Passed | Passed |
| Reliability, security, security review and maintainability | A in all four | A in all four |
| Bugs, vulnerabilities, security hotspots | 0, 0, 0 | 0, 0, 0 |
| Code smells | 3 | 0 |
| Technical debt (time to fix the code smells) | 45 minutes | 0 minutes |
| Technical debt ratio | 0.0% | 0.0% |
| Duplicated lines | 0.0% | 0.0% |

Static analysis does not find everything. The [technical debt report](15-technical-debt-report.md) §4 lists 11 remaining items from the reviews and the acceptance check, each with its reason, proposed fix, priority and effort. One has high priority: login and registration have no rate limit (TD-01).

## 6 Responsibilities and Evidence

Each issue names one Responsible member and one Reviewer.

| Issue | Work item | Responsible | Contributor | Reviewer | Pull request(s) |
|---|---|---|---|---|---|
| [#108](https://github.com/seng321CoHobby/Co-Hobby/issues/108) | PROC-03 Final plan and assessment checklist | `@xa1res` | — | `@Bruhun` | [#125](https://github.com/seng321CoHobby/Co-Hobby/pull/125) |
| [#109](https://github.com/seng321CoHobby/Co-Hobby/issues/109) | US-08 Registration and JWT authentication (backend) | `@Bruhun` | — | `@sengProje64` | [#127](https://github.com/seng321CoHobby/Co-Hobby/pull/127) |
| [#110](https://github.com/seng321CoHobby/Co-Hobby/issues/110) | US-09 Login, registration and token refresh (frontend) | `@bakicanerdogan` | `@Bruhun` | `@beyazitKRGL` | [#128](https://github.com/seng321CoHobby/Co-Hobby/pull/128) |
| [#111](https://github.com/seng321CoHobby/Co-Hobby/issues/111) | UX-04 Logo and brand assets | `@bakicanerdogan` | `@beyazitKRGL` | `@xa1res` | [#137](https://github.com/seng321CoHobby/Co-Hobby/pull/137) |
| [#112](https://github.com/seng321CoHobby/Co-Hobby/issues/112) | UX-03 Web UI polish | `@beyazitKRGL` | `@bakicanerdogan` | `@xa1res` | [#123](https://github.com/seng321CoHobby/Co-Hobby/pull/123), [#135](https://github.com/seng321CoHobby/Co-Hobby/pull/135) |
| [#113](https://github.com/seng321CoHobby/Co-Hobby/issues/113) | OPS-08 Single-command Docker Compose launch | `@sengProje64` | — | `@Bruhun` | [#129](https://github.com/seng321CoHobby/Co-Hobby/pull/129) |
| [#114](https://github.com/seng321CoHobby/Co-Hobby/issues/114) | QA-04 Playwright E2E tests and test reports | `@yigitozkaya07` | `@bakicanerdogan` | `@sengProje64` | [#136](https://github.com/seng321CoHobby/Co-Hobby/pull/136), [#140](https://github.com/seng321CoHobby/Co-Hobby/pull/140) |
| [#115](https://github.com/seng321CoHobby/Co-Hobby/issues/115) | OPS-09 SonarQube analysis in CI | `@sengProje64` | `@yigitozkaya07` | `@Bruhun` | [#130](https://github.com/seng321CoHobby/Co-Hobby/pull/130), [#132](https://github.com/seng321CoHobby/Co-Hobby/pull/132) |
| [#116](https://github.com/seng321CoHobby/Co-Hobby/issues/116) | QA-06 Sonar fixes and technical debt report | `@yigitozkaya07` | `@Bruhun` | `@sengProje64` | [#134](https://github.com/seng321CoHobby/Co-Hobby/pull/134), [#140](https://github.com/seng321CoHobby/Co-Hobby/pull/140) |
| [#117](https://github.com/seng321CoHobby/Co-Hobby/issues/117) | ARCH-06 Final architecture documentation | `@Bruhun` | — | `@bakicanerdogan` | [#144](https://github.com/seng321CoHobby/Co-Hobby/pull/144), [#149](https://github.com/seng321CoHobby/Co-Hobby/pull/149) |
| [#118](https://github.com/seng321CoHobby/Co-Hobby/issues/118) | OPS-10 Final deployment | `@Bruhun` | `@sengProje64` | `@xa1res` | [#133](https://github.com/seng321CoHobby/Co-Hobby/pull/133), [#138](https://github.com/seng321CoHobby/Co-Hobby/pull/138), [#141](https://github.com/seng321CoHobby/Co-Hobby/pull/141), [#143](https://github.com/seng321CoHobby/Co-Hobby/pull/143), [#145](https://github.com/seng321CoHobby/Co-Hobby/pull/145) |
| [#119](https://github.com/seng321CoHobby/Co-Hobby/issues/119) | PO-02 Final acceptance check, demo and defense | `@beyazitKRGL` | `@xa1res` | `@yigitozkaya07` | [#124](https://github.com/seng321CoHobby/Co-Hobby/pull/124), [#131](https://github.com/seng321CoHobby/Co-Hobby/pull/131), [#139](https://github.com/seng321CoHobby/Co-Hobby/pull/139), [#142](https://github.com/seng321CoHobby/Co-Hobby/pull/142), [#146](https://github.com/seng321CoHobby/Co-Hobby/pull/146), [#151](https://github.com/seng321CoHobby/Co-Hobby/pull/151) |
| [#120](https://github.com/seng321CoHobby/Co-Hobby/issues/120) | DOC-11 Final report and contributions | `@xa1res` | `@beyazitKRGL` | `@Bruhun` | [#126](https://github.com/seng321CoHobby/Co-Hobby/pull/126), with [#147](https://github.com/seng321CoHobby/Co-Hobby/pull/147) |
| [#121](https://github.com/seng321CoHobby/Co-Hobby/issues/121) | OPS-11 Final release `v1.0.0` | `@sengProje64` | `@xa1res` | `@Bruhun` | [#150](https://github.com/seng321CoHobby/Co-Hobby/pull/150), [#152](https://github.com/seng321CoHobby/Co-Hobby/pull/152) |
| [#155](https://github.com/seng321CoHobby/Co-Hobby/issues/155) | UX-05 Web UI redesign | `@Bruhun` | — | `@sengProje64` | [#156](https://github.com/seng321CoHobby/Co-Hobby/pull/156) |
| [#159](https://github.com/seng321CoHobby/Co-Hobby/issues/159) | US-10, US-11 Join requests | `@Bruhun` | — | One per pull request: `@beyazitKRGL`, `@sengProje64`, `@bakicanerdogan`, `@yigitozkaya07`, `@xa1res` | [#160](https://github.com/seng321CoHobby/Co-Hobby/pull/160), [#161](https://github.com/seng321CoHobby/Co-Hobby/pull/161), [#162](https://github.com/seng321CoHobby/Co-Hobby/pull/162), [#163](https://github.com/seng321CoHobby/Co-Hobby/pull/163), [#164](https://github.com/seng321CoHobby/Co-Hobby/pull/164) |
| [#122](https://github.com/seng321CoHobby/Co-Hobby/issues/122) | QA-07 Final review sweep | `@xa1res` | `@beyazitKRGL` | `@yigitozkaya07` | — (checks of the submitted version) |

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
| Test report, final acceptance check, technical debt report | [`12-test-report.md`](12-test-report.md), [`13-mvp-acceptance.md`](13-mvp-acceptance.md), [`15-technical-debt-report.md`](15-technical-debt-report.md) |
| Final assessment checklist | [`14-final-assessment-checklist.md`](14-final-assessment-checklist.md) |
| Demo and defense plan | [`17-demo-and-defense.md`](17-demo-and-defense.md) |
| Earlier submissions | [Sprint 1](seng_321_sprint_1_submission.md), [Sprint 2](seng_321_sprint_2_submission.md), [Sprint 3](seng_321_sprint_3_submission.md) |

## 8 Known Limitations

- A page refresh on Group Detail needs the search again, because the contract has no operation for a single group.
- New join requests and answers are counted when a page opens or the browser tab gets the focus again. There is no email or push message, so somebody who does not visit the site is not told.
- Render's free database expires about 30 days after it was created.
- Login and registration have no rate limit (TD-01).
- After a logout, an access token still works until it expires, at most 15 minutes (TD-03).
- The group search and the public feed return every result; there is no paging (TD-05).
- The E2E tests run in Chromium at desktop size only.

Found after `v1.2.0`, fix ready but not merged:

- A quick double click on **Advance** can move a project two stages.
- A join message is lost when the user first has to create a profile.
- Create Profile shows an empty form to a user who already has a profile.

Found after `v1.2.0`, still open:

- **Approve** and **Deny** on a join request take effect at once, without a confirmation.
- After a rejected form, focus does not move to the first field with an error (fix proposed in [#148](https://github.com/seng321CoHobby/Co-Hobby/pull/148)).
- In the group search, open and filled roles differ only in the look of the dot.
- Stages are shown with their internal names, such as `WEEK_1`.
- Text typed into a form is lost when the session ends.
- Login and registration hold a database connection while the password is hashed, so many logins at once slow the API down.

The TD numbers refer to the [technical debt report](15-technical-debt-report.md) §4, which has the full list.
