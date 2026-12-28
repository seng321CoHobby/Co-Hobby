# Final Demo and Defense

**Course:** SENG 321 Software Engineering
**Team:** 19
**Project:** Collabio (formerly Co-Hobby)
**Phase:** Final Submission
**Status:** Draft of 2026-12-21, updated on 2026-12-25 with everything the demo depends on: login and
registration (US-08 #109, US-09 #110), Docker hardening (#113), the E2E tests (#114), SonarQube in CI
(#115), the technical debt report (#116) and the redeploy (#118). Check every step on the final build
before the rehearsal (§6). Authored by @beyazitKRGL (Product Owner, Issue #119, PO-02); contributor @xa1res; reviewer
@yigitozkaya07.

> This is the plan for the final evaluation: a timed live demo in which every member shows the part
> they built, a backup plan for when the live link fails, and short answers to the questions the jury
> is most likely to ask. The acceptance check that the demo relies on is in
> [`13-mvp-acceptance.md`](13-mvp-acceptance.md) §8.

## 1. Before the demo

**The day before**

- [ ] The final build is tagged `v1.2.0` (#121, #155, #159) and deployed (#118). The acceptance check in
  [`13-mvp-acceptance.md`](13-mvp-acceptance.md) §8 passes on both the compose stack and the live link.
- [ ] The backup laptop has a fresh clone of `v1.2.0` and has run `docker compose up --build` once,
  so the images are built and no download is needed on the day (§3).
- [ ] Every presenter has run their own step (§2) at least once on the final build.

**30 minutes before**

- [ ] Wake up the live system. Render's free plan puts the API to sleep after 15 minutes without
  traffic, and the first request then takes about two minutes (136 seconds on 2026-12-21). Open
  <https://collabio-hobby.onrender.com> and <https://cohobby-api.onrender.com/api/v1/tags> and wait
  until both answer. Reload the API link again about 5 minutes before the slot, so it has not gone
  back to sleep while the room was waiting.
- [ ] Start the backup stack on the backup laptop (`docker compose up`) and open
  <http://localhost:3000>, so the switch in §3 takes seconds.
- [ ] Open two browser windows on the presenting laptop: **window A** (normal) for the group owner and
  **window B** (private) for the drummer, so the two accounts do not share cookies.
- [ ] Open these tabs in a third window for step 9: the latest green CI run on `main`, the Playwright
  report artifact (#114), the SonarQube dashboard (#115) and the `v1.0.0` GitHub Release with the reports (#121).
- [ ] Pick fresh names for this run (for example "Demo Garage Band 3" and the e-mails
  `alex.demo3@…` and `sam.demo3@…`). The demo database is shared, so names from rehearsals stay.

## 2. Demo script (7 minutes)

Each member presents the user story they built. Window A is the owner (Alex, guitarist) and window B
the hobbyist (Sam, drummer). For a 5-minute slot, shorten steps 1 and 9 to one sentence each and leave
out the token explanation in step 2.

| Time | Step | Presenter | Screen | What to show and say | API operation |
|---|---|---|---|---|---|
| 0:00–0:30 | 1. The problem | @beyazitKRGL | 01 Feed | Hobbyists cannot find a group that needs their skill, and groups lose momentum. Collabio matches people by hobby category and open role and tracks the group's project to the end. Point at "Last Bus Home" on the feed: a group that finished and shared its work. | `getSharedProjectsFeed` |
| 0:30–1:30 | 2. Register and stay signed in | @bakicanerdogan, @Bruhun | Register → 02 Profile Creation | Window A: register Alex. Registering also signs Alex in and opens Create profile. Reload the page: Alex stays signed in. @Bruhun explains why: the access token lives only in memory, and the browser keeps a rotating refresh token in an `httpOnly` cookie. Window B: register Sam. | `/auth/register`, `/auth/refresh` |
| 1:30–2:15 | 3. Create profiles | @bakicanerdogan | 02 Profile Creation | Window A: Alex, Music / Guitarist, one media link. Window B: Sam, Music / Drummer. The preview on the right follows the form. | `getTags`, `createProfile` |
| 2:15–3:00 | 4. Create a group | @beyazitKRGL | 08 Create Group | Window A: "Demo Garage Band 3", Music, Alex plays Guitarist, needs Drummer and Vocalist. Press **Create group** once with an empty field first to show the validation. Alex is now the OWNER. | `createGroup` |
| 3:00–3:45 | 5. Find the group | @yigitozkaya07 | 03 Group Search → 04 Group Detail | Window B: search Music + Drummer. The new group and the seeded "Garage Riffs" both need a drummer. Open the new group: "2 of 3 roles open". Sam chooses Drummer under **Ask to join**, adds a short message and sends the request. | `listAvailableGroups`, `requestToJoin` |
| 3:45–4:30 | 6. Fill the role | @Bruhun | Requests | Switch to window A: the top bar now shows 1 at **Requests**. Open it, read Sam's profile and message, and approve. Explain the 409 `ROLE_SLOT_FULL` rule and the row lock that stops two owners' tabs filling the same role. Window B: **Requests** shows the answer. Search for Drummer again; the group is gone. | `getJoinRequestSummary`, `listReceivedJoinRequests`, `approveJoinRequest` |
| 4:30–5:30 | 7. Run the project | @sengProje64 | 06 Milestones | Window A: search for Music + Vocalist, open the group and start "First EP" in PLANNING, then advance to WEEK_1, WEEK_2 and COMPLETED. Only the next stage is offered: a stage cannot be skipped or undone (409 from the API if tried). | `createProject`, `updateProjectProgress` |
| 5:30–6:15 | 8. Share and browse | @xa1res | 07 Share Project → 01 Feed | Window A: share the completed project. Window B: log out and open the feed: "First EP" is there without signing in. | `shareProject`, `getSharedProjectsFeed` |
| 6:15–7:00 | 9. How it is built and checked | @sengProje64, @yigitozkaya07 | Browser tabs | @sengProje64: the whole system starts with one `docker compose up`, and every PR runs CI (backend, frontend, E2E, Sonar); the backend and frontend checks must pass before it can be merged. @yigitozkaya07: the E2E report runs this same flow automatically, and the Sonar quality gate is green. | — |

**If a step fails on stage:** say what should have happened, show it in the E2E report or the
UX-05 screenshots ([`docs/screenshots/ux-05/`](screenshots/ux-05/README.md)), and move on. Do not
debug live.

## 3. Backup plan

| What goes wrong | Sign | What to do |
|---|---|---|
| The live API is asleep or down | The feed shows "Cannot reach the server" or nothing for more than 60 seconds | Switch to the backup laptop with the compose stack at <http://localhost:3000>. It has the same seed data and screens. Keep going from the same step. |
| Login works locally but not on the live link | Registration or login answers 401 or the session is lost on reload | A cookie problem over HTTPS. Switch to the compose stack, where the API and the web app share one origin (#113). |
| No internet in the room | Nothing loads | The compose stack runs offline if its images were built the day before (§1). Without them, show the E2E report and the screenshots. |
| The presenting laptop fails | — | The backup laptop takes over with the compose stack. Its owner drives, and each presenter keeps narrating their step. |
| A demo account or name is already taken | 409 on register or a duplicate group in the search | Add the next number to the name ("Demo Garage Band 4") and continue. |

**Rule:** give the live link one minute. After that, switch to the backup without discussing it.

## 4. Contributions to show in the defense

Every member explains their own work, with the issues and pull requests that hold it. Final-phase
pull requests are added here once they are merged. Earlier work is linked from
[`CONTRIBUTIONS.md`](../CONTRIBUTIONS.md).

| Member | Role | Built and owns | Final-phase issues (responsible) | Earlier PRs to point at |
|---|---|---|---|---|
| Yıldırım Beyazıt Köroğlu ([@beyazitKRGL](https://github.com/beyazitKRGL)) | Product Owner | Group creation (US-02), the MVP and final acceptance checks, the demo, the UI polish for the final demo | [#112](https://github.com/seng321CoHobby/Co-Hobby/issues/112) UX-03, [#119](https://github.com/seng321CoHobby/Co-Hobby/issues/119) PO-02 | [#42](https://github.com/seng321CoHobby/Co-Hobby/pull/42) SRS, [#81](https://github.com/seng321CoHobby/Co-Hobby/pull/81) US-02, [#89](https://github.com/seng321CoHobby/Co-Hobby/pull/89) MVP acceptance |
| Baki Can Erdoğan ([@bakicanerdogan](https://github.com/bakicanerdogan)) | Implementation Engineer | The React frontend skeleton, tags and profiles (US-01), login and registration in the web app (US-09), the logo | [#110](https://github.com/seng321CoHobby/Co-Hobby/issues/110) US-09, [#111](https://github.com/seng321CoHobby/Co-Hobby/issues/111) UX-04 | [#78](https://github.com/seng321CoHobby/Co-Hobby/pull/78) frontend, [#79](https://github.com/seng321CoHobby/Co-Hobby/pull/79) US-01 |
| Enes Alp Erkmen ([@Bruhun](https://github.com/Bruhun)) | Architect | The backend skeleton and security, member assignment (US-04), account registration with JWT and refresh tokens (US-08), deployment, the architecture documents | [#109](https://github.com/seng321CoHobby/Co-Hobby/issues/109) US-08, [#117](https://github.com/seng321CoHobby/Co-Hobby/issues/117) ARCH-06, [#118](https://github.com/seng321CoHobby/Co-Hobby/issues/118) OPS-10 | [#77](https://github.com/seng321CoHobby/Co-Hobby/pull/77) backend, [#85](https://github.com/seng321CoHobby/Co-Hobby/pull/85) US-04, [#94](https://github.com/seng321CoHobby/Co-Hobby/pull/94) deployment |
| Mete Dugan ([@xa1res](https://github.com/xa1res)) | Scrum Master | Sharing and the public feed (US-07), sprint plans and checklists, the submission reports | [#108](https://github.com/seng321CoHobby/Co-Hobby/issues/108) PROC-03, [#120](https://github.com/seng321CoHobby/Co-Hobby/issues/120) DOC-11, [#122](https://github.com/seng321CoHobby/Co-Hobby/issues/122) QA-07 | [#80](https://github.com/seng321CoHobby/Co-Hobby/pull/80) Sprint 3 checklist, [#91](https://github.com/seng321CoHobby/Co-Hobby/pull/91) US-07 |
| Abdullah Şar ([@sengProje64](https://github.com/sengProje64)) | DevOps Engineer | Project creation and milestone stages (US-05, US-06), the Docker Compose launch, SonarQube in CI, the releases | [#113](https://github.com/seng321CoHobby/Co-Hobby/issues/113) OPS-08, [#115](https://github.com/seng321CoHobby/Co-Hobby/issues/115) OPS-09, [#121](https://github.com/seng321CoHobby/Co-Hobby/issues/121) OPS-11 | [#87](https://github.com/seng321CoHobby/Co-Hobby/pull/87) US-05, [#88](https://github.com/seng321CoHobby/Co-Hobby/pull/88) US-06, [#97](https://github.com/seng321CoHobby/Co-Hobby/pull/97) Sprint 3 release |
| Hüseyin Yiğit Özkaya ([@yigitozkaya07](https://github.com/yigitozkaya07)) | QA Engineer | Group search (US-03), the CI pipeline, the test suite and reports, E2E tests, the technical debt report | [#114](https://github.com/seng321CoHobby/Co-Hobby/issues/114) QA-04, [#116](https://github.com/seng321CoHobby/Co-Hobby/issues/116) QA-06 | [#82](https://github.com/seng321CoHobby/Co-Hobby/pull/82) CI, [#83](https://github.com/seng321CoHobby/Co-Hobby/pull/83) US-03, [#84](https://github.com/seng321CoHobby/Co-Hobby/pull/84) test suite |

## 5. Likely jury questions

Short answers to give first; the linked document has the detail. Each member answers questions on
their own area; @beyazitKRGL hands questions to the right person.

### Architecture (lead: @Bruhun)

| Question | Short answer |
|---|---|
| Why a monolith and not microservices? | A six-person team and a small domain. One Spring Boot service with controller, service and repository layers is simpler to build, test and deploy, and class-scale load does not need separate services ([`08-architecture.md`](08-architecture.md) DD-01). |
| Why write the OpenAPI contract first? | Frontend and backend were built in parallel. `api/openapi.yaml` is the single source of truth, linted on every PR that changes it, and the tests check the documented status codes against it (DD-02). |
| Why PostgreSQL and Flyway? | The data is strongly related (members, role slots, projects, ordered stages). Constraints and transactions enforce the rules in the database too, and Flyway versions every schema change (DD-04). |
| What stops two owners filling the same role at the same time? | The service locks the group row (`SELECT … FOR UPDATE`) before changing its members, so the second request waits and then gets 409 `ROLE_SLOT_FULL`. The schema backs this up: a role slot holds one member, and unique constraints stop a user from joining a group twice or filling two slots. Stage changes lock the project row the same way. |
| Why does Group Detail need the search first after a refresh? | The first-release contract has no single-group `GET`, so the page uses the group picked on the search. It is a known limitation, accepted for the release ([`13-mvp-acceptance.md`](13-mvp-acceptance.md) §5, L1). |

### Security and authentication (lead: @Bruhun, frontend: @bakicanerdogan)

| Question | Short answer |
|---|---|
| How do login and sessions work? | Passwords are stored as BCrypt hashes. Login returns a 15-minute access JWT and sets a 7-day refresh token in an `httpOnly`, `Secure`, `SameSite` cookie. Each refresh replaces the refresh token, and reusing an old one revokes the whole token family. Only a token replaced less than 30 seconds ago is accepted again, because a page reload can lose the answer; the lost token is revoked, so a session never has two working tokens. |
| Why keep the access token in memory and not in `localStorage`? | A script injected into the page could read `localStorage`. JavaScript cannot read the `httpOnly` cookie, and a token kept in memory is gone when the tab closes. |
| What happens when the access token expires? | The API client gets a 401, calls `/auth/refresh` once and retries the request. If the refresh also answers 401, the user is signed out. If the server is down or does not answer, the session and the form are kept and the error is shown. Parallel requests share one refresh call. |
| Who may change a group or a project? | Every write needs a valid token (401 otherwise). The service layer checks that the user is the group's OWNER (403 otherwise). Tests check 401 on every secured operation in the contract and 403 on the six OWNER-only ones (`addGroupMember`, `approveJoinRequest`, `denyJoinRequest`, `createProject`, `updateProjectProgress`, `shareProject`). |

### Testing (lead: @yigitozkaya07)

| Question | Short answer |
|---|---|
| How is the system tested? | Unit tests for the domain rules, MockMvc web tests for each endpoint, Testcontainers integration tests against a real PostgreSQL, Vitest component tests for every screen, and Playwright E2E tests for the whole flow on the compose stack ([`12-test-report.md`](12-test-report.md)). |
| How many tests, and what coverage? | 719 tests, all passing: 456 backend (353 unit and web, 103 integration), 253 frontend and 10 E2E. Line coverage is 95.6% for the backend and 97.71% for the frontend ([`12-test-report.md`](12-test-report.md) §1.1). |
| How do you know every endpoint is protected? | The checks read the operations from `api/openapi.yaml` itself. A new secured operation gets the 401 check automatically. A new OWNER-only operation makes a guard test fail until a valid request for its 403 check is added. |

### Docker, CI and quality (lead: @sengProje64)

| Question | Short answer |
|---|---|
| How do I run it? | `docker compose up --build` from the repository root starts PostgreSQL, the API and the web app. The web app is at <http://localhost:3000>. Settings come from `.env.example`. |
| What does CI check? | On every PR: backend build, tests and a 50% coverage gate; frontend lint, tests and build; the E2E job and the Sonar quality gate. The `backend` and `frontend` checks are required, so nothing merges into `develop` or `main` while one of them fails. |
| What did SonarQube find? | The quality gate passes with the best rating (A) in every category: no bugs, no vulnerabilities and no security hotspots. The first analysis found three code smells, about 45 minutes of work. All three are fixed, so that is 0 minutes now. The debt ratio was 0.0% from the start. What we left on purpose, such as no rate limit on login, is listed with its reason in [`15-technical-debt-report.md`](15-technical-debt-report.md) §4. |
| How do you branch and release? | Git-Flow: feature branches from `develop`, reviewed PRs into `develop`, a release PR into `main` with a merge commit, and an annotated tag ([`04-git-flow-policy.md`](04-git-flow-policy.md)). |

### Product and process (lead: @beyazitKRGL, @xa1res)

| Question | Short answer |
|---|---|
| What is in scope, and what was left out? | In: profiles, groups with open roles, search, join requests, owner-assigned members, project milestones, sharing and the public feed, and accounts. Out on purpose: chat, email and push notifications, payments, swipe matching and administration panels ([`02-vision-and-boundary.md`](02-vision-and-boundary.md)). |
| How does a hobbyist join a group? | They ask for an open role on the group page, and the owner approves or denies the request on the Requests page. Until `v1.1.0` the owner had to paste a user ID (L2); that still works. |
| How does the owner notice a request? | The top bar shows the number of new requests when a page opens or the browser tab gets the focus again. Push and email were left out on purpose ([`08-architecture.md`](08-architecture.md) DD-08). |
| How did the team work? | Scrum with three sprints and a final phase. Every task is an issue with a responsible member and a reviewer (RACI), and every change is a reviewed PR that references its issue ([`03-roles-and-raci.md`](03-roles-and-raci.md)). |
| How do you know the product meets the requirements? | The Product Owner checks every acceptance criterion on the running system before each release ([`13-mvp-acceptance.md`](13-mvp-acceptance.md)), and the SRS traceability matrix links each requirement to its code and tests ([`06-srs.md`](06-srs.md) §8). |

## 6. Rehearsal

One full rehearsal with the whole team before 2026-12-26, on the final build, timed, with each
presenter doing their own step and answering two questions from §5 asked by another member.

| Date | Build | Present | Time taken | Problems found | Fixed by |
|---|---|---|---|---|---|
| *to fill in* | | | | | |
