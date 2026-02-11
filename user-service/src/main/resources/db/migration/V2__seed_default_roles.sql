INSERT INTO roles (name, description)
VALUES
  ('customer', 'Default customer role'),
  ('admin', 'System administrator role')
ON DUPLICATE KEY UPDATE
  description = VALUES(description);