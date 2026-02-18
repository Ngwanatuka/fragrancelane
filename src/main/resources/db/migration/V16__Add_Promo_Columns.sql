ALTER TABLE orders 
ADD COLUMN promo_code VARCHAR(255),
ADD COLUMN discount_amount DECIMAL(19, 2);
