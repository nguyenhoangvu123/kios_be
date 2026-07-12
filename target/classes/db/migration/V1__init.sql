-- pgcrypto: dùng crypt()/gen_salt() để sinh bcrypt hash trực tiếp trong seed
-- migration (V2), không phải hardcode hash tính sẵn từ tool ngoài.
CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE users (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    username      VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    name          VARCHAR(100) NOT NULL,
    role          VARCHAR(20) NOT NULL
);

CREATE TABLE categories (
    key   VARCHAR(50) PRIMARY KEY,
    label VARCHAR(100) NOT NULL,
    icon  VARCHAR(20) NOT NULL,
    fg    VARCHAR(20) NOT NULL,
    bg    VARCHAR(20) NOT NULL
);

CREATE TABLE tables (
    id   VARCHAR(50) PRIMARY KEY,
    name VARCHAR(100) NOT NULL
);

-- category không phải khoá ngoại: cố ý không ràng buộc REFERENCES categories(key)
-- để xoá danh mục không cascade/không bị chặn (mục 5.3 API_SPEC.md).
CREATE TABLE products (
    id       VARCHAR(50) PRIMARY KEY,
    name     VARCHAR(200) NOT NULL,
    price    BIGINT NOT NULL CHECK (price >= 0),
    category VARCHAR(50) NOT NULL,
    image    VARCHAR(20)
);

CREATE TABLE store_settings (
    id             BIGINT PRIMARY KEY,
    vat_rate       INT NOT NULL CHECK (vat_rate BETWEEN 0 AND 100),
    store_name     VARCHAR(200) NOT NULL,
    store_tagline  VARCHAR(200),
    store_address  VARCHAR(300),
    store_tax_code VARCHAR(50),
    store_phone    VARCHAR(30)
);

CREATE TABLE orders (
    id            VARCHAR(50) PRIMARY KEY,
    customer_name VARCHAR(200),
    table_name    VARCHAR(100) NOT NULL,
    order_type    VARCHAR(20) NOT NULL,
    total         BIGINT NOT NULL CHECK (total >= 0),
    order_status  VARCHAR(20) NOT NULL,
    payment_status VARCHAR(20) NOT NULL,
    payment_method VARCHAR(20) NOT NULL,
    created_at    TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_orders_created_at ON orders (created_at DESC);
CREATE INDEX idx_orders_order_status ON orders (order_status);
CREATE INDEX idx_orders_payment_status ON orders (payment_status);

-- Bảng con của orders, snapshot name/price tại thời điểm đặt — không FK sang
-- products (mục 1.4 API_SPEC.md).
CREATE TABLE order_items (
    id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    order_id   VARCHAR(50) NOT NULL REFERENCES orders (id) ON DELETE CASCADE,
    item_index INT NOT NULL,
    product_id VARCHAR(50) NOT NULL,
    name       VARCHAR(200) NOT NULL,
    price      BIGINT NOT NULL CHECK (price >= 0),
    quantity   INT NOT NULL CHECK (quantity > 0),
    note       TEXT
);

CREATE INDEX idx_order_items_order_id ON order_items (order_id);