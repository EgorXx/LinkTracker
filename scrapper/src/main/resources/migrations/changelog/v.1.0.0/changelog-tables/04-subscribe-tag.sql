--liquibase formatted sql

--changeset egor.sorokin:create-subscribe-tag-table labels:tables
CREATE TABLE subscribe_tag
(
    subscribe_id BIGINT NOT NULL,
    tag          TEXT   NOT NULL,

    FOREIGN KEY (subscribe_id) REFERENCES subscribe(id) ON DELETE CASCADE,
    PRIMARY KEY (subscribe_id, tag)
);
