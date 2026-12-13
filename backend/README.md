# Co-Hobby REST API (backend)

The REST API container from [`docs/08-architecture.md`](../docs/08-architecture.md) §3.2: one
Spring Boot service that implements [`api/openapi.yaml`](../api/openapi.yaml) under `/api/v1`.
Issue: [#61 ARCH-04](https://github.com/seng321CoHobby/Co-Hobby/issues/61).

| | |
|---|---|
| Language / build | Java 21, Maven (wrapper included: `./mvnw`, `mvnw.cmd` on Windows) |
| Framework | Spring Boot 3.5 (Web, Validation, Data JPA, Security, OAuth2 Resource Server) |
| Database | PostgreSQL 16, schema managed by Flyway |
| Tests | JUnit 5, MockMvc, Spring Security Test, Testcontainers, JaCoCo |

## Prerequisites

- JDK 21 (`java -version`)
- Docker (for the local database and the Testcontainers integration test)

Maven itself is optional: `./mvnw` downloads the right version on first use.

## Build and test

```bash
cd backend
./mvnw -B verify          # or: mvn -B verify
```

`verify` runs:

- unit and MockMvc tests (`*Test`, Surefire, no database needed),
- integration tests (`*IT`, Failsafe) against a throwaway PostgreSQL started by Testcontainers.
  They are **skipped, not failed**, when Docker is not running,
- the JaCoCo report (unit + integration coverage merged): open `target/site/jacoco/index.html`.

## Run locally

```bash
cd backend
docker compose up -d                              # PostgreSQL on localhost:5432 (db/user/password: cohobby)
SPRING_PROFILES_ACTIVE=dev ./mvnw spring-boot:run # API on http://localhost:8080/api/v1
```

On Windows PowerShell: `$env:SPRING_PROFILES_ACTIVE="dev"; .\mvnw.cmd spring-boot:run`.

Flyway applies `src/main/resources/db/migration` on start-up. Stop the database with
`docker compose down` (add `-v` to delete its data).

### Profiles

| Profile | Use | Tokens |
|---|---|---|
| `dev` | Local development and tests | Local JWT stub (HS256, shared secret), `POST /api/v1/dev/token` enabled |
| `demo` | Public course demo (Render, root `docker-compose.yml`) | Local JWT stub shown as "Demo sign-in"; `COHOBBY_DEV_JWT_SECRET` is required (no default); demo seed data from `db/demo` |
| `prod` | Deployed environments | External identity provider: set `COHOBBY_JWT_ISSUER_URI`; the stub is not loaded |

A profile is required: without `dev` or `prod` the app has no JWT decoder and will not start.
**Never enable `dev` in a deployed environment** (DD-03). The course demo uses `demo` instead, with a generated secret.

### Environment variables

| Variable | Default | Purpose |
|---|---|---|
| `COHOBBY_DB_URL` | `jdbc:postgresql://localhost:5432/cohobby` | JDBC URL |
| `DATABASE_URL` | none | Docker image only: `postgresql://user:password@host:port/db` as given by Render or Railway; split into the three `COHOBBY_DB_*` values by `docker-entrypoint.sh` |
| `COHOBBY_DB_USER` / `COHOBBY_DB_PASSWORD` | `cohobby` / `cohobby` | Database credentials |
| `PORT` | `8080` | HTTP port |
| `COHOBBY_CORS_ALLOWED_ORIGINS` | `http://localhost:5173` | Comma-separated frontend origins |
| `COHOBBY_DEV_JWT_SECRET` | built-in dev value (`dev`), none (`demo`) | `dev` and `demo`: HMAC key, at least 32 bytes |
| `COHOBBY_JWT_ISSUER_URI` | none | `prod` only: issuer URI of the identity provider |

## Get a test token (dev profile)

```bash
# New random user
curl -s -X POST http://localhost:8080/api/v1/dev/token

# A fixed user, e.g. to act as the same group OWNER across requests
curl -s -X POST http://localhost:8080/api/v1/dev/token \
     -H 'Content-Type: application/json' \
     -d '{"userId":"3fa85f64-5717-4562-b3fc-2c963f66afa6"}'
```

Response:

```json
{"accessToken":"eyJhbGciOiJIUzI1NiJ9...","tokenType":"Bearer","userId":"3fa85f64-...","expiresAt":"..."}
```

Send it on every non-public request: `Authorization: Bearer <accessToken>`. The token's `sub`
claim is the user ID (a UUID); tokens expire after 8 hours.

## Security rules

- Public (no token): `GET /tags`, `GET /groups`, `GET /feed/projects`.
- Everything else needs a valid Bearer JWT, otherwise **401**.
- OWNER-only rules are checked in the service layer and answer **403**.

In a controller, read the caller like this:

```java
@PostMapping("/profiles")
ResponseEntity<ProfileResponse> create(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody NewProfile body) {
    UUID userId = UUID.fromString(jwt.getSubject());
    ...
}
```

## Errors

Every error is `application/problem+json` with the `Problem` fields from the contract:

```json
{"title":"Role Vacancy Full","status":409,"code":"ROLE_SLOT_FULL","detail":"The Drummer vacancy has already been filled."}
```

Services throw the exceptions in `com.cohobby.error` and `GlobalExceptionHandler` formats them:

| Exception | Status | Default code |
|---|---|---|
| Bean Validation failure, bad JSON, missing query parameter | 400 | `INVALID_INPUT` / `MALFORMED_BODY` |
| `BadRequestException` | 400 | `INVALID_INPUT` |
| Missing or invalid token (security layer) | 401 | `UNAUTHENTICATED` / `INVALID_TOKEN` |
| `ForbiddenException` | 403 | `FORBIDDEN` |
| `NotFoundException`, unknown path | 404 | `NOT_FOUND` |
| `ConflictException`, database constraint violation | 409 | `CONFLICT` |

Pass a specific title and code where the contract or SRS names one, e.g.
`new ConflictException("Role Vacancy Full", "ROLE_SLOT_FULL", "...")`.

## Code layout (DD-01)

```
src/main/java/com/cohobby/
├── controller/   HTTP + validation; calls services only
├── service/      domain rules (403/404/409); calls repositories only
├── repository/   Spring Data JPA repositories
├── domain/       JPA entities and enums (MemberRole, ProgressStage)
├── dto/          request/response records matching api/openapi.yaml
├── config/       security, JWT decoding, dev JWT stub
└── error/        exceptions + global problem+json handler
```

Controllers never touch repositories, and services never return entities to controllers.

## Database schema

`V1__initial_schema.sql` creates the DD-04 tables and constraints:

| Table | Holds | Key constraints |
|---|---|---|
| `tag_category`, `skill_role` | Predefined categories and roles | unique names; role belongs to one category |
| `profile`, `profile_media_url` | Hobbyist profiles, external media URLs | one profile per user; role must belong to the profile's category; http(s) URLs only |
| `hobby_group` | Groups (`group` is an SQL keyword) | category FK |
| `group_member` | Members incl. the OWNER | one membership per user per group; exactly one OWNER; role in the group's category |
| `group_role_slot` | Needed roles (open while `member_id` is null) | one slot per role per group; one member per slot |
| `project` | Projects and milestones | valid stage; only `COMPLETED` projects can be shared |

`V2__seed_tags.sql` seeds the predefined categories and roles (US-01). Add schema changes as
new files (`V3__...sql`, `V4__...sql`); never edit a migration that is already on `develop`.
