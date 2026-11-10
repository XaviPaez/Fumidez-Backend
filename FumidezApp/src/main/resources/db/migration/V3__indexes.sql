-- Índices de navegación y relaciones más utilizadas por el sistema.
CREATE INDEX IF NOT EXISTS idx_usuario_correo ON usuario (correo);
CREATE INDEX IF NOT EXISTS idx_cliente_nombre ON cliente (nombre);
CREATE INDEX IF NOT EXISTS idx_orden_fecha ON orden_trabajo (fecha);
CREATE INDEX IF NOT EXISTS idx_orden_usuario ON orden_trabajo (usuario_id);
CREATE INDEX IF NOT EXISTS idx_orden_cliente ON orden_trabajo (cliente_id);
CREATE INDEX IF NOT EXISTS idx_servicio_orden ON servicio (orden_trabajo_id);
CREATE INDEX IF NOT EXISTS idx_informe_orden ON informe_ipm (id_orden);
CREATE INDEX IF NOT EXISTS idx_plaga_informe ON plaga (informe_id);
CREATE INDEX IF NOT EXISTS idx_formulario_informe ON formulario_ipm (informe_id);
CREATE INDEX IF NOT EXISTS idx_cantidad_plaga ON cantidad_producto_plaga (canti_id_plaga);
CREATE INDEX IF NOT EXISTS idx_cantidad_producto ON cantidad_producto_plaga (producto_id);
CREATE INDEX IF NOT EXISTS idx_factura_orden ON factura (id_orden);
CREATE INDEX IF NOT EXISTS idx_factura_archivo_factura ON factura_archivo (id_factura);
CREATE INDEX IF NOT EXISTS idx_foto_informe ON foto (id_informe);
CREATE INDEX IF NOT EXISTS idx_foto_storage_key ON foto (storage_key);
CREATE INDEX IF NOT EXISTS idx_factura_archivo_storage_key ON factura_archivo (storage_key);
