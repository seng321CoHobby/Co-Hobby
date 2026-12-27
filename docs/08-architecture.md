# Software Architecture Documentation

**Course:** SENG 321 Software Engineering
**Team:** 19
**Project:** Collabio (formerly Co-Hobby)
**Phase:** Final Submission (first released in `sprint-2`)
**Status:** Updated to the final build (Issue #117) — authored by @Bruhun; UML class and sequence diagrams for Sprint 2 by @bakicanerdogan (Issue #34)

> The architecture in C4 models, UML diagrams and design decisions.
> Diagram sources live in this file and in `docs/diagrams/`, each with a PNG export, so the
> diagrams do not depend on any external tool or link.
> The product was renamed to Collabio for the final release. The repository, the Java package
> `com.cohobby`, the `COHOBBY_*` settings, and the API and database on Render keep the old name.

## 1. Purpose and Scope

This document records the architecture of Collabio as delivered in the final release: the system context (C4 Level 1), the containers (C4 Level 2), how they are deployed and checked, the UML models, and the design decisions behind them. It sits between the requirements and the implementation:

- **What the system must do** comes from the SRS (`docs/06-srs.md`) and the API contract (`api/openapi.yaml`).
- **How well it must do it** comes from the NFR catalogue (`docs/07-nfr-quality-measures.md`). Every design decision in §4 names the NFRs that drove it.
- **How it is built** is described here and matches the code in `backend/` and `frontend/`.

The scope is US-01 to US-07 plus accounts and sign-in (US-08, US-09) and join requests (US-10, US-11). Deferred features (chat, payments, notifications, swipe matching, raw media hosting, administration, sign-in through external providers) do not appear in any diagram.

## 2. Architecture Overview

Collabio is a **layered monolith**: one Spring Boot REST API that holds all domain logic, a browser-based web frontend that calls it over HTTPS/JSON, and a single PostgreSQL database. The API implements the operations in `api/openapi.yaml`. It **registers users and issues its own tokens**: a short-lived JWT access token and a rotating refresh token in an `httpOnly` cookie (DD-03). Portfolio media stays on **external media hosts**: the platform stores URLs only, never the files.

The whole system starts with one `docker compose up --build`, and the live demo runs on Render (§3.4). Every pull request goes through the CI pipeline (§3.5).

## 3. C4 Model

### 3.1 Level 1 — System Context

> The Collabio Platform as a single system, its users, and its external systems.
> Consistent with `docs/02-vision-and-boundary.md`.

```mermaid
---
title: System Context diagram for the Collabio Platform (C4 Level 1)
config:
  flowchart:
    wrappingWidth: 340
---
flowchart TB
    hobbyist["<b>Solo Hobbyist</b><br/>[Person]<br/>Registers, keeps a profile, finds groups<br/>by hobby category and open skill role"]
    owner["<b>Project Owner</b><br/>[Person]<br/>A hobbyist who created a group:<br/>assigns members to open roles,<br/>tracks project milestones"]
    system["<b>Collabio Platform</b><br/>[Software System]<br/>Accounts and sign-in, hobby profiles,<br/>group discovery, sequential milestones,<br/>completed-project sharing"]
    media["<b>External Media Host</b><br/>[External System]<br/>Hosts portfolio media;<br/>the platform stores URLs only"]

    hobbyist -- "Registers, logs in,<br/>creates profile, searches<br/>groups, browses feed<br/>[HTTPS]" --> system
    owner -- "Creates groups, assigns<br/>members, manages and<br/>shares projects<br/>[HTTPS]" --> system
    hobbyist -- "Uploads portfolio media<br/>[HTTPS]" --> media
    system -. "References media<br/>by stored URL<br/>(no runtime call)" .-> media

    classDef person fill:#08427b,stroke:#052e56,color:#ffffff
    classDef sys fill:#1168bd,stroke:#0b4884,color:#ffffff
    classDef ext fill:#999999,stroke:#6b6b6b,color:#ffffff
    class hobbyist,owner person
    class system sys
    class media ext
```

**Relationship notes (read with the diagram):**

- **There is no identity provider.** Until Sprint 3 the diagram showed an external one, because the API was planned to validate tokens issued elsewhere. Accounts and tokens are now inside the system (DD-03).
- The media host has **no runtime integration** with Collabio: the platform only stores the URLs that users enter in their profiles, and nothing flows from the host into the system.
- **Platform administrators are omitted on purpose**: the release has no moderation or administration features (deferred in `docs/01-project-proposal.md`).
- Local development and the local Docker stack use HTTP; deployed environments require HTTPS (`docs/02-vision-and-boundary.md`).

**Notation:** the diagrams use C4 colour conventions drawn as Mermaid flowcharts, which render more legibly on GitHub than Mermaid's experimental `C4Context` syntax. Dark blue = people (actors), blue = Collabio itself (Level 1) or its containers (Level 2), grey = external systems. Solid arrows show the direction a request flows; the dotted arrow is a stored URL reference with no runtime call.

> If the Mermaid block does not render in your viewer, use the standalone Mermaid source in
> [`docs/diagrams/c4-context.md`](diagrams/c4-context.md) or the PNG export
> [`docs/diagrams/c4-context.png`](diagrams/c4-context.png).

### 3.2 Level 2 — Containers

> Zooms into the Collabio Platform box from Level 1. People and external systems are the same
> as Level 1. Source: [`docs/diagrams/c4-containers.md`](diagrams/c4-containers.md);
> PNG export: [`docs/diagrams/c4-containers.png`](diagrams/c4-containers.png).

```mermaid
---
title: Container diagram for the Collabio Platform (C4 Level 2)
config:
  flowchart:
    wrappingWidth: 340
---
flowchart TB
    hobbyist["<b>Solo Hobbyist</b><br/>[Person]<br/>Registers, creates a profile,<br/>searches groups, browses the feed"]
    owner["<b>Project Owner</b><br/>[Person]<br/>Creates groups, assigns members,<br/>manages project milestones"]

    subgraph collabio["Collabio Platform [Software System]"]
        web["<b>Web Frontend</b><br/>[Container: React, TypeScript, Vite]<br/>Single-page app: login, register, profile, group,<br/>milestone and feed screens;<br/>keeps the access token in memory only"]
        api["<b>REST API</b><br/>[Container: Java 21, Spring Boot]<br/>Implements api/openapi.yaml under /api/v1;<br/>registers users, issues and verifies tokens,<br/>enforces OWNER rules and sequential stages"]
        db[("<b>Database</b><br/>[Container: PostgreSQL 16]<br/>Accounts, refresh token hashes, tags, profiles,<br/>media URLs, groups, members,<br/>join requests, projects;<br/>schema versioned with Flyway")]
    end

    media["<b>External Media Host</b><br/>[External System]<br/>Hosts portfolio media;<br/>the platform stores URLs only"]

    hobbyist -- "Uses<br/>[HTTPS]" --> web
    owner -- "Uses<br/>[HTTPS]" --> web
    web -- "Registers, logs in,<br/>refreshes, logs out<br/>[HTTPS / JSON +<br/>httpOnly refresh cookie]" --> api
    web -- "Calls the other operations<br/>[HTTPS / JSON, Bearer JWT<br/>except on public reads]" --> api
    api -- "Reads and writes,<br/>migrates the schema<br/>[JDBC / SQL]" --> db
    hobbyist -- "Uploads portfolio media<br/>[HTTPS]" --> media
    api -. "References media<br/>by stored URL<br/>(no runtime call)" .-> media

    classDef person fill:#08427b,stroke:#052e56,color:#ffffff
    classDef container fill:#438dd5,stroke:#2e6295,color:#ffffff
    classDef ext fill:#999999,stroke:#6b6b6b,color:#ffffff
    class hobbyist,owner person
    class web,api,db container
    class media ext
    style collabio fill:#ffffff,stroke:#444444,stroke-dasharray:5 5,color:#000000
```

**Container responsibilities:**

| Container | Technology | Responsibilities | Contract / Interface |
|---|---|---|---|
| Web Frontend | Single-page web app: React, TypeScript, Vite (DD-05) | Renders the eight screens from `docs/09-ui-ux.md` plus Login, Register and Requests; sends signed-out users to Login before a screen that writes data; attaches the Bearer JWT to write requests and to reads of the user's own data; renews the session when the access token has expired; shows `application/problem+json` errors to the user | Consumes `api/openapi.yaml` |
| REST API | Java 21, Spring Boot 3.5 | Accounts and tokens (DD-03), and all domain rules: profile validation, OWNER-only mutations (403), vacancy and duplicate checks (409), sequential stages and share-only-when-`COMPLETED` (409); runs the Flyway migrations when it starts | Implements `api/openapi.yaml` (`/api/v1`) |
| Database | PostgreSQL 16 | Persists accounts, refresh token hashes, tags, profiles, media URLs, groups, role slots, members, join requests and projects; enforces uniqueness and foreign keys | JDBC, accessed only by the REST API |

**Relationship notes:**

- Only the REST API touches the database; the frontend never accesses data directly.
- `getTags`, `listAvailableGroups`, `getSharedProjectsFeed` and the four `/auth` operations need no access token; every other operation carries the Bearer JWT. The API verifies it with its own key, without a call to another system.
- The browser reaches the web app and the API on **one origin**. The refresh cookie is `SameSite=Strict`, so this is required (§3.4).
- **Media hosts are never called**, neither by the API nor by the web app: profile URLs are stored and returned as plain data.

### 3.3 Level 3 — Components

Intentionally omitted: Levels 1 and 2 with the UML models cover the system at this size. The internal layering of the REST API is described in DD-01, and its entities are drawn in the entity class diagram ([`uml-class-entities.md`](diagrams/uml-class-entities.md)).

### 3.4 Deployment

> The same three containers in both places they run; on Render the web app has two addresses. Source:
> [`docs/diagrams/c4-deployment.md`](diagrams/c4-deployment.md); PNG export:
> [`docs/diagrams/c4-deployment.png`](diagrams/c4-deployment.png).

```mermaid
---
title: Deployment diagram for the Collabio Platform
config:
  flowchart:
    wrappingWidth: 340
---
flowchart TB
    subgraph live["Live demo: Render, free plan (render.yaml)"]
        direction TB
        rbrowser["<b>Browser</b><br/>[any device]"]
        rweb["<b>collabio-hobby</b> and <b>cohobby-web</b><br/>[two Render static sites, same build]<br/>Each serves the built web app"]
        rapi["<b>cohobby-api</b><br/>[Render web service, Docker]<br/>Spring Boot API, demo profile"]
        rdb[("<b>cohobby-db</b><br/>[Render PostgreSQL 16]")]
        rbrowser -- "Web app and /api/*<br/>[HTTPS, one origin]" --> rweb
        rweb -- "Rewrites /api/*<br/>[HTTPS]" --> rapi
        rapi -- "[JDBC]" --> rdb
    end

    subgraph local["One machine: docker compose up --build (docker-compose.yml)"]
        direction TB
        lbrowser["<b>Browser</b><br/>[localhost:3000]"]
        lweb["<b>web</b><br/>[nginx container, port 3000 to 80]<br/>Serves the built web app"]
        lapi["<b>api</b><br/>[Java 21 container, port 8080]<br/>Spring Boot API, demo profile"]
        ldb[("<b>db</b><br/>[postgres:16-alpine container]<br/>Volume cohobby-pgdata")]
        lbrowser -- "Web app and /api/*<br/>[HTTP, one origin]" --> lweb
        lweb -- "Proxies /api/*<br/>[HTTP]" --> lapi
        lapi -- "[JDBC]" --> ldb
    end

    classDef client fill:#ffffff,stroke:#444444,color:#000000
    classDef container fill:#438dd5,stroke:#2e6295,color:#ffffff
    class rbrowser,lbrowser client
    class rweb,rapi,rdb,lweb,lapi,ldb container
    style live fill:#ffffff,stroke:#444444,stroke-dasharray:5 5,color:#000000
    style local fill:#ffffff,stroke:#444444,stroke-dasharray:5 5,color:#000000
```

| | Docker Compose (`docker-compose.yml`) | Render (`render.yaml`) |
|---|---|---|
| Used for | Running everything on one machine, the backup for the demo, the CI jobs `docker` and `e2e` | The live demo at <https://collabio-hobby.onrender.com>; the earlier address <https://cohobby-web.onrender.com> still works |
| Web app | nginx image built from `frontend/Dockerfile` | Two static sites built with `npm run build`: `collabio-hobby` and `cohobby-web` |
| API | Image built from `backend/Dockerfile` | The same Dockerfile |
| Database | `postgres:16-alpine` with a named volume | Managed PostgreSQL 16 |
| `/api/*` on the web app's address | Forwarded by nginx (`frontend/nginx.conf`) | Forwarded by a rewrite rule on each site |
| Transport | HTTP, `COHOBBY_COOKIE_SECURE=false` | HTTPS, `COHOBBY_COOKIE_SECURE=true` |
| JWT signing key | Default for local use, can be changed in `.env` | Generated by Render, not in the repository |

- **Why `/api/*` is forwarded:** `onrender.com` is a public suffix, so the web app and the API on their own addresses would be two different sites and the browser would never send the `SameSite=Strict` cookie. Forwarding makes them one origin in both environments.
- **Two web addresses on Render:** an `onrender.com` address cannot be renamed, so `collabio-hobby` was added with the new product name and `cohobby-web` keeps the older links working. Both use the same API and database, and both are listed in `COHOBBY_CORS_ALLOWED_ORIGINS`. The refresh cookie belongs to one address, so a user signs in on each address separately.
- **Start order:** in Compose, the API waits until the database is healthy, and the web app waits until the API is healthy. The health check of the API reads `/tags`, so it also checks the database.
- **Known limits of the free plan:** the API sleeps after about 15 minutes without traffic, and the free database expires about 30 days after it is created (`README.md`, "Live demo").

### 3.5 Continuous Integration

GitHub Actions runs `ci.yml` on every pull request to `develop` and `main` and every push to them. `validate-openapi.yml` runs on pull requests that change the contract.

| Check | What it does | Required by the branch ruleset |
|---|---|---|
| `backend` | `./mvnw verify`: unit tests, integration tests against a real PostgreSQL (Testcontainers), and at least 50% line coverage (JaCoCo) | Yes |
| `frontend` | ESLint, component tests with coverage, production build | Yes |
| `docker` | Starts the Compose stack from a fresh checkout and runs `scripts/compose-smoke.sh` | No |
| `e2e` | Playwright tests in a real browser against the Compose stack | No |
| `sonar` | SonarQube Cloud analysis with the coverage of `backend` and `frontend`; fails when the quality gate fails. It does not run on pushes to `main` | No |
| `lint` | Redocly lint of `api/openapi.yaml`, only when that file changes | No |

The checks that are not required do not block the merge button. The team rule is that they must pass as well (`docs/04-git-flow-policy.md`).

## 4. Design Decisions

> Each decision lists its context, the decision, the rationale, the alternatives considered, the
> consequences, and the NFRs (from `docs/07-nfr-quality-measures.md`) that drove it.

| Decision | Chosen | Instead of | Main reason |
|---|---|---|---|
| DD-01 | Layered monolith | Microservices | Small team and domain; one service to build, test and deploy |
| DD-02 | OpenAPI contract first | Contract generated from the code | Frontend and backend were built in parallel |
| DD-03 | Own accounts, 15-minute JWT, rotating refresh token | External identity provider, server-side sessions, one long-lived token | No extra service, and a stolen token has little use |
| DD-04 | PostgreSQL with Flyway | Document database, schema generated by Hibernate | The database enforces the domain rules, and every schema change is versioned |
| DD-05 | React single-page app | Pages rendered by the server | The frontend uses only the API contract |
| DD-06 | Docker Compose | Manual setup, Kubernetes | One command on any machine with Docker |
| DD-07 | Automatic quality gates in CI | Review by people only | Every change gets the same checks |
| DD-08 | New requests are counted when a page opens | WebSocket, server-sent events, polling, email | The owner answers within hours or days, so seconds do not matter |

### DD-01 Layered Monolith

- **Context:** A six-person student team, a small domain (tags, profiles, groups, members, projects), and a class-scale user base.
- **Decision:** Build one deployable Spring Boot service with three layers: controllers (HTTP and validation), services (domain rules), and repositories (persistence), in the packages `controller`, `service` and `repository` of `com.cohobby`. Layers call only the layer directly below them.
- **Rationale:** The layered architecture pattern from the course architecture slides gives a clean separation of concerns and lets each layer be tested on its own. A single deployable avoids the network, deployment, and consistency cost of microservices that the scope does not need.
- **Alternatives considered:** *Microservices* (for example accounts, groups and projects): each group operation would need calls between services, and rules such as "only the OWNER may start a project" would cross a service border instead of being checked in one transaction.
- **Consequences:** Simple build, deploy, and debugging for the first release. Horizontal scaling is limited to running more copies of the same service, which is enough for class-scale load. Domain rules live only in the service layer, so a rule change touches one place.
- **NFRs:** NFR-M-02 (testable, reviewable codebase), NFR-P-01 (latency is verified against one service, not a chain of services).

### DD-02 OpenAPI-First Contract

- **Context:** Frontend and backend were built in parallel by different team members.
- **Decision:** `api/openapi.yaml` is the single source of truth for every endpoint, schema, and status code. Code follows the contract; a contract change goes through a reviewed PR before the code that depends on it.
- **Rationale:** Both containers can be built and tested against the same contract at the same time. The existing Redocly lint workflow already checks the contract on every PR that changes it.
- **Alternatives considered:** *Code first* (contract generated from the controllers): the frontend could only start after the backend endpoint exists, and an accidental change in the code would silently become the contract.
- **Consequences:** Schema changes need a PR review, which slows ad-hoc changes but keeps the frontend, backend, SRS, and tests in sync. The backend tests read the operations from the contract, so a new secured operation gets its 401 check automatically.
- **NFRs:** NFR-M-01 (contract lint passes on every PR), NFR-S-03 (media URI validation defined in the schema).

### DD-03 Authentication (Own Accounts, JWT and Refresh Tokens)

> Changed for the final release (Issue #109). Until Sprint 3 the API only validated tokens: an external identity provider was planned and a local JWT stub issued test tokens.

- **Context:** The final release needs real accounts. No external provider was ever connected, so the only way to sign in was the stub, which asks for no password.
- **Decision:** The REST API registers users and issues its own tokens (`/auth/register`, `/auth/login`, `/auth/refresh`, `/auth/logout`). Passwords are stored as BCrypt hashes. The access token is a JWT (HS256) that lasts 15 minutes. The refresh token is a random value that lasts 7 days, is stored as a SHA-256 hash, and is sent as an `httpOnly`, `Secure`, `SameSite=Strict` cookie. Each refresh replaces the refresh token; using an old one again revokes every token of that sign-in. The exception is a token replaced less than 30 seconds ago in a session that is still active: a page reload can lose the answer, so the API revokes the lost token and issues another one. A family therefore never has more than one working token, and a copied token is still detected when the other copy is used after that time. Authorization (OWNER vs MEMBER) is still checked in the service layer against the group's member list.
- **Rationale:** One deployable (DD-01) and one database are enough, with no extra service to host or pay for. An access token cannot be revoked, so it is short-lived; the refresh token can be, so it may last longer. JavaScript cannot read the cookie, so a script injected into the page cannot steal the refresh token.
- **Alternatives considered:**
  - *External identity provider* (the plan until Sprint 3): no password storage for us, but a second system to configure, and login would depend on it.
  - *Server-side sessions:* easy to revoke, but every request needs a session lookup, and the contract already used Bearer JWTs.
  - *One long-lived access token:* simpler, but a stolen token would work until it expires and could not be revoked.
  - *Refresh token in `localStorage`:* no cookie or same-origin setup, but any script on the page could read it.
  - *Asymmetric signing (RS256):* useful when other services verify the tokens. Here the API is the only issuer and the only reader, so one shared key is enough.
- **Consequences:** The team is responsible for password storage and the signing key (`COHOBBY_JWT_SECRET`). The web app and the API must be served from the same site, or browsers do not send the cookie. After a logout, an access token still works until it expires. The stub remains as the demo sign-in, only in the `demo` and `test` profiles, off by default, and it refuses registered accounts.
- **NFRs:** NFR-S-01 (all writes require a valid JWT, 401), NFR-S-02 (OWNER-restricted mutations return 403), NFR-S-04 (no secrets in the repository).

### DD-04 Relational Data Storage

- **Context:** The domain is structured and strongly related: members belong to groups, projects belong to groups, and stages follow a fixed order.
- **Decision:** Use a relational database (PostgreSQL) accessed only by the REST API, with uniqueness and foreign-key constraints matching the domain rules. Flyway owns the schema: versioned migrations in `backend/src/main/resources/db/migration` run when the API starts, and Hibernate only checks that the entities match (`ddl-auto: validate`).
- **Rationale:** Constraints such as one member per role slot and one membership per user per group can be enforced by the database as well as by the service layer. Transactions with row locks (`SELECT ... FOR UPDATE`) stop two concurrent requests from filling the same vacancy or advancing the same project twice.
- **Alternatives considered:**
  - *Document database:* a group with its members fits in one document, but the constraints between groups, members, roles and projects would exist only in application code.
  - *Schema generated by Hibernate:* no migration files to write, but no history and no control over how existing data changes.
  - *In-memory database for tests:* faster, but it does not behave like PostgreSQL for row locks and partial indexes, so the tests would prove less.
- **Consequences:** A migration that has run is never edited; a change is a new file. The integration tests need Docker, because they use a real PostgreSQL. Concurrency conflicts surface as `409 Conflict` responses rather than inconsistent data.
- **NFRs:** NFR-R-01 (domain rules never allow invalid state; all 409 paths hold).

### DD-05 Web Frontend Framework (Sprint 3, Issue #62)

- **Context:** §3.2 left the frontend framework open until Sprint 3. The eight prototype screens in `docs/09-ui-ux.md` had to become one single-page app that several story owners extend in parallel, with its own lint and test steps for the Sprint 3 CI pipeline.
- **Decision:** React with TypeScript, built and served with Vite, in `frontend/`. React Router maps one route to each prototype screen, to Login and Register (US-09), and to the Requests page (US-10, US-11). Vitest and React Testing Library run the component tests, and ESLint lints the code. Styles are plain CSS ported from `docs/figma/src/styles.css`, with no UI kit or CSS framework.
- **Rationale:** One page component per screen keeps story work separate. TypeScript types can mirror the schemas in `api/openapi.yaml` (DD-02). The Vite dev server forwards `/api` to the REST API on port 8080, so local development needs no CORS setup, and Vitest reuses the same Vite configuration. Keeping the prototype class names lets each screen start from its prototype HTML.
- **Alternatives considered:** *Pages rendered by the server* (for example Thymeleaf in the Spring Boot application): one container less, but the screens would bypass the API contract, and frontend and backend work would mix in one codebase.
- **Consequences:** CI needs Node.js 22.22+ or 24.15+ next to Java. TypeScript stays on 6.0 until typescript-eslint supports version 7. Screens call the API only through `frontend/src/api/`, which attaches the Bearer token to write requests and private reads and turns `application/problem+json` into a typed error. The dev sign-in helper uses the demo sign-in (DD-03); production builds leave it out unless they are built with `VITE_DEV_SIGN_IN=true`.
- **NFRs:** NFR-M-02 (ESLint and component tests for the frontend), NFR-A-01 and NFR-A-02 (semantic HTML, labelled controls, visible keyboard focus), NFR-P-02 (minified production build from Vite).

### DD-06 Single-Command Launch with Docker Compose (Issues #72, #113)

- **Context:** The final submission asks for a system that starts with one command. Without containers a reviewer would need the right versions of Java, Node.js and PostgreSQL.
- **Decision:** `docker compose up --build` starts three services: `db`, `api` and `web`. The API and web images are built in two stages, so the final images hold only the runtime and the built application. Every setting has a default that works locally and can be changed in `.env` (`.env.example`).
- **Rationale:** The same command works on a laptop, on the backup machine for the demo and in CI, where the `docker` and `e2e` jobs use it on every pull request. nginx serves the web app and forwards `/api`, so the browser sees one origin, as in the live demo.
- **Alternatives considered:**
  - *Manual setup with installed tools:* still possible for development (`backend/README.md`, `frontend/README.md`), but too many steps for a reviewer.
  - *One image with the web app inside the Spring Boot application:* one container less, but every frontend change would rebuild the API.
  - *Kubernetes:* made for many machines and many copies of a service, which class-scale use does not need.
- **Consequences:** Docker is the only prerequisite. The API runs from the same Dockerfile on Render, but the web app does not (nginx locally, a static site on Render), so the `/api` forwarding is configured in two places and both must be kept in step. The default signing key and passwords are only for local use.
- **NFRs:** NFR-S-04 (no real secrets in the repository; HTTPS on the deployed system), NFR-M-02 (the same environment for every member and for CI).

### DD-07 Quality Gates in CI (Issues #63, #113, #114, #115)

- **Context:** Six people merge into one branch, and the assignment asks for automated tests, coverage and static analysis.
- **Decision:** GitHub Actions runs the checks in §3.5 on every pull request. The branch rulesets of `develop` and `main` require `backend` and `frontend` to pass, an up-to-date branch and one approval. Backend line coverage below 50% fails the build (frontend coverage is only reported), and SonarQube Cloud applies its quality gate to new code.
- **Rationale:** A broken build or a missing test is found before the merge, not after it. The checks are split into jobs, so a failure shows at once which part is broken, and `sonar` reuses the coverage reports instead of running the tests again.
- **Alternatives considered:**
  - *Review by people only:* reviewers miss regressions, and the result depends on who reviews.
  - *Checks only before a release:* faster pull requests, but errors pile up and are harder to trace to one change.
  - *A higher coverage gate for the whole backend:* 50% is the minimum of the assignment. The 70% target for the service layer is reported as a warning, so it guides the work without blocking a merge.
- **Consequences:** A pull request waits for the pipeline. `docker`, `e2e` and `sonar` report failures but do not block the merge button, so the reviewer has to look at them.
- **NFRs:** NFR-M-01 (contract lint), NFR-M-02 (coverage and static analysis), NFR-S-01 and NFR-S-02 (401 and 403 checks run on every change), NFR-R-01 (the 409 paths are tested against a real database).

### DD-08 Join Requests Without Push (Issue #159)

- **Context:** Owners have to notice new requests, and hobbyists the answers (US-10, US-11). The proposal left chat and push notifications out.
- **Decision:** A request is a row in `join_request` with a status. The web app reads two counts (`getJoinRequestSummary`) when a page opens or the browser tab gets the focus again, and shows their sum in the top bar. Approving calls the same service method as `addGroupMember`, which also answers the other requests that this decides.
- **Rationale:** One small request per page is enough for something that is answered within hours or days. With one method that fills a role, the rules and the row lock of `addGroupMember` hold for approvals too.
- **Alternatives considered:**
  - *WebSocket or server-sent events:* the number would change at once, but every open page holds a connection, and the proxies in front of the API would need extra configuration.
  - *Polling:* simple, but an open tab would keep the free Render instance awake.
  - *Email:* reaches people who are not on the site, but needs a mail service and confirmed addresses.
- **Consequences:** A user who stays on one page sees a new request only after opening another page or coming back to the tab. Somebody who does not visit the site is not told.
- **NFRs:** NFR-S-01 (401 without a token, also on these reads), NFR-S-02 (only the OWNER answers, 403), NFR-R-01 (parallel approvals cannot fill a role twice).

## 5. UML Diagrams

Every diagram is a Mermaid source with a PNG export in [`docs/diagrams/`](diagrams/README.md).

| Diagram | Source | PNG | Covers |
|---|---|---|---|
| Class diagram, API schemas (Issue #34, @bakicanerdogan) | [`uml-class.md`](diagrams/uml-class.md) | [`uml-class.png`](diagrams/uml-class.png) | The component schemas in `api/openapi.yaml`, with the `/auth` schemas |
| Class diagram, entities | [`uml-class-entities.md`](diagrams/uml-class-entities.md) | [`uml-class-entities.png`](diagrams/uml-class-entities.png) | The stored entities, with `User` and `RefreshToken` |
| Sequence diagram, `login` | [`uml-seq-login.md`](diagrams/uml-seq-login.md) | [`uml-seq-login.png`](diagrams/uml-seq-login.png) | Login and the first request with the access token |
| Sequence diagram, `refreshSession` | [`uml-seq-refresh.md`](diagrams/uml-seq-refresh.md) | [`uml-seq-refresh.png`](diagrams/uml-seq-refresh.png) | Token rotation, the 30-second grace period and reuse detection |
| Sequence diagram, `addGroupMember` (Issue #34, @bakicanerdogan) | [`uml-seq-add-member.md`](diagrams/uml-seq-add-member.md) | [`uml-seq-add-member.png`](diagrams/uml-seq-add-member.png) | Member assignment with its error answers |
| Sequence diagram, join request (Issue #159) | [`uml-seq-join-request.md`](diagrams/uml-seq-join-request.md) | [`uml-seq-join-request.png`](diagrams/uml-seq-join-request.png) | Asking for a role, the owner's approval and their error answers |
| Sequence diagram, `updateProjectProgress` (Issue #34, @bakicanerdogan) | [`uml-seq-progress.md`](diagrams/uml-seq-progress.md) | [`uml-seq-progress.png`](diagrams/uml-seq-progress.png) | Sequential milestones with their error answers |

### 5.1 Use-Case and Milestone State Diagrams (Issue #33)

- Use-case diagram: [`uml-use-case.md`](diagrams/uml-use-case.md) / [`uml-use-case.png`](diagrams/uml-use-case.png). Actors Hobbyist and Project Owner (a Hobbyist who created a group); 16 use cases tagged with US-01 to US-11 and SRS UC-01 to UC-07; every use case that needs a token includes *Authenticate*.
- Milestone state diagram: [`uml-state.md`](diagrams/uml-state.md) / [`uml-state.png`](diagrams/uml-state.png). PLANNING → WEEK_1 → WEEK_2 → COMPLETED, with 409 self-transitions for skipped or backward stages and for sharing before COMPLETED; sharing is a substate of COMPLETED.

### 5.2 User Flows (Issue #31)

The three user flows drawn in Figma are described in `docs/09-ui-ux.md` §3: [find a group](diagrams/user-flow-find-group.png), [create a group](diagrams/user-flow-create-group.png), [milestones and sharing](diagrams/user-flow-project-share.png).

## 6. Consistency with the System Boundary

- C4 Level 1 has no actors, external systems or responsibilities that are missing from `docs/02-vision-and-boundary.md`.
- The API follows `api/openapi.yaml`; if a requirement forces a contract change, the contract is updated in the same PR.
- Deferred items stay out: chat, payments, email and push notifications, swipe matching, raw media hosting,
  administration panels, sign-in through external providers, password reset by email.
