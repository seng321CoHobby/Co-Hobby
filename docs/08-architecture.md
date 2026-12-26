# Software Architecture Documentation

**Course:** SENG 321 Software Engineering
**Team:** 19
**Project:** Co-Hobby
**Sprint:** 2
**Status:** Final (released in `sprint-2`) — authored by @Bruhun (Issue #32); UML class and sequence diagrams by @bakicanerdogan (Issue #34)

> Document the architecture using C4 models and UML diagrams.
> Diagram sources live in this file and in `docs/diagrams/`; commit PNG exports alongside them
> so diagrams survive independently of any external tool or link.
> C4 Level 1 below is already drawn and must stay consistent with `docs/02-vision-and-boundary.md`.

## 1. Purpose and Scope

This document records the first-release architecture of Co-Hobby: the system context (C4 Level 1), the deployable containers (C4 Level 2), the UML models, and the design decisions that shape them. It sits between the requirements and the implementation:

- **What the system must do** comes from the SRS (`docs/06-srs.md`) and the API contract (`api/openapi.yaml`).
- **How well it must do it** comes from the NFR catalogue (`docs/07-nfr-quality-measures.md`). Every design decision in §4 names the NFRs that drove it.
- **How it is built** is described here, and Sprint 3 implementation follows it.

The scope is the first release only (US-01 through US-07). Deferred features (chat, payments, notifications, swipe matching, raw media hosting, administration) do not appear in any diagram.

## 2. Architecture Overview

Co-Hobby is a **layered monolith**: one Spring Boot REST API that holds all domain logic, a browser-based web frontend that calls it over HTTPS/JSON, and a single relational database. The API implements exactly the operations in `api/openapi.yaml`. It validates Bearer JWTs issued by an **external identity provider**; during development, a documented local JWT stub keeps the same boundary. Portfolio media stays on **external media hosts**: the platform stores and returns URLs only, never the files. There is no chat, payment, notification, or administration component in the first release.

## 3. C4 Model

### 3.1 Level 1 — System Context (Issue #32) ✅

> The Co-Hobby Platform as a single system, its users, and its external systems.
> Person/System/External-System mapping follows the C4 model.
> Consistent with `docs/02-vision-and-boundary.md`: no new actors or systems were added.

```mermaid
---
title: System Context diagram for Co-Hobby Platform (C4 Level 1)
---
flowchart TB
    hobbyist["<b>Solo Hobbyist</b><br/>[Person]<br/>Finds groups by hobby category and<br/>open skill role; keeps a hobbyist profile"]
    owner["<b>Project Owner</b><br/>[Person]<br/>Creates groups, assigns members to<br/>open roles, tracks project milestones"]
    system["<b>Co-Hobby Platform</b><br/>[Software System]<br/>Hobby profiles, group discovery,<br/>sequential milestones, completed-project sharing"]
    auth["<b>Identity Provider</b><br/>[External System]<br/>External OAuth provider; a local JWT stub<br/>keeps the same boundary during development"]
    media["<b>External Media Host</b><br/>[External System]<br/>Hosts portfolio media;<br/>the platform stores URLs only"]

    hobbyist -- "Creates profile, searches groups,<br/>browses feed<br/>[HTTPS / JSON]" --> system
    owner -- "Creates groups, assigns members,<br/>manages projects<br/>[HTTPS / JSON]" --> system
    system -- "Verifies Bearer JWT<br/>[HTTPS]" --> auth
    auth -- "Returns validated identity claims<br/>[HTTPS]" --> system
    hobbyist -- "Uploads portfolio media<br/>[HTTPS]" --> media
    system -. "References media by stored URL<br/>(no runtime call)" .-> media

    classDef person fill:#08427b,stroke:#052e56,color:#ffffff
    classDef sys fill:#1168bd,stroke:#0b4884,color:#ffffff
    classDef ext fill:#999999,stroke:#6b6b6b,color:#ffffff
    class hobbyist,owner person
    class system sys
    class auth,media ext
```

**Relationship notes (read with the diagram):**

- The media host has **no runtime integration** with Co-Hobby: the platform only stores user-provided URLs in profiles; nothing flows from the host into the system. The arrow direction here deliberately corrects the Sprint 1 sketch, which drew this relationship as `Media → System`.
- **Platform Administrators are omitted on purpose** — the first release has no moderation or administration features (deferred in `docs/01-project-proposal.md`).
- Local development uses HTTP; deployed environments require HTTPS (`docs/02-vision-and-boundary.md`).

**Notation:** the diagrams use C4 colour conventions drawn as Mermaid flowcharts, which render more legibly on GitHub than Mermaid's experimental `C4Context` syntax. Dark blue = people (actors), blue = Co-Hobby itself (Level 1) or its containers (Level 2), grey = external systems. Solid arrows show the direction a request flows; the dotted arrow is a stored URL reference with no runtime call.

> If the Mermaid block does not render in your viewer, use the standalone Mermaid source in
> [`docs/diagrams/c4-context.md`](diagrams/c4-context.md) or the PNG export
> [`docs/diagrams/c4-context.png`](diagrams/c4-context.png).

### 3.2 Level 2 — Containers (Issue #32)

> Zooms into the Co-Hobby Platform box from Level 1. People and external systems are the same
> as Level 1; nothing new was added. Source: [`docs/diagrams/c4-containers.md`](diagrams/c4-containers.md);
> PNG export: [`docs/diagrams/c4-containers.png`](diagrams/c4-containers.png).

```mermaid
---
title: Container diagram for Co-Hobby Platform (C4 Level 2)
---
flowchart TB
    hobbyist["<b>Solo Hobbyist</b><br/>[Person]<br/>Creates a profile, searches groups,<br/>browses the feed"]
    owner["<b>Project Owner</b><br/>[Person]<br/>Creates groups, assigns members,<br/>manages project milestones"]

    subgraph cohobby["Co-Hobby Platform [Software System]"]
        web["<b>Web Frontend</b><br/>[Container: single-page web app]<br/>Profile, group search, group detail,<br/>milestone board, and public feed screens"]
        api["<b>REST API</b><br/>[Container: Java, Spring Boot]<br/>Implements api/openapi.yaml under /api/v1;<br/>validates JWTs, enforces OWNER rules<br/>and sequential stages"]
        db[("<b>Database</b><br/>[Container: PostgreSQL]<br/>Tags, profiles, groups, members,<br/>projects, media URLs")]
    end

    auth["<b>Identity Provider</b><br/>[External System]<br/>External OAuth provider;<br/>local JWT stub in development"]
    media["<b>External Media Host</b><br/>[External System]<br/>Hosts portfolio media;<br/>platform stores URLs only"]

    hobbyist -- "Uses<br/>[HTTPS]" --> web
    owner -- "Uses<br/>[HTTPS]" --> web
    web -- "Signs in, obtains Bearer JWT<br/>[HTTPS / OAuth]" --> auth
    web -- "Calls API operations<br/>[HTTPS / JSON + Bearer JWT]" --> api
    api -- "Verifies JWT signature and claims<br/>[HTTPS]" --> auth
    api -- "Reads and writes<br/>[JDBC / SQL]" --> db
    web -. "Displays media from stored URLs<br/>[HTTPS]" .-> media

    classDef person fill:#08427b,stroke:#052e56,color:#ffffff
    classDef container fill:#438dd5,stroke:#2e6295,color:#ffffff
    classDef ext fill:#999999,stroke:#6b6b6b,color:#ffffff
    class hobbyist,owner person
    class web,api,db container
    class auth,media ext
    style cohobby fill:#ffffff,stroke:#444444,stroke-dasharray:5 5,color:#000000
```

**Container responsibilities:**

| Container | Technology | Responsibilities | Contract / Interface |
|---|---|---|---|
| Web Frontend | Single-page web app: React + Vite, TypeScript (DD-05) | Renders the first-release screens from `docs/09-ui-ux.md`; attaches the Bearer JWT to write requests; shows `application/problem+json` errors to the user | Consumes `api/openapi.yaml` |
| REST API | Java, Spring Boot | All domain rules: profile validation, OWNER-only mutations (403), vacancy and duplicate checks (409), sequential stages and share-only-when-`COMPLETED` (409) | Implements `api/openapi.yaml` (`/api/v1`) |
| Database | Relational (PostgreSQL) | Persists tags, profiles, groups, members, projects, and media URLs; enforces uniqueness and foreign keys | JDBC, accessed only by the REST API |

**Relationship notes:**

- Only the REST API touches the database; the frontend never accesses data directly.
- Public operations (`getTags`, `listAvailableGroups`, `getSharedProjectsFeed`) are called without a token; all write operations carry the Bearer JWT (`docs/02-vision-and-boundary.md`).
- The media host is still **not called by the API**. Media URLs pass through the API as plain data, and the browser loads them directly. This matches the Level 1 note.
- Local development uses HTTP; deployed environments use HTTPS on every link.

### 3.3 Level 3 — Components

Intentionally omitted. Issue #32 asks for Level 3 only if the assessment rubric requires it, and the Sprint 2 assignment text lists "C4 models" without naming Level 3. The internal layering of the REST API is described in DD-01 and in the UML class diagram (`docs/diagrams/uml-class.md`).

## 4. Design Decisions

> Each decision lists its context, the decision, the rationale, the consequences, and the NFRs
> (from `docs/07-nfr-quality-measures.md`) that drove it.

### DD-01 Layered Monolith

- **Context:** A six-person student team, a small domain (tags, profiles, groups, members, projects), and a class-scale user base.
- **Decision:** Build one deployable Spring Boot service with three layers: controllers (HTTP and validation), services (domain rules), and repositories (persistence). Layers call only the layer directly below them.
- **Rationale:** The layered architecture pattern from the course architecture slides gives a clean separation of concerns and lets each layer be tested on its own. A single deployable avoids the network, deployment, and consistency cost of microservices that the scope does not need.
- **Consequences:** Simple build, deploy, and debugging for the first release. Horizontal scaling is limited to running more copies of the same service, which is enough for class-scale load. Domain rules live only in the service layer, so a rule change touches one place.
- **NFRs:** NFR-M-02 (testable, reviewable codebase), NFR-P-01 (latency is verified against one service, not a chain of services).

### DD-02 OpenAPI-First Contract

- **Context:** Frontend and backend will be built in parallel by different team members in Sprint 3.
- **Decision:** `api/openapi.yaml` is the single source of truth for every endpoint, schema, and status code. Code follows the contract; a contract change goes through a reviewed PR before the code that depends on it.
- **Rationale:** Both containers can be built and tested against the same contract at the same time. The existing Redocly lint workflow already checks the contract on every PR that changes it.
- **Consequences:** Schema changes need a PR review, which slows ad-hoc changes but keeps the frontend, backend, SRS, and tests in sync. Integration tests can assert the documented status codes (400, 401, 403, 404, 409) directly.
- **NFRs:** NFR-M-01 (contract lint passes on every PR), NFR-S-03 (media URI validation defined in the schema).

### DD-03 Authentication (Own Accounts, JWT and Refresh Tokens)

> Changed for the final release (Issue #109). Until Sprint 3 the API only validated tokens: an external identity provider was planned and a local JWT stub issued test tokens.

- **Context:** The final release needs real accounts. No external provider was ever connected, so the only way to sign in was the stub, which asks for no password.
- **Decision:** The REST API registers users and issues its own tokens (`/auth/register`, `/auth/login`, `/auth/refresh`, `/auth/logout`). Passwords are stored as BCrypt hashes. The access token is a JWT (HS256) that lasts 15 minutes. The refresh token is a random value that lasts 7 days, is stored as a SHA-256 hash, and is sent as an `httpOnly`, `Secure`, `SameSite=Strict` cookie. Each refresh replaces the refresh token; using an old one again revokes every token of that sign-in. The exception is a token replaced less than 30 seconds ago in a session that is still active: a page reload can lose the answer, so the API revokes the lost token and issues another one. A family therefore never has more than one working token, and a copied token is still detected when the other copy is used after that time. Authorization (OWNER vs MEMBER) is still checked in the service layer against the group's member list.
- **Rationale:** One deployable (DD-01) and one database are enough, with no extra service to host or pay for. An access token cannot be revoked, so it is short-lived; the refresh token can be, so it may last longer. JavaScript cannot read the cookie, so a script injected into the page cannot steal the refresh token.
- **Consequences:** The team is responsible for password storage and the signing key (`COHOBBY_JWT_SECRET`). The web app and the API must be served from the same site, or browsers do not send the cookie. After a logout, an access token still works until it expires. The stub remains as the demo sign-in, only in the `demo` and `test` profiles, off by default, and it refuses registered accounts.
- **NFRs:** NFR-S-01 (all writes require a valid JWT, 401), NFR-S-02 (OWNER-restricted mutations return 403), NFR-S-04 (no secrets in the repository).

### DD-04 Relational Data Storage

- **Context:** The domain is structured and strongly related: members belong to groups, projects belong to groups, and stages follow a fixed order.
- **Decision:** Use a relational database (PostgreSQL) accessed only by the REST API, with uniqueness and foreign-key constraints matching the domain rules.
- **Rationale:** Constraints such as one member per role slot and one membership per user per group can be enforced by the database as well as by the service layer. ACID transactions stop two concurrent requests from filling the same vacancy or advancing the same project twice.
- **Consequences:** The schema needs versioned migrations from Sprint 3 onward. Concurrency conflicts surface as `409 Conflict` responses rather than inconsistent data.
- **NFRs:** NFR-R-01 (domain rules never allow invalid state; all 409 paths hold).

### DD-05 Web Frontend Framework (Sprint 3, Issue #62)

- **Context:** §3.2 left the frontend framework open until Sprint 3. The eight prototype screens in `docs/09-ui-ux.md` have to become one single-page app that several story owners extend in parallel, with its own lint and test steps for the Sprint 3 CI pipeline.
- **Decision:** React with TypeScript, built and served with Vite, in `frontend/`. React Router maps one route to each prototype screen. Vitest and React Testing Library run the component tests, and ESLint lints the code. Styles are plain CSS ported from `docs/figma/src/styles.css`, with no UI kit or CSS framework.
- **Rationale:** One page component per screen keeps story work separate. TypeScript types can mirror the schemas in `api/openapi.yaml` (DD-02). The Vite dev server forwards `/api` to the REST API on port 8080, so local development needs no CORS setup, and Vitest reuses the same Vite configuration. Keeping the prototype class names lets each screen start from its prototype HTML.
- **Consequences:** CI needs Node.js 22.22+ or 24.15+ next to Java. TypeScript stays on 6.0 until typescript-eslint supports version 7. Screens call the API only through `frontend/src/api/`, which attaches the Bearer token to write requests and turns `application/problem+json` into a typed error. The dev sign-in helper uses the local JWT stub (DD-03); production builds leave it out unless they are built with `VITE_DEV_SIGN_IN=true`.
- **NFRs:** NFR-M-02 (ESLint and component tests for the frontend), NFR-A-01 and NFR-A-02 (semantic HTML, labelled controls, visible keyboard focus), NFR-P-02 (minified production build from Vite).

## 5. UML Diagrams

- Domain class diagram (Issue #34, @bakicanerdogan): [`uml-class.md`](diagrams/uml-class.md) / [`uml-class.png`](diagrams/uml-class.png)
- Sequence diagram, `addGroupMember` (Issue #34, @bakicanerdogan): [`uml-seq-add-member.md`](diagrams/uml-seq-add-member.md) / [`uml-seq-add-member.png`](diagrams/uml-seq-add-member.png)
- Sequence diagram, `updateProjectProgress` (Issue #34, @bakicanerdogan): [`uml-seq-progress.md`](diagrams/uml-seq-progress.md) / [`uml-seq-progress.png`](diagrams/uml-seq-progress.png)

> Diagrams are committed as Mermaid sources and PNG exports and are cross-referenced from
> `docs/06-srs.md` use cases.

### 5.1 Use-Case and Milestone State Diagrams (Issue #33)

- Use-case diagram: [`uml-use-case.md`](diagrams/uml-use-case.md) / [`uml-use-case.png`](diagrams/uml-use-case.png). Actors Hobbyist, Project Owner (generalization of Hobbyist) and External Identity Provider; nine use cases tagged with US-01 to US-07 and SRS UC-01 to UC-05; every authenticated use case includes *Authenticate*.
- Milestone state diagram: [`uml-state.md`](diagrams/uml-state.md) / [`uml-state.png`](diagrams/uml-state.png). PLANNING → WEEK_1 → WEEK_2 → COMPLETED, with 409 self-transitions for skipped or backward stages and for sharing before COMPLETED; sharing is a substate of COMPLETED.

## 6. Consistency with Sprint 1 Boundary

- C4 Level 1 must not add actors, external systems, or responsibilities missing from `docs/02-vision-and-boundary.md`.
- The API still follows `api/openapi.yaml`; if a requirement forces a contract change, update
  the contract in the same PR.
- Deferred items stay out: chat, payments, notifications, swipe matching, raw media hosting,
  administration panels, identity-provider implementation.
