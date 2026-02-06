-- Remove the test product
DELETE FROM products WHERE name = 'Live Test Product';

-- Remove the test category if it is empty (which it should be if only the test product was in it)
DELETE FROM categories 
WHERE name = 'Exclusive Test' 
AND NOT EXISTS (SELECT 1 FROM products WHERE category_id = categories.id);
