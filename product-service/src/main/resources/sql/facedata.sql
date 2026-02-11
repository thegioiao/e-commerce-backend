
use product_service;

-- select * from categories;
-- ============================================
-- INIT
-- ============================================
SET FOREIGN_KEY_CHECKS = 0;
SET UNIQUE_CHECKS = 0;
SET SQL_SAFE_UPDATES = 0;

-- ============================================
-- CATEGORY
-- ============================================
TRUNCATE TABLE categories;

INSERT INTO categories (id, name, slug) VALUES
(1, 'Electronics', 'electronics'),
(2, 'Smartphones', 'smartphones'),
(3, 'Laptops', 'laptops'),
(4, 'Fashion', 'fashion'),
(5, 'Shoes', 'shoes'),
(6, 'Home Appliances', 'home-appliances'),
(7, 'Gaming', 'gaming'),
(8, 'Books', 'books'),
(9, 'Health & Beauty', 'health-beauty'),
(10, 'Accessories', 'accessories');

ALTER TABLE categories AUTO_INCREMENT = 11;

-- ============================================
-- PRODUCTS (1000 rows)
-- ============================================
TRUNCATE TABLE products;

INSERT INTO products (id, name, description, price, quantity, slug, category_id)
SELECT 
  n,
  CONCAT(
    CASE FLOOR(RAND() * 5)
      WHEN 0 THEN 'Premium '
      WHEN 1 THEN 'New '
      WHEN 2 THEN 'Pro '
      WHEN 3 THEN 'Ultra '
      ELSE ''
    END,
    CASE FLOOR(RAND() * 5)
      WHEN 0 THEN 'Phone '
      WHEN 1 THEN 'Laptop '
      WHEN 2 THEN 'Headphone '
      WHEN 3 THEN 'Sneaker '
      ELSE 'Device '
    END,
    n
  ),
  CONCAT('High quality product number ', n),
  ROUND(RAND() * 900 + 100, 2),
  FLOOR(RAND() * 200 + 1),
  CONCAT('product-', n),
  FLOOR(RAND() * 10 + 1)
FROM (
  SELECT @row := @row + 1 AS n
  FROM (SELECT 0 UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4
        UNION ALL SELECT 5 UNION ALL SELECT 6 UNION ALL SELECT 7 UNION ALL SELECT 8 UNION ALL SELECT 9) a,
       (SELECT 0 UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4
        UNION ALL SELECT 5 UNION ALL SELECT 6 UNION ALL SELECT 7 UNION ALL SELECT 8 UNION ALL SELECT 9) b,
       (SELECT 0 UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4
        UNION ALL SELECT 5 UNION ALL SELECT 6 UNION ALL SELECT 7 UNION ALL SELECT 8 UNION ALL SELECT 9) c,
       (SELECT @row := 0) r
) numbers
WHERE n <= 1000;

ALTER TABLE products AUTO_INCREMENT = 1001;

-- ============================================
-- PRODUCT VARIANTS (2–3 variants per product)
-- ============================================
TRUNCATE TABLE product_variants;

INSERT INTO product_variants (sku, price, discount, product_id)
SELECT
  CONCAT('SKU-', p.id, '-', v.n),
  ROUND(p.price + RAND() * 300, 2),
  ROUND(RAND() * 50, 2),
  p.id
FROM products p
JOIN (
  SELECT 1 AS n UNION ALL SELECT 2 UNION ALL SELECT 3
) v
WHERE v.n <= FLOOR(RAND() * 2 + 2);

-- ============================================
-- PRODUCT IMAGES (~100 products x 4 images)
-- ============================================
TRUNCATE TABLE product_images;

INSERT INTO product_images (url, is_main, sort_order, product_id)
SELECT
  CONCAT(
    'https://picsum.photos/seed/',
    REPLACE(p.slug, '-', ''),
    i.n,
    '/600/600'
  ),
  IF(i.n = 1, TRUE, FALSE),
  i.n,
  p.id
FROM products p
JOIN (
  SELECT 1 AS n UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4
) i
WHERE p.id <= 100;

ALTER TABLE product_images AUTO_INCREMENT = 401;

-- ============================================
-- ENABLE CONSTRAINTS
-- ============================================
SET FOREIGN_KEY_CHECKS = 1;
SET UNIQUE_CHECKS = 1;
