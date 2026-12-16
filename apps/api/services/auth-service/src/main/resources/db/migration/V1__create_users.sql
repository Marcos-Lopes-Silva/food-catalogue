CREATE TABLE users (
    id       UUID PRIMARY KEY,
    name     VARCHAR(255),
    email    VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role     VARCHAR(50)  NOT NULL CHECK (role IN ('ROLE_ADMIN', 'ROLE_GESTOR', 'ROLE_CLIENTE'))
);
