-- Join requests (US-10, US-11): a hobbyist asks for an open role of a group and the group's owner
-- answers. The user has no foreign key, like in profile and group_member.
CREATE TABLE join_request (
    id            UUID         PRIMARY KEY,
    group_id      UUID         NOT NULL,
    category_id   BIGINT       NOT NULL,
    user_id       UUID         NOT NULL,
    skill_role_id BIGINT       NOT NULL,
    message       VARCHAR(500),
    status        VARCHAR(16)  NOT NULL DEFAULT 'PENDING',
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    answered_at   TIMESTAMPTZ,
    -- When the requester saw the answer; empty while it is unread.
    read_at       TIMESTAMPTZ,
    CONSTRAINT fk_join_request_group FOREIGN KEY (group_id, category_id)
        REFERENCES hobby_group (id, category_id) ON DELETE CASCADE,
    CONSTRAINT fk_join_request_skill_role FOREIGN KEY (skill_role_id, category_id)
        REFERENCES skill_role (id, category_id),
    CONSTRAINT ck_join_request_status CHECK (status IN ('PENDING', 'APPROVED', 'DENIED', 'CLOSED')),
    CONSTRAINT ck_join_request_answered CHECK ((status = 'PENDING') = (answered_at IS NULL)),
    CONSTRAINT ck_join_request_read CHECK (read_at IS NULL OR answered_at IS NOT NULL)
);

-- One pending request per user and role of a group; asking again after an answer is allowed.
CREATE UNIQUE INDEX uq_join_request_pending ON join_request (group_id, user_id, skill_role_id)
    WHERE status = 'PENDING';
CREATE INDEX ix_join_request_user ON join_request (user_id, created_at DESC);
