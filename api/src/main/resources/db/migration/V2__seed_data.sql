-- Seed Data

INSERT INTO products (id, code, name, price) VALUES
(1, 'PROD-001', 'Wooden Table', 750.00),
(2, 'PROD-002', 'Wooden Chair', 320.00),
(3, 'PROD-003', 'Small Cabinet', 1200.00);

INSERT INTO raw_materials (id, code, name, stock_quantity) VALUES
(1, 'RAW-001', 'Pine Wood', 500.0000),
(2, 'RAW-002', 'Steel Screw 5mm', 10000.0000),
(3, 'RAW-003', 'Matte Varnish', 120.5000),
(4, 'RAW-004', 'Industrial Glue', 80.0000);

INSERT INTO product_components (product_id, raw_material_id, quantity_required) VALUES
(1, 1, 15.0000),
(1, 2, 40.0000),
(1, 3, 1.2000),
(2, 1, 6.5000),
(2, 2, 18.0000),
(2, 3, 0.5000),
(3, 1, 22.0000),
(3, 2, 55.0000),
(3, 3, 2.0000),
(3, 4, 0.8000);
