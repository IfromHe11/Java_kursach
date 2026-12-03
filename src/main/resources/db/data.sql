MERGE INTO brands(name) KEY(name) VALUES ('Toyota');
MERGE INTO brands(name) KEY(name) VALUES ('Volkswagen');
MERGE INTO brands(name) KEY(name) VALUES ('Geely');
MERGE INTO brands(name) KEY(name) VALUES ('Audi');
MERGE INTO brands(name) KEY(name) VALUES ('BMW');
MERGE INTO brands(name) KEY(name) VALUES ('SEAT');
MERGE INTO brands(name) KEY(name) VALUES ('Mercedes-Benz');

INSERT INTO cars(brand_id, model, trim_level, price, status)
SELECT b.id, 'Camry', 'Comfort', 125000.00, 'AVAILABLE'
FROM brands b
WHERE b.name = 'Toyota'
  AND NOT EXISTS (SELECT 1 FROM cars c WHERE c.brand_id = b.id AND c.model = 'Camry' AND c.trim_level = 'Comfort');

INSERT INTO cars(brand_id, model, trim_level, price, status)
SELECT b.id, 'Tiguan', 'Status', 139500.00, 'AVAILABLE'
FROM brands b
WHERE b.name = 'Volkswagen'
  AND NOT EXISTS (SELECT 1 FROM cars c WHERE c.brand_id = b.id AND c.model = 'Tiguan' AND c.trim_level = 'Status');

INSERT INTO cars(brand_id, model, trim_level, price, status)
SELECT b.id, 'Monjaro', 'Flagship', 148900.00, 'AVAILABLE'
FROM brands b
WHERE b.name = 'Geely'
  AND NOT EXISTS (SELECT 1 FROM cars c WHERE c.brand_id = b.id AND c.model = 'Monjaro' AND c.trim_level = 'Flagship');

INSERT INTO cars(brand_id, model, trim_level, price, status)
SELECT b.id, 'A4', 'Business', 158000.00, 'AVAILABLE'
FROM brands b
WHERE b.name = 'Audi'
  AND NOT EXISTS (SELECT 1 FROM cars c WHERE c.brand_id = b.id AND c.model = 'A4' AND c.trim_level = 'Business');

INSERT INTO cars(brand_id, model, trim_level, price, status)
SELECT b.id, 'Q5', 'Premium', 214000.00, 'AVAILABLE'
FROM brands b
WHERE b.name = 'Audi'
  AND NOT EXISTS (SELECT 1 FROM cars c WHERE c.brand_id = b.id AND c.model = 'Q5' AND c.trim_level = 'Premium');

INSERT INTO cars(brand_id, model, trim_level, price, status)
SELECT b.id, 'A6', 'Sport', 239000.00, 'AVAILABLE'
FROM brands b
WHERE b.name = 'Audi'
  AND NOT EXISTS (SELECT 1 FROM cars c WHERE c.brand_id = b.id AND c.model = 'A6' AND c.trim_level = 'Sport');

INSERT INTO cars(brand_id, model, trim_level, price, status)
SELECT b.id, '3 Series', 'Sport Line', 172000.00, 'AVAILABLE'
FROM brands b
WHERE b.name = 'BMW'
  AND NOT EXISTS (SELECT 1 FROM cars c WHERE c.brand_id = b.id AND c.model = '3 Series' AND c.trim_level = 'Sport Line');

INSERT INTO cars(brand_id, model, trim_level, price, status)
SELECT b.id, 'X3', 'xLine', 225000.00, 'AVAILABLE'
FROM brands b
WHERE b.name = 'BMW'
  AND NOT EXISTS (SELECT 1 FROM cars c WHERE c.brand_id = b.id AND c.model = 'X3' AND c.trim_level = 'xLine');

INSERT INTO cars(brand_id, model, trim_level, price, status)
SELECT b.id, '5 Series', 'Luxury', 248000.00, 'AVAILABLE'
FROM brands b
WHERE b.name = 'BMW'
  AND NOT EXISTS (SELECT 1 FROM cars c WHERE c.brand_id = b.id AND c.model = '5 Series' AND c.trim_level = 'Luxury');

INSERT INTO cars(brand_id, model, trim_level, price, status)
SELECT b.id, 'Leon', 'Style', 98000.00, 'AVAILABLE'
FROM brands b
WHERE b.name = 'SEAT'
  AND NOT EXISTS (SELECT 1 FROM cars c WHERE c.brand_id = b.id AND c.model = 'Leon' AND c.trim_level = 'Style');

INSERT INTO cars(brand_id, model, trim_level, price, status)
SELECT b.id, 'Ateca', 'Xperience', 126000.00, 'AVAILABLE'
FROM brands b
WHERE b.name = 'SEAT'
  AND NOT EXISTS (SELECT 1 FROM cars c WHERE c.brand_id = b.id AND c.model = 'Ateca' AND c.trim_level = 'Xperience');

INSERT INTO cars(brand_id, model, trim_level, price, status)
SELECT b.id, 'Ibiza', 'FR', 89000.00, 'AVAILABLE'
FROM brands b
WHERE b.name = 'SEAT'
  AND NOT EXISTS (SELECT 1 FROM cars c WHERE c.brand_id = b.id AND c.model = 'Ibiza' AND c.trim_level = 'FR');

INSERT INTO cars(brand_id, model, trim_level, price, status)
SELECT b.id, 'C-Class', 'Avantgarde', 189000.00, 'AVAILABLE'
FROM brands b
WHERE b.name = 'Mercedes-Benz'
  AND NOT EXISTS (SELECT 1 FROM cars c WHERE c.brand_id = b.id AND c.model = 'C-Class' AND c.trim_level = 'Avantgarde');

INSERT INTO cars(brand_id, model, trim_level, price, status)
SELECT b.id, 'GLC', 'AMG Line', 252000.00, 'AVAILABLE'
FROM brands b
WHERE b.name = 'Mercedes-Benz'
  AND NOT EXISTS (SELECT 1 FROM cars c WHERE c.brand_id = b.id AND c.model = 'GLC' AND c.trim_level = 'AMG Line');

INSERT INTO cars(brand_id, model, trim_level, price, status)
SELECT b.id, 'E-Class', 'Exclusive', 267000.00, 'AVAILABLE'
FROM brands b
WHERE b.name = 'Mercedes-Benz'
  AND NOT EXISTS (SELECT 1 FROM cars c WHERE c.brand_id = b.id AND c.model = 'E-Class' AND c.trim_level = 'Exclusive');

