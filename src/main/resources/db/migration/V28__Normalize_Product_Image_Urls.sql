-- Normalize hardcoded fragrancelane.online upload URLs to domain-independent relative paths
UPDATE products
SET image_url = REPLACE(
    REPLACE(image_url, 'https://fragrancelane.online/uploads/', '/uploads/'),
    'http://fragrancelane.online/uploads/', '/uploads/'
)
WHERE image_url LIKE '%fragrancelane.online/uploads/%';
