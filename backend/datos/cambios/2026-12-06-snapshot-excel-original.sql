-- ============================================================
-- Snapshot del Excel original por importación
-- ============================================================
-- Guarda una copia de los productos tal como llegaron en el Excel.
-- Así "Excel subido" no cambia aunque la tienda escanee o edite.
-- Ejecutar una sola vez sobre la base local/VPS.

CREATE TABLE IF NOT EXISTS importacion_productos (
  id UUID PRIMARY KEY,
  importacion_id UUID NOT NULL REFERENCES importaciones(id) ON DELETE CASCADE,
  producto_id UUID REFERENCES productos(id) ON DELETE SET NULL,
  producto TEXT NOT NULL,
  codigo TEXT NOT NULL,
  cantidad INTEGER NOT NULL DEFAULT 0,
  estado TEXT NOT NULL DEFAULT '',
  categoria TEXT NOT NULL DEFAULT 'Otros',
  categoria_excel TEXT,
  tipo TEXT NOT NULL DEFAULT 'producto',
  marca TEXT,
  precio_compra TEXT,
  precio_venta TEXT,
  stock_minimo TEXT,
  detalle TEXT,
  almacen TEXT,
  atributos JSONB NOT NULL DEFAULT '{}'::jsonb,
  imeis TEXT,
  creado_en TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS importacion_productos_importacion_idx
  ON importacion_productos (importacion_id);

CREATE INDEX IF NOT EXISTS importacion_productos_codigo_idx
  ON importacion_productos (LOWER(codigo));

-- Respaldo de las importaciones que ya existían antes de este cambio.
INSERT INTO importacion_productos (
  id, importacion_id, producto_id, producto, codigo, cantidad, estado,
  categoria, categoria_excel, tipo, marca, precio_compra, precio_venta,
  stock_minimo, detalle, almacen, atributos, imeis, creado_en
)
SELECT
  gen_random_uuid(),
  p.importacion_id,
  p.id,
  p.producto,
  p.codigo,
  p.cantidad,
  p.estado,
  p.categoria,
  p.categoria_excel,
  p.tipo,
  p.marca,
  p.precio_compra,
  p.precio_venta,
  p.stock_minimo,
  p.detalle,
  p.almacen,
  p.atributos,
  COALESCE((
    SELECT STRING_AGG(c.codigo, ' | ' ORDER BY c.codigo)
    FROM codigos c
    WHERE c.producto_id = p.id
  ), p.codigo),
  p.creado_en
FROM productos p
WHERE p.importacion_id IS NOT NULL
  AND NOT EXISTS (
    SELECT 1
    FROM importacion_productos ip
    WHERE ip.importacion_id = p.importacion_id
      AND LOWER(ip.codigo) = LOWER(p.codigo)
  );

ALTER TABLE public.importacion_productos OWNER TO pastrana;

DO $$
BEGIN
  IF EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'pastrana') THEN
    EXECUTE 'GRANT SELECT, INSERT, UPDATE, DELETE ON public.importacion_productos TO pastrana';
  END IF;
END $$;
