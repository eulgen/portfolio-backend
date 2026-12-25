CREATE TABLE refresh_token (
    id         UUID PRIMARY KEY,
    token_hash VARCHAR(255) NOT NULL UNIQUE,
    family_id  UUID         NOT NULL,
    expires_at TIMESTAMPTZ  NOT NULL,
    revoked_at TIMESTAMPTZ
);
CREATE INDEX idx_refresh_token_family ON refresh_token (family_id);

CREATE TABLE stored_file (
    id           UUID PRIMARY KEY,
    content_type VARCHAR(255) NOT NULL,
    data         BYTEA        NOT NULL
);
