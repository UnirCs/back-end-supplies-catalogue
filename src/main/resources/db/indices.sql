-- =====================================================
-- ÍNDICES para optimización de consultas
-- =====================================================

USE supplies_catalogue;

-- Índices en tabla supplies
CREATE INDEX idx_supplies_type ON supplies(type);
CREATE INDEX idx_supplies_name ON supplies(name);
CREATE INDEX idx_supplies_stock ON supplies(stock);
CREATE INDEX idx_supplies_price ON supplies(price);

-- Índices en tabla supply_specifications
CREATE INDEX idx_supply_spec_supply_id ON supply_specifications(supply_id);
CREATE INDEX idx_supply_spec_key ON supply_specifications(spec_key);

-- Índices en tabla supply_images
CREATE INDEX idx_supply_image_supply_id ON supply_images(supply_id);
CREATE INDEX idx_supply_image_order ON supply_images(supply_id, image_order);