CREATE TABLE product (
    id          UUID PRIMARY KEY,
    name        VARCHAR(255)   NOT NULL,
    description VARCHAR(2000),
    image_url   VARCHAR(1000),
    price       NUMERIC(10, 2) NOT NULL CHECK (price > 0),
    available   BOOLEAN        NOT NULL DEFAULT TRUE
);
