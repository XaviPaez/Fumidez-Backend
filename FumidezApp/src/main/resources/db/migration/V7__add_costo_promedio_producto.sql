ALTER TABLE producto
ADD COLUMN IF NOT EXISTS costo_promedio NUMERIC(12,4);

UPDATE producto
SET costo_promedio = 0
WHERE costo_promedio IS NULL;

ALTER TABLE producto
ALTER COLUMN costo_promedio SET DEFAULT 0;

ALTER TABLE producto
ALTER COLUMN costo_promedio SET NOT NULL;