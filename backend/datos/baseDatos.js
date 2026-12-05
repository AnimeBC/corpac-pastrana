import pg from 'pg';

const { Pool } = pg;

const pool = new Pool({
  host: process.env.DB_HOST || '127.0.0.1',
  port: Number(process.env.DB_PORT) || 5432,
  user: process.env.DB_USER || 'postgres',
  password: process.env.DB_PASSWORD || undefined,
  database: process.env.DB_NAME || 'inventario_pastrana',
  // Northflank y otros PostgreSQL administrados exigen TLS.
  // En local no se activa porque DB_SSL no está definido.
  ssl: process.env.DB_SSL === 'true'
    ? { rejectUnauthorized: false }
    : false,
  max: 10,
  idleTimeoutMillis: 30_000,
  connectionTimeoutMillis: 5_000,
});

pool.on('error', (error) => {
  console.error('Error inesperado de PostgreSQL:', error);
});

export function consultar(texto, valores = []) {
  return pool.query(texto, valores);
}

export async function transaccion(callback) {
  const cliente = await pool.connect();

  try {
    await cliente.query('BEGIN');
    const resultado = await callback(cliente);
    await cliente.query('COMMIT');
    return resultado;
  } catch (error) {
    await cliente.query('ROLLBACK');
    throw error;
  } finally {
    cliente.release();
  }
}

