# UML Sequence — POST /auth/refresh (refreshSession)

The access token has expired, or a page reload has cleared it from memory. The web app exchanges the
refresh token cookie for new tokens (US-08, US-09, SRS UC-06, DD-03).
PNG export: `uml-seq-refresh.png`.

```mermaid
sequenceDiagram
    actor U as User
    participant W as Web app
    participant API as Collabio REST API
    participant DB as Database

    alt A write request finds the access token expired
        U->>W: submit a form
        W->>API: write request with the expired JWT
        API-->>W: 401 Unauthorized (INVALID_TOKEN)
    else The page was reloaded
        U->>W: reload the page (no token in memory)
    end

    W->>W: take the refresh lock<br/>(one refresh at a time in all tabs)
    W->>API: POST /auth/refresh<br/>Cookie: cohobby_refresh
    API->>DB: find the token's user by SHA-256 hash,<br/>lock the user row, read the token
    DB-->>API: refresh token or none

    alt Cookie missing, token unknown or expired
        API-->>W: 401 Unauthorized (INVALID_REFRESH_TOKEN)
        W-->>U: signed out
    else Token active
        API->>DB: revoke this token,<br/>insert the next one of the family
        API-->>W: 200 OK new access JWT<br/>Set-Cookie: next refresh token
    else Token already replaced
        API->>DB: revoke every active token of the family
        alt Replaced less than 30 seconds ago, family was still active
            Note over API,DB: The answer to the last refresh was lost,<br/>for example by a page reload
            API->>DB: insert the next token of the family
            API-->>W: 200 OK new access JWT<br/>Set-Cookie: next refresh token
        else Reused later, or the session had already ended
            Note over API,DB: Treated as a stolen token
            API-->>W: 401 Unauthorized (INVALID_REFRESH_TOKEN)
            W-->>U: signed out
        end
    end

    opt New tokens received
        W->>W: keep the new access token in memory
        W->>API: repeat the write request once (if there was one)
        API-->>W: normal response
        W-->>U: the user stays signed in
    end
```

## Token states

| Refresh token sent | Effect in the database | Answer |
|---|---|---|
| Active | Revoked and replaced by the next token of the same family | 200 |
| Replaced less than 30 seconds ago, family still active | The unused replacement is revoked and another one is issued | 200 |
| Replaced 30 seconds ago or earlier | The whole family is revoked | 401 `INVALID_REFRESH_TOKEN` |
| Any token of a family that was logged out | None | 401 `INVALID_REFRESH_TOKEN` |
| Expired, unknown or missing (without a cookie the API does not query the database) | None | 401 `INVALID_REFRESH_TOKEN` |

## Notes

- A **family** is every refresh token that follows from one login, so ending one leaves the user's
  other devices signed in. A family never has more than one active token.
- **Locking the user row** makes two refreshes with the same token run one after the other.
- **Server down or no answer within 10 seconds:** the web app keeps the session and the form and
  shows the error. Only a 401 signs the user out.
- **Logout** (`POST /auth/logout`) revokes the family, deletes the cookie and always answers 204. An
  access token that was already issued stays valid until it expires, at most 15 minutes later.
- The code is in `RefreshTokenService.rotate` (API) and `frontend/src/auth/` (web app).
