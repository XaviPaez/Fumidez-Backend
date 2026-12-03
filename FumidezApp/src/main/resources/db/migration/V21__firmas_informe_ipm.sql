ALTER TABLE informe_ipm
    ADD COLUMN firma_cliente bytea,
    ADD COLUMN firma_tecnico bytea,
    ADD COLUMN fecha_firma_cliente timestamp,
    ADD COLUMN fecha_firma_tecnico timestamp;
