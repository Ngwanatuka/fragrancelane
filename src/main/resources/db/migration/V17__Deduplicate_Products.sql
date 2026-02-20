-- 1. Delete duplicate products, keeping the one with the lowest ID
DELETE t1 FROM products t1
INNER JOIN products t2 
WHERE 
    t1.id > t2.id AND 
    t1.name = t2.name AND 
    (t1.brand = t2.brand OR (t1.brand IS NULL AND t2.brand IS NULL));

-- 2. Add unique constraint to prevent future duplicates
-- Using name and brand to enforce uniqueness
ALTER TABLE products ADD CONSTRAINT unique_product_name_brand UNIQUE (name, brand);
