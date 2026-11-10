-- Compatibilidad para bases históricas anteriores al Lote 4.
ALTER TABLE IF EXISTS foto
    ADD COLUMN IF NOT EXISTS storage_key VARCHAR(1024);

ALTER TABLE IF EXISTS factura_archivo
    ADD COLUMN IF NOT EXISTS storage_key VARCHAR(1024);
