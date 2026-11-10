CREATE SEQUENCE IF NOT EXISTS agenda_trabajo_id_seq
    START WITH 1
    INCREMENT BY 1;


CREATE TABLE IF NOT EXISTS agenda_trabajo (

    id INTEGER NOT NULL
        DEFAULT nextval('agenda_trabajo_id_seq'),

    fecha DATE NOT NULL,

    hora_inicio TIME NOT NULL,

    hora_fin TIME NOT NULL,

    cliente_id INTEGER,

    sucursal_id INTEGER,

    usuario_id INTEGER,

    titulo VARCHAR(255) NOT NULL,

    descripcion TEXT,

    estado VARCHAR(30) NOT NULL DEFAULT 'AGENDADO',

    orden_trabajo_id INTEGER,

    CONSTRAINT pk_agenda_trabajo
        PRIMARY KEY (id),

    CONSTRAINT chk_agenda_horario
        CHECK (hora_fin > hora_inicio),

    CONSTRAINT chk_agenda_estado
        CHECK (
            estado IN (
                'AGENDADO',
                'CONFIRMADO',
                'ORDEN_CREADA',
                'CANCELADO',
                'BLOQUEADO'
            )
        ),

    CONSTRAINT fk_agenda_cliente
        FOREIGN KEY (cliente_id)
        REFERENCES cliente(id),

    CONSTRAINT fk_agenda_sucursal
        FOREIGN KEY (sucursal_id)
        REFERENCES sucursal_cliente(id),

    CONSTRAINT fk_agenda_usuario
        FOREIGN KEY (usuario_id)
        REFERENCES usuario(id),

    CONSTRAINT fk_agenda_orden
        FOREIGN KEY (orden_trabajo_id)
        REFERENCES orden_trabajo(id)
);


ALTER SEQUENCE agenda_trabajo_id_seq
    OWNED BY agenda_trabajo.id;


CREATE INDEX IF NOT EXISTS idx_agenda_fecha
    ON agenda_trabajo(fecha);

CREATE INDEX IF NOT EXISTS idx_agenda_cliente
    ON agenda_trabajo(cliente_id);

CREATE INDEX IF NOT EXISTS idx_agenda_sucursal
    ON agenda_trabajo(sucursal_id);

CREATE INDEX IF NOT EXISTS idx_agenda_usuario
    ON agenda_trabajo(usuario_id);

CREATE INDEX IF NOT EXISTS idx_agenda_orden
    ON agenda_trabajo(orden_trabajo_id);