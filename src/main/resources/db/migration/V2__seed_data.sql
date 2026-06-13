-- Insert admin user (password: admin123)
INSERT INTO users (username, password, full_name, email, role, active)
VALUES ('admin', '$2a$10$x4WdFdElUWITwJnsxq1hmOoJs7yALU4X.GT9hK45kjEoATHeW/Udu', 'Administrator', 'admin@restaurant.com', 'ADMIN', true);

-- Insert areas
INSERT INTO areas (name, description, active) VALUES
('Main Hall', 'Khu vực chính của nhà hàng', true),
('VIP Room', 'Phòng VIP riêng tư', true),
('Outdoor', 'Khu vực ngoài trời', true),
('Private Room', 'Phòng riêng cho nhóm', true);

-- Insert tables
INSERT INTO restaurant_tables (table_number, capacity, area_id, status, active) VALUES
('A01', 2, 1, 'AVAILABLE', true),
('A02', 2, 1, 'AVAILABLE', true),
('A03', 4, 1, 'AVAILABLE', true),
('A04', 4, 1, 'AVAILABLE', true),
('A05', 6, 1, 'AVAILABLE', true),
('A06', 8, 1, 'AVAILABLE', true),
('V01', 4, 2, 'AVAILABLE', true),
('V02', 6, 2, 'AVAILABLE', true),
('V03', 8, 2, 'AVAILABLE', true),
('O01', 2, 3, 'AVAILABLE', true),
('O02', 4, 3, 'AVAILABLE', true),
('P01', 10, 4, 'AVAILABLE', true),
('P02', 12, 4, 'AVAILABLE', true);

-- Insert menu categories
INSERT INTO menu_categories (name, description, display_order, active) VALUES
('Appetizers', 'Món khai vị', 1, true),
('Main Courses', 'Món chính', 2, true),
('Seafood', 'Hải sản tươi sống', 3, true),
('Desserts', 'Tráng miệng', 4, true),
('Beverages', 'Đồ uống', 5, true);

-- Insert menu items
INSERT INTO menu_items (name, description, base_price, category_id, available, active) VALUES
('Spring Rolls', 'Chả giò truyền thống', 85000, 1, true, true),
('Salad Caesar', 'Salad Caesar với sốt đặc biệt', 120000, 1, true, true),
('Grilled Salmon', 'Cá hồi nướng sốt chanh', 280000, 3, true, true),
('Beef Steak', 'Bò bít tết tái với sốt tiêu', 350000, 2, true, true),
('Chicken Pasta', 'Mì Ý sốt kem gà', 180000, 2, true, true),
('Seafood Platter', 'Đĩa hải sản thập cẩm', 450000, 3, true, true),
('Chocolate Lava', 'Bánh sô cô la chảy', 95000, 4, true, true),
('Tiramisu', 'Bánh Tiramisu Ý', 110000, 4, true, true),
('Fresh Juice', 'Nước ép trái cây tươi', 55000, 5, true, true),
('Cocktail', 'Cocktail đặc biệt', 125000, 5, true, true);

-- Insert combos
INSERT INTO combos (name, description, price, available, active) VALUES
('Lunch Special', 'Set trưa: 1 món chính + 1 nước uống', 280000, true, true),
('Dinner Feast', 'Set tối: 2 món chính + 1 tráng miệng + 2 nước uống', 580000, true, true),
('Seafood Deluxe', 'Set hải sản: 3 món hải sản + salad + tráng miệng', 750000, true, true),
('Family Pack', 'Set gia đình: 4 món chính + 4 nước uống + 4 tráng miệng', 950000, true, true);

-- Insert combo items
INSERT INTO combo_items (combo_id, menu_item_id, quantity) VALUES
(1, 4, 1), -- Dinner Feast has Beef Steak
(1, 9, 1), -- Dinner Feast has Fresh Juice
(2, 4, 1), -- Dinner Feast has Beef Steak
(2, 6, 1), -- Dinner Feast has Seafood Platter
(2, 7, 1), -- Dinner Feast has Chocolate Lava
(2, 9, 2), -- Dinner Feast has 2 Fresh Juices
(3, 3, 1), -- Seafood Deluxe has Grilled Salmon
(3, 6, 1), -- Seafood Deluxe has Seafood Platter
(3, 2, 1), -- Seafood Deluxe has Salad Caesar
(3, 7, 1), -- Seafood Deluxe has Chocolate Lava
(4, 4, 2), -- Family Pack has 2 Beef Steaks
(4, 5, 2), -- Family Pack has 2 Chicken Pastas
(4, 7, 4), -- Family Pack has 4 Chocolate Lavas
(4, 9, 4); -- Family Pack has 4 Fresh Juices
