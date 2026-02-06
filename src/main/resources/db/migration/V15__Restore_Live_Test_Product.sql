-- Ensure 'Exclusive Test' category exists or insert it
INSERT INTO categories (name, description)
SELECT 'Exclusive Test', 'Special products for live testing'
WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = 'Exclusive Test');

-- Insert the R10 test product linked to the category
INSERT INTO products (
    name, 
    brand, 
    price, 
    description, 
    image_url, 
    scent_notes, 
    stock_quantity, 
    category_id, 
    active, 
    seasonal, 
    season, 
    time_of_day, 
    fragrance_type,
    longevity,
    sillage,
    main_accords,
    best_occasions,
    why_you_love_it,
    tags
)
SELECT 
    'Live Test Product',
    'Tester Brand',
    10.00,
    'A cheap product for testing live payments.',
    'https://placehold.co/600x400/png?text=Test+Product',
    'Test Notes',
    100,
    id,
    TRUE,
    FALSE,
    'ALL_SEASONS', -- Updated from 'All Year' to match V13
    'ALL_DAY',     -- Updated from 'Anytime' to match V13
    'Eau de Test',
    'Moderate',
    'Moderate',
    'Fresh, Clean',
    'Testing',
    'Perfect for verifying payment gateways.',
    'test, live, cheap'
FROM categories 
WHERE name = 'Exclusive Test'
LIMIT 1;
