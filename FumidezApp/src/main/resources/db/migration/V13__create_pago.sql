-- ============================================================
-- V13 - Registro de pagos/cobros de facturas
-- ============================================================
-- Cada registro representa dinero REAL recibido por FUMIDEZ.
--
-- Una factura puede tener múltiples pagos.
--
-- Ejemplo:
-- Factura: $500
-- Pago 1:  $200
-- Pago 2:  $300
--
-- Cobrado: $500
-- ============================================================


-- ============================================================
-- SECUENCIA
-- ============================================================

CREATE SEQUENCE IF NOT EXISTS pago_id_seq
    START WITH 1
    INCREMENT BY 1;


-- ============================================================
-- TABLA PAGO
-- ============================================================

CREATE TABLE IF NOT EXISTS pago (

    id INTEGER NOT NULL
        DEFAULT nextval('pago_id_seq'),

    id_factura INTEGER NOT NULL,

    fecha_pago TIMESTAMP NOT NULL,

    monto NUMERIC(12, 2) NOT NULL,

    forma_pago VARCHAR(30) NOT NULL,

    numero_comprobante VARCHAR(100),

    comprobante_storage_key VARCHAR(255),

    comprobante_nombre VARCHAR(255),

    comprobante_mime_type VARCHAR(255),

    id_usuario INTEGER,

    observacion VARCHAR(500),

    CONSTRAINT pk_pago
        PRIMARY KEY (id),

    CONSTRAINT fk_pago_factura
        FOREIGN KEY (id_factura)
        REFERENCES factura(id),

    CONSTRAINT chk_pago_monto_positivo
        CHECK (monto > 0),

    CONSTRAINT chk_pago_forma_pago
        CHECK (
            forma_pago IN (
                'EFECTIVO',
                'TARJETA',
                'TRANSFERENCIA',
                'OTRO'
            )
        )
);


-- ============================================================
-- VINCULAR SECUENCIA CON LA COLUMNA
-- ============================================================

ALTER SEQUENCE pago_id_seq
    OWNED BY pago.id;


-- ============================================================
-- ÍNDICES
-- ============================================================

CREATE INDEX IF NOT EXISTS idx_pago_factura
    ON pago(id_factura);

CREATE INDEX IF NOT EXISTS idx_pago_fecha
    ON pago(fecha_pago);

CREATE INDEX IF NOT EXISTS idx_pago_forma_pago
    ON pago(forma_pago);

CREATE INDEX IF NOT EXISTS idx_pago_usuario
    ON pago(id_usuario);