## Product backlog (Sprint 2 refinement, extended for the final submission)

### Backlog hierarchy
- **Epic 1: Hobbyist Identity**
  - Feature F-1.1: Tags and profiles (`US-01`).
  - Feature F-1.2: Accounts and sign-in (`US-08`, `US-09`), added for the final submission.
- **Epic 2: Group Formation**
  - Feature F-2.1: Group creation and discovery (`US-02`, `US-03`).
  - Feature F-2.2: Role-based member assignment (`US-04`).
  - Feature F-2.3: Join requests (`US-10`, `US-11`), added after `v1.1.0`.
- **Epic 3: Project Execution and Showcase**
  - Feature F-3.1: Project milestones (`US-05`, `US-06`).
  - Feature F-3.2: Completed-project sharing (`US-07`).

### Prioritized user stories
Priorities and estimates (in story points, SP) of `US-01` to `US-07` (total 26 SP) were re-validated in Sprint 2 for Sprint 3 readiness. `US-08` and `US-09` (8 SP) were added for the final submission, which brings the total to 34 SP. `US-10` and `US-11` (8 SP) were added after `v1.1.0`, for a total of 42 SP. Acceptance criteria are extended to match the SRS alternate/error flows in `docs/06-srs.md` and `api/openapi.yaml` (`application/problem+json` on `400`/`409` errors).

| Priority | ID | Feature | Story | Acceptance criteria | SP | Dependencies | Owner |
|---|---|---|---|---|---|---|---|
| 1 | US-01 | F-1.1 | As a hobbyist, I can view hobby tags and create a profile so that owners can evaluate my skills. | Public `GET /tags` returns `200` (invalid request returns `400`); valid `POST /profiles` returns `201`; missing fields or invalid `mediaUrls` return `400`; missing/invalid Bearer JWT returns `401`. | 3 | None | `@bakicanerdogan` |
| 2 | US-02 | F-2.1 | As a creator, I can create a group with my skill and open roles so that vacancies are clear. | Valid group returns `201` with creator as `OWNER`; missing fields or empty `neededRoles` return `400`; missing/invalid Bearer JWT returns `401`. | 3 | US-01 | `@beyazitKRGL` |
| 3 | US-03 | F-2.1 | As a hobbyist, I can search groups by category and role so that I can find a compatible team. | Public search returns `200` with matching groups or an empty list `[]`; missing/invalid `category` returns `400`. | 3 | US-02 | `@yigitozkaya07` |
| 4 | US-04 | F-2.2 | As a Project Owner, I can add a member to a specific open role so that the vacancy is filled. | Valid addition returns `200` and `MEMBER`; invalid payload/UUID returns `400`; missing/invalid JWT returns `401`; non-owner returns `403`; unknown group/user IDs return `404`; a duplicate member returns `409` (`ALREADY_MEMBER`) and a filled role returns `409` (`ROLE_SLOT_FULL`). | 5 | US-02, US-03 | `@Bruhun` |
| 5 | US-05 | F-3.1 | As a Project Owner, I can start a group project so that we can track its progress. | Valid project returns `201` in `PLANNING` (`isShared: false`); invalid payload/UUID returns `400`; missing/invalid JWT returns `401`; non-owner returns `403`; unknown group returns `404`. | 3 | US-04 | `@sengProje64` |
| 6 | US-06 | F-3.1 | As a Project Owner, I can advance stages sequentially so that progress remains structured. | Next sequential stage (`PLANNING -> WEEK_1 -> WEEK_2 -> COMPLETED`) returns `200`; invalid stage/UUID returns `400`; missing/invalid JWT returns `401`; non-owner returns `403`; unknown project returns `404`; skipped/backward stages return `409`. | 5 | US-05 | `@sengProje64` |
| 7 | US-07 | F-3.2 | As a Project Owner, I can share a completed project so that users can browse it in the public feed. | Sharing a `COMPLETED` project and public feed query return `200`; invalid feed request returns `400`; missing/invalid JWT on share returns `401`; non-owner returns `403`; unknown project returns `404`; sharing before `COMPLETED` returns `409`. | 4 | US-06 | `@xa1res` |
| 8 | US-08 | F-1.2 | As a hobbyist, I can register, log in, stay signed in and log out so that only I can act as my account. | Valid `POST /auth/register` returns `201` and `POST /auth/login` returns `200`, each with a 15-minute access token and a 7-day refresh token in an `httpOnly` cookie; invalid input returns `400`; a registered email returns `409` (`EMAIL_TAKEN`); an unknown email and a wrong password return the same `401` (`BAD_CREDENTIALS`); `POST /auth/refresh` returns `200` and replaces the refresh token; a missing or expired refresh token returns `401`; reusing a replaced one returns `401` and ends the session, except within 30 seconds of its replacement, when it is still accepted (a page reload can lose the answer); `POST /auth/logout` returns `204`. | 5 | None | `@Bruhun` |
| 9 | US-09 | F-1.2 | As a hobbyist, I can use login and register pages in the web app so that I can reach the screens that need an account. | Login and Register show field errors and the API's `401`/`409` errors; a new account continues to Create Profile; a signed-out visitor who opens a screen that writes data is sent to Login and brought back after signing in; a page reload keeps the session; a write request that gets `401` renews the session once and is repeated once; Log out ends the session; the access token is never written to browser storage. | 3 | US-08 | `@bakicanerdogan` |
| 10 | US-10 | F-2.3 | As a hobbyist, I can ask to join an open role of a group and see the answer, so that I do not have to reach the owner outside the site. | Valid `POST /groups/{groupId}/join-requests` returns `201` in `PENDING`, with an optional message of up to 500 characters; a role the group does not need or an invalid payload returns `400`; missing/invalid JWT returns `401`; unknown group returns `404`; no profile yet (`PROFILE_REQUIRED`), already a member (`ALREADY_MEMBER`), a filled role (`ROLE_SLOT_FULL`) and a second pending request for the same role (`REQUEST_PENDING`) return `409`; the hobbyist sees each request with its answer, and the number of unread answers in the top bar. | 3 | US-04, US-09 | `@Bruhun` |
| 11 | US-11 | F-2.3 | As a Project Owner, I can approve or deny the people who ask to join my groups, so that I can choose members by their profile. | The owner sees the pending requests for all their groups with each person's profile and message, and their number in the top bar; approving returns `200` and adds the person as `MEMBER` in the requested role; denying returns `200` and changes no member; non-owner returns `403`; unknown request returns `404`; a request that is no longer pending returns `409` (`REQUEST_ANSWERED`); when a role is filled, also by US-04, the other pending requests for it become `CLOSED`. | 5 | US-10 | `@Bruhun` |

