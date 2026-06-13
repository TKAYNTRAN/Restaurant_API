
INSERT INTO reservations (customer_id, table_id, reservation_time, end_time, number_of_guests, special_requests, status, confirmation_code, created_at, updated_at)
VALUES (2, 1, '2026-05-25T18:00:00', '2026-05-25T20:00:00', 4, 'Test penalty fee v2', 'CONFIRMED', 'TESTFEE3', '2026-05-25T11:50:00', '2026-05-25T11:50:00');


INSERT INTO preorders (reservation_id, total_amount, status, notes, created_at, updated_at)
VALUES ((SELECT id FROM reservations WHERE confirmation_code = 'TESTFEE3'), 500000, 'PENDING', 'Test preorder for penalty fee v2', '2026-05-25T11:50:00', '2026-05-25T11:50:00');


INSERT INTO preorder_items (preorder_id, menu_item_id, quantity, unit_price, subtotal, special_instructions)
VALUES (
    (SELECT id FROM preorders WHERE reservation_id = (SELECT id FROM reservations WHERE confirmation_code = 'TESTFEE3')),
    4, 2, 350000, 700000, 'Extra spicy'
);

