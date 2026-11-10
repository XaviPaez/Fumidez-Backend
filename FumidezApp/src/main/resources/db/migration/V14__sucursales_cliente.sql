-- ============================================================
-- V14 - Sucursales de clientes
-- ============================================================
--
-- Un cliente puede tener cero, una o muchas sucursales.
--
-- La persona_contacto de una sucursal es exclusivamente
-- un contacto operativo para notificaciones.
--
-- IMPORTANTE:
-- La persona responsable oficial del cliente continúa siendo
-- cliente.persona_encargada y es la que debe aparecer en
-- la orden de trabajo / PDF.
-- ============================================================


-- ============================================================
-- SECUENCIA
-- ============================================================

CREATE SEQUENCE IF NOT EXISTS sucursal_cliente_id_seq
    START WITH 1
    INCREMENT BY 1;


-- ============================================================
-- TABLA SUCURSAL CLIENTE
-- ============================================================

CREATE TABLE IF NOT EXISTS sucursal_cliente (

    id INTEGER NOT NULL
        DEFAULT nextval('sucursal_cliente_id_seq'),

    cliente_id INTEGER NOT NULL,

    nombre VARCHAR(255) NOT NULL,

    direccion VARCHAR(500),

    persona_contacto VARCHAR(255),

    correo_contacto VARCHAR(255),

    telefono_contacto VARCHAR(50),

    activa BOOLEAN NOT NULL DEFAULT TRUE,

    CONSTRAINT pk_sucursal_cliente
        PRIMARY KEY (id),

    CONSTRAINT fk_sucursal_cliente_cliente
        FOREIGN KEY (cliente_id)
        REFERENCES cliente(id)
);


-- ============================================================
-- VINCULAR SECUENCIA
-- ============================================================

ALTER SEQUENCE sucursal_cliente_id_seq
    OWNED BY sucursal_cliente.id;


-- ============================================================
-- SUCURSAL EN ORDEN DE TRABAJO
-- ============================================================

ALTER TABLE orden_trabajo
    ADD COLUMN IF NOT EXISTS sucursal_id INTEGER;


ALTER TABLE orden_trabajo
    ADD CONSTRAINT fk_orden_trabajo_sucursal
        FOREIGN KEY (sucursal_id)
        REFERENCES sucursal_cliente(id);


-- ============================================================
-- ÍNDICES
-- ============================================================

CREATE INDEX IF NOT EXISTS idx_sucursal_cliente_cliente
    ON sucursal_cliente(cliente_id);


CREATE INDEX IF NOT EXISTS idx_sucursal_cliente_activa
    ON sucursal_cliente(activa);


CREATE INDEX IF NOT EXISTS idx_orden_trabajo_sucursal
    ON orden_trabajo(sucursal_id);