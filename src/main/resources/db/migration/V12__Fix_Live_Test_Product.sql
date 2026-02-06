-- Fix the scent_notes to be valid JSON and ensure the product is seasonal
UPDATE products
SET 
    scent_notes = '{"top": ["Test Note"], "heart": ["Test Note"], "base": ["Test Note"]}',
    seasonal = TRUE
WHERE name = 'Live Test Product';
