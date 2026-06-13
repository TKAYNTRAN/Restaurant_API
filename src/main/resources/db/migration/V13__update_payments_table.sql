
ALTER TABLE payments DROP CONSTRAINT IF EXISTS payments_reservation_id_key;


ALTER TABLE payments ALTER COLUMN reservation_id DROP NOT NULL;


ALTER TABLE payments ADD COLUMN IF NOT EXISTS bill_id BIGINT;

ALTER TABLE payments ADD CONSTRAINT fk_payments_bill 
    FOREIGN KEY (bill_id) REFERENCES bills(id) ON DELETE CASCADE;


CREATE INDEX IF NOT EXISTS idx_payments_bill_id ON payments(bill_id);
