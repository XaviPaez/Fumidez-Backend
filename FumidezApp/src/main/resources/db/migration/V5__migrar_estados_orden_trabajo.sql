-- =============================================
-- Migración de estados antiguos de OrdenTrabajo
-- al nuevo enum EstadoOrdenTrabajo
-- =============================================

UPDATE orden_trabajo
SET estado = 'PENDIENTE'
WHERE estado IS NULL
   OR TRIM(estado) = ''
   OR LOWER(TRIM(estado)) = 'pendiente';


UPDATE orden_trabajo
SET estado = 'EN_PROCESO'
WHERE LOWER(TRIM(estado)) IN (
    'confirmado',
    'confirmada',
    'en proceso',
    'en_proceso'
);


UPDATE orden_trabajo
SET estado = 'FINALIZADA'
WHERE LOWER(TRIM(estado)) IN (
    'finalizado',
    'finalizada',
    'completado',
    'completada'
);


UPDATE orden_trabajo
SET estado = 'CANCELADA'
WHERE LOWER(TRIM(estado)) IN (
    'cancelado',
    'cancelada'
);