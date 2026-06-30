-- ============================================================
--  V1__init_schema.sql — Flyway Migration
-- ============================================================
--  Flyway tracks which migrations have run in the "flyway_schema_history" table.
--  Migrations run in version order and are NEVER re-run.
--  If a migration file changes after running → Flyway will fail (checksum mismatch).
--  This enforces immutable migration history — safe, reproducible deployments.
--
--  Naming: V{version}__{description}.sql
--    V1__init_schema.sql
--    V2__add_product_index.sql
--    V3__add_user_address.sql
-- ============================================================

-- Users table
CREATE TABLE IF NOT EXISTS users (
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(100)  NOT NULL,
    email       VARCHAR(150)  NOT NULL UNIQUE,
    password    VARCHAR(255)  NOT NULL,
    phone       VARCHAR(20)   NOT NULL,
    enabled     BOOLEAN       NOT NULL DEFAULT TRUE,
    deleted     BOOLEAN       NOT NULL DEFAULT FALSE,
    created_at  TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by  VARCHAR(150),
    updated_by  VARCHAR(150)
);

CREATE INDEX idx_users_email ON users(email);

-- User roles (element collection)
CREATE TABLE IF NOT EXISTS user_roles (
    user_id BIGINT      NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    role    VARCHAR(50) NOT NULL,
    PRIMARY KEY (user_id, role)
);

-- Categories
CREATE TABLE IF NOT EXISTS categories (
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(500),
    parent_id   BIGINT REFERENCES categories(id) ON DELETE SET NULL,
    created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by  VARCHAR(150),
    updated_by  VARCHAR(150)
);

-- Products
CREATE TABLE IF NOT EXISTS products (
    id              BIGSERIAL PRIMARY KEY,
    name            VARCHAR(200)   NOT NULL,
    description     VARCHAR(2000),
    price           NUMERIC(10,2)  NOT NULL,
    stock_quantity  INT            NOT NULL DEFAULT 0,
    image_url       VARCHAR(500),
    active          BOOLEAN        NOT NULL DEFAULT TRUE,
    deleted         BOOLEAN        NOT NULL DEFAULT FALSE,
    version         BIGINT         NOT NULL DEFAULT 0,
    category_id     BIGINT         NOT NULL REFERENCES categories(id),
    created_at      TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by      VARCHAR(150),
    updated_by      VARCHAR(150)
);

CREATE INDEX idx_products_name       ON products(name);
CREATE INDEX idx_products_category   ON products(category_id);
CREATE INDEX idx_products_price      ON products(price);

-- Orders
CREATE TABLE IF NOT EXISTS orders (
    id               BIGSERIAL PRIMARY KEY,
    order_number     VARCHAR(50)    NOT NULL UNIQUE,
    status           VARCHAR(30)    NOT NULL DEFAULT 'PENDING',
    total_amount     NUMERIC(10,2)  NOT NULL,
    user_id          BIGINT         NOT NULL REFERENCES users(id),
    notes            VARCHAR(500),
    -- Embedded ShippingAddress columns
    shipping_street  VARCHAR(255),
    shipping_city    VARCHAR(100),
    shipping_state   VARCHAR(100),
    shipping_zip_code VARCHAR(20),
    shipping_country VARCHAR(100),
    created_at       TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at       TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by       VARCHAR(150),
    updated_by       VARCHAR(150)
);

CREATE INDEX idx_orders_user_id ON orders(user_id);
CREATE INDEX idx_orders_status  ON orders(status);

-- Order Items
CREATE TABLE IF NOT EXISTS order_items (
    id          BIGSERIAL     PRIMARY KEY,
    order_id    BIGINT        NOT NULL REFERENCES orders(id) ON DELETE CASCADE,
    product_id  BIGINT        NOT NULL REFERENCES products(id),
    quantity    INT           NOT NULL,
    unit_price  NUMERIC(10,2) NOT NULL,
    created_at  TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by  VARCHAR(150),
    updated_by  VARCHAR(150)
);
