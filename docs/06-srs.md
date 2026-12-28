# Software Requirements Specification (SRS)

**Course:** SENG 321 Software Engineering
**Team:** 19
**Project:** Co-Hobby
**Sprint:** 2
**Status:** Released in `sprint-2`, extended with US-08 and US-09 for the final submission — authored by @beyazitKRGL (Issue #26)

## 1. Introduction

### 1.1 Purpose

This document specifies the functional, data and interface requirements of Co-Hobby's first release. It is written for the implementation team in Sprint 3 and later, for peer reviewers who must be able to implement the system from it, and for evaluators who check traceability from user story to API operation.

### 1.2 Scope

Co-Hobby is a web platform where hobbyists build skill profiles, find open groups by hobby category and needed skill role, and then track and share the projects their groups complete. The scope is the first-release scope in `docs/01-project-proposal.md`, plus accounts and sign-in (US-08, US-09), which were added for the final submission.

**Intended outcome:** a registered hobbyist can filter open groups by category and needed role and be added to a compatible group in less than three minutes during a usability test; after a group is formed, the Project Owner can track the project through sequential milestones and publish it to the public feed.

**Included in the first release (US-01 to US-07)**

- Predefined hobby categories and skill roles.
- Hobbyist profiles with external media URLs.
- Group creation and category/role search.
- Owner-controlled assignment to open skill roles.
- Sequential project milestones (PLANNING → WEEK_1 → WEEK_2 → COMPLETED).
- Completed-project sharing and a public feed.

**Added for the final submission (US-08, US-09)**

- Accounts with email and password, token issuing, session refresh and logout.
- Login and Register pages in the web app.

**Added after `v1.1.0` (US-10, US-11)**

- Join requests: a hobbyist asks for an open role, and the Project Owner approves or denies.
- A count of new requests and answers inside the web app.

**Deferred (outside the first release)**

- Real-time chat; swipe-based matching; voice and video calls.
- Payments, selling services and advertising.
- Automated email or push notifications; live GPS tracking.
- Administration and moderation panels.
- Raw media hosting (media stays on external hosts).
- Sign-in through external identity providers; password reset by email.

### 1.3 Definitions and Abbreviations

| Term | Definition |
|---|---|
| Hobbyist | Registered user with a hobbyist profile |
| Project Owner | Group creator; holds the OWNER member role |
| Milestone | Project stage: PLANNING → WEEK_1 → WEEK_2 → COMPLETED |
| Category | A predefined hobby category (e.g. Music) returned by `getTags` |
| Skill Role | A predefined role within a category (e.g. Guitarist, Drummer, Vocalist) |
| Join Request | A hobbyist's request to fill an open role; PENDING until the owner approves (APPROVED) or denies it (DENIED), or CLOSED when the role is filled another way |
| Open Role | A needed skill role of a group that has no member assigned yet |
| Public Feed | List of completed projects that were shared by their Project Owner |
| JWT | JSON Web Token sent as a Bearer token to authenticate API requests |
| Access token | The JWT that proves who the user is; issued by the system and valid for 15 minutes |
| Refresh token | Random value in an `httpOnly` cookie that is exchanged once for a new access token; valid for 7 days |

### 1.4 References

- Sprint 2 assignment text (Teams submission)
- `docs/01-project-proposal.md` — problem, stakeholders, scope
- `docs/02-vision-and-boundary.md` — vision, boundary, constraints
- `docs/05-product-backlog.md` — user stories and acceptance criteria
- `api/openapi.yaml` — API contract (source of truth for interfaces)
- Course slides: Requirements Engineering; OOAD & UML; Software Architecture

### 1.5 Document Conventions

- Requirements are numbered sentences with unique IDs: `FR-<epic>.<number>`. Each requirement maps to one user story (`US-xx`), one or more use cases (`UC-xx`) and API operations (by operationId).
- "Shall" marks a mandatory requirement. Nothing in this document is optional for the first release.
- In use cases, the main flow is numbered 1, 2, 3...; error flows are `E1, E2...` and alternative flows are `A1, A2...`, each with its HTTP status where the API defines one.
- Use cases follow the scenario structure of the course slides: starting situation (preconditions), normal flow of events, what can go wrong (alternate/error flows) and the state when the scenario finishes (postconditions).
- Key terms and field names are written in `code font`.

## 2. Overall Description

**User classes**

- **Solo Hobbyist:** a registered user looking for a group for a hobby. Can create a profile, search groups and view the public feed. Reading categories, searching groups and browsing the feed are public and do not require login.
- **Project Owner:** a Hobbyist who created a group. Additionally can assign members, create the project, advance milestones and share the completed project.

**Accounts:** users register with an email and a password. The system issues the tokens itself (US-08, DD-03 in `docs/08-architecture.md`), and the web app offers Login and Register pages (US-09).

**External systems**

- **External media hosts:** host portfolio media that profiles reference by URL. The system stores URLs only.

**Operating environment:** the first release supports web users. The system is a web API (`api/openapi.yaml`, version 0.1.0) served under the `/api/v1` base path, over HTTP locally and HTTPS when deployed.

**Constraints**

- Requests and responses use JSON. Validation and domain errors use `application/problem+json` (the `Problem` schema).
- `GET /tags`, `GET /groups`, `GET /feed/projects` and the `/auth` operations are public; all other operations require a Bearer JWT.
- Mutations on a group or project (adding members, answering join requests, creating a project, advancing progress, sharing) are restricted to the OWNER and return 403 otherwise.
- Project stages advance sequentially only; only completed projects can be shared.
- No feature beyond US-01 to US-07, plus accounts and sign-in (US-08, US-09) and join requests (US-10, US-11).

**Assumptions** (from `docs/01`)

- Users provide accurate profile and skill information; required fields and predefined tags support this.
- Users can provide external URLs for portfolio media.

**Risks** (from `docs/01`)

- A user is added twice or assigned to a role that is already filled → the system returns 409.
- An owner skips project stages or shares an unfinished project → the system enforces sequential transitions and returns 409.
- A refresh token is stolen → it works only once, and using it again ends the session. A token replaced less than 30 seconds ago is still accepted, because a page reload can lose the answer.
- Public pages (groups, feed) may show fake or inappropriate content because moderation tools are deferred → every write requires authentication and only completed projects can be shared.
- The scope grows beyond what the team can deliver in the sprint schedule → the deferred list stays explicit.

## 3. Functional Requirements

Each requirement maps to one user story, except FR-2.8, which serves both US-10 and US-11. No scope is added beyond the eleven stories in the backlog. Acceptance criteria follow `docs/05-product-backlog.md`; where the API contract adds detail (for example 403 or 404 responses), the contract is followed.

### 3.1 Epic 1 — Hobbyist Identity

**Rationale:** owners can only judge a candidate if the profile states a category and a skill role; predefined tags keep profiles comparable and searchable. Accounts make sure that only the user can act on their own profile, groups and projects.

| ID | Requirement | User Story | Acceptance Criteria |
|---|---|---|---|
| FR-1.1 | The system shall provide predefined hobby categories and skill roles. | US-01 | `GET /tags` returns an array of categories, each with its roles, with 200 and without authentication. |
| FR-1.2 | The system shall allow a registered user to create a hobbyist profile. | US-01 | A request with `displayName`, `primaryCategory` and `skillRole` (and optional `bio`, `mediaUrls`) returns 201 with the profile; a missing required field or an invalid media URL returns 400; a missing or invalid token returns 401. |
| FR-1.3 | The system shall allow a visitor to register an account with an email and a password. | US-08 | A valid, unused email and a password of at least 8 characters and at most 72 bytes return 201 with an access token and set the refresh token cookie; invalid input returns 400; a registered email returns 409 (EMAIL_TAKEN). |
| FR-1.4 | The system shall allow a registered user to log in. | US-08 | Correct credentials return 200 with an access token and set the refresh token cookie; missing fields return 400; an unknown email and a wrong password return the same 401 (BAD_CREDENTIALS). |
| FR-1.5 | The system shall renew a session with a refresh token that works only once. | US-08 | A valid refresh token cookie returns 200 with a new access token and a new refresh token; a missing or expired token returns 401 (INVALID_REFRESH_TOKEN); a token that was replaced less than 30 seconds ago in an active session is still accepted, because a page reload can lose the answer; using it later or after logout returns 401 and ends the session it belongs to. |
| FR-1.6 | The system shall allow a user to log out. | US-08 | `POST /auth/logout` revokes the session's refresh tokens, deletes the cookie and returns 204, also when no session exists. |
| FR-1.7 | The web app shall provide Login and Register pages. | US-09 | Invalid fields are marked before a request is sent; 401 and 409 answers are shown on the form; after registration the user continues to Create Profile, or to the page that asked for the login. |
| FR-1.8 | The web app shall ask for a login before it shows a screen that writes data. | US-09 | A signed-out visitor who opens Create Profile, Create Group, Assign Member or Share Project is sent to Login and returns to that screen after signing in; the feed, group search, group detail and milestones screens open without a login. |
| FR-1.9 | The web app shall keep the user signed in while the session is valid. | US-09 | A page reload restores the session with the refresh token cookie; a write request that gets 401 renews the session once and is repeated once; the access token is kept in memory only. |

### 3.2 Epic 2 — Group Formation

**Rationale:** general-purpose channels cannot filter by category and needed role or show open vacancies (see `docs/01`, problem statement); explicit open roles and owner-controlled assignment make vacancies clear and prevent double assignment.

| ID | Requirement | User Story | Acceptance Criteria |
|---|---|---|---|
| FR-2.1 | The system shall allow a creator to create a group with open roles. | US-02 | A request with `groupName`, `category`, `creatorSkillRole` and at least one entry in `neededRoles` returns 201 and the creator is the OWNER; a missing field or empty `neededRoles` returns 400; no token returns 401. |
| FR-2.2 | The system shall allow searching groups by category and role. | US-03 | `GET /groups` with the required `category` and optional `seekingRole` returns 200 with the matching open groups, or an empty list when none match, without authentication; a missing `category` returns 400. |
| FR-2.3 | The system shall allow the Project Owner to assign a member to an open role. | US-04 | The OWNER submits `userId` and `skillRole` and receives 200 with the updated group, in which the user is a MEMBER; a non-owner gets 403; an unknown group or user gets 404; a duplicate member gets 409 (ALREADY_MEMBER) and a filled role gets 409 (ROLE_SLOT_FULL). |
| FR-2.4 | The system shall allow a hobbyist with a profile to ask for an open role of a group. | US-10 | A request with `skillRole` and an optional `message` (at most 500 characters) returns 201 with status PENDING; an invalid body or a role the group does not need gets 400; an unknown group gets 404; PROFILE_REQUIRED, ALREADY_MEMBER, ROLE_SLOT_FULL and REQUEST_PENDING are 409. |
| FR-2.5 | The system shall show hobbyists their own join requests with the answers. | US-10 | `GET /join-requests/sent` returns the caller's requests, newest first, with their status; no token returns 401. |
| FR-2.6 | The system shall allow the Project Owner to see and answer the join requests for their groups. | US-11 | `GET /join-requests/received` returns only the pending requests for groups the caller owns, with each requester's profile; approving returns 200 and makes the requester a MEMBER in the role; denying returns 200; a non-owner gets 403; an unknown request gets 404; a request that is no longer pending gets 409 (REQUEST_ANSWERED). |
| FR-2.7 | The system shall close join requests that can no longer succeed. | US-11 | When a role is filled, by an approval or by `addGroupMember`, the other pending requests for that role and the new member's other pending requests in the group become CLOSED. |
| FR-2.8 | The web app shall show signed-in users the number of pending requests and unread answers. | US-10, US-11 | The top bar shows the sum of `pendingReceived` and `unreadAnswers`; opening the Requests page marks the answers as read. |

### 3.3 Epic 3 — Project Execution and Showcase

**Rationale:** informal groups lose momentum without progress tracking and finished work is hard to showcase; sequential milestones and a public feed address both.

| ID | Requirement | User Story | Acceptance Criteria |
|---|---|---|---|
| FR-3.1 | The system shall allow the Project Owner to initialize a project in PLANNING. | US-05 | The OWNER submits `groupId` and `title` and receives 201 with `progressStage` PLANNING and `isShared` false; a non-owner gets 403; an unknown group gets 404. |
| FR-3.2 | The system shall allow sequential milestone advancement only. | US-06 | The OWNER submits the next `progressStage` and receives 200; skipping a stage or moving backward returns 409; a non-owner gets 403; an unknown project gets 404. |
| FR-3.3 | The system shall allow sharing completed projects to a public feed. | US-07 | The OWNER can share a COMPLETED project and receives 200 with `isShared` true; sharing a project that is not COMPLETED returns 409; `GET /feed/projects` returns the shared projects with 200 without authentication. |

## 4. Use Cases

**Use case model**

```mermaid
flowchart LR
    Hobbyist([Hobbyist])
    Owner([Project Owner])
    Owner -->|is a| Hobbyist
    subgraph System[Co-Hobby Platform]
        UC01((UC-01 Create Profile))
        UC02((UC-02 Create Group))
        UC03((UC-03 Discover Groups))
        UC04((UC-04 Assign Member to an Open Role))
        UC05((UC-05 Advance Milestones and Share Project))
        UC06((UC-06 Register and Sign In))
        UC07((UC-07 Request to Join and Answer))
    end
    Hobbyist --- UC01
    Hobbyist --- UC03
    Hobbyist --- UC06
    Hobbyist --- UC07
    Hobbyist -. member added .- UC04
    Hobbyist -. reads public feed .- UC05
    Owner --- UC02
    Owner --- UC04
    Owner --- UC05
    Owner --- UC07
```

Each use case below lists its actors, preconditions, main flow, alternate/error flows and postconditions.

### UC-01 Create Profile (US-01)

- **Primary actor:** Hobbyist (registered user)
- **Preconditions:**
  - User has a valid Bearer JWT (needed for profile creation, not for viewing categories).
- **Main flow:**
  1. User requests the predefined hobby categories and skill roles.
  2. System returns the list of categories with their roles.
  3. User submits displayName, primaryCategory and skillRole, and optionally a bio and media URLs.
  4. System authenticates the token.
  5. System validates the request body.
  6. System stores the profile.
  7. System returns 201 with the created profile.
- **Alternate/error flows:**
  - E1: Missing or invalid authentication → 401.
  - E2: Invalid or incomplete body (e.g. a required field is missing or a media URL is not a valid URI) → 400.
- **Postconditions:** A hobbyist profile exists for the user.

### UC-02 Create Group (US-02)

- **Primary actor:** Hobbyist (becomes Project Owner)
- **Preconditions:**
  - User has a valid Bearer JWT.
- **Main flow:**
  1. User submits groupName, category, creatorSkillRole and neededRoles, and optionally a description.
  2. System authenticates the token.
  3. System validates the body, including at least one needed role.
  4. System creates the group and assigns the creator the OWNER member role with the creator's skill role.
  5. System returns 201 with the group listing.
- **Alternate/error flows:**
  - E1: Missing or invalid authentication → 401.
  - E2: Invalid body, such as a missing required field or an empty neededRoles list → 400.
- **Postconditions:** A group with open roles exists and the creator is its OWNER.

### UC-03 Discover Groups (US-03)

- **Primary actor:** Hobbyist (login is not required)
- **Preconditions:** None.
- **Main flow:**
  1. User selects a category and, optionally, the skill role they are looking for.
  2. System validates the query.
  3. System returns the open groups that match.
  4. User views a group listing and its open roles.
- **Alternate/error flows:**
  - E1: Missing or invalid query parameter (e.g. no category) → 400.
  - A1: No group matches → system returns 200 with an empty list.
- **Postconditions:** None; no data is changed.

### UC-04 Assign Member to an Open Role (US-04)

- **Primary actor:** Project Owner
- **Secondary actor:** Hobbyist (member being added)
- **Preconditions:**
  - Owner has a valid Bearer JWT.
  - Target group exists.
  - The requested skill role still has an open vacancy.
- **Main flow:**
  1. Owner submits userId and skillRole for the group.
  2. System authenticates the token.
  3. System verifies the requester is the group's OWNER.
  4. System verifies the group exists and the role is still open.
  5. System adds the user as MEMBER with the requested skillRole.
  6. System returns 200 with the updated group listing.
- **Alternate/error flows:**
  - E1: Missing or invalid authentication → 401.
  - E2: Requester is not OWNER → 403.
  - E3: Unknown group or user ID → 404.
  - E4: User is already a member of the group → 409 (ALREADY_MEMBER); role already filled → 409 (ROLE_SLOT_FULL).
  - E5: Invalid or incomplete request body (e.g. userId or skillRole is missing) → 400.
- **Postconditions:** Role vacancy is filled; group contains the new MEMBER.

### UC-05 Advance Milestones and Share Project (US-05, US-06, US-07)

- **Primary actor:** Project Owner
- **Secondary actor:** Hobbyist (reads the public feed)
- **Preconditions:**
  - Owner has a valid Bearer JWT.
  - The group exists and the requester is its OWNER.
- **Main flow:**
  1. Owner creates a project with the group's ID and a title; the system creates it in stage PLANNING with isShared false and returns 201 (US-05).
  2. Owner advances the project to WEEK_1; the system validates the order and returns 200 (US-06).
  3. Owner advances the project to WEEK_2; the system returns 200.
  4. Owner advances the project to COMPLETED; the system returns 200.
  5. Owner shares the completed project; the system publishes it, sets isShared to true and returns 200 (US-07).
  6. Any user can see the project in the public feed (`getSharedProjectsFeed`), without login.
- **Alternate/error flows:**
  - E1: Missing or invalid authentication → 401.
  - E2: Requester is not OWNER → 403.
  - E3: Unknown group (on create) or unknown project (on progress or share) → 404.
  - E4: Invalid body (e.g. missing title, or an unknown stage value) → 400 on `createProject` and `updateProjectProgress`.
  - E5: Stage skipped or moved backward → 409 on `updateProjectProgress`.
  - E6: Project is not COMPLETED → 409 on `shareProject`.
- **Postconditions:** The project is in its new stage; after step 5 it appears in the public feed.

### UC-06 Register and Sign In (US-08, US-09)

- **Primary actor:** Hobbyist
- **Preconditions:** None for registration; an account exists for login.
- **Main flow:**
  1. User opens the Register page and submits an email, a password and the password again.
  2. The web app checks the fields and sends the email and password.
  3. System validates the body and checks that the email is not registered.
  4. System stores the account with a hash of the password.
  5. System returns 201 with an access token and sets the refresh token cookie.
  6. User is signed in and continues to Create Profile (UC-01).
- **Alternate/error flows:**
  - A1: User already has an account → logs in on the Login page; the system returns 200 with an access token and sets the cookie.
  - A2: User was sent to Login by a screen that needs an account → returns to that screen after signing in.
  - A3: The access token has expired or the page was reloaded → the web app exchanges the refresh token for new tokens and the user stays signed in (200).
  - A4: User logs out → the system ends the session and returns 204.
  - E1: Invalid or incomplete body (e.g. invalid email or a password that is too short) → 400.
  - E2: Email is already registered → 409 (EMAIL_TAKEN).
  - E3: Unknown email or wrong password → 401 (BAD_CREDENTIALS), the same answer for both.
  - E4: Refresh token is missing, expired or was replaced 30 seconds ago or earlier → 401 (INVALID_REFRESH_TOKEN); the user has to log in again.
- **Postconditions:** The user has an account and a session; after A4 the session has ended.

### UC-07 Request to Join and Answer (US-10, US-11)

- **Primary actor:** Hobbyist
- **Secondary actor:** Project Owner (answers the request)
- **Preconditions:**
  - Both have a valid Bearer JWT.
  - The hobbyist has a profile and is not a member of the group.
  - The group has an open role.
- **Main flow:**
  1. Hobbyist opens the group, chooses an open role, writes an optional message and sends the request.
  2. System validates the request, stores it as PENDING and returns 201.
  3. Owner sees the number of pending requests in the top bar and opens the Requests page.
  4. System returns the pending requests for the owner's groups, each with the hobbyist's profile and message.
  5. Owner approves the request.
  6. System adds the hobbyist as MEMBER in that role, marks the request APPROVED, closes the requests that can no longer succeed (the same role, or the same hobbyist in this group), and returns 200.
  7. Hobbyist sees the number of unread answers in the top bar and reads the answer on the Requests page.
- **Alternate/error flows:**
  - A1: Owner denies the request → DENIED, 200; the role stays open and the hobbyist may ask again.
  - A2: Owner fills the role by user ID (UC-04) → a matching request of that hobbyist becomes APPROVED; other requests for the role become CLOSED.
  - E1: Missing or invalid authentication → 401.
  - E2: Invalid body, a message that is too long, or a role the group does not need → 400.
  - E3: Unknown group or request → 404.
  - E4: The hobbyist has no profile → 409 (PROFILE_REQUIRED); is already a member → 409 (ALREADY_MEMBER); the role is filled → 409 (ROLE_SLOT_FULL); the same request is still pending → 409 (REQUEST_PENDING).
  - E5: Someone other than the OWNER answers → 403.
  - E6: The request is no longer pending → 409 (REQUEST_ANSWERED).
- **Postconditions:** The request has a final status. After an approval the role is filled and the group contains the new MEMBER.

## 5. Data Requirements

Every entity below matches the component schemas in `api/openapi.yaml`.

| Entity (schema) | Fields and rules |
|---|---|
| TagCategory | `category` (string, required), `roles` (array of string, required). Returned by `getTags`. |
| RegisterRequest | `email` (string in email format, at most 254 characters, required), `password` (string, at least 8 characters and at most 72 bytes, required). |
| LoginRequest | `email` (string, required), `password` (string, required). |
| AuthResponse | `accessToken` (string), `tokenType` (string, `Bearer`), `userId` (UUID), `expiresAt` (date-time); all required. The refresh token is only in the cookie. |
| NewProfile | `displayName` (string, required), `primaryCategory` (string, required), `skillRole` (string, required), `bio` (string, optional), `mediaUrls` (array of string in URI format, optional). |
| ProfileResponse | NewProfile fields plus `id` (UUID, required) and `userId` (UUID, required). |
| NewGroupListing | `groupName` (string, required), `category` (string, required), `creatorSkillRole` (string, required), `neededRoles` (array of string, `minItems` 1, required), `description` (string, optional). |
| GroupMember | `userId` (UUID), `memberRole` (enum OWNER, MEMBER), `skillRole` (string); all required. `memberRole` is distinct from `skillRole`. |
| AddMemberRequest | `userId` (UUID, required), `skillRole` (string, required). |
| NewJoinRequest | `skillRole` (string, required), `message` (string, at most 500 characters, optional). |
| JoinRequest | `id` (UUID), `groupId` (UUID), `groupName` (string), `category` (string), `skillRole` (string), `status` (enum PENDING, APPROVED, DENIED, CLOSED), `createdAt` (date-time), `unread` (boolean) and `requester` (ProfileResponse) are required; `message` (string) and `answeredAt` (date-time) are optional. |
| JoinRequestSummary | `pendingReceived` (integer, required), `unreadAnswers` (integer, required). |
| GroupListingResponse | NewGroupListing fields plus `id` (UUID, required) and `members` (array of GroupMember, required). |
| NewProject | `groupId` (UUID, required), `title` (string, required), `description` (string, optional). |
| ProgressUpdateRequest | `progressStage` (enum PLANNING, WEEK_1, WEEK_2, COMPLETED, required). |
| ProjectResponse | NewProject fields plus `id` (UUID, required), `progressStage` (enum PLANNING, WEEK_1, WEEK_2, COMPLETED, required) and `isShared` (boolean, required). |
| Problem | `title` (string, required), `status` (integer, required), `code` (string, required), `detail` (string, optional). Sent as `application/problem+json`. |

**General field rules:** identifiers are UUIDs, media URLs use URI format, required fields are enforced by the schema, and `neededRoles` must contain at least one role.

## 6. Interface Requirements

Every endpoint is listed with its operationId and its representative success and error responses. The contract in `api/openapi.yaml` is authoritative. All paths are relative to the `/api/v1` base path. `getTags`, `listAvailableGroups`, `getSharedProjectsFeed` and the `/auth` operations are public; all other operations require a Bearer JWT.

| Path | OperationId | Method | Success | Errors |
|---|---|---|---|---|
| `/auth/register` | register | POST | 201 | 400, 409 |
| `/auth/login` | login | POST | 200 | 400, 401 |
| `/auth/refresh` | refreshSession | POST | 200 | 401 |
| `/auth/logout` | logout | POST | 204 | none |
| `/tags` | getTags | GET | 200 | 400 |
| `/profiles` | createProfile | POST | 201 | 400, 401 |
| `/groups` | listAvailableGroups | GET | 200 | 400 |
| `/groups` | createGroup | POST | 201 | 400, 401 |
| `/groups/{groupId}/members` | addGroupMember | POST | 200 | 400, 401, 403, 404, 409 |
| `/groups/{groupId}/join-requests` | requestToJoin | POST | 201 | 400, 401, 404, 409 |
| `/join-requests/received` | listReceivedJoinRequests | GET | 200 | 401 |
| `/join-requests/sent` | listSentJoinRequests | GET | 200 | 401 |
| `/join-requests/sent/read` | markJoinRequestAnswersRead | POST | 204 | 401 |
| `/join-requests/summary` | getJoinRequestSummary | GET | 200 | 401 |
| `/join-requests/{requestId}/approve` | approveJoinRequest | POST | 200 | 400, 401, 403, 404, 409 |
| `/join-requests/{requestId}/deny` | denyJoinRequest | POST | 200 | 400, 401, 403, 404, 409 |
| `/projects` | createProject | POST | 201 | 400, 401, 403, 404 |
| `/projects/{projectId}/progress` | updateProjectProgress | PATCH | 200 | 400, 401, 403, 404, 409 |
| `/projects/{projectId}/share` | shareProject | POST | 200 | 401, 403, 404, 409 |
| `/feed/projects` | getSharedProjectsFeed | GET | 200 | 400 |

**Representative responses**

- **Success (200 or 201):** the created or updated resource as a `ProfileResponse`, `GroupListingResponse` or `ProjectResponse`; `getTags` returns an array of `TagCategory`.
- **400:** a `Problem` with code `INVALID_INPUT`, e.g. detail "Required field skillRole is missing."
- **409 on `addGroupMember`:** a `Problem` with title "Role Vacancy Full" and code `ROLE_SLOT_FULL`, e.g. "The Drummer vacancy has already been filled."; for a duplicate member, title "Already a Member" and code `ALREADY_MEMBER`.
- **409 on `register`:** a `Problem` with title "Email Already Registered" and code `EMAIL_TAKEN`.
- **401 on `login` and `refreshSession`:** a `Problem` with code `BAD_CREDENTIALS` or `INVALID_REFRESH_TOKEN`.

## 7. Non-Functional Requirements

See `docs/07-nfr-quality-measures.md`.

## 8. Requirements Traceability Matrix

Each row traces a functional requirement to its user story, use case and API operation. Operation names come from `api/openapi.yaml`. The implementation status of US-01 to US-07 comes from the Sprint 3 MVP acceptance check ([`13-mvp-acceptance.md`](13-mvp-acceptance.md), final check on 2026-12-13): "Merged" means merged into `develop`; "Accepted" means every acceptance criterion passed on the running system.

| FR | User Story | Use Case | API Operation(s) | Implementation status |
|---|---|---|---|---|
| FR-1.1, FR-1.2 | US-01 | UC-01 | getTags, createProfile | Merged (#79, #86), accepted |
| FR-2.1 | US-02 | UC-02 | createGroup | Merged (#81), accepted |
| FR-2.2 | US-03 | UC-03 | listAvailableGroups | Merged (#83), accepted |
| FR-2.3 | US-04 | UC-04 | addGroupMember | Merged (#85), accepted |
| FR-3.1 | US-05 | UC-05 | createProject | Merged (#87), accepted |
| FR-3.2 | US-06 | UC-05 | updateProjectProgress | Merged (#88), accepted |
| FR-3.3 | US-07 | UC-05 | shareProject, getSharedProjectsFeed | Merged (#91), accepted |
| FR-1.3, FR-1.4, FR-1.5, FR-1.6 | US-08 | UC-06 | register, login, refreshSession, logout | Merged (#127), acceptance check pending |
| FR-1.7, FR-1.8, FR-1.9 | US-09 | UC-06 | register, login, refreshSession, logout | Final submission (#128), acceptance check pending |
| FR-2.4, FR-2.5 | US-10 | UC-07 | requestToJoin, listSentJoinRequests, markJoinRequestAnswersRead | In progress (#159) |
| FR-2.6, FR-2.7 | US-11 | UC-07 | listReceivedJoinRequests, approveJoinRequest, denyJoinRequest, addGroupMember | In progress (#159) |
| FR-2.8 | US-10, US-11 | UC-07 | getJoinRequestSummary, markJoinRequestAnswersRead | In progress (#159) |

## 9. UML Models

The use cases in §4 and the milestone rules in FR-3.2 and FR-3.3 are modelled in UML:

- Use-case diagram ([`diagrams/uml-use-case.md`](diagrams/uml-use-case.md), PNG [`diagrams/uml-use-case.png`](diagrams/uml-use-case.png)): the use cases are tagged with their user story and their UC-01 to UC-07 identifier.
- Project milestone state diagram ([`diagrams/uml-state.md`](diagrams/uml-state.md), PNG [`diagrams/uml-state.png`](diagrams/uml-state.png)): the states and 409 conflict transitions behind UC-05, FR-3.2 and FR-3.3.
- Sequence diagrams for login and token refresh ([`diagrams/uml-seq-login.md`](diagrams/uml-seq-login.md), [`diagrams/uml-seq-refresh.md`](diagrams/uml-seq-refresh.md)): the flows behind UC-06, FR-1.4 and FR-1.5.
