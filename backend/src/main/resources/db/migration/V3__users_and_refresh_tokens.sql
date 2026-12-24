-- Accounts and refresh tokens (US-08, DD-03).
-- profile.user_id and group_member.user_id get no foreign key to users: the seeded demo users
-- (db/demo) have profiles and groups but no account.

CREATE TABLE users (
    id            UUID         PRIMARY KEY,           -- the "sub" claim of the access token
    email         VARCHAR(254) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,              -- BCrypt output, never the password
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT uq_users_email UNIQUE (email),
    -- The service lowercases emails, so one address cannot be registered twice.
    CONSTRAINT ck_users_email_lowercase CHECK (email = lower(email))
);

CREATE TABLE refresh_tokens (
    id         UUID        PRIMARY KEY,
    user_id    UUID        NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    family_id  UUID        NOT NULL,                  -- the same for every token of one sign-in
    token_hash VARCHAR(64) NOT NULL,                  -- SHA-256 in hex; the token itself is not stored
    expires_at TIMESTAMPTZ NOT NULL,
    revoked_at TIMESTAMPTZ,                           -- NULL while the token can still be used
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_refresh_tokens_hash UNIQUE (token_hash)
);

CREATE INDEX ix_refresh_tokens_family ON refresh_tokens (family_id);
CREATE INDEX ix_refresh_tokens_user ON refresh_tokens (user_id);
