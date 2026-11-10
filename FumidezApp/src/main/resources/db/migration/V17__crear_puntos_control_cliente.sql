CREATE SEQUENCE IF NOT EXISTS punto_control_id_seq
    START WITH 1
    INCREMENT BY 1;

CREATE TABLE IF NOT EXISTS punto_control (
    id INTEGER PRIMARY KEY
        DEFAULT nextval('punto_control_id_seq'),

    cliente_id INTEGER NOT NULL,

    -- NULL significa que el punto pertenece al cliente en general.
    -- Si tiene valor, pertenece específicamente a esa sucursal.
    sucursal_id INTEGER,

    numero_punto INTEGER NOT NULL,

    ubicacion VARCHAR(255) NOT NULL,

    observaciones VARCHAR(500),

    tipo_identificador_cordon BOOLEAN,

    csp VARCHAR(255),

    activo BOOLEAN NOT NULL DEFAULT TRUE,

    fecha_creacion TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_punto_control_cliente
    ON punto_control(cliente_id);

CREATE INDEX IF NOT EXISTS idx_punto_control_sucursal
    ON punto_control(sucursal_id);

CREATE INDEX IF NOT EXISTS idx_punto_control_cliente_sucursal
    ON punto_control(cliente_id, sucursal_id);

-- Evita repetir P01, P02, etc. para los puntos generales
-- del mismo cliente.
CREATE UNIQUE INDEX IF NOT EXISTS uk_punto_control_cliente_general
    ON punto_control(cliente_id, numero_punto)
    WHERE sucursal_id IS NULL;

-- Evita repetir el mismo número dentro de una sucursal.
CREATE UNIQUE INDEX IF NOT EXISTS uk_punto_control_sucursal
    ON punto_control(cliente_id, sucursal_id, numero_punto)
    WHERE sucursal_id IS NOT NULL;