--liquibase formatted sql

--changeset lovro:1

CREATE TABLE restaurant (
    id VARCHAR(64) PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    address VARCHAR(200) NOT NULL,
    lat DOUBLE PRECISION NOT NULL,
    lon DOUBLE PRECISION NOT NULL,
    city VARCHAR(50),
    opening_hours VARCHAR(500),
    price NUMERIC(10,2),
    phone VARCHAR(30),
    version BIGINT NOT NULL DEFAULT 0
);

--rollback DROP TABLE restaurant

--changeset lovro:2

CREATE TABLE menu (
    restaurant_id VARCHAR(64) NOT NULL REFERENCES restaurant(id),
    dish VARCHAR(300) NOT NULL
);

--rollback DROP TABLE MENU


--changeset lovro:3

CREATE TABLE features (
    restaurant_id VARCHAR(64) NOT NULL REFERENCES restaurant(id),
    feature VARCHAR(300) NOT NULL
);

--rollback DROP TABLE features

--changeset lovro:4
CREATE INDEX idx_restaurant_city ON restaurant (city);
--rollback DROP INDEX idx_restaurant_city

--changeset lovro:5
ALTER TABLE restaurant ALTER COLUMN phone TYPE VARCHAR(100);
--rollback ALTER TABLE restaurant ALTER COLUMN phone TYPE VARCHAR(30)