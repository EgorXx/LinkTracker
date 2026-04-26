-- liquibase formatted sql

--changeset egor.sorokin:create-outbox-event-table labels:tables
CREATE TABLE outbox_event
(
    id            BIGSERIAL PRIMARY KEY,
    topic         VARCHAR(255) NOT NULL,
    payload       jsonb        NOT NULL,
    outbox_status VARCHAR(32)  NOT NULL,
    attempts      SMALLINT     NOT NULL,
    created_at    timestamptz  NOT NULL,
    updated_at    timestamptz  NOT NULL,

    CONSTRAINT outbox_status_check CHECK ( outbox_status IN ('NEW', 'FAILED', 'SENT') )
)
