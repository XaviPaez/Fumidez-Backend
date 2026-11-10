-- =====================================================
-- Relacionar usuarios CLIENTE con un cliente de Fumidez
-- =====================================================

ALTER TABLE usuario
ADD COLUMN IF NOT EXISTS cliente_id INTEGER;


CREATE INDEX IF NOT EXISTS idx_usuario_cliente_id
ON usuario(cliente_id);