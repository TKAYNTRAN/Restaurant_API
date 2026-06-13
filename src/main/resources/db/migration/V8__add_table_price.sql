-- Add price column to restaurant_tables
ALTER TABLE restaurant_tables
    ADD COLUMN price DECIMAL(10,2) NOT NULL DEFAULT 0;

-- Update existing tables with default prices based on capacity
UPDATE restaurant_tables SET price = 50000 WHERE capacity = 2;
UPDATE restaurant_tables SET price = 100000 WHERE capacity = 4;
UPDATE restaurant_tables SET price = 150000 WHERE capacity = 6;
UPDATE restaurant_tables SET price = 200000 WHERE capacity = 8;
UPDATE restaurant_tables SET price = 250000 WHERE capacity = 10;
UPDATE restaurant_tables SET price = 300000 WHERE capacity = 12;
