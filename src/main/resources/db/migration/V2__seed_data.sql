-- ============================================================
--  V2__seed_data.sql — Initial seed data
-- ============================================================
--  Seed data for development and staging environments.
--  Admin user password = "Admin@1234" (BCrypt hash below)
--  Generate BCrypt: https://bcrypt-generator.com/ or
--    new BCryptPasswordEncoder(12).encode("Admin@1234")
-- ============================================================

-- Seed admin user
INSERT INTO users (name, email, password, phone, enabled, deleted, created_at, updated_at, created_by)
VALUES (
    'Admin User',
    'admin@smartstore.com',
    '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewFX7VmvGV8J8zDu', -- Admin@1234
    '+1234567890',
    TRUE,
    FALSE,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    'system'
);

INSERT INTO user_roles (user_id, role)
SELECT id, 'ROLE_ADMIN' FROM users WHERE email = 'admin@smartstore.com';

INSERT INTO user_roles (user_id, role)
SELECT id, 'ROLE_USER' FROM users WHERE email = 'admin@smartstore.com';

-- Seed categories
INSERT INTO categories (name, description, created_at, updated_at, created_by) VALUES
('Electronics',   'Gadgets and electronic devices',     CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'system'),
('Clothing',      'Fashion and apparel',                CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'system'),
('Books',         'Books and educational materials',    CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'system'),
('Home & Garden', 'Home improvement and garden tools',  CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'system');

-- Sub-categories
INSERT INTO categories (name, description, parent_id, created_at, updated_at, created_by) VALUES
('Smartphones', 'Mobile phones and accessories', (SELECT id FROM categories WHERE name='Electronics'),  CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'system'),
('Laptops',     'Laptops and notebooks',         (SELECT id FROM categories WHERE name='Electronics'),  CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'system'),
('Men''s Wear', 'Clothing for men',              (SELECT id FROM categories WHERE name='Clothing'),     CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'system'),
('Fiction',     'Novels and fiction books',      (SELECT id FROM categories WHERE name='Books'),        CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'system');

-- Seed products
INSERT INTO products (name, description, price, stock_quantity, active, deleted, version, category_id, created_at, updated_at, created_by)
VALUES
('iPhone 15 Pro',     'Apple flagship smartphone with titanium body',       999.99,  50, TRUE, FALSE, 0, (SELECT id FROM categories WHERE name='Smartphones'), CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'system'),
('Samsung Galaxy S24','Android flagship with AI features',                  849.99,  75, TRUE, FALSE, 0, (SELECT id FROM categories WHERE name='Smartphones'), CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'system'),
('MacBook Pro M3',    'Apple laptop with M3 chip, 16GB RAM',               2499.00,  30, TRUE, FALSE, 0, (SELECT id FROM categories WHERE name='Laptops'),     CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'system'),
('Dell XPS 15',       'Premium Windows laptop with OLED display',          1799.00,  25, TRUE, FALSE, 0, (SELECT id FROM categories WHERE name='Laptops'),     CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'system'),
('Clean Code',        'A Handbook of Agile Software Craftsmanship by R.C. Martin', 39.99, 200, TRUE, FALSE, 0, (SELECT id FROM categories WHERE name='Fiction'), CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'system');