export async function verificarConexion() {
  await pool.query('SELECT 1');

  // Migración mínima para instalaciones que ya tenían la tabla productos.
  await pool.query(
    "ALTER TABLE productos ADD COLUMN IF NOT EXISTS tipo TEXT NOT NULL DEFAULT 'producto'",
  );
  await pool.query('ALTER TABLE productos ADD COLUMN IF NOT EXISTS ciudad TEXT');
  await pool.query(
    'ALTER TABLE productos ADD COLUMN IF NOT EXISTS stock_actual INTEGER NOT NULL DEFAULT 0',
  );
  await pool.query('ALTER TABLE productos ADD COLUMN IF NOT EXISTS importacion_id UUID');
  await pool.query(
    'CREATE INDEX IF NOT EXISTS productos_importacion_idx ON productos (importacion_id)',
  );
  await pool.query('ALTER TABLE importaciones ADD COLUMN IF NOT EXISTS ciudad TEXT');
  await pool.query('ALTER TABLE importaciones ADD COLUMN IF NOT EXISTS hash TEXT');
  await pool.query('ALTER TABLE fotos ADD COLUMN IF NOT EXISTS ciudad TEXT');
  await pool.query("ALTER TABLE fotos ADD COLUMN IF NOT EXISTS codigos JSONB NOT NULL DEFAULT '[]'::jsonb");
  await pool.query(
    'ALTER TABLE fotos ADD COLUMN IF NOT EXISTS producto_id UUID REFERENCES productos(id) ON DELETE SET NULL',
  );
  await pool.query('CREATE INDEX IF NOT EXISTS fotos_producto_idx ON fotos (producto_id)');
  await pool.query(`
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
    )
  `);
  await pool.query('CREATE UNIQUE INDEX IF NOT EXISTS usuarios_email_unico ON usuarios (LOWER(email))');
  await pool.query(`
    CREATE TABLE IF NOT EXISTS sesiones_usuario (
      token_hash TEXT PRIMARY KEY,
      usuario_id UUID NOT NULL REFERENCES usuarios(id) ON DELETE CASCADE,
      expira_en TIMESTAMPTZ NOT NULL,
      creado_en TIMESTAMPTZ NOT NULL DEFAULT NOW()
    )
  `);
  await pool.query(
    'CREATE INDEX IF NOT EXISTS sesiones_usuario_usuario_idx ON sesiones_usuario (usuario_id)',
  );
  await pool.query('CREATE INDEX IF NOT EXISTS importaciones_hash_idx ON importaciones (hash)');
  await pool.query('CREATE INDEX IF NOT EXISTS importaciones_archivo_idx ON importaciones (LOWER(archivo))');

  // Los productos antiguos sin carga se asignan a la importación más reciente
  // de su misma tienda para que también se puedan eliminar por grupo.
  await pool.query(`
    UPDATE productos p
    SET importacion_id = (
      SELECT i.id
      FROM importaciones i
      WHERE i.ciudad IS NOT DISTINCT FROM p.ciudad
      ORDER BY i.creado_en DESC
      LIMIT 1
    )
    WHERE p.importacion_id IS NULL
      AND p.origen = 'excel'
      AND EXISTS (
        SELECT 1
        FROM importaciones i
        WHERE i.ciudad IS NOT DISTINCT FROM p.ciudad
      )
  `);

  await pool.query(`
    CREATE TABLE IF NOT EXISTS codigos (
      codigo TEXT PRIMARY KEY,
      producto_id UUID NOT NULL REFERENCES productos(id) ON DELETE CASCADE,
      tipo TEXT NOT NULL DEFAULT 'otro',
      modo TEXT NOT NULL DEFAULT 'unico',
      origen TEXT NOT NULL DEFAULT 'vinculado',
      creado_en TIMESTAMPTZ NOT NULL DEFAULT NOW()
    )
  `);

  await pool.query(
    'CREATE INDEX IF NOT EXISTS codigos_producto_idx ON codigos (producto_id)',
  );

  await pool.query(`
    CREATE TABLE IF NOT EXISTS sesiones_escaneo (
      id UUID PRIMARY KEY,
      categoria TEXT NOT NULL,
      modelo TEXT,
      estado TEXT NOT NULL DEFAULT 'abierta',
      iniciada_en TIMESTAMPTZ NOT NULL DEFAULT NOW(),
      cerrada_en TIMESTAMPTZ
    )
  `);

  await pool.query('ALTER TABLE escaneos ADD COLUMN IF NOT EXISTS sesion_id UUID');
  await pool.query("ALTER TABLE escaneos ADD COLUMN IF NOT EXISTS modo TEXT NOT NULL DEFAULT 'unico'");
  await pool.query("ALTER TABLE escaneos ADD COLUMN IF NOT EXISTS codigos JSONB NOT NULL DEFAULT '[]'::jsonb");
  await pool.query('CREATE INDEX IF NOT EXISTS escaneos_sesion_idx ON escaneos (sesion_id)');

  // Carga como alias los códigos que ya tienen los productos.
  await pool.query(`
    INSERT INTO codigos (codigo, producto_id, tipo, modo, origen)
    SELECT
      UPPER(TRIM(codigo)),
      id,
      CASE
        WHEN categoria = 'Celulares'
          AND REGEXP_REPLACE(UPPER(TRIM(codigo)), '[\\s-]', '', 'g') ~ '^[0-9]{15}$' THEN 'imei'
        WHEN REGEXP_REPLACE(UPPER(TRIM(codigo)), '[\\s-]', '', 'g') ~ '^[0-9]{15}$' THEN 'interno'
        WHEN REGEXP_REPLACE(UPPER(TRIM(codigo)), '[\\s-]', '', 'g') ~ '^[0-9]{8}$' THEN 'ean'
        WHEN REGEXP_REPLACE(UPPER(TRIM(codigo)), '[\\s-]', '', 'g') ~ '^[0-9]{12,14}$' THEN 'ean'
        ELSE 'otro'
      END,
      CASE
        WHEN categoria = 'Celulares'
          AND (
            REGEXP_REPLACE(UPPER(TRIM(codigo)), '[\\s-]', '', 'g') ~ '^[0-9]{15}$'
            OR NOT REGEXP_REPLACE(UPPER(TRIM(codigo)), '[\\s-]', '', 'g') ~ '^[0-9]{8}$'
            AND NOT REGEXP_REPLACE(UPPER(TRIM(codigo)), '[\\s-]', '', 'g') ~ '^[0-9]{12,14}$'
          ) THEN 'unico'
        ELSE 'repetido'
      END,
      'producto'
    FROM productos
    WHERE TRIM(COALESCE(codigo, '')) <> ''
    ON CONFLICT (codigo) DO NOTHING
  `);
}

export async function cerrarBase() {
  await pool.end();
}
