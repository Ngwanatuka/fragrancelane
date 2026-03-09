UPDATE products SET image_url = REPLACE(image_url, '.webp', '.jpg') WHERE image_url LIKE '%.webp';
