-- Co-Hobby first-release schema (docs/08-architecture.md, DD-04).
-- Tables: tags (categories + skill roles), profiles, profile media URLs, groups,
-- group role slots, group members and projects.
-- Domain rules are enforced by the service layer AND by the constraints below, so two
-- concurrent requests cannot leave invalid data (they get 409 instead).
-- User IDs are the `sub` claim (UUID) of the Bearer JWT; identity data stays in the IdP.

-- ---------------------------------------------------------------------------
-- Tags: predefined hobby categories and their skill roles (getTags, FR-1.1)
-- ---------------------------------------------------------------------------
CREATE TABLE tag_category (
    id   BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR(64) NOT NULL,
    CONSTRAINT uq_tag_category_name UNIQUE (name)
);

CREATE TABLE skill_role (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    category_id BIGINT      NOT NULL REFERENCES tag_category (id),
    name        VARCHAR(64) NOT NULL,
    -- A role name appears once per category (e.g. Music/Drummer).
    CONSTRAINT uq_skill_role_category_name UNIQUE (category_id, name),
    -- Target of composite FKs that force "role belongs to this category".
    CONSTRAINT uq_skill_role_id_category UNIQUE (id, category_id)
);

-- ---------------------------------------------------------------------------
-- Profiles (createProfile, FR-1.2)
-- ---------------------------------------------------------------------------
CREATE TABLE profile (
    id            UUID         PRIMARY KEY,
    user_id       UUID         NOT NULL,
    display_name  VARCHAR(100) NOT NULL,
    bio           VARCHAR(1000),
    category_id   BIGINT       NOT NULL REFERENCES tag_category (id),
    skill_role_id BIGINT       NOT NULL,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    -- One profile per user.
    CONSTRAINT uq_profile_user UNIQUE (user_id),
    -- The skill role must belong to the primary category.
    CONSTRAINT fk_profile_skill_role FOREIGN KEY (skill_role_id, category_id)
        REFERENCES skill_role (id, category_id)
);

-- Portfolio media stays on external hosts; only URLs are stored (vision and boundary).
CREATE TABLE profile_media_url (
    id         UUID          PRIMARY KEY,
    profile_id UUID          NOT NULL REFERENCES profile (id) ON DELETE CASCADE,
    url        VARCHAR(2048) NOT NULL,
    position   INTEGER       NOT NULL,
    CONSTRAINT uq_profile_media_url UNIQUE (profile_id, url),
    CONSTRAINT uq_profile_media_position UNIQUE (profile_id, position),
    CONSTRAINT ck_profile_media_url_scheme CHECK (url ~* '^https?://')
);

-- ---------------------------------------------------------------------------
-- Groups (createGroup, listAvailableGroups, FR-2.1, FR-2.2)
-- "group" is a reserved word in SQL, so the table is hobby_group.
-- ---------------------------------------------------------------------------
CREATE TABLE hobby_group (
    id            UUID          PRIMARY KEY,
    name          VARCHAR(120)  NOT NULL,
    description   VARCHAR(2000),
    category_id   BIGINT        NOT NULL REFERENCES tag_category (id),
    created_at    TIMESTAMPTZ   NOT NULL DEFAULT now(),
    -- Target of composite FKs from group_member and group_role_slot.
    CONSTRAINT uq_hobby_group_id_category UNIQUE (id, category_id)
);

CREATE INDEX ix_hobby_group_category ON hobby_group (category_id);

-- Members (addGroupMember, FR-2.3). The creator is stored here as the OWNER with
-- creatorSkillRole, so the owner is read from this table, not from hobby_group.
CREATE TABLE group_member (
    id            UUID        PRIMARY KEY,
    group_id      UUID        NOT NULL,
    category_id   BIGINT      NOT NULL,
    user_id       UUID        NOT NULL,
    member_role   VARCHAR(16) NOT NULL,
    skill_role_id BIGINT      NOT NULL,
    joined_at     TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT fk_group_member_group FOREIGN KEY (group_id, category_id)
        REFERENCES hobby_group (id, category_id) ON DELETE CASCADE,
    -- The member's skill role must be a role of the group's category.
    CONSTRAINT fk_group_member_skill_role FOREIGN KEY (skill_role_id, category_id)
        REFERENCES skill_role (id, category_id),
    CONSTRAINT ck_group_member_role CHECK (member_role IN ('OWNER', 'MEMBER')),
    -- One membership per user per group (duplicate member -> 409).
    CONSTRAINT uq_group_member_user UNIQUE (group_id, user_id),
    CONSTRAINT uq_group_member_id_group UNIQUE (id, group_id)
);

-- Exactly one OWNER per group.
CREATE UNIQUE INDEX uq_group_single_owner ON group_member (group_id) WHERE member_role = 'OWNER';

-- Open roles (neededRoles). A slot is open while member_id is NULL; it holds at most one
-- member, and a member fills at most one slot (filled role -> 409 ROLE_SLOT_FULL).
CREATE TABLE group_role_slot (
    id            UUID   PRIMARY KEY,
    group_id      UUID   NOT NULL,
    category_id   BIGINT NOT NULL,
    skill_role_id BIGINT NOT NULL,
    member_id     UUID,
    CONSTRAINT fk_group_role_slot_group FOREIGN KEY (group_id, category_id)
        REFERENCES hobby_group (id, category_id) ON DELETE CASCADE,
    CONSTRAINT fk_group_role_slot_skill_role FOREIGN KEY (skill_role_id, category_id)
        REFERENCES skill_role (id, category_id),
    -- The filling member must belong to the same group.
    CONSTRAINT fk_group_role_slot_member FOREIGN KEY (member_id, group_id)
        REFERENCES group_member (id, group_id),
    -- Each needed role appears once per group.
    CONSTRAINT uq_group_role_slot_role UNIQUE (group_id, skill_role_id),
    CONSTRAINT uq_group_role_slot_member UNIQUE (member_id)
);

-- Speeds up "open groups seeking role X" (listAvailableGroups).
CREATE INDEX ix_group_role_slot_open ON group_role_slot (skill_role_id) WHERE member_id IS NULL;

-- ---------------------------------------------------------------------------
-- Projects (createProject, updateProjectProgress, shareProject, getSharedProjectsFeed)
-- ---------------------------------------------------------------------------
CREATE TABLE project (
    id             UUID          PRIMARY KEY,
    group_id       UUID          NOT NULL REFERENCES hobby_group (id) ON DELETE CASCADE,
    title          VARCHAR(160)  NOT NULL,
    description    VARCHAR(2000),
    progress_stage VARCHAR(16)   NOT NULL DEFAULT 'PLANNING',
    is_shared      BOOLEAN       NOT NULL DEFAULT FALSE,
    shared_at      TIMESTAMPTZ,
    created_at     TIMESTAMPTZ   NOT NULL DEFAULT now(),
    updated_at     TIMESTAMPTZ   NOT NULL DEFAULT now(),
    CONSTRAINT ck_project_stage CHECK (progress_stage IN ('PLANNING', 'WEEK_1', 'WEEK_2', 'COMPLETED')),
    -- Only COMPLETED projects can be shared (share before COMPLETED -> 409).
    CONSTRAINT ck_project_share_completed CHECK (NOT is_shared OR progress_stage = 'COMPLETED'),
    CONSTRAINT ck_project_shared_at CHECK (is_shared = (shared_at IS NOT NULL))
);

CREATE INDEX ix_project_group ON project (group_id);
-- Public feed: newest shared projects first.
CREATE INDEX ix_project_feed ON project (shared_at DESC) WHERE is_shared;
