# Final Submission Assessment Checklist

**Course:** SENG 321 Software Engineering
**Team:** 19
**Project:** Collabio (formerly Co-Hobby)
**Submission:** Final (due 2026-12-27; team target 2026-12-26)
**Status:** Plan on 2026-12-22, mid-point check on 2026-12-23, status updated on 2026-12-24 and 2026-12-26 — authored by @xa1res (Issue #108, PROC-03); reviewer @Bruhun; to be ticked in the QA-07 sweep (Issue #122)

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
| F1.1 | US-01 to US-07 still work on the final version. | [`13-mvp-acceptance.md`](13-mvp-acceptance.md), final check | #119 / [PR #124](https://github.com/seng321CoHobby/Co-Hobby/pull/124), [PR #146](https://github.com/seng321CoHobby/Co-Hobby/pull/146), [PR #151](https://github.com/seng321CoHobby/Co-Hobby/pull/151) | @beyazitKRGL / @yigitozkaya07 | ✅ 50 of 50 calls on compose; 49 of 50 on the live site, 1 not recorded | [ ] |
| F1.2 | US-08: register, log in, refresh and log out with a 15-minute access JWT and a rotating 7-day refresh token in an `httpOnly` cookie. | Auth integration tests, `api/openapi.yaml` | #109 / [PR #127](https://github.com/seng321CoHobby/Co-Hobby/pull/127) | @Bruhun / @sengProje64 | ✅ | [ ] |
| F1.3 | US-09: login and register pages, protected routes, one refresh and retry on `401`, logout. `DevSignIn` is not in the normal build. | Component tests; the flow in the compose stack | #110 / [PR #128](https://github.com/seng321CoHobby/Co-Hobby/pull/128) | @bakicanerdogan / @beyazitKRGL | ✅ | [ ] |
| F1.4 | The logo is in `docs/brand/`, the app header, the favicon and the README. | `docs/brand/README.md` | #111 / [PR #137](https://github.com/seng321CoHobby/Co-Hobby/pull/137) | @bakicanerdogan / @xa1res | ✅ | [ ] |
| F1.5 | The web UI has the screens of the prototypes, works at phone width, and has loading, empty and error states. | `docs/screenshots/ux-03/`, final look in `docs/screenshots/ux-05/` | #112, #155 / [PR #123](https://github.com/seng321CoHobby/Co-Hobby/pull/123), [PR #135](https://github.com/seng321CoHobby/Co-Hobby/pull/135), [PR #156](https://github.com/seng321CoHobby/Co-Hobby/pull/156) | @beyazitKRGL / @xa1res | ✅ | [ ] |

### F2 — Single-command Docker launch and deployment

| ID | Check | Expected evidence | Issue / PR | Owner / Reviewer | Status | QA |
|---|---|---|---|---|---|---|
| F2.1 | `docker compose up --build` from a fresh clone starts the database, API and web app with real login. | Fresh-clone result in the PR | #113 / [PR #129](https://github.com/seng321CoHobby/Co-Hobby/pull/129) | @sengProje64 / @Bruhun | ✅ also run by @yigitozkaya07 on a fresh clone for #119 | [ ] |
| F2.2 | `.env.example` lists every variable, `api` and `web` have health checks, and no real secret is committed. | `.env.example`, `docker-compose.yml` | #113 / [PR #129](https://github.com/seng321CoHobby/Co-Hobby/pull/129) | @sengProje64 / @Bruhun | ✅ | [ ] |
| F2.3 | The README has Docker instructions: prerequisites, the command, URLs, demo accounts and how to reset the data. | `README.md` "Run with Docker" | #113 / [PR #129](https://github.com/seng321CoHobby/Co-Hobby/pull/129) | @sengProje64 / @Bruhun | ✅ | [ ] |
| F2.4 | The final version is deployed over HTTPS, and register, login and one full user flow pass on it. | <https://collabio-hobby.onrender.com>, smoke test result | #118 / [PR #133](https://github.com/seng321CoHobby/Co-Hobby/pull/133), [PR #138](https://github.com/seng321CoHobby/Co-Hobby/pull/138), [PR #141](https://github.com/seng321CoHobby/Co-Hobby/pull/141), [PR #143](https://github.com/seng321CoHobby/Co-Hobby/pull/143), [PR #145](https://github.com/seng321CoHobby/Co-Hobby/pull/145) | @Bruhun / @xa1res | ✅ checked with accounts (PR #151); the live `develop` build has the same files as `v1.0.0` | [ ] |

### F3 — Integration and E2E test reports

| ID | Check | Expected evidence | Issue / PR | Owner / Reviewer | Status | QA |
|---|---|---|---|---|---|---|
| F3.1 | Integration tests (Failsafe, Testcontainers) cover the auth endpoints. | CI run | #109, #114 / [PR #127](https://github.com/seng321CoHobby/Co-Hobby/pull/127), [PR #136](https://github.com/seng321CoHobby/Co-Hobby/pull/136) | @Bruhun, @yigitozkaya07 / @sengProje64 | ✅ | [ ] |
| F3.2 | Playwright tests cover the main flows against the compose stack in a CI `e2e` job, with a downloadable HTML report. | CI run and its Playwright artifact | #114 / [PR #136](https://github.com/seng321CoHobby/Co-Hobby/pull/136) | @yigitozkaya07 / @sengProje64 | ✅ 9 tests pass | [ ] |
| F3.3 | The final test report gives the strategy, the number of unit, integration and E2E tests, results, coverage, and the CI run it came from. | [`12-test-report.md`](12-test-report.md) | #114 / [PR #136](https://github.com/seng321CoHobby/Co-Hobby/pull/136), [PR #140](https://github.com/seng321CoHobby/Co-Hobby/pull/140) | @yigitozkaya07 / @sengProje64 | ✅ | [ ] |
| F3.4 | Backend line coverage stays at or above the 50% gate with the auth code included. | JaCoCo artifact of the release CI run | #109, #114 | @Bruhun, @yigitozkaya07 / @sengProje64 | ✅ 94.9%; the release [run 52001278009](https://github.com/seng321CoHobby/Co-Hobby/actions/runs/52001278009) is green | [ ] |

### F4 — SonarQube and technical debt reports

| ID | Check | Expected evidence | Issue / PR | Owner / Reviewer | Status | QA |
|---|---|---|---|---|---|---|
| F4.1 | Sonar analyses `backend` and `frontend` in CI with coverage imported, and the README shows the badge. | Sonar dashboard, CI run | #115 / [PR #130](https://github.com/seng321CoHobby/Co-Hobby/pull/130), [PR #132](https://github.com/seng321CoHobby/Co-Hobby/pull/132) | @sengProje64 / @Bruhun | ✅ | [ ] |
| F4.2 | The quality gate passes, with no blocker or critical issue and no open security hotspot. | Sonar dashboard | #116 / [PR #134](https://github.com/seng321CoHobby/Co-Hobby/pull/134), [PR #140](https://github.com/seng321CoHobby/Co-Hobby/pull/140) | @yigitozkaya07 / @sengProje64 | ✅ | [ ] |
| F4.3 | The technical debt report gives ratings, debt time and ratio, coverage, duplication, counts before and after, and a reason for each remaining item. | [`15-technical-debt-report.md`](15-technical-debt-report.md) | #116 / [PR #134](https://github.com/seng321CoHobby/Co-Hobby/pull/134), [PR #140](https://github.com/seng321CoHobby/Co-Hobby/pull/140) | @yigitozkaya07 / @sengProje64 | ✅ | [ ] |

### F5 — Documentation, demo and defense

| ID | Check | Expected evidence | Issue / PR | Owner / Reviewer | Status | QA |
|---|---|---|---|---|---|---|
| F5.1 | The C4 and UML diagrams and the architecture document match the final code, with a login and refresh sequence diagram and design-decision notes. | [`08-architecture.md`](08-architecture.md), [`diagrams/`](diagrams/README.md) | #117 / [PR #144](https://github.com/seng321CoHobby/Co-Hobby/pull/144), [PR #149](https://github.com/seng321CoHobby/Co-Hobby/pull/149) | @Bruhun / @bakicanerdogan | ✅ | [ ] |
| F5.2 | There is a timed demo script with a backup plan, and defense notes for every member. | [`17-demo-and-defense.md`](17-demo-and-defense.md) | #119 / [PR #124](https://github.com/seng321CoHobby/Co-Hobby/pull/124), [PR #139](https://github.com/seng321CoHobby/Co-Hobby/pull/139), [PR #142](https://github.com/seng321CoHobby/Co-Hobby/pull/142) | @beyazitKRGL / @yigitozkaya07 | ✅ | [ ] |
| F5.3 | The whole team has held one full rehearsal before 2026-12-26. | Rehearsal log in `docs/17-demo-and-defense.md` | #119 | @beyazitKRGL / @yigitozkaya07 | 🔴 the rehearsal log is empty | [ ] |
| F5.4 | The final checklist is merged and kept current. | This file | #108 / [PR #125](https://github.com/seng321CoHobby/Co-Hobby/pull/125) | @xa1res / @Bruhun | ✅ | [ ] |

## 3. Submission Requirements (SRC-1)

| ID | Check | Expected evidence | Issue | Status | QA |
|---|---|---|---|---|---|
| S1 | Team information: team 19, Co-Hobby, and members with student numbers and GitHub accounts. | `docs/16-final-submission.md` | #120 | ✅ in the report, [PR #126](https://github.com/seng321CoHobby/Co-Hobby/pull/126) | [ ] |
| S2 | The repository link: <https://github.com/seng321CoHobby/Co-Hobby> | `docs/16-final-submission.md` | #120 | ✅ in the report, [PR #126](https://github.com/seng321CoHobby/Co-Hobby/pull/126) | [ ] |
| S3 | The submitted version: the annotated `v1.2.0` tag on `main` and its GitHub Release. | Releases page | #121, #155, #159 | 🟡 [`v1.0.0`](https://github.com/seng321CoHobby/Co-Hobby/releases/tag/v1.0.0) published; [`v1.2.0`](https://github.com/seng321CoHobby/Co-Hobby/releases/tag/v1.2.0) (redesigned UI and join requests) to be tagged on 2026-12-27 | [ ] |
| S4 | Each member's name and responsibilities. | `docs/16-final-submission.md`, [`CONTRIBUTIONS.md`](../CONTRIBUTIONS.md) | #120 | ✅ in the report, [PR #126](https://github.com/seng321CoHobby/Co-Hobby/pull/126), with the final contributions; every member should read their own part | [ ] |
| S5 | Links to the issues, pull requests, technical documentation, architecture diagrams, test reports and CI runs. | Traceability table in the report | #120 | ✅ in the report, with the release run | [ ] |
| S6 | Links to the Sonar dashboard and the technical debt report. | `docs/16-final-submission.md` | #116, #120 | ✅ in the report, [PR #126](https://github.com/seng321CoHobby/Co-Hobby/pull/126) | [ ] |
| S7 | Docker instructions. | `README.md`, linked from the report | #113, #120 | ✅ in the report, [PR #126](https://github.com/seng321CoHobby/Co-Hobby/pull/126); the instructions in `README.md` are final ([PR #129](https://github.com/seng321CoHobby/Co-Hobby/pull/129)) | [ ] |
| S8 | The link to the working (deployed) system. | `README.md`, `docs/16-final-submission.md` | #118, #120 | ✅ in the report | [ ] |
| S9 | The GitHub Release attaches the test, coverage and technical debt reports, and its notes link the CI run, the Sonar report and the live system. | `v1.0.0` GitHub Release | #121 | ✅ [`v1.0.0`](https://github.com/seng321CoHobby/Co-Hobby/releases/tag/v1.0.0) | [ ] |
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

| ID | Check | How to verify | Status on 2026-12-26 | QA |
|---|---|---|---|---|
| P1 | Repository history stays intact: no force-push, history rewrite or squash on `main` or `develop`. | Repository activity log | No force-push on `main` or `develop`; the ruleset blocks it for both branches | [ ] |
| P2 | The release PR `develop` → `main` uses a merge commit. | Release PR | Done: PR #150 was merged with the merge commit `9ed020f` | [ ] |
| P3 | Every final PR targets `develop`, references its issue (`Refs #N`), and has one approval and green `backend` and `frontend` checks before merge. | PR list from #123 on | PRs #123 to #152 were merged with an approval and green checks, except #148, which is open, and #147, which went into the branch of #126. The release PR #150 targets `main` | [ ] |
| P4 | Commits follow Conventional Commits and reference the issue. | `git log sprint-3..origin/develop` | All 66 non-merge commits between `sprint-3` and `v1.0.0` reference an issue. 64 follow Conventional Commits; `b1777a3` and `abdf609` start with `ops:`, which is not a standard type, and stay as they are because the history is not rewritten (P1). To be checked again in the sweep | [ ] |
| P5 | Every final issue has the `Final Submission` milestone, the `final` label, one Responsible owner and one Reviewer. | Issue list filtered by milestone | Confirmed for all 15 issues (#108–#122); no open issue is outside the milestone | [ ] |
| P6 | No real secret is committed (NFR-S-04). | Repository search, Sonar hotspots | Only local defaults, marked as such, are in the repository, and `.env` is git-ignored. Sonar shows no open security hotspot. To be checked again on the tag | [ ] |
| P7 | Every final issue is closed after its evidence is merged. | Issue list | 10 closed, 5 open (#112, #117, #119, #120, #122). The main work of #112 is merged; the follow-up PR #148 is open and not part of `v1.0.0` | [ ] |

## 6. Status and Mid-Point Check

The mid-point check was on 2026-12-23. This is the state on 2026-12-26: `v1.0.0` is released from `main` at `9ed020f`, and its CI [run 52001278009](https://github.com/seng321CoHobby/Co-Hobby/actions/runs/52001278009) is green in `backend`, `frontend`, `docker` and `e2e`. Only documents changed since `6e1d4c0`.

**Update of 2026-12-27:** the redesigned web UI ([#156](https://github.com/seng321CoHobby/Co-Hobby/pull/156), #155) is merged as `v1.1.0`. Join requests ([#159](https://github.com/seng321CoHobby/Co-Hobby/issues/159), PRs [#160](https://github.com/seng321CoHobby/Co-Hobby/pull/160) to [#164](https://github.com/seng321CoHobby/Co-Hobby/pull/164)) follow, and the submitted version becomes `v1.2.0`.

**Result:** ten of the 15 issues are closed (#108–#111, #113–#116, #118, #121), and the architecture documents of #117, the acceptance check of #119 and the main work of #112 are merged. What is left is the rehearsal, the final sweep and the submission.

| Issue | Owner | Target | Waits for | State on 2026-12-26 | Flag |
|---|---|---|---|---|---|
| #108 PROC-03 plan | @xa1res | 12-21 | — | PR #125 merged, issue closed | Done |
| #109 US-08 auth backend | @Bruhun | 12-22 | — | PR #127 merged, issue closed | Done |
| #111 UX-04 logo | @bakicanerdogan | 12-22 | — | PR #137 merged, issue closed | Done |
| #115 OPS-09 Sonar in CI | @sengProje64 | 12-22 | — | PRs #130 and #132 merged, issue closed | Done |
| #110 US-09 auth frontend | @bakicanerdogan | 12-23 | — | PR #128 merged, issue closed | Done |
| #112 UX-03 UI polish | @beyazitKRGL | 12-23 | — | PRs #123 and #135 merged, logo added with PR #137 | Main work done; follow-up PR #148 is open |
| #113 OPS-08 Docker | @sengProje64 | 12-23 | — | PR #129 merged, issue closed | Done |
| #117 ARCH-06 architecture | @Bruhun | 12-24 | — | PRs #144 and #149 merged | Done; the issue can be closed |
| #114 QA-04 E2E tests | @yigitozkaya07 | 12-25 | — | PRs #136 and #140 merged, issue closed | Done |
| #116 QA-06 technical debt | @yigitozkaya07 | 12-25 | — | PRs #134 and #140 merged, issue closed | Done |
| #118 OPS-10 redeploy | @Bruhun | 12-26 | #121 | PRs #133, #138, #141, #143 and #145 merged, live site checked, issue closed | Done |
| #119 PO-02 demo and defense | @beyazitKRGL | 12-26 | — | Compose and live checks passed and the release decision is recorded (PRs #146, #151). The rehearsal log is empty | Rehearsal open |
| #120 DOC-11 final report | @xa1res | 12-26 | #117, #118, #119, #121 | PR #126 merged; the release links are added after the release | Done with this update |
| #121 OPS-11 release | @sengProje64 | 12-26 | — | PRs #150 and #152 merged, `v1.0.0` published, issue closed | Done |
| #122 QA-07 final sweep | @xa1res | 12-26 | #120 | The release is out; the sweep and the upload are open | **Due today** |

### Risks and proposed actions (for the team to confirm)

R1, R5, R6 and R7 of the earlier checks are solved: US-08, US-09, Docker, the backlog update, the logo and the Sonar analysis are merged.

| ID | Risk | Proposed action | Who |
|---|---|---|---|
| R2 | The live API sleeps on the free plan, and the first request can then take more than two minutes. The README now says so. | Open the live site a few minutes before the demo and before the jury opens the link. | @Bruhun |
| R3 | The final issues depend on each other in a circle: #121 and #120 wait for all others, and #118 redeploys after the release. | Follow the release order below. | @sengProje64, @xa1res |
| R4 | `render.yaml` says to deploy from `develop`, but #118 redeploys from `main`. | Set the Render branch to `main`. Not urgent: `develop` had the same files as `v1.0.0` at the release. | @Bruhun |
| R8 | The submission is due on 2026-12-27, and the release, the redeployment and the sweep have to follow each other. | The release is out. Finish the sweep and the submission. | @Bruhun, @beyazitKRGL, @xa1res, @sengProje64 |
| R9 | The full rehearsal has no recorded result yet. | Hold it before the demo and fill in the log. | @beyazitKRGL, whole team |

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
| @Bruhun (Enes Alp Erkmen) | #109, #117, #118 | #110, #116 | #108, #113, #115, #120, #121 | Yes |
| @bakicanerdogan (Baki Can Erdoğan) | #110, #111 | #112, #114 | #117 | Yes |
| @beyazitKRGL (Yıldırım Beyazıt Köroğlu) | #112, #119 | #111, #120, #122 | #110 | Yes |
| @yigitozkaya07 (Hüseyin Yiğit Özkaya) | #114, #116 | #115 | #119, #122 | Yes |
| @sengProje64 (Abdullah Şar) | #113, #115, #121 | #118 | #109, #114, #116 | Yes |
| @xa1res (Mete Dugan) | #108, #120, #122 | #119, #121 | #111, #112, #118 | Yes |
