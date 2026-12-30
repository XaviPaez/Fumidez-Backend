-- Separa el booleano reemplazo_pega_cebo en dos columnas
-- independientes: reemplazo_pega y reemplazo_cebo.
--
-- El booleano anterior no permitía representar el cebo: con el
-- toggle activado siempre se marcaba pega en el PDF, y no había
-- forma de elegir cebo. Migración de datos existentes:
-- toggle activado (true) => reemplazo_pega = true
-- toggle apagado (false/null) => sin reemplazo (ambas en false),
-- ya que apagado nunca significó "cebo" en la interfaz.

ALTER TABLE formulario_ipm
    ADD COLUMN reemplazo_pega boolean,
    ADD COLUMN reemplazo_cebo boolean;

UPDATE formulario_ipm
SET reemplazo_pega = COALESCE(reemplazo_pega_cebo, false),
    reemplazo_cebo = false;

ALTER TABLE formulario_ipm
    DROP COLUMN reemplazo_pega_cebo;
