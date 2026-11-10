
-- V16: Agregar firma digital a las órdenes de trabajo

ALTER TABLE orden_trabajo
    ADD COLUMN IF NOT EXISTS firma_cliente BYTEA;

ALTER TABLE orden_trabajo
    ADD COLUMN IF NOT EXISTS fecha_firma TIMESTAMP;
