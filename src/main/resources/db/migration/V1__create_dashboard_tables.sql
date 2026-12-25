CREATE TABLE profile (
    id          UUID PRIMARY KEY,
    full_name   VARCHAR(255) NOT NULL,
    role        VARCHAR(255) NOT NULL,
    photo       TEXT         NOT NULL,
    email       VARCHAR(255) NOT NULL,
    phone       VARCHAR(255) NOT NULL,
    location    VARCHAR(255) NOT NULL,
    description TEXT         NOT NULL,
    cv          TEXT         NOT NULL
);

CREATE TABLE social_link (
    id            UUID PRIMARY KEY,
    profile_id    UUID         NOT NULL REFERENCES profile (id) ON DELETE CASCADE,
    network       VARCHAR(255) NOT NULL,
    url           TEXT         NOT NULL,
    display_order INTEGER      NOT NULL
);

CREATE TABLE skill_category (
    id            UUID PRIMARY KEY,
    title         VARCHAR(255) NOT NULL,
    description   TEXT         NOT NULL,
    icon          VARCHAR(255) NOT NULL,
    display_order INTEGER      NOT NULL
);

CREATE TABLE skill (
    id            UUID PRIMARY KEY,
    category_id   UUID         NOT NULL REFERENCES skill_category (id) ON DELETE CASCADE,
    name          VARCHAR(255) NOT NULL,
    icon          VARCHAR(255) NOT NULL,
    highlight     BOOLEAN      NOT NULL,
    display_order INTEGER      NOT NULL
);

CREATE TABLE experience (
    id            UUID PRIMARY KEY,
    position      VARCHAR(255) NOT NULL,
    company       VARCHAR(255) NOT NULL,
    url           TEXT         NOT NULL,
    logo          TEXT         NOT NULL,
    color         VARCHAR(255) NOT NULL,
    start_date    DATE         NOT NULL,
    end_date      DATE,
    is_current    BOOLEAN      NOT NULL,
    display_order INTEGER      NOT NULL
);

CREATE TABLE project (
    id            UUID PRIMARY KEY,
    title         VARCHAR(255) NOT NULL,
    description   TEXT         NOT NULL,
    image         TEXT         NOT NULL,
    category      VARCHAR(255) NOT NULL,
    github        TEXT         NOT NULL,
    demo          TEXT         NOT NULL,
    platform      VARCHAR(255) NOT NULL,
    start_date    DATE         NOT NULL,
    end_date      DATE,
    display_order INTEGER      NOT NULL
);

CREATE TABLE project_tag (
    project_id    UUID         NOT NULL REFERENCES project (id) ON DELETE CASCADE,
    display_order INTEGER      NOT NULL,
    tag           VARCHAR(255) NOT NULL,
    PRIMARY KEY (project_id, display_order)
);

CREATE INDEX idx_social_link_profile ON social_link (profile_id);
CREATE INDEX idx_skill_category ON skill (category_id);
