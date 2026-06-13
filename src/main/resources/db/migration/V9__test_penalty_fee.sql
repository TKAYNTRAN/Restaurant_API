-- Test data for penalty fee cancellation
-- Create a reservation that is less than 24 hours away from now
-- Current time: 2026-05-25T11:30:00+07:00
-- Reservation time: 2026-05-25T18:00:00+07:00 (6.5 hours from now - less than 24h)

-- Insert test reservation
INSERT INTO reservations (customer_id, table_id, reservation_time, end_time, number_of_guests, special_requests, status, confirmation_code, created_at, updated_at)
VALUES (2, 1, '2026-05-25T18:00:00', '2026-05-25T20:00:00', 4, 'Test penalty fee', 'CONFIRMED', 'TESTFEE2', '2026-05-25T11:30:00', '2026-05-25T11:30:00');

-- Insert preorder for this reservation
INSERT INTO preorders (reservation_id, total_amount, status, notes, created_at, updated_at)
VALUES ((SELECT id FROM reservations WHERE confirmation_code = 'TESTFEE2'), 500000, 'PENDING', 'Test preorder for penalty fee', '2026-05-25T11:30:00', '2026-05-25T11:30:00');

-- Insert preorder items
INSERT INTO preorder_items (preorder_id, menu_item_id, quantity, unit_price, subtotal, special_instructions)
VALUES (
    (SELECT id FROM preorders WHERE reservation_id = (SELECT id FROM reservations WHERE confirmation_code = 'TESTFEE2')),
    4, 2, 350000, 700000, 'Extra spicy'
);

-- Expected penalty fee calculation:
-- Table price (A01, capacity 4): 100,000 VND
-- 20% of table price: 20,000 VND
-- Preorder total: 500,000 VND
-- 40% of preorder: 200,000 VND
-- Total penalty fee: 220,000 VND
