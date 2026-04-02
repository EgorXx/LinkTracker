--liquibase formatted sql

--changeset egor.sorokin:create-chat-table labels:tables
CREATE TABLE chat
(
    id BIGINT PRIMARY KEY
);
