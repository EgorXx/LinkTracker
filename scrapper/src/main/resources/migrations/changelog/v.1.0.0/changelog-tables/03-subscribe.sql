--liquibase formatted sql

--changeset egor.sorokin:create-subscribe-table labels:tables
CREATE TABLE subscribe
(
    id      BIGSERIAL PRIMARY KEY,
    chat_id BIGINT NOT NULL,
    link_id BIGINT NOT NULL,

    CONSTRAINT unique_subscribe UNIQUE (chat_id, link_id),
    FOREIGN KEY (chat_id) REFERENCES chat(id) ON DELETE CASCADE,
    FOREIGN KEY (link_id) REFERENCES link(id)
);
