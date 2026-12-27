-- Messages reçus par le formulaire de contact
CREATE TABLE contact_message (
    id         UUID         PRIMARY KEY,
    full_name  VARCHAR(100) NOT NULL,
    email      VARCHAR(254) NOT NULL,
    subject    VARCHAR(150) NOT NULL,
    message    TEXT         NOT NULL,
    sent       BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ  NOT NULL
);
CREATE INDEX idx_contact_message_created_at ON contact_message (created_at);
