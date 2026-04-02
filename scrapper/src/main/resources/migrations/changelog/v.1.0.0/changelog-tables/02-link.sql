--liquibase formatted sql

--changeset egor.sorokin:create-link-table labels:tables
CREATE TABLE link
(
    id      BIGSERIAL PRIMARY KEY,
    url     TEXT UNIQUE NOT NULL,
    domain  TEXT        NOT NULL,
    payload JSONB       NOT NULL
);
