# MVP Acceptance Check and Demo Script

**Course:** SENG 321 Software Engineering
**Team:** 19
**Project:** Co-Hobby
**Sprint:** 3
**Status:** First run on 2026-12-13, before the release (#74). Authored by @beyazitKRGL (Product Owner, Issue #73, PO-01); reviewer @yigitozkaya07. To be re-run on the release candidate once every story is merged.

> This is the product-side check that the MVP shows the core functionality before it is released.
> Each acceptance criterion from [`05-product-backlog.md`](05-product-backlog.md) (US-01 to US-07)
> was called on the running system, and the result is recorded below. §6 is the 5-minute demo
> script for the evaluation.

## 1. Summary

| Story | Feature | Result | Notes |
|---|---|---|---|
| US-01 | F-1.1 Tags and profiles | ✅ Pass (8/8) | Merged (#79). |
| US-02 | F-2.1 Group creation | ✅ Pass (5/5) | Merged (#81). |
| US-03 | F-2.1 Group search | ✅ Pass (5/5) | PR #83 is approved but still targets `feature/US-02-create-group`; it must be retargeted to `develop`. |
| US-04 | F-2.2 Member assignment | ✅ Pass (9/9) | PR #85 is open and conflicts with #83 in `GroupController`, `HobbyGroupRepository` and `frontend/src/api/groups.ts`. |
| US-05 | F-3.1 Project creation | ✅ Pass (6/6) | PR #87 is open. |
| US-06 | F-3.1 Stage transitions | ✅ Pass (10/10) | PR #88 is open and is stacked on #87. |
| US-07 | F-3.2 Sharing and public feed | ❌ Fail (not implemented) | No PR yet. `POST /projects/{id}/share` and `GET /feed/projects` answer `404 NOT_FOUND`. Tracked in #70. |

**Product Owner decision:** US-01 to US-06 meet their acceptance criteria on the combined build.
The MVP is **not ready to release** until US-07 (#70) is merged, because the public feed is the last
step of the end-to-end flow (§6, step 6). No other failure was found, so no extra bug issue was
opened. The release (#74) should re-run this check (§5) on the release candidate.

## 2. What was tested

`develop` at `b0051aa` (US-01 and US-02 merged), with the open PR branches merged on top of it in a
local branch, so that every story implemented so far runs together:

| PR | Branch | Head |
|---|---|---|
| #82 OPS-05 CI pipeline | `feature/OPS-05-ci-pipeline` | `9f98e6a` |
| #83 US-03 Group search | `feature/US-03-group-search` | `497a51d` |
| #84 QA-02 Test suite | `feature/QA-02-test-suite` | `e828ff4` |
| #85 US-04 Member assignment | `feature/US-04-add-member` | `e160101` |
| #86 US-01 Profile tests | `feature/US-01-profile-tests` | `9e50b99` |
| #87 US-05 Project creation | `feature/US-05-create-project` | `4a35297` |
| #88 US-06 Stage transitions | `feature/US-06-stage-progress` | `d764ea1` |

The only merge conflict was #83 against #85: both add code to the same files. Keeping both sides
was enough, and nothing else changed. The deployment (#72) was not live yet, so the check ran
locally, as the issue allows:

- Backend: JDK 21, `SPRING_PROFILES_ACTIVE=dev ./mvnw spring-boot:run`, PostgreSQL 16 on
  `localhost:5432`. Flyway applied V1 and V2 on an empty database.
- Frontend: `npm run dev` on `http://localhost:5173`, signed in with **Dev sign-in**.
- API calls used tokens from `POST /api/v1/dev/token`: an OWNER, a MEMBER and an unrelated user,
  each with a profile.

## 3. Acceptance criteria results (running API)

Every error response was also checked for the `application/problem+json` content type. 45 of 50
calls passed. The 5 failures are all US-07, and the 2 US-07 calls that "passed" are not counted
as a pass for the story (see the last row of its table).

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
| Share before `COMPLETED` | `POST /projects/{id}/share` | 409 | 404 (no endpoint) | ❌ |
| Share a `COMPLETED` project | `POST /projects/{id}/share` | 200, `isShared: true` | 404 (no endpoint) | ❌ |
| Non-owner | called by the MEMBER | 403 | 404 (no endpoint) | ❌ |
| Public feed | `GET /feed/projects` (no token) | 200 with the project | 404 (no endpoint) | ❌ |
| Invalid feed request | `GET /feed/projects?limit=-1` | 400 | 404 (no endpoint) | ❌ |
| Missing token / unknown project | | 401 / 404 | 401 / 404 | Not counted: only the security layer and the unknown-path handler answer. |

Screens 01 (Feed) and 07 (Share Project) still show the "Not built yet" placeholder that links to #70.

## 4. Automated tests and UI walk-through

**Automated tests on the combined build**

- Frontend: `npm run lint` clean, `tsc -b` clean, **124 of 124** Vitest tests pass.
- Backend: `./mvnw -B verify` ran 271 unit and MockMvc tests. All story tests pass. 46 tests in
  `WriteEndpointAuthMatrixTest` and `ProblemSchemaContractTest` (QA-02, #84) error with
  `No qualifying bean of type 'com.cohobby.service.GroupService'`. Both classes use a bare
  `@WebMvcTest`, which loads every controller but mocks no service. This is the problem already
  reported in the review of #84, so no new issue was opened. The Testcontainers `*IT` tests were
  skipped because Docker was not available. CI (#82) runs them.

**UI walk-through** (screens from [`09-ui-ux.md`](09-ui-ux.md), signed in with Dev sign-in)

| Screen | What was done | Result |
|---|---|---|
| 02 Profile Creation | Created "Alex Rivera", Music / Guitarist, one media link | ✅ Shows "Profile created" and the user ID to copy |
| 08 Create Group | Created "Demo Garage Band", Music, creator Guitarist, needs Drummer and Vocalist | ✅ Shows "Group created" and the role chips |
| 03 Group Search | Music + Drummer | ✅ "1 open group needs a Drummer" |
| 04 Group Detail | Opened the group as its OWNER | ✅ Roles table "2 of 3 roles open", owner actions shown |
| 05 Member Assignment | Assigned a second user as Drummer | ✅ "Member assigned", Drummer shown as "Just filled" |
| 06 Milestones | Created "First EP", advanced to WEEK_1, WEEK_2, COMPLETED | ✅ Stage bar updates. At COMPLETED the screen says the project can now be shared |
| 07 Share Project, 01 Feed | | ❌ Placeholders (US-07, #70) |

## 5. Failures, follow-ups and known limitations

| # | Finding | Type | Tracked in | Needed before release? |
|---|---|---|---|---|
| F1 | US-07 sharing and the public feed are not implemented. | Story not done | #70 | **Yes** |
| F2 | QA-02 matrix tests fail to load their context once controllers exist. | Test setup | Review on #84 | Yes (CI must be green) |
| F3 | #83 still targets `feature/US-02-create-group` and not `develop`. | Process | Review on #83 | Yes |
| F4 | #83 and #85 conflict in the same three files. Whichever merges second has to resolve it. | Merge order | #83, #85 | Yes |
| L1 | Group Detail (04) and Member Assignment (05) get the group from router state, because the API has no single-group `GET`. After a page refresh, Screen 04 asks the user to open the group from the search again, and Screen 05's breadcrumb shows the raw group ID. | Known limitation | — | No |
| L2 | The owner adds a member by pasting their user ID. There is no invite or request flow, by design for the first release (`05-product-backlog.md`, scope control). | Known limitation | — | No |
| L3 | `listAvailableGroups` loads members and role slots lazily per group (N+1 queries). Fine at demo size. | Known limitation | Review on #83 | No |

**Re-run before release (#74):** run §3 and §4 on the release candidate and update the result
columns and the summary in §1. The check takes about 10 minutes with the calls listed above.

## 6. Demo script (5 minutes)

**Setup (before the demo):** the deployed app (#72), or the local setup in §2. Two browser windows:
window A for the group owner and window B, in a private window, for the drummer. Each signs in with
**Dev sign-in**, so each gets its own user.

| Time | Step | Screen | What to say and show | API operation |
|---|---|---|---|---|
| 0:00–0:30 | 1. The problem | 01 Feed | Solo hobbyists can't find groups that need their skill, and groups lose momentum. Co-Hobby matches by category and open role, and tracks projects through milestones. | — |
| 0:30–1:15 | 2. Create profiles | 02 Profile Creation | Window A: "Alex Rivera", Music / Guitarist, one media link. Window B: "Sam Drum", Music / Drummer. Copy Sam's user ID from the confirmation. | `getTags`, `createProfile` |
| 1:15–2:00 | 3. Create a group | 08 Create Group | Window A: "Demo Garage Band", Music, creator role Guitarist, needs Drummer and Vocalist. Alex becomes the OWNER. | `createGroup` |
| 2:00–2:45 | 4. Find the group | 03 Group Search → 04 Group Detail | Window B: search Music + Drummer with no sign-in needed. Open the group: "2 of 3 roles open". Sam sees their user ID to send to the owner. | `listAvailableGroups` |
| 2:45–3:30 | 5. Fill the role | 05 Member Assignment | Window A: paste Sam's ID and assign them as Drummer. The Drummer option is now "Just filled" and can't be picked again (the API would answer 409 `ROLE_SLOT_FULL`). Window B: search Drummer again, and the group is gone. | `addGroupMember` |
| 3:30–4:30 | 6. Run the project | 06 Milestones | Window A: start "First EP" in PLANNING, advance to WEEK_1, WEEK_2, COMPLETED. Point out that only the next stage is offered, so a stage can't be skipped or undone. | `createProject`, `updateProjectProgress` |
| 4:30–5:00 | 7. Share and browse | 07 Share Project → 01 Feed | Window A: share the completed project. Window B: open the public feed without signing in and find "First EP". **Needs US-07 (#70).** | `shareProject`, `getSharedProjectsFeed` |

If US-07 is not merged in time, end the demo at step 6 and state that sharing is the known open item.

## 7. Traceability

The implementation status of each functional requirement is recorded in the SRS traceability
matrix ([`06-srs.md`](06-srs.md) §8).