### Definition of Ready
- Actor, capability, and user value are explicit;
- Acceptance criteria cover the main success and alternate/failure cases in `docs/06-srs.md`;
- Dependencies and API operations in `api/openapi.yaml` are understood;
- The story fits within one sprint;
- Each story has a re-validated estimate and an assigned owner.

### Sprint 3 implementation order
Stories are sequenced by dependency order so core contracts and authentication unblock downstream work early in Sprint 3:

| Order | Story | Owner | Primary Focus | Unblocks |
|---:|---|---|---|---|
| 1 | `US-01` | `@bakicanerdogan` | Tags endpoint, profile creation, local JWT stub, and `Problem` error responses | `US-02` |
| 2 | `US-02` | `@beyazitKRGL` | Group creation with `OWNER` membership and open `neededRoles` | `US-03`, `US-04` |
| 3 | `US-03` | `@yigitozkaya07` | Public group discovery filtered by `category` and `seekingRole` | `US-04` |
| 4 | `US-04` | `@Bruhun` | Owner-only member assignment and duplicate/vacancy `409` guards | `US-05` |
| 5 | `US-05` | `@sengProje64` | Project initialization in `PLANNING` stage for an existing group | `US-06` |
| 6 | `US-06` | `@sengProje64` | Sequential milestone transitions (`PLANNING -> WEEK_1 -> WEEK_2 -> COMPLETED`) | `US-07` |
| 7 | `US-07` | `@xa1res` | Sharing `COMPLETED` projects and public shared-projects feed | End-to-end demo |

### Final submission implementation order
Tests, deployment and the release depend on real accounts, so these two stories come first in the final phase:

| Order | Story | Issue | Owner | Primary Focus | Unblocks |
|---:|---|---|---|---|---|
| 8 | `US-08` | #109 | `@Bruhun` | Accounts, access and refresh tokens, `/auth` endpoints | `US-09` |
| 9 | `US-09` | #110 | `@bakicanerdogan` | Login and Register pages, protected screens, session refresh | E2E tests (#114), redeploy (#118) |

### Definition of Done (Sprint 3)
A Sprint 3 implementation story (`US-01`–`US-07`) is complete only when:
- Implemented endpoints, schemas, and status codes match `api/openapi.yaml` and the OpenAPI CI check passes;
- Automated unit and API integration tests cover both the main success flow and all specified error paths (`400`, `401`, `403`, `404`, `409` as applicable);
- Authentication (`BearerAuth`), `OWNER`-only authorization, and domain integrity rules are enforced in code;
- Code passes CI build, lint, and coverage targets referenced in `docs/07-nfr-quality-measures.md`;
- Changes are submitted via a `feature/*` branch and PR targeting `develop` with `Refs #N`, passing required checks and receiving at least one peer approval.

The same criteria apply to `US-08` and `US-09` in the final submission, and to `US-10` and `US-11`.

### Scope control
Sprint 2 backlog refinement introduces **no new features, stories, or endpoints** beyond the seven Sprint 1 stories (`US-01` through `US-07`). Deferred items from Sprint 1 (real-time chat, swipe matching, voice/video calls, payments, notifications, GPS tracking, moderation panels, raw media hosting, and building an external identity provider) remain out of scope for the first release.

The final submission adds exactly two stories, `US-08` and `US-09`: the system now registers users and issues its own tokens in place of the Sprint 3 JWT stub. Sign-in through external providers (such as Google) and password reset by email stay out of scope, as do the other deferred items.

Two more stories, `US-10` and `US-11`, follow after `v1.1.0` (#159). Until then a hobbyist had to send the owner a user ID through another channel, although the site does not show who the owner is or how to reach them. The proposal had already named join requests as a later step (`docs/01-project-proposal.md`, assumption 2). The only notification is a count inside the web app. Chat and email or push notifications stay out of scope.