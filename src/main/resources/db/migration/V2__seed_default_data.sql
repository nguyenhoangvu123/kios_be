-- Tài khoản quản lý mặc định (username: admin / password: 123456)
-- crypt()/gen_salt('bf') sinh bcrypt hash tương thích với BCryptPasswordEncoder
-- phía Java (cùng định dạng $2a$).
INSERT INTO users (username, password_hash, name, role)
VALUES ('admin', crypt('123456', gen_salt('bf', 10)), 'Quản lý', 'admin');

-- Danh mục mẫu, khớp SAMPLE_CATEGORIES trong kios/src/data/store.js
INSERT INTO categories (key, label, icon, fg, bg) VALUES
    ('com', 'Cơm', '🍚', '#b06a00', '#fff2d6'),
    ('pho', 'Phở & Bún', '🍜', '#2D5BFF', '#e6edff'),
    ('mi', 'Mì & Hủ Tiếu', '🍝', '#0f9b78', '#dcf4ec'),
    ('khaivi', 'Khai Vị', '🥢', '#15a34a', '#e1f6e8'),
    ('douong', 'Đồ Uống', '🥤', '#7c4dff', '#ece5ff');

-- Món ăn mẫu, khớp SAMPLE_PRODUCTS trong kios/src/data/store.js
INSERT INTO products (id, name, price, category, image) VALUES
    ('pho-bo', 'Phở bò tái', 55000, 'pho', '🍜'),
    ('pho-ga', 'Phở gà', 50000, 'pho', '🍜'),
    ('bun-bo', 'Bún bò Huế', 60000, 'pho', '🍲'),
    ('bun-cha', 'Bún chả', 45000, 'pho', '🍢'),
    ('com-tam', 'Cơm tấm sườn', 50000, 'com', '🍚'),
    ('com-ga', 'Cơm gà xối mỡ', 55000, 'com', '🍗'),
    ('com-suon', 'Cơm sườn trứng', 48000, 'com', '🍳'),
    ('hu-tieu', 'Hủ tiếu Nam Vang', 50000, 'mi', '🍜'),
    ('mi-xao', 'Mì xào bò', 55000, 'mi', '🍝'),
    ('goi-cuon', 'Gỏi cuốn', 35000, 'khaivi', '🥢'),
    ('cha-gio', 'Chả giò', 40000, 'khaivi', '🍤'),
    ('canh-chua', 'Canh chua cá', 65000, 'khaivi', '🐟'),
    ('tra-da', 'Trà đá', 5000, 'douong', '🧊'),
    ('tra-tac', 'Trà tắc', 15000, 'douong', '🍋'),
    ('cafe', 'Cà phê sữa đá', 25000, 'douong', '☕'),
    ('nuoc-ngot', 'Nước ngọt', 15000, 'douong', '🥤');

-- Bàn mặc định, khớp SAMPLE_TABLES trong kios/src/data/store.js
INSERT INTO tables (id, name) VALUES
    ('t1', 'Bàn 1'),
    ('t2', 'Bàn 2'),
    ('t3', 'Bàn 3'),
    ('t4', 'Bàn 4'),
    ('t5', 'Bàn 5'),
    ('t6', 'Bàn 6'),
    ('t7', 'Bàn 7'),
    ('t8', 'Bàn 8');

-- Cấu hình quán mặc định — chỉ 1 row duy nhất (id cố định = 1), khớp
-- DEFAULT_SETTINGS trong kios/src/data/store.js
INSERT INTO store_settings (id, vat_rate, store_name, store_tagline, store_address, store_tax_code, store_phone)
VALUES (1, 8, 'Cô Na', 'Quán cơm · phở · bún', '128 Lê Lợi, Q.1, TP.HCM', '0312345678', '0909 123 456');