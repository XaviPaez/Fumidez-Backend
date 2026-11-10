-- Alinea secuencias con los IDs ya existentes para evitar colisiones tras adoptar Flyway.
-- El tercer parámetro de setval evita saltarse el primer ID cuando la tabla todavía está vacía.
WITH maxima AS (
    SELECT GREATEST(
        COALESCE((SELECT MAX(id) FROM informe_ipm), 0),
        COALESCE((SELECT MAX(id) FROM foto), 0)
    ) AS max_id
)
SELECT setval('informe_id_seq', GREATEST(max_id, 1), max_id > 0) FROM maxima;

WITH maxima AS (SELECT COALESCE(MAX(id), 0) AS max_id FROM cantidad_producto_plaga)
SELECT setval('cant_id_seq', GREATEST(max_id, 1), max_id > 0) FROM maxima;

WITH maxima AS (SELECT COALESCE(MAX(id), 0) AS max_id FROM plaga)
SELECT setval('plaga_id_seq', GREATEST(max_id, 1), max_id > 0) FROM maxima;

WITH maxima AS (SELECT COALESCE(MAX(id), 0) AS max_id FROM procedimineto)
SELECT setval('proce_id_seq', GREATEST(max_id, 1), max_id > 0) FROM maxima;

WITH maxima AS (SELECT COALESCE(MAX(id), 0) AS max_id FROM sanitizacion_confidencial)
SELECT setval('sani_id_seq', GREATEST(max_id, 1), max_id > 0) FROM maxima;

WITH maxima AS (SELECT COALESCE(MAX(id), 0) AS max_id FROM producto)
SELECT setval('producto_seq', GREATEST(max_id, 1), max_id > 0) FROM maxima;

WITH maxima AS (SELECT COALESCE(MAX(id), 0) AS max_id FROM proveedor)
SELECT setval('proveedor_seq', GREATEST(max_id, 1), max_id > 0) FROM maxima;
