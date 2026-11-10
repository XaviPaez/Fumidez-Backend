-- Segunda firma en la orden de trabajo: la del responsable (administrador).
ALTER TABLE orden_trabajo
    ADD COLUMN IF NOT EXISTS firma_admin bytea,
    ADD COLUMN IF NOT EXISTS fecha_firma_admin timestamp;
