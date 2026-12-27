# MVP Acceptance Check and Demo Script

**Course:** SENG 321 Software Engineering
**Team:** 19
**Project:** Collabio (formerly Co-Hobby)
**Sprint:** 3
**Status:** Sprint 3: final check on 2026-12-13 on `develop` at `634cfcf`, with every story merged, before the release (#74). Authored by @beyazitKRGL (Product Owner, Issue #73, PO-01); reviewer @yigitozkaya07. Earlier runs on the same day are summarised in §5.
Final Submission: the acceptance check of the final build (US-01 to US-09, Issue #119, PO-02) is
in §8, and the final demo script is in [`17-demo-and-defense.md`](17-demo-and-defense.md).

> This is the product-side check that the MVP shows the core functionality before it is released.
> Each acceptance criterion from [`05-product-backlog.md`](05-product-backlog.md) (US-01 to US-07)
> was called on the running system, and the result is recorded below. §6 is the 5-minute demo
> script for the evaluation.

## 1. Summary

| Story | Feature | Result | Notes |
|---|---|---|---|
| US-01 | F-1.1 Tags and profiles | ✅ Pass (8/8) | Merged (#79, tests #86). |
| US-02 | F-2.1 Group creation | ✅ Pass (5/5) | Merged (#81). |
| US-03 | F-2.1 Group search | ✅ Pass (5/5) | Merged (#83). |
| US-04 | F-2.2 Member assignment | ✅ Pass (9/9) | Merged (#85). |
| US-05 | F-3.1 Project creation | ✅ Pass (6/6) | Merged (#87). |
| US-06 | F-3.1 Stage transitions | ✅ Pass (10/10) | Merged (#88). |
| US-07 | F-3.2 Sharing and public feed | ✅ Pass (7/7) | Merged (#91). |

**Product Owner decision:** every US-01 to US-07 acceptance criterion passes on the running system
(50 of 50 API checks), and the end-to-end flow in the demo script (§6) works in the browser. The MVP
is **ready to release**. The first run found 4 problems (§5, F1–F4); all are fixed now, so no bug
issue had to be opened. The known limitations are listed in §5.

## 2. What was tested

`develop` at `634cfcf`: every story is merged (US-01 to US-07), together with CI (#82), the QA-02
tests (#84, #90) and this document (#89). The deployment (#72) was not live yet, so the check ran
locally, as the issue allows, on an empty database:

- Backend: JDK 21, `SPRING_PROFILES_ACTIVE=dev ./mvnw spring-boot:run`, PostgreSQL 16 on
  `localhost:5432`. Flyway applied V1 and V2 on an empty database.
- Frontend: `npm run dev` on `http://localhost:5173`, signed in with **Dev sign-in**.
- API calls used tokens from `POST /api/v1/dev/token`: an OWNER, a MEMBER and an unrelated user,
  each with a profile.

## 3. Acceptance criteria results (running API)

Every error response was also checked for the `application/problem+json` content type. All 50
calls passed.

### US-01: Hobby tags and profile creation

| Criterion | Call | Expected | Actual | Result |
|---|---|---|---|---|
| Public tags | `GET /tags` (no token) | 200 | 200 | ✅ |
| Valid profile | `POST /profiles` | 201 | 201 | ✅ |
| Missing required field | `POST /profiles` without `primaryCategory`/`skillRole` | 400 | 400 | ✅ |
| Invalid `mediaUrls` | `POST /profiles` with `ftp://bad` | 400 | 400 | ✅ |
| Missing token | `POST /profiles` | 401 | 401 | ✅ |
| Invalid token | `POST /profiles` with a malformed JWT | 401 | 401 | ✅ |
| Profiles for the other two test users | `POST /profiles` | 201 | 201 | ✅ |

### US-02: Group creation with open roles

| Criterion | Call | Expected | Actual | Result |
|---|---|---|---|---|
| Valid group, creator is `OWNER` | `POST /groups` | 201 | 201, creator listed as `OWNER` | ✅ |
| Empty `neededRoles` | `POST /groups` | 400 | 400 | ✅ |
| Missing field | `POST /groups` | 400 | 400 | ✅ |
| Missing token | `POST /groups` | 401 | 401 | ✅ |
| Invalid token | `POST /groups` | 401 | 401 | ✅ |

### US-03: Group search by category and role

| Criterion | Call | Expected | Actual | Result |
|---|---|---|---|---|
| Matching groups, no token | `GET /groups?category=Music&seekingRole=Drummer` | 200 with the group | 200 with the group | ✅ |
| No match | `GET /groups?category=Short Film&seekingRole=Editor` | 200 `[]` | 200 `[]` | ✅ |
| Missing `category` | `GET /groups` | 400 | 400 | ✅ |
| Invalid `category` | `GET /groups?category=Cooking` | 400 | 400 | ✅ |
| Filled role left out | Same search after the Drummer slot was filled | 200 without the group | 200 without the group | ✅ |

### US-04: Owner-only member assignment

| Criterion | Call | Expected | Actual | Result |
|---|---|---|---|---|
| Owner adds a member | `POST /groups/{id}/members` | 200, user is `MEMBER` | 200, user is `MEMBER` | ✅ |
| Invalid payload | missing `userId` | 400 | 400 | ✅ |
| Invalid UUID | `POST /groups/not-a-uuid/members` | 400 | 400 | ✅ |
| Missing token | | 401 | 401 | ✅ |
| Non-owner | called by the MEMBER | 403 | 403 | ✅ |
| Unknown group | random group ID | 404 | 404 | ✅ |
| Unknown user | random user ID | 404 | 404 | ✅ |
| Duplicate member | same user again, other role | 409 | 409 | ✅ |
| Filled role | another user for the filled Drummer role | 409 `ROLE_SLOT_FULL` | 409 `ROLE_SLOT_FULL` | ✅ |

### US-05: Project creation in PLANNING

| Criterion | Call | Expected | Actual | Result |
|---|---|---|---|---|
| Valid project | `POST /projects` | 201, `PLANNING`, `isShared: false` | 201, `PLANNING`, `isShared: false` | ✅ |
| Invalid payload | missing `title` | 400 | 400 | ✅ |
| Invalid UUID | `groupId: "nope"` | 400 | 400 | ✅ |
| Missing token | | 401 | 401 | ✅ |
| Non-owner | called by the MEMBER | 403 | 403 | ✅ |
| Unknown group | random group ID | 404 | 404 | ✅ |

### US-06: Sequential stage transitions

| Criterion | Call | Expected | Actual | Result |
|---|---|---|---|---|
| Skipped stage | `PLANNING -> WEEK_2` | 409 | 409 | ✅ |
| Invalid stage | `progressStage: "DONE"` | 400 | 400 | ✅ |
| Invalid UUID | `PATCH /projects/nope/progress` | 400 | 400 | ✅ |
| Missing token | | 401 | 401 | ✅ |
| Non-owner | called by the MEMBER | 403 | 403 | ✅ |
| Unknown project | random project ID | 404 | 404 | ✅ |
| Next stage | `PLANNING -> WEEK_1` | 200 | 200 | ✅ |
| Backward stage | `WEEK_1 -> PLANNING` | 409 | 409 | ✅ |
| Next stage | `WEEK_1 -> WEEK_2` | 200 | 200 | ✅ |
| Next stage | `WEEK_2 -> COMPLETED` | 200 | 200 | ✅ |

### US-07: Completed-project sharing and public feed

| Criterion | Call | Expected | Actual | Result |
|---|---|---|---|---|
| Share before `COMPLETED` | `POST /projects/{id}/share` | 409 | 409 `PROJECT_NOT_COMPLETED` | ✅ |
| Missing token | `POST /projects/{id}/share` | 401 | 401 | ✅ |
| Non-owner | called by the MEMBER | 403 | 403 | ✅ |
| Unknown project | random project ID | 404 | 404 | ✅ |
| Share a `COMPLETED` project | `POST /projects/{id}/share` | 200, `isShared: true` | 200, `isShared: true` | ✅ |
| Public feed | `GET /feed/projects` (no token) | 200 with the project | 200 with the project | ✅ |
| Invalid feed request | `GET /feed/projects?limit=-1` | 400 | 400 | ✅ |

## 4. Automated tests and UI walk-through

**Automated tests on `develop` (`634cfcf`)**

- Backend: `./mvnw -B clean verify`: **290 of 290** unit and web tests pass, and JaCoCo line coverage
  is about 92%, above the 50% gate. The Testcontainers `*IT` tests were skipped on this machine
  (no Docker); @yigitozkaya07 ran them with Docker on the same code, and all 52 pass
  (comment on #91). CI is green on `develop`.
- Frontend: `npm run lint` clean, `tsc -b` clean, **141 of 141** Vitest tests pass, and `npm run build`
  succeeds.

**UI walk-through** (screens from [`09-ui-ux.md`](09-ui-ux.md), signed in with Dev sign-in)

| Screen | What was done | Result |
|---|---|---|
| 02 Profile Creation | Created "Alex Rivera", Music / Guitarist, one media link | ✅ Shows "Profile created" and the user ID to copy |
| 08 Create Group | Created "Demo Garage Band", Music, creator Guitarist, needs Drummer and Vocalist | ✅ Shows "Group created" and the role chips |
| 03 Group Search | Music + Drummer | ✅ "1 open group needs a Drummer" |
| 04 Group Detail | Opened the group as its OWNER | ✅ Roles table "2 of 3 roles open", owner actions shown |
| 05 Member Assignment | Assigned a second user as Drummer | ✅ "Member assigned", Drummer shown as "Just filled" |
| 06 Milestones | Created "First EP", advanced to WEEK_1, WEEK_2, COMPLETED | ✅ Stage bar updates. At COMPLETED the screen says the project can now be shared |
| 06 → 07 Share Project | At COMPLETED, opened "Share project" and confirmed | ✅ "Project shared", with a link to the feed |
| 01 Feed | Opened the feed, then again after signing out | ✅ Shared projects listed, newest first, also without a token |

The walk-through was repeated end to end on the final check, from Dev sign-in and profile creation
to the shared project on the feed after signing out, with no problem.

**Live demo (#72), read-only check on 2026-12-13, after #94 and #96 were merged.** Only requests
that change nothing were sent, so the shared demo data stayed as it is:

| Check | Result |
|---|---|
| <https://cohobby-web.onrender.com> (and `http://`, which redirects to `https://`) | ✅ 200 |
| `GET /tags`, `GET /feed/projects`, `GET /groups?category=Music` | ✅ 200, with the seed data |
| `GET /groups` without `category`; `GET /feed/projects?limit=-1` | ✅ 400 `application/problem+json` |
| `POST /profiles` without a token | ✅ 401 |
| Feed and group search in the browser | ✅ The web app loads the data from the API |

## 5. Failures, follow-ups and known limitations

**Earlier runs on 2026-12-13.** The first run (`develop` `b0051aa` with the open PRs #82–#88): US-01
to US-06 passed all 43 checks, and US-07 was not implemented. The second run (`develop` `be8fd71`
with #91): all 50 checks passed. The problems found in the first run are all fixed:

| # | Finding | Fixed by |
|---|---|---|
| F1 | US-07 sharing and the public feed were not implemented (5 checks failed with 404). | #91, merged |
| F2 | The QA-02 matrix tests could not load their context once controllers existed. | #84 (`5a8a9fa`), merged |
| F3 | #83 targeted `feature/US-02-create-group` and not `develop`. | Base changed, #83 merged |
| F4 | #83 and #85 conflicted in the same three files. | Resolved when #85 was merged |

**Known limitations** (accepted for the first release, not blockers):

| # | Limitation | Source |
|---|---|---|
| L1 | Group Detail (04) and Member Assignment (05) get the group from router state, because the API has no single-group `GET`. After a page refresh (or when opened from a pasted link), Screen 04 asks the user to open the group from the search again, and Screen 05's breadcrumb shows the group ID instead of its name. | Contract |
| L2 | The owner adds a member by pasting their user ID. There is no invite or request flow, by design for the first release (`05-product-backlog.md`, scope control). **Resolved in `v1.2.0`** by join requests (US-10, US-11, #159). | Scope |
| L3 | `listAvailableGroups` loads members and role slots lazily per group (N+1 queries). Fine at demo size. | Review on #83 |
| L4 | The feed shows title, description and stage but no group name, so two projects with the same title look alike. `ProjectResponse` has no group name. | Review on #91 |
| L5 | Share Project (07) knows a project's title only in the browser that created it, because the API has no single-project `GET`. Elsewhere it shows the project ID, and sharing still works. | Contract |

**Before the release (#74):** this final check covers `develop` at `634cfcf`. If anything else is
merged into `develop` before the `sprint-3` tag, run §3 again on the release candidate (about 10
minutes).

## 6. Demo script (5 minutes)

> Sprint 3 demo. For the final evaluation use [`17-demo-and-defense.md`](17-demo-and-defense.md),
> which adds login and registration and gives each member their own step. The **Demo sign-in** button
> of this script is switched off since #138.

**Setup (before the demo):** the live demo at <https://cohobby-web.onrender.com> (#72).

- **Wake it up 2–3 minutes before.** Render's free plan puts the API to sleep when nobody uses it,
  and the first request can then take up to a minute. Open the site and
  <https://cohobby-api.onrender.com/api/v1/tags> once, and wait until both answer.
- **Two browser windows:** window A for the group owner and window B, a private window, for the
  drummer. At Sprint 3 each one clicked **Demo sign-in** to get a new test user. Now register one
  account in each window instead.
- **Seed data is already there:** the feed shows the shared short film "Last Bus Home", and the
  search for Music shows the groups "Garage Riffs" and "Lo-fi Sessions". The demo uses them to show
  a lived-in app, and creates its own group for the steps that need an owner.
- The demo database is shared, so groups from earlier rehearsals stay. Use a new group name for
  each run (for example "Demo Garage Band 2") so the right one is easy to find.

| Time | Step | Screen | What to say and show | API operation |
|---|---|---|---|---|
| 0:00–0:30 | 1. The problem | 01 Feed | Solo hobbyists can't find groups that need their skill, and groups lose momentum. Co-Hobby matches by category and open role, and tracks projects through milestones. Point at "Last Bus Home" in the feed: a group that finished and shared its project. | `getSharedProjectsFeed` |
| 0:30–1:15 | 2. Create profiles | 02 Profile Creation | Window A: "Alex Rivera", Music / Guitarist, one media link. Window B: "Sam Drum", Music / Drummer. Copy Sam's user ID from the confirmation. | `getTags`, `createProfile` |
| 1:15–2:00 | 3. Create a group | 08 Create Group | Window A: "Demo Garage Band", Music, creator role Guitarist, needs Drummer and Vocalist. Alex becomes the OWNER. | `createGroup` |
| 2:00–2:45 | 4. Find the group | 03 Group Search → 04 Group Detail | Window B: search Music + Drummer with no sign-in needed. The results also list the seeded "Garage Riffs", which needs a Drummer too. Open the demo group: "2 of 3 roles open". Sam sees their user ID to send to the owner. | `listAvailableGroups` |
| 2:45–3:30 | 5. Fill the role | 05 Member Assignment | Window A: paste Sam's ID and assign them as Drummer. The Drummer option is now "Just filled" and can't be picked again (the API would answer 409 `ROLE_SLOT_FULL`). Window B: search Drummer again, and the group is gone. | `addGroupMember` |
| 3:30–4:30 | 6. Run the project | 06 Milestones | Window A: start "First EP" in PLANNING, advance to WEEK_1, WEEK_2, COMPLETED. Point out that only the next stage is offered, so a stage can't be skipped or undone. | `createProject`, `updateProjectProgress` |
| 4:30–5:00 | 7. Share and browse | 07 Share Project → 01 Feed | Window A: share the completed project. Window B: open the public feed without signing in and find "First EP". | `shareProject`, `getSharedProjectsFeed` |

Fallback: if the live demo does not wake up, run the same script locally with `docker compose up --build`
from the repository root and open <http://localhost:3000> (see `README.md`, "Run with Docker"). It uses the
same seed data; register the two accounts there as well.

## 7. Traceability

The implementation status of each functional requirement is recorded in the SRS traceability
matrix ([`06-srs.md`](06-srs.md) §8).

## 8. Final acceptance check (Final Submission, Issue #119)

**Status: ready to tag `v1.0.0` (§8.5).** Everything that ran on compose passed; only three screens were not repeated there at
phone width (§8.4). On the live site, everything that ran passed, now also with accounts: 49 of the 50 API
calls and the main flows of US-08, US-09 and the demo. What was not run there is marked in the tables. The checks run again on `v1.0.0` if the code changes before
the tag. Authored by @beyazitKRGL (PO-02); contributor @xa1res; reviewer @yigitozkaya07.

**Where it runs.** Every check runs twice:

- **Compose:** a fresh clone of the release candidate, `docker compose up --build`, web app on
  <http://localhost:3000> and API on <http://localhost:8080/api/v1>.
- **Live:** <https://collabio-hobby.onrender.com> and <https://cohobby-api.onrender.com/api/v1>. Use new
  test accounts, and only data with a "Demo" name, so the jury's demo accounts stay as they are.
  Results from before #143 were taken on the earlier address, <https://cohobby-web.onrender.com>, which serves
  the same app.

In the tables, — means not run yet. A row that is only partly done says which part passed.

**What was checked**

- **Compose, 2026-12-25:** run by @yigitozkaya07 on a fresh clone of `develop` at `d45a4a7`, without a
  `.env` file ([report](https://github.com/seng321CoHobby/Co-Hobby/issues/119#issuecomment-8074655095)).
  Until `6e1d4c0`, only `render.yaml` and documents changed after that commit.
- **Live, 2026-12-25:** the API calls and the browser checks that need no account, with the web app and the
  API deployed from `54cc910`.
- **Live, 2026-12-26:** the API calls again, after #141 (five more categories) and #143 (the second web
  address) were deployed. The browser checks were not repeated; both web addresses serve the same build.
- **Live with accounts, 2026-12-26, 16:31 to 17:22 (UTC+3):** run by @beyazitKRGL in the browser with two new
  test accounts, the owner on the new web address and the member on the earlier one, so both stayed signed in.
  It left the group "Demo Acceptance Band" and its shared project "Demo Acceptance Track" on the live site.
  Later that day, a third account was used for the filled role, and three invalid registrations and a log out
  without a cookie were sent without an account.

### 8.1 US-01 to US-07 (regression)

Run the 50 calls of §3 again. After US-08, the tokens come from `POST /auth/login` (an OWNER, a MEMBER
and an unrelated user, each registered first) instead of `POST /dev/token`.

Live, without an account: 15 of the 50 calls passed. These are the public reads of US-01, US-03 and US-07
and the writes without a token or with a malformed one. Each call was sent to the API's own address and
through the web app's `/api` address, and every error was `application/problem+json`. In the second run,
these 15 calls and 6 similar ones passed on all three addresses (63 of 63).

Live, with accounts: 34 more calls passed, so 49 of the 50 have passed, and every error was
`application/problem+json`. The owner-only calls were tried by the second account before and after it joined
the group. The one call left is the owner's own profile: it was created before the recorded run, so its 201
was not seen.

Compose: all 50 calls passed, and every error was `application/problem+json`.

| Story | Checks | Compose | Live |
|---|---|---|---|
| US-01 Tags and profiles | 8 | ✅ 8 of 8 | 7 of 8 passed, 1 not recorded |
| US-02 Group creation | 5 | ✅ 5 of 5 | ✅ 5 of 5 |
| US-03 Group search | 5 | ✅ 5 of 5 | ✅ 5 of 5 |
| US-04 Member assignment | 9 | ✅ 9 of 9 | ✅ 9 of 9 |
| US-05 Project creation | 6 | ✅ 6 of 6 | ✅ 6 of 6 |
| US-06 Stage transitions | 10 | ✅ 10 of 10 | ✅ 10 of 10 |
| US-07 Sharing and feed | 7 | ✅ 7 of 7 | ✅ 7 of 7 |

### 8.2 US-08: Account registration and JWT authentication (backend, #109)

Success codes and error codes are the ones documented in `api/openapi.yaml` by #109.

| Criterion | Call | Expected | Compose | Live |
|---|---|---|---|---|
| Register | `POST /auth/register` with a new e-mail and a valid password | Success; the password is stored only as a BCrypt hash | ✅ The hash was checked in the database | ✅ 201. The database was not checked on the live site |
| E-mail already registered | Same e-mail again | 409 `application/problem+json` | ✅ | — |
| Invalid input | Bad e-mail, missing or too short password | 400 | ✅ | ✅ |
| Log in | `POST /auth/login` | Access JWT (15 min) in the body; refresh token in an `httpOnly`, `SameSite` cookie (7 days), also `Secure` on the live site; the compose stack runs on plain HTTP and sets `COHOBBY_COOKIE_SECURE=false` (#113) | ✅ Cookie: `HttpOnly`, `SameSite=Strict`, 7 days, not `Secure`, as expected here | ✅ Access token valid for 15 minutes. The API sends the refresh cookie as `Secure`, `HttpOnly` and `SameSite=Strict` (read from the log out answer, which uses the same settings); its 7 days were not read |
| Wrong password | `POST /auth/login` | 401 | ✅ | ✅ |
| Refresh | `POST /auth/refresh` with the cookie | New access token; the refresh cookie is replaced | ✅ | ✅ New access token. The browser hides the cookie from scripts, so its replacement was not read |
| Reuse of a refresh token replaced a moment ago | `POST /auth/refresh` with the replaced token, within 30 seconds | 200 with another new token, because a page reload can lose the answer; the token it replaces stops working (#110) | ✅ | Not run on its own. Two refreshes sent at the same moment both got 200, and so did the next one |
| Reuse of an old refresh token | Refresh once, wait more than 30 seconds, then `POST /auth/refresh` with the replaced token | 401, and the newest token of that family stops working too | ✅ Checked after 31 seconds | Not run: the browser does not give access to the old cookie |
| Log out | `POST /auth/logout` | Success; a refresh with the same cookie then fails with 401 | ✅ | Partly. 204, and the browser's next refresh got 401. The browser had deleted the cookie, so the old one was not sent again |
| Expired or invalid access token | Any write, e.g. `POST /groups` | 401 | ✅ | ✅ Invalid token: 401 on all six writes. Expired token: 401 on two writes |
| Real token, not the owner | `POST /groups/{id}/members` as the MEMBER | 403 | ✅ | ✅ 403, also for creating a project, advancing a stage and sharing |
| No dev stub outside `demo` and test profiles | `POST /dev/token` with the `prod` profile | 401 without a token (`DemoSignInSwitchTest`); no token is given out | ✅ 401. Compose runs the `demo` profile with the demo sign-in switched off; the `prod` profile is covered only by the test | ✅ 401. The live site runs the `demo` profile with the demo sign-in switched off (#138) |

### 8.3 US-09: Login, registration and token refresh in the web app (#110)

| Criterion | How | Expected | Compose | Live |
|---|---|---|---|---|
| Register page | Submit empty, then an invalid e-mail, then an e-mail already used | Field messages, then the API's 409 message | ✅ | Partly. Empty form and invalid e-mail: passed. Used e-mail: to run |
| Login page | Wrong password, then the right one | The API's 401 message, then signed in | ✅ | ✅ |
| Stay signed in | Reload the page after logging in | Still signed in | ✅ | ✅ |
| Access token in memory only | Browser dev tools: Application → Local and Session Storage | No token stored; the refresh token is an `httpOnly` cookie | ✅ | ✅ Local Storage holds only the "signed in" flag |
| Refresh and retry | Wait until the access token expires (or shorten its lifetime on compose), plus up to 60 seconds of allowed clock difference, then save a form | One `/auth/refresh` call, then the original request succeeds | ✅ With `COHOBBY_ACCESS_TOKEN_TTL=1s` and a wait of 66 seconds: 401, 200, 201 | ✅ Shared the project 17 minutes after logging in: 401, 200, 200, with one refresh call |
| Parallel refresh | Two requests with an expired token at once (component test, #110) | One `/auth/refresh` call | ✅ Component test | — (component test only) |
| Failed refresh | Log out in another tab, wait until this tab's access token has expired (15 minutes, plus up to 60 seconds of allowed clock difference), then save a form | Signed out and sent to Login | ✅ With the same setting: 401, 401, then the Login page | ✅ After 16 minutes: 401, 401, then the Login page; no group was created |
| Protected routes | Open `/groups/new` and `/profile/new` signed out | Redirected to Login, then back after logging in | ✅ | ✅ Redirect also from the member and share pages; back on Create profile after logging in |
| Log out | **Log out** in the header | Signed out; protected pages redirect to Login | ✅ | ✅ |
| No dev sign-in | Normal build | No "Dev sign-in" or "Demo sign-in" button | ✅ | ✅ |

### 8.4 Browser walk-through and UI

| Check | Expected | Compose | Live |
|---|---|---|---|
| The final demo script ([`17-demo-and-defense.md`](17-demo-and-defense.md) §2), end to end, with two accounts | Every step works as described | ✅ Steps 1 to 8, with the repeated search after the role is filled (#135) | Partly. Steps 2 to 8 were done with two accounts, but not in one pass in the order of the script, and the owner's profile was created before the recorded run |
| The screens on a 390 px phone width (UX-03, #112) | Top bar, forms and tables usable; nothing cut off | Partly. Passed: feed and the screens behind the login (profile, create group, group detail, member assignment, project, milestones, share). Not repeated here: search, Login and Register, which passed on the live site | ✅ Public pages on 2026-12-25; profile, create group, group detail, member assignment, project, milestones and share on 2026-12-26 |
| The logo and favicon (UX-04, #111) | Shown in the header and the browser tab | ✅ Logo in the header; the page links the new favicon | ✅ Logo in the header; the page links the new favicon and the site serves it |

One thing to know for the demo: the live API went to sleep during a 15-minute wait, and the next save then
took about two and a half minutes. The page kept showing "Sharing…" and finished without an error.

### 8.5 Result

| | Compose | Live |
|---|---|---|
| Date | 2026-12-25 | 2026-12-25 and 2026-12-26 |
| Build | `develop` at `d45a4a7` | The deployed `develop`; the application code is the same as at `d45a4a7` |
| US-01 to US-07 (§8.1) | 50 of 50 | 49 of 50, 1 not recorded |
| US-08, US-09 and the walk-through (§8.2 to §8.4) | Everything that ran passed; three screens not repeated at phone width | Everything that ran passed; the rows marked "Partly" or "Not run" say what is missing |
| Failures and bug issues | None | None |

**Product Owner's decision (@beyazitKRGL, 2026-12-26): the final build is ready to tag `v1.0.0` (#121).** No
check failed on either environment, and the application code has not changed since the compose run on
`d45a4a7`. The live checks that were not run, or only partly, passed on compose. If the code changes before
the tag, the checks run again.

**After `v1.0.0`:** `v1.2.0` adds the redesigned UI (#155) and join requests (US-10, US-11, #159). On
2026-12-27 @yigitozkaya07 ran the 50 API calls of §8.1 again on the compose stack, with the join requests
installed as an upgrade of the previous version: all pass ([review](https://github.com/seng321CoHobby/Co-Hobby/pull/163#pullrequestreview-6521625654)).
The other checks above were not repeated, and none of them covers US-10 and US-11. The automated tests do; they
pass in CI [run 52113467031](https://github.com/seng321CoHobby/Co-Hobby/actions/runs/52113467031).

