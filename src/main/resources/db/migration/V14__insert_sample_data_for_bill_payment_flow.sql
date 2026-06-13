-- Insert sample data for testing Reservation -> Bill -> Payment flow
-- Based on existing data from V1-V8 migrations
-- Using existing user id = 2

-- 1. Insert sample reservation (PENDING - user will complete it via API)
-- Using existing table A03 (capacity 4, area Main Hall, price 100000 from V8)
-- Using existing user id = 2
INSERT INTO reservations (customer_id, table_id, reservation_time, end_time, number_of_guests, special_requests, status, confirmation_code, created_at, updated_at)
SELECT 
    2,
    (SELECT id FROM restaurant_tables WHERE table_number = 'A03' LIMIT 1),
    NOW() + INTERVAL '1 day',
    NOW() + INTERVAL '1 day' + INTERVAL '2 hours',
    4,
    'Window seat please',
    'PENDING',
    'TEST1234',
    NOW(),
    NOW()
WHERE NOT EXISTS (
    SELECT 1 FROM reservations WHERE confirmation_code = 'TEST1234'
);

-- 3. Insert sample preorder (PENDING - user can add items via API)
INSERT INTO preorders (reservation_id, total_amount, status, notes, created_at, updated_at)
SELECT 
    (SELECT id FROM reservations WHERE confirmation_code = 'TEST1234' LIMIT 1),
    0.00,
    'PENDING',
    'Sample preorder for testing',
    NOW(),
    NOW()
WHERE NOT EXISTS (
    SELECT 1 FROM preorders WHERE reservation_id = (SELECT id FROM reservations WHERE confirmation_code = 'TEST1234' LIMIT 1)
);

-- 4. Insert preorder items (using existing menu items from V2)
-- Beef Steak (id=4, price=350000) x 2 = 700000
INSERT INTO preorder_items (preorder_id, menu_item_id, quantity, unit_price, subtotal, special_instructions)
SELECT 
    (SELECT id FROM preorders WHERE reservation_id = (SELECT id FROM reservations WHERE confirmation_code = 'TEST1234' LIMIT 1)),
    4, 2, 350000, 700000, 'Medium rare'
WHERE NOT EXISTS (
    SELECT 1 FROM preorder_items WHERE preorder_id = (SELECT id FROM preorders WHERE reservation_id = (SELECT id FROM reservations WHERE confirmation_code = 'TEST1234' LIMIT 1) LIMIT 1)
);

-- Update preorder total amount
UPDATE preorders
SET total_amount = 700000
WHERE reservation_id = (SELECT id FROM reservations WHERE confirmation_code = 'TEST1234' LIMIT 1);

-- Note: User will update reservation status to COMPLETED to trigger bill creation
-- Then make payments via API
