-- =====================================================
-- DDL para crear el esquema completo de UNIR Supplies Catalogue
-- =====================================================

-- Creacion de schema
CREATE SCHEMA supplies_catalogue;
USE supplies_catalogue;

-- Tabla principal de suministros
CREATE TABLE supply (
                        id INTEGER NOT NULL AUTO_INCREMENT,
                        name VARCHAR(255) NOT NULL,
                        description VARCHAR(500),
                        full_description TEXT,
                        type VARCHAR(100),
                        price DECIMAL(10,2),
                        stock INTEGER,
                        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                        updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                        PRIMARY KEY (id)
);

-- Tabla para especificaciones de suministros (normalización del Map)
CREATE TABLE spec (
                      id INTEGER NOT NULL AUTO_INCREMENT,
                      supply_id INTEGER NOT NULL,
                      spec_key VARCHAR(100) NOT NULL,
                      spec_value VARCHAR(255),
                      PRIMARY KEY (id),
                      CONSTRAINT fk_supply_spec_supply_id
                          FOREIGN KEY (supply_id) REFERENCES supply(id)
                              ON DELETE CASCADE ON UPDATE CASCADE,
                      CONSTRAINT uk_supply_spec_unique
                          UNIQUE (supply_id, spec_key)
);

-- Tabla para imágenes de suministros (normalización de la List)
CREATE TABLE image (
                       id INTEGER NOT NULL AUTO_INCREMENT,
                       supply_id INTEGER NOT NULL,
                       image_url VARCHAR(500) NOT NULL,
                       PRIMARY KEY (id),
                       CONSTRAINT fk_supply_image_supply_id
                           FOREIGN KEY (supply_id) REFERENCES supply(id)
                               ON DELETE CASCADE ON UPDATE CASCADE
);


-- Insertar algunos suministros de ejemplo
INSERT INTO supply (name, description, full_description, type, price, stock) VALUES
                                                                                 ('Laptop Dell XPS 13', 'Laptop ultrabook de alta gama', 'Laptop Dell XPS 13 con procesador Intel i7, 16GB RAM, 512GB SSD, pantalla 13.3" 4K', 'Electronics', 1299.99, 15),
                                                                                 ('Silla Ergonómica Herman Miller', 'Silla de oficina ergonómica premium', 'Silla Herman Miller Aeron con soporte lumbar ajustable, reposabrazos y base de aluminio', 'Furniture', 899.50, 8),
                                                                                 ('Impresora HP LaserJet Pro', 'Impresora láser monocromática', 'Impresora HP LaserJet Pro M404dn con impresión dúplex automática y conectividad Ethernet', 'Electronics', 299.99, 25);

-- Insertar especificaciones para el laptop
INSERT INTO spec (supply_id, spec_key, spec_value) VALUES
                                                       (1, 'Processor', 'Intel Core i7-1165G7'),
                                                       (1, 'RAM', '16GB LPDDR4x'),
                                                       (1, 'Storage', '512GB NVMe SSD'),
                                                       (1, 'Display', '13.3" 4K UHD+ TouchScreen'),
                                                       (1, 'Battery', 'Up to 12 hours'),
                                                       (1, 'Weight', '2.64 lbs');

-- Insertar especificaciones para la silla
INSERT INTO spec (supply_id, spec_key, spec_value) VALUES
                                                       (2, 'Material', 'Mesh and Aluminum'),
                                                       (2, 'Size', 'Medium'),
                                                       (2, 'Weight Capacity', '350 lbs'),
                                                       (2, 'Warranty', '12 years'),
                                                       (2, 'Adjustable Height', 'Yes'),
                                                       (2, 'Lumbar Support', 'PostureFit SL');

-- Insertar especificaciones para la impresora
INSERT INTO spec (supply_id, spec_key, spec_value) VALUES
                                                       (3, 'Print Speed', '38 ppm'),
                                                       (3, 'Resolution', '1200 x 1200 dpi'),
                                                       (3, 'Paper Capacity', '250 sheets'),
                                                       (3, 'Connectivity', 'USB, Ethernet'),
                                                       (3, 'Duplex', 'Automatic'),
                                                       (3, 'Monthly Duty Cycle', '80,000 pages');

-- Insertar imágenes para los suministros
INSERT INTO image (supply_id, image_url) VALUES
                                             (1, 'https://example.com/images/dell-xps13-front.jpg'),
                                             (1, 'https://example.com/images/dell-xps13-side.jpg'),
                                             (1, 'https://example.com/images/dell-xps13-keyboard.jpg'),
                                             (2, 'https://example.com/images/herman-miller-aeron-front.jpg'),
                                             (2, 'https://example.com/images/herman-miller-aeron-side.jpg'),
                                             (3, 'https://example.com/images/hp-laserjet-pro-front.jpg'),
                                             (3, 'https://example.com/images/hp-laserjet-pro-back.jpg');