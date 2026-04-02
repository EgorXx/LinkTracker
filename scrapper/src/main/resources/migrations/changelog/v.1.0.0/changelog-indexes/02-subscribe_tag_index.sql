--liquibase formatted sql

--changeset egor.sorokin:create-subscribe-tag-index labels:indexes
CREATE INDEX subscribe_tag_index ON subscribe_tag (tag);
