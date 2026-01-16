-- Add payment tracking fields to orders table
ALTER TABLE orders ADD COLUMN payment_id VARCHAR(255);
ALTER TABLE orders ADD COLUMN payment_method VARCHAR(50);
ALTER TABLE orders ADD COLUMN payment_status VARCHAR(50) DEFAULT 'PENDING';
