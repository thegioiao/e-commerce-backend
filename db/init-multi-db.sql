-- Tạo database
CREATE DATABASE order_service;
CREATE DATABASE product_service;
CREATE DATABASE payment_service;
CREATE DATABASE inventory_service;

-- Tạo user cho từng service
CREATE USER order_user WITH PASSWORD 'order_pass';
CREATE USER product_user WITH PASSWORD 'product_pass';
CREATE USER payment_user WITH PASSWORD 'payment_pass';
CREATE USER inventory_user WITH PASSWORD 'inventory_pass';

-- Gán quyền database
GRANT ALL PRIVILEGES ON DATABASE order_service TO admin;
GRANT ALL PRIVILEGES ON DATABASE product_service TO admin;
GRANT ALL PRIVILEGES ON DATABASE payment_service TO admin;
GRANT ALL PRIVILEGES ON DATABASE inventory_service TO admin;

-- Gán quyền cho từng service
GRANT ALL PRIVILEGES ON DATABASE order_service TO order_user;
GRANT ALL PRIVILEGES ON DATABASE product_service TO product_user;
GRANT ALL PRIVILEGES ON DATABASE payment_service TO payment_user;
GRANT ALL PRIVILEGES ON DATABASE inventory_service TO inventory_user;

-- Chặn user nhìn database khác
REVOKE CONNECT ON DATABASE order_service FROM PUBLIC;
REVOKE CONNECT ON DATABASE product_service FROM PUBLIC;
REVOKE CONNECT ON DATABASE payment_service FROM PUBLIC;
REVOKE CONNECT ON DATABASE inventory_service FROM PUBLIC;

GRANT CONNECT ON DATABASE order_service TO order_user;
GRANT CONNECT ON DATABASE product_service TO product_user;
GRANT CONNECT ON DATABASE payment_service TO payment_user;
GRANT CONNECT ON DATABASE inventory_service TO inventory_user;

-- Chuyển sang từng database để tạo schema
\connect order_service
CREATE SCHEMA order_service AUTHORIZATION order_user;
ALTER ROLE order_user IN DATABASE order_service SET search_path TO order_service;
CREATE SCHEMA orders AUTHORIZATION order_user;
ALTER ROLE order_user IN DATABASE order_service SET search_path TO orders;

\connect product_service
CREATE SCHEMA product_service AUTHORIZATION product_user;
ALTER ROLE product_user IN DATABASE product_service SET search_path TO product_service;

\connect payment_service
CREATE SCHEMA payment_service AUTHORIZATION payment_user;
ALTER ROLE payment_user IN DATABASE payment_service SET search_path TO payment_service;


\connect inventory_service
CREATE SCHEMA inventory_service AUTHORIZATION inventory_user;
ALTER ROLE inventory_user IN DATABASE inventory_service SET search_path TO inventory_service;
