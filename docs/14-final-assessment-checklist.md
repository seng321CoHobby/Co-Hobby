# Final Submission Assessment Checklist

**Course:** SENG 321 Software Engineering
**Team:** 19
**Project:** Co-Hobby
**Submission:** Final (due 2026-12-27; team target 2026-12-26)
**Status:** Plan on 2026-12-22, mid-point check on 2026-12-23, status updated on 2026-12-24 — authored by @xa1res (Issue #108, PROC-03); reviewer @Bruhun; to be ticked in the QA-07 sweep (Issue #122)

> The final submission asks for the completed system with a single-command Docker launch,
> integration and E2E test reports, SonarQube and technical debt reports, and a final release.
> This checklist turns the brief into rows the team can track. It is the reference for the
> release (#121), the final report (#120) and the final sweep (#122).

## 1. Sources

| ID | Source | Used for |
|---|---|---|
| SRC-1 | Final submission brief, as summarised in issue #108 (due 2026-12-27) | §2 deliverables, §3 submission requirements, §4 evaluation points |
| SRC-2 | [`11-sprint-3-assessment-checklist.md`](11-sprint-3-assessment-checklist.md) and the [Sprint 3 report](seng_321_sprint_3_submission.md) | §5 process rules carried over from Sprint 3 |
| SRC-3 | Final Submission issues #108–#122: tasks, owners, dependencies and target dates | §2 rows, §6 status, §7 ownership |
| SRC-4 | [`04-git-flow-policy.md`](04-git-flow-policy.md) and [`05-product-backlog.md`](05-product-backlog.md) (Definition of Done) | §5 process rules |

## 2. Required Deliverables (SRC-1, SRC-3)

**How to use this table:** the owner adds the evidence link when the PR is merged; the QA-07 sweep (#122) checks it and ticks the QA column. A row is ✅ only when its PR is merged into `develop` with CI green and one approval.

Legend: ✅ merged into `develop` · 🟡 open pull request · 🔴 no pull request yet

### F1 — Completed functionality

| ID | Check | Expected evidence | Issue / PR | Owner / Reviewer | Status | QA |
|---|---|---|---|---|---|---|
| F1.1 | US-01 to US-07 still work on the final version. | [`13-mvp-acceptance.md`](13-mvp-acceptance.md), final check | #119 / [PR #124](https://github.com/seng321CoHobby/Co-Hobby/pull/124) | @beyazitKRGL / @yigitozkaya07 | 🟡 plan only; the check has not been run | [ ] |
| F1.2 | US-08: register, log in, refresh and log out with a 15-minute access JWT and a rotating 7-day refresh token in an `httpOnly` cookie. | Auth integration tests, `api/openapi.yaml` | #109 / [PR #127](https://github.com/seng321CoHobby/Co-Hobby/pull/127) | @Bruhun / @sengProje64 | ✅ | [ ] |
| F1.3 | US-09: login and register pages, protected routes, one refresh and retry on `401`, logout. `DevSignIn` is not in the normal build. | Component tests; the flow in the compose stack | #110 / [PR #128](https://github.com/seng321CoHobby/Co-Hobby/pull/128) | @bakicanerdogan / @beyazitKRGL | 🟡 waiting for review; PR #127 is merged, and the branch now conflicts with `develop` in `frontend/README.md` | [ ] |
| F1.4 | The logo is in `docs/brand/`, the app header, the favicon and the README. | `docs/brand/README.md` | #111 | @bakicanerdogan / @xa1res | 🔴 | [ ] |
| F1.5 | The web UI matches the prototypes, works at phone width, and has loading, empty and error states. | `docs/screenshots/ux-03/` | #112 / [PR #123](https://github.com/seng321CoHobby/Co-Hobby/pull/123) | @beyazitKRGL / @xa1res | ✅ the logo and brand colours follow with #111 | [ ] |

### F2 — Single-command Docker launch and deployment

| ID | Check | Expected evidence | Issue / PR | Owner / Reviewer | Status | QA |
|---|---|---|---|---|---|---|
| F2.1 | `docker compose up --build` from a fresh clone starts the database, API and web app with real login. | Fresh-clone result in the PR | #113 / [PR #129](https://github.com/seng321CoHobby/Co-Hobby/pull/129) | @sengProje64 / @Bruhun | 🟡 the CI `docker` job starts the stack from a fresh checkout and logs in; the login page waits for #110 | [ ] |
| F2.2 | `.env.example` lists every variable, `api` and `web` have health checks, and no real secret is committed. | `.env.example`, `docker-compose.yml` | #113 / [PR #129](https://github.com/seng321CoHobby/Co-Hobby/pull/129) | @sengProje64 / @Bruhun | 🟡 | [ ] |
| F2.3 | The README has Docker instructions: prerequisites, the command, URLs, demo accounts and how to reset the data. | `README.md` "Run with Docker" | #113 / [PR #129](https://github.com/seng321CoHobby/Co-Hobby/pull/129) | @sengProje64 / @Bruhun | 🟡 | [ ] |
| F2.4 | The final version is deployed over HTTPS, and register, login and one full user flow pass on it. | <https://cohobby-web.onrender.com>, smoke test result | #118 | @Bruhun / @xa1res | 🔴 a `develop` build with the US-08 API is live; see R2 and R4 | [ ] |

### F3 — Integration and E2E test reports

| ID | Check | Expected evidence | Issue / PR | Owner / Reviewer | Status | QA |
|---|---|---|---|---|---|---|
| F3.1 | Integration tests (Failsafe, Testcontainers) cover the auth endpoints. | CI run | #109, #114 | @Bruhun, @yigitozkaya07 / @sengProje64 | ✅ the auth tests were merged with PR #127 | [ ] |
| F3.2 | Playwright tests cover the main flows against the compose stack in a CI `e2e` job, with a downloadable HTML report. | CI run and its Playwright artifact | #114 | @yigitozkaya07 / @sengProje64 | 🔴 | [ ] |
| F3.3 | The final test report gives the strategy, the number of unit, integration and E2E tests, results, coverage, and the CI run it came from. | [`12-test-report.md`](12-test-report.md) | #114 | @yigitozkaya07 / @sengProje64 | 🔴 the file still holds the Sprint 3 figures | [ ] |
| F3.4 | Backend line coverage stays at or above the 50% gate with the auth code included. | JaCoCo artifact of the release CI run | #109, #114 | @Bruhun, @yigitozkaya07 / @sengProje64 | 🟡 94.9% reported in PR #127, now merged; the release run is still to come | [ ] |

### F4 — SonarQube and technical debt reports

| ID | Check | Expected evidence | Issue / PR | Owner / Reviewer | Status | QA |
|---|---|---|---|---|---|---|
| F4.1 | Sonar analyses `backend` and `frontend` in CI with coverage imported, and the README shows the badge. | Sonar dashboard, CI run | #115 / [PR #130](https://github.com/seng321CoHobby/Co-Hobby/pull/130) | @sengProje64 / @Bruhun | 🟡 changes requested; no analysis runs until the `SONAR_TOKEN` secret is set (R7) | [ ] |
| F4.2 | The quality gate passes, with no blocker or critical issue and no open security hotspot. | Sonar dashboard | #116 | @yigitozkaya07 / @sengProje64 | 🔴 | [ ] |
| F4.3 | The technical debt report gives ratings, debt time and ratio, coverage, duplication, counts before and after, and a reason for each remaining item. | `docs/15-technical-debt-report.md` | #116 | @yigitozkaya07 / @sengProje64 | 🔴 | [ ] |

### F5 — Documentation, demo and defense

| ID | Check | Expected evidence | Issue / PR | Owner / Reviewer | Status | QA |
|---|---|---|---|---|---|---|
| F5.1 | The C4 and UML diagrams and the architecture document match the final code, with a login and refresh sequence diagram and design-decision notes. | [`08-architecture.md`](08-architecture.md), [`diagrams/`](diagrams/README.md) | #117 | @Bruhun / @bakicanerdogan | 🔴 | [ ] |
| F5.2 | There is a timed demo script with a backup plan, and defense notes for every member. | `docs/17-demo-and-defense.md` | #119 / [PR #124](https://github.com/seng321CoHobby/Co-Hobby/pull/124) | @beyazitKRGL / @yigitozkaya07 | 🟡 | [ ] |
| F5.3 | The whole team has held one full rehearsal before 2026-12-26. | Rehearsal log in `docs/17-demo-and-defense.md` | #119 | @beyazitKRGL / @yigitozkaya07 | 🔴 | [ ] |
| F5.4 | The final checklist is merged and kept current. | This file | #108 / [PR #125](https://github.com/seng321CoHobby/Co-Hobby/pull/125) | @xa1res / @Bruhun | ✅ | [ ] |

## 3. Submission Requirements (SRC-1)

| ID | Check | Expected evidence | Issue | Status | QA |
|---|---|---|---|---|---|
| S1 | Team information: team 19, Co-Hobby, and members with student numbers and GitHub accounts. | `docs/16-final-submission.md` | #120 | 🟡 in the draft, [PR #126](https://github.com/seng321CoHobby/Co-Hobby/pull/126) | [ ] |
| S2 | The repository link: <https://github.com/seng321CoHobby/Co-Hobby> | `docs/16-final-submission.md` | #120 | 🟡 in the draft, [PR #126](https://github.com/seng321CoHobby/Co-Hobby/pull/126) | [ ] |
| S3 | The submitted version: the annotated `v1.0.0` tag on `main` and its GitHub Release. | Releases page | #121 | 🔴 | [ ] |
| S4 | Each member's name and responsibilities. | `docs/16-final-submission.md`, [`CONTRIBUTIONS.md`](../CONTRIBUTIONS.md) | #120 | 🟡 in the draft, [PR #126](https://github.com/seng321CoHobby/Co-Hobby/pull/126); the final contributions are missing | [ ] |
| S5 | Links to the issues, pull requests, technical documentation, architecture diagrams, test reports and CI runs. | Traceability table in the report | #120 | 🟡 in the draft, [PR #126](https://github.com/seng321CoHobby/Co-Hobby/pull/126); the final links are missing | [ ] |
| S6 | Links to the Sonar dashboard and the technical debt report. | `docs/16-final-submission.md` | #116, #120 | 🔴 | [ ] |
| S7 | Docker instructions. | `README.md`, linked from the report | #113, #120 | 🟡 in the draft, [PR #126](https://github.com/seng321CoHobby/Co-Hobby/pull/126); the final instructions are in [PR #129](https://github.com/seng321CoHobby/Co-Hobby/pull/129) | [ ] |
| S8 | The link to the working (deployed) system. | `README.md`, `docs/16-final-submission.md` | #118, #120 | 🟡 in the draft, [PR #126](https://github.com/seng321CoHobby/Co-Hobby/pull/126); the final version waits for #118 | [ ] |
| S9 | The GitHub Release attaches the test, coverage and technical debt reports, and its notes link the CI run, the Sonar report and the live system. | `v1.0.0` GitHub Release | #121 | 🔴 | [ ] |
| S10 | Every link in the README and the final report opens from a logged-out browser. | QA-07 sweep | #122 | 🔴 | [ ] |
| S11 | The submission is on Microsoft Teams before the deadline. | Teams submission | #122 | 🔴 | [ ] |

## 4. Evaluation Points (SRC-1)

| ID | Evaluation point | Evidence rows | QA |
|---|---|---|---|
| E1 | Functionality | F1.1–F1.5 | [ ] |
| E2 | Architecture | F5.1 | [ ] |
| E3 | Automated testing | F3.1–F3.4 | [ ] |
| E4 | Docker-based deployment | F2.1–F2.4 | [ ] |
| E5 | Documentation | F4.3, F5.1, F5.4, S1–S10 | [ ] |
| E6 | Repository history | P1–P4 | [ ] |
| E7 | Individual contributions | §7, S4 | [ ] |
| E8 | Live demo and architectural defense | F2.4, F5.2, F5.3 | [ ] |

## 5. Process and GitHub Evidence (SRC-2, SRC-4)

| ID | Check | How to verify | Status on 2026-12-24 | QA |
|---|---|---|---|---|
| P1 | Repository history stays intact: no force-push, history rewrite or squash on `main` or `develop`. | Repository activity log | No force-push on `main` or `develop`; the ruleset blocks it for both branches | [ ] |
| P2 | The release PR `develop` → `main` uses a merge commit. | Release PR | The ruleset allows merge and rebase, so choose "Create a merge commit" by hand | [ ] |
| P3 | Every final PR targets `develop`, references its issue (`Refs #N`), and has one approval and green `backend` and `frontend` checks before merge. | PR list from #123 on | PRs #123, #125 and #127 were merged with one approval and green checks. The open PRs #124, #126 and #128–#131 target `develop`, reference their issue and have green checks; none has an approval yet | [ ] |
| P4 | Commits follow Conventional Commits and reference the issue. | `git log sprint-3..origin/develop` | Followed by every non-merge commit since `sprint-3` on `develop`; to be checked again in the sweep | [ ] |
| P5 | Every final issue has the `Final Submission` milestone, the `final` label, one Responsible owner and one Reviewer. | Issue list filtered by milestone | Confirmed for all 15 issues (#108–#122); no open issue is outside the milestone | [ ] |
| P6 | No real secret is committed (NFR-S-04). | Repository search, Sonar hotspots | To be checked after #113; #109 is merged | [ ] |
| P7 | Every final issue is closed after its evidence is merged. | Issue list | 14 open, #109 closed; the PR of #108 is merged; #112 stays open for the logo | [ ] |

## 6. Status and Mid-Point Check

Mid-point check on 2026-12-23, updated on the evening of 2026-12-24 after PRs #125 and #127 were merged. `develop` is at `6b27d9d`, and its CI run is green.

**Result:** three of the 15 issues have their main PR merged (#108, #109, #112), five have an open PR (#110, #113, #115, #119, #120) and seven have no PR yet. The critical path is now PR #128 and PR #129: the E2E tests (#114) and the final deployment (#118) wait for both.

| Issue | Owner | Target | Waits for | State on 2026-12-24 | Flag |
|---|---|---|---|---|---|
| #108 PROC-03 plan | @xa1res | 12-21 | — | PR #125 merged | Done |
| #109 US-08 auth backend | @Bruhun | 12-22 | — | PR #127 merged, issue closed | Done |
| #111 UX-04 logo | @bakicanerdogan | 12-22 | — | No branch or PR | **Behind by two days** — holds the last task of #112 |
| #115 OPS-09 Sonar in CI | @sengProje64 | 12-22 | `SONAR_TOKEN` secret | PR #130 open, checks green, changes requested by @Bruhun | **Behind by two days** — blocks #116 |
| #110 US-09 auth frontend | @bakicanerdogan | 12-23 | — | PR #128 open, checks green, waiting for review by @beyazitKRGL; conflicts with `develop`, and @Bruhun reported a bug when the refresh call fails | **Behind by one day** — blocks #114, #116, #118 |
| #112 UX-03 UI polish | @beyazitKRGL | 12-23 | #111 | PR #123 merged; the logo and brand colours are left | On track, except the logo |
| #113 OPS-08 Docker | @sengProje64 | 12-23 | — | PR #129 open, checks green; the requested change was pushed, waiting for a second review by @Bruhun | **Behind by one day** — blocks #114, #118 |
| #117 ARCH-06 architecture | @Bruhun | 12-24 | — | No branch or PR | **Due today**; no longer blocked |
| #114 QA-04 E2E tests | @yigitozkaya07 | 12-25 | #110, #112, #113 | No branch or PR | At risk — waits for #110 and #113; blocks #119 |
| #116 QA-06 technical debt | @yigitozkaya07 | 12-25 | #110, #115 | No branch or PR | At risk |
| #118 OPS-10 redeploy | @Bruhun | 12-26 | #110, #113 | Not started | At risk |
| #119 PO-02 demo and defense | @beyazitKRGL | 12-26 | #114 | PR #124 open with the plan, checks green; corrected after the review, waiting for a second review by @yigitozkaya07. PR #131 (backlog and SRS) open, checks green, no review yet | Plan on track; the check waits |
| #120 DOC-11 final report | @xa1res | 12-26 | All others | Draft PR #126 open, checks green | Draft on track; the final links wait |
| #121 OPS-11 release | @sengProje64 | 12-26 | All others | Not started | Waiting |
| #122 QA-07 final sweep | @xa1res | 12-26 | #121 | Not started | Waiting |

### Risks and proposed actions (for the team to confirm)

| ID | Risk | Proposed action | Who |
|---|---|---|---|
| R1 | PR #127 is merged, but US-09 (PR #128) and Docker (PR #129) are not, and #114 and #118 wait for both. | Resolve the conflict and the reported bug in PR #128 and review it; review PR #129 again. Both today. | @bakicanerdogan, @beyazitKRGL, @sengProje64, @Bruhun |
| R2 | The live API sleeps on the free plan and wakes up slowly. On 2026-12-22 the first requests got no answer within 100 seconds, and then within 50 seconds; once awake it answered in 1.2 seconds. On 2026-12-23 it answered about 2 minutes 20 seconds after the first request. On 2026-12-24 a first request got no answer within 100 seconds. The README says up to a minute. | Correct the time in the README as part of #118, and wake the API well before the demo and before the jury opens the link. | @Bruhun |
| R3 | The final issues depend on each other in a circle: #121 waits for all others, #120 waits for all others, and #118 redeploys after the release. | Follow the release order below. | @sengProje64, @xa1res |
| R4 | `render.yaml` says to deploy from `develop`, but #118 redeploys from `main`. On 2026-12-24 the live API already had the login endpoint of PR #127, which is not on `main`. | Set the Render branch to `main` as part of #118. | @Bruhun |
| R5 | US-08 and US-09 are not in `05-product-backlog.md`, and US-09 is not in `06-srs.md`. PR #131 adds them. | Review and merge PR #131 before the release. | @beyazitKRGL |
| R6 | The logo (#111) waits for nothing, but was due on 2026-12-22 and has no PR yet. | Open the PR today. If the logo is late, release with the current header and favicon and record it as a known limitation. | @bakicanerdogan |
| R7 | The Sonar job of PR #130 passes without an analysis while the SonarQube Cloud project and the `SONAR_TOKEN` secret are missing. #116 needs the first results. | An organisation admin sets up the project and the secret today, with the steps in PR #130. | @sengProje64, organisation admin |

### Release order

1. Merge #109–#117, the configuration part of #118, the compose-stack check of #119 and the draft report of #120 into `develop`. CI, the E2E job and the Sonar gate are green.
2. Open the reviewed release PR `develop` → `main` with a merge commit, and wait for green CI on `main` (#121).
3. Create the annotated `v1.0.0` tag and the GitHub Release with the reports attached (#121).
4. Redeploy from `main`, run the smoke test, and run the live-link acceptance check (#118, #119).
5. Add the final links to the report through a docs PR, as in Sprint 3 (#120).
6. Run the final sweep and submit on Teams (#122).

## 7. Ownership and Contribution Balance (SRC-3)

**Target:** every member is Responsible for at least one final issue and reviews at least one. Final PR and review counts go into `CONTRIBUTIONS.md` (#120).

| Member | Responsible | Contributor | Reviewer | Meets target? |
|---|---|---|---|---|
| @Bruhun (Enes Alp Erkmen) | #109, #117, #118 | #110, #116 | #108, #113, #115, #120, #121 | Planned |
| @bakicanerdogan (Baki Can Erdoğan) | #110, #111 | #112, #114 | #117 | Planned |
| @beyazitKRGL (Yıldırım Beyazıt Köroğlu) | #112, #119 | #111, #120, #122 | #110 | Planned |
| @yigitozkaya07 (Hüseyin Yiğit Özkaya) | #114, #116 | #115 | #119, #122 | Planned |
| @sengProje64 (Abdullah Şar) | #113, #115, #121 | #118 | #109, #114, #116 | Planned |
| @xa1res (Mete Dugan) | #108, #120, #122 | #119, #121 | #111, #112, #118 | Planned |
