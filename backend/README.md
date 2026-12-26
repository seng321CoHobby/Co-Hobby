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
| `dev` | Local development | Real accounts; built-in signing key |
| `demo` | Public course demo (Render, root `docker-compose.yml`) | Real accounts; demo seed data from `db/demo`; `POST /api/v1/dev/token` when `COHOBBY_DEMO_SIGN_IN_ENABLED=true` |
| `prod` | Deployed environments | Real accounts; the demo sign-in cannot be switched on |
| `test` | Automated tests (set by the tests themselves) | Fixed signing key, demo sign-in on |

Outside `dev`, `COHOBBY_JWT_SECRET` is required and the app does not start without it.
**Never enable `dev` in a deployed environment**: its signing key is in this repository.

The web app signs in with real accounts. Its passwordless **Demo sign-in** button is off by
default. To use it locally, build the web app with `VITE_DEV_SIGN_IN=true` and run the API with
`COHOBBY_DEMO_SIGN_IN_ENABLED=true SPRING_PROFILES_ACTIVE=dev,demo ./mvnw spring-boot:run`.

### Environment variables

| Variable | Default | Purpose |
|---|---|---|
| `COHOBBY_DB_URL` | `jdbc:postgresql://localhost:5432/cohobby` | JDBC URL |
| `DATABASE_URL` | none | Docker image only: `postgresql://user:password@host:port/db` as given by Render or Railway; split into the three `COHOBBY_DB_*` values by `docker-entrypoint.sh` |
| `COHOBBY_DB_USER` / `COHOBBY_DB_PASSWORD` | `cohobby` / `cohobby` | Database credentials |
| `PORT` | `8080` | HTTP port |
| `COHOBBY_CORS_ALLOWED_ORIGINS` | `http://localhost:5173` | Comma-separated frontend origins |
| `COHOBBY_JWT_SECRET` | built-in value in `dev`, none otherwise | HMAC key that signs the access tokens, at least 32 bytes |
| `COHOBBY_ACCESS_TOKEN_TTL` | `15m` | Lifetime of access tokens |
| `COHOBBY_REFRESH_TOKEN_TTL` | `7d` | Lifetime of refresh tokens and their cookie |
| `COHOBBY_COOKIE_SECURE` | `true` | Sends the refresh cookie over HTTPS only. Chrome and Firefox also accept it on `http://localhost`; set `false` for Safari in local development |
| `COHOBBY_COOKIE_SAME_SITE` | `Strict` | `SameSite` attribute of the refresh cookie |
| `COHOBBY_DEMO_SIGN_IN_ENABLED` | `false` | `demo` only: `true` lets `POST /dev/token` give out tokens without a password |

## Sign in

```bash
# Create an account; -c saves the refresh token cookie
curl -s -c cookies.txt -X POST http://localhost:8080/api/v1/auth/register \
     -H 'Content-Type: application/json' \
     -d '{"email":"ada@example.com","password":"correct horse"}'
```

Response:

```json
{"accessToken":"eyJhbGciOiJIUzI1NiJ9...","tokenType":"Bearer","userId":"3fa85f64-...","expiresAt":"..."}
```

Send the access token on every non-public request: `Authorization: Bearer <accessToken>`. Its `sub`
claim is the user ID (a UUID).

| Endpoint | Does |
|---|---|
| `POST /auth/register` | Creates an account and signs in |
| `POST /auth/login` | Signs in with email and password |
| `POST /auth/refresh` | Exchanges the refresh cookie for a new access token and a new cookie |
| `POST /auth/logout` | Revokes the refresh tokens of this session and deletes the cookie |

- The access token lasts 15 minutes and cannot be revoked. The refresh token lasts 7 days, is stored
  only as a hash, and is in an `httpOnly` cookie that is sent to `/api/v1/auth` only.
- A refresh token works once. If it is used again, somebody copied it, so every token of that sign-in
  is revoked. A client must therefore never send two refreshes at the same time.
- The exception is a token replaced less than 30 seconds ago (`REUSE_GRACE` in
  `RefreshTokenService`): a page reload can lose the answer with the new cookie. The API then revokes
  the lost token and issues another one, so a sign-in never has two working tokens. After a logout
  there is no such grace time.
- With the demo sign-in on, `POST /dev/token` returns an 8-hour token without a password, for a new
  random user or for `{"userId":"..."}`. It answers 403 for a registered account.

## Security rules

- Public (no token): `GET /tags`, `GET /groups`, `GET /feed/projects` and `POST /auth/*`.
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
| `UnauthorizedException` (auth endpoints) | 401 | `BAD_CREDENTIALS` / `INVALID_REFRESH_TOKEN` |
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
├── config/       security, JWT signing and decoding, demo sign-in switch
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

`V2__seed_tags.sql` seeds the predefined categories and roles (US-01).
`V3__users_and_refresh_tokens.sql` adds the accounts (US-08): `users` (unique lowercase email, BCrypt
hash) and `refresh_tokens` (SHA-256 hash, family, expiry, revoked time).
`V4__seed_more_tags.sql` adds five more categories (OPS-10).
Add schema changes as new files (`V5__...sql`, `V6__...sql`); never edit a migration that is already
on `develop`.
