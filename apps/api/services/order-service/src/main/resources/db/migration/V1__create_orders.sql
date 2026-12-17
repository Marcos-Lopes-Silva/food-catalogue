CREATE TABLE orders (
    id            UUID PRIMARY KEY,
    user_id       UUID,
    customer_name VARCHAR(255),
    customer_tel  VARCHAR(255),
    total_price   NUMERIC(10, 2),
    created_at    TIMESTAMP(6) WITH TIME ZONE NOT NULL,
    updated_at    TIMESTAMP(6) WITH TIME ZONE NOT NULL
);

CREATE INDEX idx_orders_user_id ON orders (user_id);

CREATE TABLE order_item (
    id         UUID PRIMARY KEY,
    order_id   UUID           NOT NULL REFERENCES orders (id),
    product_id UUID           NOT NULL,
    name       VARCHAR(255)   NOT NULL,
    price      NUMERIC(10, 2) NOT NULL,
    quantity   INTEGER        NOT NULL CHECK (quantity > 0)
);

CREATE INDEX idx_order_item_order_id ON order_item (order_id);
