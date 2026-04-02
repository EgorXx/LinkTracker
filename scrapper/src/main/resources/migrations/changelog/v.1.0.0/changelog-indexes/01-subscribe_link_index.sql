--liquibase formatted sql

--changeset egor.sorokin:create-subscribe-link-index labels:indexes
CREATE INDEX subscribe_link_index ON subscribe (link_id);
