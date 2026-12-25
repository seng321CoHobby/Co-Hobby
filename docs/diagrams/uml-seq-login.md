# UML Sequence — POST /auth/login (login) and the first write request

A registered user logs in and then calls an operation that needs a token (US-08, US-09, SRS UC-06,
DD-03). Error answers follow `api/openapi.yaml`.
PNG export: `uml-seq-login.png`.

```mermaid
sequenceDiagram
    actor U as User
    participant W as Web app
    participant API as Collabio REST API
    participant DB as Database

    U->>W: enter email and password
    W->>API: POST /auth/login<br/>{email, password}
    alt Email or password missing
        API-->>W: 400 Bad Request (INVALID_INPUT)
        W-->>U: show the error on the form
    else Body valid
        API->>DB: find user by lowercase email
        DB-->>API: user or none
        API->>API: compare the password with the BCrypt hash<br/>(a dummy hash when there is no such user)
        alt Unknown email or wrong password
            API-->>W: 401 Unauthorized (BAD_CREDENTIALS)
            W-->>U: show the same error for both cases
        else Password correct
            API->>API: sign access JWT (HS256, sub = user ID, 15 min)
            API->>DB: insert refresh token (SHA-256 hash,<br/>new family, expires in 7 days)
            API-->>W: 200 OK {accessToken, tokenType, userId, expiresAt}<br/>Set-Cookie: cohobby_refresh (HttpOnly, Secure, SameSite=Strict)
            W->>W: keep the access token in memory only
            W-->>U: signed in, open the requested page
        end
    end

    Note over U,DB: Later: a write request, for example createGroup
    U->>W: submit the form
    W->>API: POST /groups<br/>Authorization: Bearer (access JWT)
    API->>API: verify signature, expiry, issuer and sub<br/>(no database call)
    API->>DB: insert group with the user as OWNER
    API-->>W: 201 Created GroupListingResponse
    W-->>U: show the new group
```

## Response mapping

| Status | Condition | OpenAPI |
|---|---|---|
| 200 | Password correct; access token in the body, refresh token in the cookie | `login` `'200'` |
| 400 | Email or password missing | `BadRequest` |
| 401 | Unknown email or wrong password (`BAD_CREDENTIALS`) | `login` `'401'` |

## Notes

- **Registration** (`POST /auth/register`) ends the same way as a successful login, with 201 instead
  of 200. Before that, the API checks the email format, the password length (at least 8 characters,
  at most 72 bytes) and that the email is not taken (409 `EMAIL_TAKEN`), and stores the BCrypt hash.
- **Same answer, same work:** a hash is compared even when the email is unknown, so neither the
  answer nor its timing shows which emails have an account.
- **Cookie:** its path is `/api/v1/auth`, so the browser sends it only with the `/auth` operations.
  `Secure` is off in the local Docker Compose stack, which runs over HTTP (`COHOBBY_COOKIE_SECURE`).
- What happens when the access token expires is in [`uml-seq-refresh.md`](uml-seq-refresh.md).
