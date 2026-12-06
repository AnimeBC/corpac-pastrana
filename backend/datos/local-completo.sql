-- ============================================================
-- ESQUEMA COMPLETO LOCAL PARA PRUEBAS
-- ============================================================
-- PELIGRO: este archivo BORRA las tablas de la app y las vuelve
-- a crear desde cero. Incluye los 9 usuarios iniciales.
-- No crea la base de datos.
-- ============================================================

DROP TABLE IF EXISTS sesiones_usuario CASCADE;
DROP TABLE IF EXISTS sesiones_escaneo CASCADE;
DROP TABLE IF EXISTS escaneos CASCADE;
DROP TABLE IF EXISTS fotos CASCADE;
DROP TABLE IF EXISTS codigos CASCADE;
DROP TABLE IF EXISTS importaciones CASCADE;
DROP TABLE IF EXISTS campos CASCADE;
DROP TABLE IF EXISTS productos CASCADE;
DROP TABLE IF EXISTS usuarios CASCADE;

CREATE TABLE IF NOT EXISTS productos (
  id UUID PRIMARY KEY,
  producto TEXT NOT NULL,
  codigo TEXT NOT NULL,
  cantidad INTEGER NOT NULL DEFAULT 0,
  estado TEXT NOT NULL DEFAULT '',
  categoria TEXT NOT NULL DEFAULT 'Otros',
  tipo TEXT NOT NULL DEFAULT 'producto',
  categoria_excel TEXT,
  marca TEXT,
  precio_compra TEXT,
  precio_venta TEXT,
  stock_minimo TEXT,
  stock_actual INTEGER NOT NULL DEFAULT 0,
  detalle TEXT,
  almacen TEXT,
  ciudad TEXT,
  atributos JSONB NOT NULL DEFAULT '{}'::jsonb,
  origen TEXT NOT NULL DEFAULT 'manual',
  importacion_id UUID,
  creado_en TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  actualizado_en TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE UNIQUE INDEX IF NOT EXISTS productos_codigo_unico
  ON productos (LOWER(codigo));

CREATE INDEX IF NOT EXISTS productos_categoria_idx
  ON productos (categoria);

CREATE INDEX IF NOT EXISTS productos_nombre_idx
  ON productos (LOWER(producto));

ALTER TABLE productos ADD COLUMN IF NOT EXISTS stock_actual INTEGER NOT NULL DEFAULT 0;
ALTER TABLE productos ADD COLUMN IF NOT EXISTS importacion_id UUID;

CREATE INDEX IF NOT EXISTS productos_importacion_idx
  ON productos (importacion_id);

CREATE TABLE IF NOT EXISTS codigos (
  codigo TEXT PRIMARY KEY,
  producto_id UUID NOT NULL REFERENCES productos(id) ON DELETE CASCADE,
  tipo TEXT NOT NULL DEFAULT 'otro',
  modo TEXT NOT NULL DEFAULT 'unico',
  origen TEXT NOT NULL DEFAULT 'vinculado',
  creado_en TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS codigos_producto_idx
  ON codigos (producto_id);

CREATE TABLE IF NOT EXISTS campos (
  id TEXT PRIMARY KEY,
  nombre TEXT NOT NULL,
  tipo TEXT NOT NULL DEFAULT 'texto',
  opciones JSONB NOT NULL DEFAULT '[]'::jsonb,
  categorias TEXT[] NOT NULL DEFAULT ARRAY[]::TEXT[],
  creado_en TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  actualizado_en TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS fotos (
  id UUID PRIMARY KEY,
  archivo TEXT NOT NULL,
  codigo TEXT,
  codigos JSONB NOT NULL DEFAULT '[]'::jsonb,
  producto_id UUID REFERENCES productos(id) ON DELETE SET NULL,
  categoria TEXT,
  ciudad TEXT,
  creado_en TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS fotos_codigo_idx
  ON fotos (codigo);

CREATE INDEX IF NOT EXISTS fotos_producto_idx
  ON fotos (producto_id);

CREATE TABLE IF NOT EXISTS sesiones_escaneo (
  id UUID PRIMARY KEY,
  categoria TEXT NOT NULL,
  modelo TEXT,
  estado TEXT NOT NULL DEFAULT 'abierta',
  iniciada_en TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  cerrada_en TIMESTAMPTZ
);

CREATE TABLE IF NOT EXISTS escaneos (
  id UUID PRIMARY KEY,
  codigo TEXT NOT NULL,
  modelo TEXT,
  formato TEXT NOT NULL DEFAULT 'DESCONOCIDO',
  foto_id UUID REFERENCES fotos(id) ON DELETE SET NULL,
  sesion_id UUID,
  modo TEXT NOT NULL DEFAULT 'unico',
  codigos JSONB NOT NULL DEFAULT '[]'::jsonb,
  encontrado BOOLEAN NOT NULL DEFAULT FALSE,
  producto_id UUID REFERENCES productos(id) ON DELETE SET NULL,
  cantidad INTEGER NOT NULL DEFAULT 0,
  accion TEXT NOT NULL,
  creado_en TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS escaneos_codigo_idx
  ON escaneos (LOWER(codigo));

CREATE INDEX IF NOT EXISTS escaneos_sesion_idx
  ON escaneos (sesion_id);

CREATE TABLE IF NOT EXISTS importaciones (
  id UUID PRIMARY KEY,
  archivo TEXT NOT NULL,
  categoria TEXT NOT NULL,
  ciudad TEXT,
  hash TEXT,
  total_filas INTEGER NOT NULL DEFAULT 0,
  creados INTEGER NOT NULL DEFAULT 0,
  actualizados INTEGER NOT NULL DEFAULT 0,
  campos_nuevos INTEGER NOT NULL DEFAULT 0,
  campos_actualizados INTEGER NOT NULL DEFAULT 0,
  errores JSONB NOT NULL DEFAULT '[]'::jsonb,
  creado_en TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS importaciones_hash_idx
  ON importaciones (hash);

CREATE INDEX IF NOT EXISTS importaciones_archivo_idx
  ON importaciones (LOWER(archivo));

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

CREATE TABLE IF NOT EXISTS usuarios (
  id UUID PRIMARY KEY,
  email TEXT NOT NULL,
  nombre TEXT NOT NULL,
  password_hash TEXT NOT NULL,
  rol TEXT NOT NULL DEFAULT 'tienda',
  ciudad TEXT,
  activo BOOLEAN NOT NULL DEFAULT TRUE,
  creado_en TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  actualizado_en TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE UNIQUE INDEX IF NOT EXISTS usuarios_email_unico
  ON usuarios (LOWER(email));

CREATE TABLE IF NOT EXISTS sesiones_usuario (
  token_hash TEXT PRIMARY KEY,
  usuario_id UUID NOT NULL REFERENCES usuarios(id) ON DELETE CASCADE,
  expira_en TIMESTAMPTZ NOT NULL,
  creado_en TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS sesiones_usuario_usuario_idx
  ON sesiones_usuario (usuario_id);

-- Fin del esquema limpio local.

-- Usuarios iniciales completos: administrador y tiendas.
-- Contraseña para todos: 123456
-- Este bloque es idempotente: crea o actualiza los usuarios por correo.

DROP TABLE IF EXISTS usuarios_iniciales;

CREATE TEMP TABLE usuarios_iniciales (
  id UUID PRIMARY KEY,
  email TEXT NOT NULL,
  nombre TEXT NOT NULL,
  password_hash TEXT NOT NULL,
  rol TEXT NOT NULL,
  ciudad TEXT
);

INSERT INTO usuarios_iniciales (id, email, nombre, password_hash, rol, ciudad) VALUES
  (
    'e1e7af93-66ab-4c23-b2cf-c29b26185e71',
    'prueba@gmail.com',
    'Administrador Pastrana',
    'bf4d99cbb2e3224d3947e4fdfe0ae8e5:c600a4e5e013b402fe866c8c94dc9830843e64388feb5683c40b90b04fba71af9a2392b3cf12f4866bbf4be68a5f3cbed2876e09706ad6a538566be167ccb744',
    'admin',
    NULL
  ),
  (
    '69f2c0ca-c955-4869-81b6-77abf00902e7',
    'bitel.ascension@pastrana.pe',
    'BITEL ASCENSIÓN',
    'b2983c7094df81c4c0dd5f626931a9ba:0d2017c3c61d624f68994b3769545eb3c2a76e7a3c383770f8e56d503ab47a3641052ab600ab974acaa42c90ab890f39e73804221d5eae4c8abf976893c6be26',
    'tienda',
    'BITEL ASCENSIÓN'
  ),
  (
    'abc471f9-59e3-49c5-a37b-f9dc0278fcd1',
    'bitel.lircay@pastrana.pe',
    'BITEL LIRCAY',
    '33ed7fb1440731580565814cd08477b9:52d072771e3879bd4b32e2c01f4ee6fe4c055c7756c831bdbc191c28ccbe46d28bcb686796056d4d8c3a4b51737eaefd2515b9c62c67d91d084b13b169b0c0e5',
    'tienda',
    'BITEL LIRCAY'
  ),
  (
    '65bbc18b-e0fa-42eb-8891-984f4d0f9029',
    'bitel.manchego@pastrana.pe',
    'BITEL MANCHEGO',
    '4940f89e07c71e9b39130a1a5e91c92c:9cf76e46662098175dac602966d8ca524f71bcfca68d72a95e9fe16dd3f03c69d83bb34c6d53722560903132424e8ec7d7f1e41134ca16d5e89e82d0fc2a71c5',
    'tienda',
    'BITEL MANCHEGO'
  ),
  (
    'fcf9e2c4-9d13-41dd-99e9-f4b7c4160fb6',
    'bitel.virrey@pastrana.pe',
    'BITEL VIRREY',
    '1726c7a8f758460da3fcf974685e0874:fd3566354cf633e7db439fcf25b536a32f53204042ebe94fa98ef5a848df83fa6656e51fdf471ecccdf92b49c28786d3ffb56bd01f7e02115d2428eb6b6992ae',
    'tienda',
    'BITEL VIRREY'
  ),
  (
    'a3468072-ebe0-4f44-aa47-67bc135a7141',
    'claro.lircay@pastrana.pe',
    'CLARO LIRCAY',
    'd87de7a70a78104eec5f6532dbadc036:1871232ffbb19ebedfa9c464be578cecad78108273ea5d84545d74cd6c992cc4df191974d481072f12a2b988b90118170cae5bee97378a3d94ee99ddbe6297d9',
    'tienda',
    'CLARO LIRCAY'
  ),
  (
    '293d5f19-a159-4565-a5b2-91bfae535707',
    'claro.manchego@pastrana.pe',
    'CLARO MANCHEGO',
    'a2e006ad2388df8e634bd35e4dc0dfc5:747c53e5fa637b824693a6ce638055b90bbe5a9658e3a705b40542a6245b1df6a022941b4bef7b4023174962cdc54c03c58a6c3269ccdd20df370a5caf700f87',
    'tienda',
    'CLARO MANCHEGO'
  ),
  (
    '0ca87413-54ff-4890-b72a-cbe9509df750',
    'claro.paucara@pastrana.pe',
    'CLARO PAUCARÁ',
    '94d21d8128467c6cdf57aa0b854f1a76:4af4d2b14b115f2dca72a03ce441919229b2ded68efb0032018573623d10de7305d84de10f9331bf035644b55b64d8bde58f34f61ed3dba104240708de44f48b',
    'tienda',
    'CLARO PAUCARÁ'
  ),
  (
    '0344063b-b9ae-43e2-a885-e6a9df67f970',
    'claro.virrey@pastrana.pe',
    'CLARO VIRREY TOLEDO',
    'ad650e38c6787a23dfc9fd182c60b7be:8b46c859705c4d9efd3c10f518595af4b5f9dabcb9865749a0b0ee498220c07a5e6e1e87db29016eae107f621a53fdb6b36c536332c161d450e7b20a17faee60',
    'tienda',
    'CLARO VIRREY TOLEDO'
  );

INSERT INTO usuarios (id, email, nombre, password_hash, rol, ciudad, activo)
SELECT id, email, nombre, password_hash, rol, ciudad, TRUE
FROM usuarios_iniciales
ON CONFLICT DO NOTHING;

UPDATE usuarios u
SET nombre = t.nombre,
    password_hash = t.password_hash,
    rol = t.rol,
    ciudad = t.ciudad,
    activo = TRUE,
    actualizado_en = NOW()
FROM usuarios_iniciales t
WHERE LOWER(u.email) = LOWER(t.email);

DROP TABLE usuarios_iniciales;

-- El backend local se conecta como "pastrana". Si este archivo se ejecuta
-- desde pgAdmin con "postgres", las tablas quedan de postgres y falla la
-- migracion "debe ser dueno de la tabla productos". Se corrige el dueno.
ALTER TABLE public.campos OWNER TO pastrana;
ALTER TABLE public.codigos OWNER TO pastrana;
ALTER TABLE public.escaneos OWNER TO pastrana;
ALTER TABLE public.fotos OWNER TO pastrana;
ALTER TABLE public.importacion_productos OWNER TO pastrana;
ALTER TABLE public.importaciones OWNER TO pastrana;
ALTER TABLE public.productos OWNER TO pastrana;
ALTER TABLE public.sesiones_escaneo OWNER TO pastrana;
ALTER TABLE public.sesiones_usuario OWNER TO pastrana;
ALTER TABLE public.usuarios OWNER TO pastrana;

-- Permisos para la aplicación local si el esquema fue creado por postgres.
DO $$
BEGIN
  IF current_user <> 'pastrana'
     AND EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'pastrana') THEN
    EXECUTE 'GRANT USAGE, CREATE ON SCHEMA public TO pastrana';
    EXECUTE 'GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA public TO pastrana';
    EXECUTE 'GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA public TO pastrana';
  END IF;
END
$$;