# Sprint 3 Assessment Checklist

**Course:** SENG 321 Software Engineering
**Team:** 19
**Project:** Co-Hobby
**Sprint:** 3 (due 2026-12-14 23:59)
**Status:** Plan and mid-sprint check on 2026-12-10 — authored by @xa1res (Issue #60, PROC-02); reviewer @Bruhun; to be ticked by @yigitozkaya07 in the QA-03 sweep (Issue #76)

> Sprint 3 asks for a working MVP, a GitHub Actions CI pipeline, and unit tests with at least
> 50% coverage. As in Sprint 2, no official rubric has been shared, so this checklist turns the
> assignment text into rows the team can track. It is the reference for the QA-03 sweep (#76),
> the release (#74) and the submission report (#75).

## 1. Sources

| ID | Source | Used for |
|---|---|---|
| SRC-1 | Sprint 3 assignment text on Microsoft Teams (MVP, GitHub Actions CI, unit tests with at least 50% coverage; due 2026-12-14 23:59) | §2 deliverables, §3 submission requirements, §4 evaluation points |
| SRC-2 | [`10-sprint-2-assessment-checklist.md`](10-sprint-2-assessment-checklist.md) and the Sprint 2 report | §5 process rules carried over from Sprint 2 |
| SRC-3 | [`05-product-backlog.md`](05-product-backlog.md) (acceptance criteria, Definition of Done, implementation order) and [`07-nfr-quality-measures.md`](07-nfr-quality-measures.md) §3 | §2 story rows, §6 mid-sprint check |
| SRC-4 | Team agreements: [`04-git-flow-policy.md`](04-git-flow-policy.md) and the Sprint 3 issues #60–#76 | §5 process rules, §7 ownership |

**Official rubric:** not available. This checklist applies instead.

## 2. Required Deliverables (SRC-1, SRC-3)

**How to use this table:** the QA-03 sweep (#76) fills the Evidence link and ticks the QA column. A story row is ✅ only when its PR is merged into `develop` and meets the Definition of Done in `05-product-backlog.md` (contract match, automated tests for every acceptance criterion, CI green, coverage at or above 50%).

Legend: ✅ merged into `develop` · 🟡 open pull request · 🔴 no pull request yet

Status snapshot: 2026-12-13, first part of the QA-03 sweep, on `develop` at `5368956`; the deployment rows were added at `a9cd344`. Final sweep on 2026-12-14, on `develop` at `84d875d` after the release (#74) and the report (#75, PRs #100 and #101).

### D1 — MVP core functionality (US-01 to US-07)

| ID | Check | Evidence | Issue / PR | Owner / Reviewer | Status | QA |
|---|---|---|---|---|---|---|
| D1.0a | Spring Boot backend skeleton: layered packages, Flyway schema, `Problem` error handler, local JWT stub, `/api/v1`, JaCoCo report from `mvn verify`. | `backend/`, `backend/README.md` | #61 / [PR #77](https://github.com/seng321CoHobby/Co-Hobby/pull/77) | @Bruhun / @bakicanerdogan | ✅ | [x] |
| D1.0b | React web frontend skeleton with one route per Figma screen and the dev sign-in. | `frontend/`, `frontend/README.md` | #62 / [PR #78](https://github.com/seng321CoHobby/Co-Hobby/pull/78) | @bakicanerdogan / @Bruhun | ✅ | [x] |
| D1.1 | US-01: public `GET /tags` and `POST /profiles` with the profile creation screen. | `ProfileApiMockMvcTest`, `ProfileCreationPage.test.tsx` | #64 / [PR #79](https://github.com/seng321CoHobby/Co-Hobby/pull/79), [PR #86](https://github.com/seng321CoHobby/Co-Hobby/pull/86) | @bakicanerdogan / @yigitozkaya07 | ✅ | [x] |
| D1.2 | US-02: `POST /groups` creates a group with the creator as `OWNER` and open `neededRoles`. | `GroupApiMockMvcTest`, `CreateGroupPage.test.tsx` | #65 / [PR #81](https://github.com/seng321CoHobby/Co-Hobby/pull/81) | @beyazitKRGL / @Bruhun | ✅ | [x] |
| D1.3 | US-03: public group search by `category` and `seekingRole`. | `GroupApiMockMvcTest`, `GroupSearchPage.test.tsx` | #66 / [PR #83](https://github.com/seng321CoHobby/Co-Hobby/pull/83) | @yigitozkaya07 / @beyazitKRGL | ✅ | [x] |
| D1.4 | US-04: owner-only member assignment with the `ROLE_SLOT_FULL` and duplicate `409` guards. | `GroupMemberApiMockMvcTest`, `MemberAssignmentPage.test.tsx` | #67 / [PR #85](https://github.com/seng321CoHobby/Co-Hobby/pull/85) | @Bruhun / @bakicanerdogan | ✅ | [x] |
| D1.5 | US-05: `POST /projects` starts a project in `PLANNING` with `isShared: false`, owner only. | `ProjectApiMockMvcTest`, `MilestonesPage.test.tsx` | #68 / [PR #87](https://github.com/seng321CoHobby/Co-Hobby/pull/87) | @sengProje64 / @xa1res | ✅ | [x] |
| D1.6 | US-06: sequential stage transitions `PLANNING → WEEK_1 → WEEK_2 → COMPLETED`; skipped or backward stages return `409`. | `ProjectApiMockMvcTest`, `ProgressStageTest`, `MilestonesPage.test.tsx` | #69 / [PR #88](https://github.com/seng321CoHobby/Co-Hobby/pull/88) | @sengProje64 / @Bruhun | ✅ | [x] |
| D1.7 | US-07: owner shares a `COMPLETED` project (`409` otherwise); public `GET /feed/projects` needs no token. | `ProjectApiMockMvcTest`, `ShareProjectPage.test.tsx`, `FeedPage.test.tsx` | #70 / [PR #91](https://github.com/seng321CoHobby/Co-Hobby/pull/91) | @xa1res / @beyazitKRGL | ✅ | [x] |
| D1.8 | Every US-01 to US-07 acceptance criterion passes on the running MVP, and a 5-minute demo script exists. | [`13-mvp-acceptance.md`](13-mvp-acceptance.md) | #73 / [PR #89](https://github.com/seng321CoHobby/Co-Hobby/pull/89), [PR #93](https://github.com/seng321CoHobby/Co-Hobby/pull/93) | @beyazitKRGL / @yigitozkaya07 | ✅ | [x] |
| D1.9 | The MVP is deployed over HTTPS with demo seed data, and the working-system link is in `README.md`. | <https://cohobby-web.onrender.com>, `README.md` "Live demo" | #72 / [PR #94](https://github.com/seng321CoHobby/Co-Hobby/pull/94), [PR #96](https://github.com/seng321CoHobby/Co-Hobby/pull/96) | @Bruhun / @sengProje64 | ✅ | [x] |

### D2 — CI pipeline (GitHub Actions)

| ID | Check | Evidence | Issue / PR | Owner / Reviewer | Status | QA |
|---|---|---|---|---|---|---|
| D2.1 | `.github/workflows/ci.yml` runs on `push` and `pull_request` to `develop` and `main`. | [`ci.yml`](../.github/workflows/ci.yml) | #63 / [PR #82](https://github.com/seng321CoHobby/Co-Hobby/pull/82) | @sengProje64 / @yigitozkaya07 | ✅ | [x] |
| D2.2 | The backend job runs `mvn -B verify` on Temurin 21. | [CI run 49155103782](https://github.com/seng321CoHobby/Co-Hobby/actions/runs/49155103782) | #63 / [PR #82](https://github.com/seng321CoHobby/Co-Hobby/pull/82) | @sengProje64 / @yigitozkaya07 | ✅ | [x] |
| D2.3 | The frontend job runs `npm ci`, `npm run lint`, `npm test -- --coverage` and `npm run build`. | [CI run 49155103782](https://github.com/seng321CoHobby/Co-Hobby/actions/runs/49155103782) | #63 / [PR #82](https://github.com/seng321CoHobby/Co-Hobby/pull/82) | @sengProje64 / @yigitozkaya07 | ✅ | [x] |
| D2.4 | The Surefire test report and the JaCoCo HTML report are uploaded as workflow artifacts. | [CI run 49155103782](https://github.com/seng321CoHobby/Co-Hobby/actions/runs/49155103782): `backend-test-reports`, `backend-coverage-report`, `frontend-coverage-report` | #63 / [PR #82](https://github.com/seng321CoHobby/Co-Hobby/pull/82) | @sengProje64 / @yigitozkaya07 | ✅ | [x] |
| D2.5 | The CI checks are required status checks on `develop` and `main`, and the README shows a CI badge. | Repository rulesets, `README.md` | #63 / [PR #82](https://github.com/seng321CoHobby/Co-Hobby/pull/82) | @sengProje64 / @yigitozkaya07 | ✅ `backend` and `frontend` are required status checks in the "Direct Push Prevention" ruleset for `main` and `develop`; the README shows the CI badge | [x] |
| D2.6 | The OpenAPI lint workflow still passes, with a pinned Redocly CLI version. | `validate-openapi.yml` | #63 / [PR #82](https://github.com/seng321CoHobby/Co-Hobby/pull/82) | @sengProje64 / @yigitozkaya07 | ✅ Redocly CLI is pinned to 2.91.0. The workflow runs only when `api/openapi.yaml` changes; the contract did not change between `sprint-2` and `sprint-3`, and the last run is green | [x] |

### D3 — Unit tests and coverage

| ID | Check | Evidence | Issue / PR | Owner / Reviewer | Status | QA |
|---|---|---|---|---|---|---|
| D3.1 | JaCoCo `check` fails the build below 50% overall line coverage. | `backend/pom.xml`; [PR #82](https://github.com/seng321CoHobby/Co-Hobby/pull/82) shows the build failing when the minimum is above the coverage | #63 / [PR #82](https://github.com/seng321CoHobby/Co-Hobby/pull/82) | @sengProje64 / @yigitozkaya07 | ✅ | [x] |
| D3.2 | Every story has service unit tests and MockMvc tests for each status code in its acceptance criteria. | Test classes of D1.1–D1.7 | #64–#70 / [PR #79](https://github.com/seng321CoHobby/Co-Hobby/pull/79), [PR #81](https://github.com/seng321CoHobby/Co-Hobby/pull/81), [PR #83](https://github.com/seng321CoHobby/Co-Hobby/pull/83), [PR #85](https://github.com/seng321CoHobby/Co-Hobby/pull/85), [PR #86](https://github.com/seng321CoHobby/Co-Hobby/pull/86), [PR #87](https://github.com/seng321CoHobby/Co-Hobby/pull/87), [PR #88](https://github.com/seng321CoHobby/Co-Hobby/pull/88), [PR #91](https://github.com/seng321CoHobby/Co-Hobby/pull/91) | Story owners | ✅ | [x] |
| D3.3 | Shared fixtures, the role-matrix test (`401` / `403` on every write endpoint) and the `Problem` schema assertion exist. | `WriteEndpointAuthMatrixTest`, `OwnerOnlyMatrixIT`, `ProblemSchemaContractTest`, `support/` | #71 / [PR #84](https://github.com/seng321CoHobby/Co-Hobby/pull/84), [PR #90](https://github.com/seng321CoHobby/Co-Hobby/pull/90) | @yigitozkaya07 / @sengProje64 | ✅ | [x] |
| D3.4 | `docs/12-test-report.md` gives the test strategy, test counts per layer, overall and service-layer coverage, and links the CI run and JaCoCo artifact it came from. | [`12-test-report.md`](12-test-report.md) | #71 / [PR #90](https://github.com/seng321CoHobby/Co-Hobby/pull/90), [PR #92](https://github.com/seng321CoHobby/Co-Hobby/pull/92) | @yigitozkaya07 / @sengProje64 | ✅ | [x] |
| D3.5 | The coverage figure in the test report, the release notes and the submission report matches the JaCoCo artifact of the release CI run, and it is at least 50%. | Release CI run artifact | #71, #74, #75 | @yigitozkaya07, @sengProje64, @xa1res | ✅ the `jacoco.csv` in the release asset `backend-coverage-report.zip` ([run 49160619459](https://github.com/seng321CoHobby/Co-Hobby/actions/runs/49160619459)) gives 94.1% (512/544) overall and 100% (207/207) for the service layer, the same as the test report, the release notes and the submission report | [x] |

## 3. Submission Requirements (SRC-1)

| ID | Check | Evidence | Issue / PR | Status | QA |
|---|---|---|---|---|---|
| S1 | Team information is given: team 19, Co-Hobby, and members with student numbers and GitHub accounts. | `seng_321_sprint_3_submission.md` | #75 | ✅ [PR #101](https://github.com/seng321CoHobby/Co-Hobby/pull/101) | [x] |
| S2 | The report links the GitHub repository: <https://github.com/seng321CoHobby/Co-Hobby> | `seng_321_sprint_3_submission.md` | #75 | ✅ [PR #101](https://github.com/seng321CoHobby/Co-Hobby/pull/101) | [x] |
| S3 | The report identifies the submitted MVP: the annotated `sprint-3` tag on `main` and its GitHub Release. | Releases page | #74, #75 | ✅ [`sprint-3`](https://github.com/seng321CoHobby/Co-Hobby/releases/tag/sprint-3) is an annotated tag on `main` at `de7ede7`; the report links it ([PR #101](https://github.com/seng321CoHobby/Co-Hobby/pull/101)) | [x] |
| S4 | The report gives each of the six members' names and Sprint 3 responsibilities. | `seng_321_sprint_3_submission.md`, `CONTRIBUTIONS.md` | #75 | ✅ [PR #101](https://github.com/seng321CoHobby/Co-Hobby/pull/101), [PR #100](https://github.com/seng321CoHobby/Co-Hobby/pull/100) | [x] |
| S5 | The report links the Sprint 3 issues, pull requests, test report, CI pipeline runs and coverage report. | Traceability table in the report | #75 | ✅ report §7 ([PR #101](https://github.com/seng321CoHobby/Co-Hobby/pull/101)) | [x] |
| S6 | The report gives the link to the working (deployed) system. | Live demo link | #72, #75 | ✅ report §2 ([PR #101](https://github.com/seng321CoHobby/Co-Hobby/pull/101)); the live demo answers 200 | [x] |
| S7 | The GitHub Release attaches the JaCoCo coverage report and the test report, and its notes link the CI run and the live demo. | `sprint-3` GitHub Release | #74 | ✅ assets `backend-coverage-report.zip`, `backend-test-reports.zip`, `frontend-coverage-report.zip`; the notes link [run 49160619459](https://github.com/seng321CoHobby/Co-Hobby/actions/runs/49160619459), the test report and the live demo | [x] |
| S8 | Every link in the report, README and `CONTRIBUTIONS.md` resolves from a logged-out browser. | QA-03 sweep | #76 | ✅ on 2026-12-14, without signing in: 84 links in the report and `README.md`, 108 in `CONTRIBUTIONS.md`. All answer 200, except the API base URL, which answers 401 without a token, as expected | [x] |
| S9 | The report is uploaded to the Teams assignment before 2026-12-14 23:59 (PDF export if needed). | Teams submission | #75 | 🟡 PDF export ready; upload by @xa1res | [ ] |

## 4. Evaluation Points (SRC-1)

The assignment grades the six points below. Each one points to the rows above that carry its evidence.

| ID | Evaluation point | Evidence rows | QA |
|---|---|---|---|
| E1 | MVP functionality | D1.1–D1.9 | [x] |
| E2 | CI implementation | D2.1–D2.6 | [x] |
| E3 | Coverage (at least 50%) | D3.1–D3.5 | [x] |
| E4 | Commit history | P1, P3, P6 | [x] |
| E5 | Pull requests | P2, P4 | [x] |
| E6 | Individual contributions | §7, `CONTRIBUTIONS.md` Sprint 3 section (#75) | [x] |

## 5. Process and GitHub Evidence (SRC-2, SRC-4)

| ID | Check | How to verify | Status | QA |
|---|---|---|---|---|
| P1 | Repository history stays intact: no force-push, history rewrite or squash on `main` or `develop`. The release PR uses a merge commit. | Commit graph; compare `sprint-2` with `main` | ✅ the repository activity log has no force-push on `main` or `develop`; release PR #97 is a merge commit, and `sprint-2` is in the history of `main` | [x] |
| P2 | Every Sprint 3 pull request targets `develop` (the release PR targets `main`), references its issue (`Refs #N`) and has at least one approval before merge. | Closed PR list from #77 on | ✅ PRs #77–#101 all reference their issue and have an approval before merge; only release PR #97 targets `main` | [x] |
| P3 | Commits follow Conventional Commits (`feat:`, `fix:`, `test:`, `docs:`, `ci:`, …) and reference the issue. | `git log origin/main..origin/develop` | ✅ all 38 non-merge commits between `sprint-2` and `sprint-3` use a Conventional Commits type and reference their issue; one uses the `ops:` type (`68089c0`) | [x] |
| P4 | CI is green on every story PR before merge, and the latest run on `main` is green after the release. | Actions tab | 🟡 PRs #79, #81 and #86 were merged before the CI workflow existed (PR #82); every PR after that ran CI, and [run 49160619459](https://github.com/seng321CoHobby/Co-Hobby/actions/runs/49160619459) on `main` is green | [x] |
| P5 | Every Sprint 3 issue (#60–#76) has the `sprint-3` label, an area label, the `Sprint 3` milestone, one Responsible owner and one Reviewer. | Issue list filtered by milestone | ✅ checked 2026-12-13 | [x] |
| P6 | Every commit author email is linked to the member's GitHub account. | Commit list on GitHub | ✅ all 79 commits from `sprint-2` to `develop` are linked to a GitHub account | [x] |
| P7 | No secrets are committed; deployment secrets live in the host's environment settings (NFR-S-04). | Repository search, #72 PR | ✅ so far: no real secret in `develop` at `a9cd344`. Render generates the JWT secret; the passwords in the compose files are for local use only | [x] |
| P8 | The release follows this order: all Sprint 3 PRs merged into `develop` with CI green, then the reviewed release PR to `main`, then CI green on `main`, then the `sprint-3` tag and GitHub Release, then the final links in the report. | #74, #75 | ✅ all story PRs merged into `develop` with CI green, then release PR #97, then [run 49160619459](https://github.com/seng321CoHobby/Co-Hobby/actions/runs/49160619459) green on `main`, then the `sprint-3` tag and Release; the report followed in PR #101 | [x] |
| P9 | Every Sprint 3 issue is closed after its evidence is merged, or explicitly carried over to Sprint 4. | Issue list after the release | ✅ #60–#75 are closed; #76 is closed after this sweep | [x] |

## 6. Mid-Sprint Check (2026-12-10)

The plan asked for a check around 2026-12-08 against the implementation order in `05-product-backlog.md`. Snapshot on 2026-12-10, four days before the deadline:

| Order | Item | Owner | Target | State on 2026-12-10 | Flag |
|---|---|---|---|---|---|
| — | ARCH-04 backend skeleton (#61) | @Bruhun | 12-02 | Merged (PR #77) | On track |
| — | ARCH-05 frontend skeleton (#62) | @bakicanerdogan | 12-03 | Merged (PR #78) | On track |
| — | OPS-05 CI pipeline (#63) | @sengProje64 | 12-03 | No branch or PR | **Behind** — every story's DoD needs CI |
| 1 | US-01 (#64) | @bakicanerdogan | 12-06 | PR #79 open since 12-07, waiting for review by @yigitozkaya07 | **Behind** — blocks US-02 |
| 2 | US-02 (#65) | @beyazitKRGL | 12-07 | No branch or PR | **Behind** — blocks US-03, US-04 |
| 3 | US-03 (#66) | @yigitozkaya07 | 12-08 | No branch or PR | **Behind** |
| 4 | US-04 (#67) | @Bruhun | 12-09 | No branch or PR | **Behind** — blocks US-05 |
| 5 | US-05 (#68) | @sengProje64 | 12-09 | No branch or PR | **Behind** — blocks US-06 |
| 6 | US-06 (#69) | @sengProje64 | 12-10 | No branch or PR | **Behind** — blocks US-07 |
| 7 | US-07 (#70) | @xa1res | 12-11 | Not started; waiting for US-06 | At risk |
| — | QA-02, OPS-06, PO-01 (#71–#73) | various | 12-11 / 12-12 | Not started | At risk |

**Proposed actions for the remaining days (for the team to confirm):**

1. Review and merge PR #79 (US-01) first; it is the only open story PR.
2. Start OPS-05 (#63) in parallel, since it only needs the backend skeleton.
3. US-02 to US-07 can be coded in parallel against the Flyway schema from #61 (all tables already exist), as long as each PR is rebased on `develop` before merge and keeps the dependency order for merging.
4. If a story cannot be merged with tests and CI green by 2026-12-13, record it as carried over to Sprint 4 in this checklist and the report instead of merging it untested.

## 7. Ownership and Contribution Balance (SRC-1, SRC-4)

**Target:** every member is Responsible for at least one Sprint 3 implementation or delivery issue and reviews at least one PR. Final authored-PR and review counts go into `CONTRIBUTIONS.md` (#75).
PRs are counted up to #93. OPS-05 (#63) was planned for @sengProje64; @yigitozkaya07 implemented it (PR #82) and @sengProje64 reviewed it.

| Member | Responsible (Sprint 3) | Reviewer (Sprint 3) | Meets target? |
|---|---|---|---|
| @Bruhun (Enes Alp Erkmen) | ARCH-04 #61, US-04 #67, OPS-06 #72 | #60, #62, #65, #69, #74, #75 | Yes — merged PRs #77, #85, #86; approved #78, #80, #81, #88 |
| @bakicanerdogan (Baki Can Erdoğan) | ARCH-05 #62, US-01 #64 | #61, #67 | Yes — merged PRs #78, #79; approved #77, #85, #86 |
| @beyazitKRGL (Yıldırım Beyazıt Köroğlu) | US-02 #65, PO-01 #73 | #66, #70, #76 | Yes — merged PRs #81, #89, #93; approved #83, #91 |
| @yigitozkaya07 (Hüseyin Yiğit Özkaya) | US-03 #66, QA-02 #71, QA-03 #76 | #63, #64, #73 | Yes — merged PRs #82, #83, #84, #90, #92; approved #79, #89, #93 |
| @sengProje64 (Abdullah Şar) | OPS-05 #63, US-05 #68, US-06 #69, OPS-07 #74 | #71, #72 | Yes — merged PRs #87, #88; approved #82, #84, #90, #92 |
| @xa1res (Mete Dugan) | PROC-02 #60, US-07 #70, DOC-10 #75 | #68 | Yes — merged PRs #80, #91; approved #87 |

## 8. Open Items Before the Deadline

| Order | Item | Owner / Reviewer | Target | Status |
|---|---|---|---|---|
| 1 | Review and merge PR #79 (US-01) | @bakicanerdogan / @yigitozkaya07 | ASAP | ✅ |
| 2 | CI pipeline with the 50% coverage gate (#63) | @sengProje64 / @yigitozkaya07 | 12-11 | ✅ gate merged; `backend` and `frontend` are required checks |
| 3 | US-02 to US-06 PRs (#65–#69) | Story owners | 12-12 | ✅ |
| 4 | US-07 PR (#70) | @xa1res / @beyazitKRGL | 12-12 | ✅ |
| 5 | Test suite and `docs/12-test-report.md` (#71) | @yigitozkaya07 / @sengProje64 | 12-12 | ✅ |
| 6 | Deployment and live demo link (#72) | @Bruhun / @sengProje64 | 12-12 | ✅ |
| 7 | MVP acceptance and demo script (#73) | @beyazitKRGL / @yigitozkaya07 | 12-13 | ✅ |
| 8 | Release PR, `sprint-3` tag and GitHub Release (#74) | @sengProje64, @xa1res / @Bruhun | 12-13 | ✅ |
| 9 | Submission report, `CONTRIBUTIONS.md`, README (#75) | @xa1res, @yigitozkaya07 / @Bruhun | 12-14 | ✅ |
| 10 | QA-03 final sweep against this checklist (#76) | @yigitozkaya07, @xa1res / @beyazitKRGL | 12-14 | ✅ |
| 11 | Teams upload | @xa1res | 12-14 23:59 | 🟡 PDF ready |

## 9. QA-03 Findings (2026-12-13, updated 2026-12-14)

| # | Finding | What is needed | Who |
|---|---|---|---|
| Q1 | No status check is required on `develop` or `main` (D2.5), so a PR can be merged while CI is red. | Done: `backend` and `frontend` are required checks for `main` and `develop` (checked 2026-12-14). | Organisation admin |
| Q2 | The `lint` job only runs when `api/openapi.yaml` changes. If it were a required check, every other PR would wait for a check that never starts. | Done: `lint` is not a required check. | @yigitozkaya07 |
| Q3 | The code of #67 was merged, but the issue was still open (P9). | Done: closed on 2026-12-13. | @Bruhun |
| Q4 | PRs #91, #94 and #96 have no `sprint-3` label or milestone, unlike the other Sprint 3 PRs. | Done: labels and milestone added on 2026-12-14. | PR authors |
