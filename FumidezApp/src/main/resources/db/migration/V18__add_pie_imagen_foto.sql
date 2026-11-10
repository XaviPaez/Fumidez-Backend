-- La entidad Foto espera pie_imagen pero el esquema base no la creó.
ALTER TABLE foto
    ADD COLUMN IF NOT EXISTS pie_imagen varchar(255);
