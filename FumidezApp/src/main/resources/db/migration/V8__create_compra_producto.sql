CREATE SEQUENCE IF NOT EXISTS compra_producto_id_seq
    START WITH 1
    INCREMENT BY 1;

CREATE TABLE IF NOT EXISTS compra_producto
(
    id INTEGER PRIMARY KEY
        DEFAULT nextval('compra_producto_id_seq'),

    fecha TIMESTAMP NOT NULL,

    id_producto INTEGER NOT NULL,

    id_proveedor INTEGER,

    cantidad NUMERIC(12,2) NOT NULL,

    costo_unitario NUMERIC(12,4) NOT NULL,

    costo_total NUMERIC(12,2) NOT NULL,

    numero_documento VARCHAR(255),

    id_usuario INTEGER,

    comprobante_storage_key VARCHAR(255),

    comprobante_nombre VARCHAR(255),

    comprobante_mime_type VARCHAR(255),

    observacion VARCHAR(500),

    CONSTRAINT fk_compra_producto_producto
        FOREIGN KEY (id_producto)
        REFERENCES producto(id)
);