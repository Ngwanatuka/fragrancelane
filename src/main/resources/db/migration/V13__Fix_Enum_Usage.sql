-- Fix Enum values to match Java Enums
-- Season: 'All Year' -> 'ALL_SEASONS'
-- TimeOfDay: 'Anytime' -> 'ALL_DAY'

UPDATE products
SET 
    season = 'ALL_SEASONS',
    time_of_day = 'ALL_DAY'
WHERE name = 'Live Test Product';

-- Also ensure any other rows are correct if they exist (safe update)
UPDATE products SET season = 'ALL_SEASONS' WHERE season = 'All Year';
UPDATE products SET time_of_day = 'ALL_DAY' WHERE time_of_day = 'Anytime';
