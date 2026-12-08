-- Family members: parents and children (specification 001).
CREATE TABLE family_member (
    id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    version      BIGINT       NOT NULL DEFAULT 0,
    display_name VARCHAR(40)  NOT NULL,
    role         VARCHAR(20)  NOT NULL,
    color        VARCHAR(20)  NOT NULL,
    symbol       VARCHAR(30)  NOT NULL,
    created_at   TIMESTAMPTZ  NOT NULL,
    CONSTRAINT family_member_color_unique UNIQUE (color)
);

-- Optional photo of a family member, kept in a separate table so member lists do not load images.
-- Deleting the member removes the photo (NFA-32).
CREATE TABLE member_photo (
    member_id    BIGINT       PRIMARY KEY REFERENCES family_member (id) ON DELETE CASCADE,
    content_type VARCHAR(50)  NOT NULL,
    content      BYTEA        NOT NULL
);

-- Sign-in data of a parent. Kept apart from family_member so further roles can get their own access later (NFA-13).
CREATE TABLE parent_account (
    member_id               BIGINT       PRIMARY KEY REFERENCES family_member (id) ON DELETE CASCADE,
    version                 BIGINT       NOT NULL DEFAULT 0,
    username                VARCHAR(30)  NOT NULL,
    password_hash           VARCHAR(100) NOT NULL,
    pin_hash                VARCHAR(100),
    must_change_credentials BOOLEAN      NOT NULL,
    failed_attempts         INTEGER      NOT NULL DEFAULT 0,
    locked_until            TIMESTAMPTZ,
    CONSTRAINT parent_account_username_unique UNIQUE (username)
);

-- Sign-in sessions on a parent's own device. Only a hash of the token is stored.
CREATE TABLE auth_session (
    id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    token_hash   VARCHAR(64)  NOT NULL,
    member_id    BIGINT       NOT NULL REFERENCES family_member (id) ON DELETE CASCADE,
    created_at   TIMESTAMPTZ  NOT NULL,
    last_used_at TIMESTAMPTZ  NOT NULL,
    CONSTRAINT auth_session_token_hash_unique UNIQUE (token_hash)
);

CREATE INDEX auth_session_member_idx ON auth_session (member_id);
