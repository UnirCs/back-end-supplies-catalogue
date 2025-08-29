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