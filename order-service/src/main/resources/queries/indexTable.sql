CREATE INDEX idx_orders_created_at_desc 
ON orders.orders (created_at DESC);

CREATE INDEX idx_orders_covering 
ON orders.orders (user_id, created_at DESC) 
INCLUDE (order_number, total_price); -- Chỉ áp dụng cho PostgreSQL

EXPLAIN ANALYZE 
SELECT * FROM orders.orders 
WHERE user_id = 100 
ORDER BY created_at DESC 
LIMIT 20;