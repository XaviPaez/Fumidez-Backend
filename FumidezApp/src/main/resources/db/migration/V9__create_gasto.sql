CREATE SEQUENCE IF NOT EXISTS gasto_id_seq
    START WITH 1
    INCREMENT BY 1;

CREATE TABLE IF NOT EXISTS gasto
(
    id INTEGER PRIMARY KEY
        DEFAULT nextval('gasto_id_seq'),

    fecha TIMESTAMP NOT NULL,

    monto NUMERIC(12,2) NOT NULL,

    categoria VARCHAR(40) NOT NULL,

    descripcion VARCHAR(500),

    forma_pago VARCHAR(30),

    id_orden INTEGER,

    id_usuario INTEGER NOT NULL,

    comprobante_storage_key VARCHAR(255),

    comprobante_nombre VARCHAR(255),

    comprobante_mime_type VARCHAR(255),

    operativo BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE INDEX IF NOT EXISTS idx_gasto_fecha
    ON gasto(fecha);

CREATE INDEX IF NOT EXISTS idx_gasto_id_orden
    ON gasto(id_orden);

CREATE INDEX IF NOT EXISTS idx_gasto_categoria
    ON gasto(categoria);

CREATE INDEX IF NOT EXISTS idx_gasto_id_usuario
    ON gasto(id_usuario);