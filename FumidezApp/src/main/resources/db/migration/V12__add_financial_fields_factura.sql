-- ============================================================
-- V12 - Información financiera de factura
-- ============================================================
-- Agrega los datos necesarios para diferenciar:
--
-- 1. Servicio ejecutado  -> Informe IPM.precio
-- 2. Valor facturado     -> Factura.total_factura
-- 3. Dinero cobrado      -> se implementará mediante pagos
--
-- Los campos se dejan nullable por compatibilidad con
-- facturas históricas existentes.
-- ============================================================

ALTER TABLE factura
    ADD COLUMN IF NOT EXISTS total_factura NUMERIC(12, 2);

ALTER TABLE factura
    ADD COLUMN IF NOT EXISTS fecha_emision TIMESTAMP;

ALTER TABLE factura
    ADD COLUMN IF NOT EXISTS fecha_vencimiento DATE;


-- ============================================================
-- Facturas históricas
-- ============================================================
-- Para las facturas que ya existen, si no tienen fecha de
-- emisión usamos la fecha actual como valor inicial.
--
-- No asignamos total_factura automáticamente porque no debemos
-- inventar un valor financiero para registros históricos.
-- ============================================================

UPDATE factura
SET fecha_emision = CURRENT_TIMESTAMP
WHERE fecha_emision IS NULL;


-- ============================================================
-- Índices
-- ============================================================

CREATE INDEX IF NOT EXISTS idx_factura_id_orden
    ON factura(id_orden);

CREATE INDEX IF NOT EXISTS idx_factura_fecha_emision
    ON factura(fecha_emision);

CREATE INDEX IF NOT EXISTS idx_factura_fecha_vencimiento
    ON factura(fecha_vencimiento);

CREATE INDEX IF NOT EXISTS idx_factura_estado
    ON factura(estado_factura);