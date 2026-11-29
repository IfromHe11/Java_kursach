INSERT INTO brands(name) VALUES ('Toyota');
INSERT INTO brands(name) VALUES ('Volkswagen');
INSERT INTO brands(name) VALUES ('Geely');

INSERT INTO cars(brand_id, model, trim_level, price, status)
SELECT id, 'Camry', 'Comfort', 125000.00, 'AVAILABLE' FROM brands WHERE name = 'Toyota';
INSERT INTO cars(brand_id, model, trim_level, price, status)
SELECT id, 'Tiguan', 'Status', 139500.00, 'AVAILABLE' FROM brands WHERE name = 'Volkswagen';
INSERT INTO cars(brand_id, model, trim_level, price, status)
SELECT id, 'Monjaro', 'Flagship', 148900.00, 'AVAILABLE' FROM brands WHERE name = 'Geely';

