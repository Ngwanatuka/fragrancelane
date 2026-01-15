-- Add comprehensive product detail columns
ALTER TABLE products ADD COLUMN longevity VARCHAR(50);
ALTER TABLE products ADD COLUMN sillage VARCHAR(50);
ALTER TABLE products ADD COLUMN main_accords TEXT;
ALTER TABLE products ADD COLUMN best_occasions TEXT;
ALTER TABLE products ADD COLUMN why_you_love_it TEXT;
ALTER TABLE products ADD COLUMN tags TEXT;
