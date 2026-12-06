import { Router } from 'express';
import { consultar } from '../datos/baseDatos.js';
import { soloAdmin } from '../seguridad/auth.js';

const router = Router();
const SIN_TIENDA = 'Sin tienda';

router.use(soloAdmin);

function sumar(destino, fila) {
  destino.productos += Number(fila.productos || 0);
  destino.stockInicial += Number(fila.stockInicial || 0);
  destino.stockActual += Number(fila.stockActual || 0);
  destino.faltantes += Number(fila.faltantes || 0);
  destino.sobrantes += Number(fila.sobrantes || 0);
  destino.nuevos += Number(fila.nuevos || 0);
}

router.get('/resumen', async (_req, res, next) => {
  try {
    const [productos, categorias, importaciones, usuarios, escaneos, admins] = await Promise.all([
      consultar(
        `SELECT
           COALESCE(NULLIF(TRIM(ciudad), ''), 'Sin tienda') AS ciudad,
           COUNT(*)::int AS productos,
           COALESCE(SUM(CASE WHEN tipo <> 'servicio' THEN cantidad ELSE 0 END), 0)::int AS "stockInicial",
           COALESCE(SUM(CASE WHEN tipo <> 'servicio' THEN stock_actual ELSE 0 END), 0)::int AS "stockActual",
           COALESCE(SUM(CASE WHEN tipo <> 'servicio' THEN GREATEST(cantidad - stock_actual, 0) ELSE 0 END), 0)::int AS faltantes,
           COALESCE(SUM(CASE WHEN tipo <> 'servicio' THEN GREATEST(stock_actual - cantidad, 0) ELSE 0 END), 0)::int AS sobrantes,
           COUNT(*) FILTER (WHERE COALESCE(origen, 'excel') = 'escaneo')::int AS nuevos
         FROM productos
         GROUP BY 1
         ORDER BY 1`,
      ),
      consultar(
        `SELECT
           COALESCE(NULLIF(TRIM(ciudad), ''), 'Sin tienda') AS ciudad,
           categoria,
           COUNT(*)::int AS productos,
           COALESCE(SUM(CASE WHEN tipo <> 'servicio' THEN cantidad ELSE 0 END), 0)::int AS "stockInicial",
           COALESCE(SUM(CASE WHEN tipo <> 'servicio' THEN stock_actual ELSE 0 END), 0)::int AS "stockActual",
           COALESCE(SUM(CASE WHEN tipo <> 'servicio' THEN GREATEST(cantidad - stock_actual, 0) ELSE 0 END), 0)::int AS faltantes,
           COALESCE(SUM(CASE WHEN tipo <> 'servicio' THEN GREATEST(stock_actual - cantidad, 0) ELSE 0 END), 0)::int AS sobrantes,
           COUNT(*) FILTER (WHERE COALESCE(origen, 'excel') = 'escaneo')::int AS nuevos
         FROM productos
         GROUP BY 1, 2
         ORDER BY 1, 2`,
      ),
      consultar(
        `SELECT
           COALESCE(NULLIF(TRIM(ciudad), ''), 'Sin tienda') AS ciudad,
           COUNT(*)::int AS total,
           MAX(creado_en) AS "ultimaEn",
           (ARRAY_AGG(archivo ORDER BY creado_en DESC))[1] AS "ultimoArchivo",
           COALESCE(SUM(total_filas), 0)::int AS "totalFilas",
           COALESCE(SUM(creados), 0)::int AS creados,
           COALESCE(SUM(actualizados), 0)::int AS actualizados
         FROM importaciones
         GROUP BY 1
         ORDER BY 1`,
      ),
      consultar(
        `SELECT
           COALESCE(NULLIF(TRIM(ciudad), ''), 'Sin tienda') AS ciudad,
           COUNT(*)::int AS total
         FROM usuarios
         WHERE rol = 'tienda'
         GROUP BY 1
         ORDER BY 1`,
      ),
      consultar(
        `SELECT
           COALESCE(NULLIF(TRIM(p.ciudad), ''), 'Sin tienda') AS ciudad,
           COUNT(*)::int AS total
         FROM escaneos e
         JOIN productos p ON p.id = e.producto_id
         WHERE e.encontrado = TRUE
           AND e.creado_en >= (NOW() AT TIME ZONE 'America/Lima')::date
           AND e.creado_en < ((NOW() AT TIME ZONE 'America/Lima')::date + INTERVAL '1 day')
         GROUP BY 1
         ORDER BY 1`,
      ),
      consultar(
        `SELECT COUNT(*)::int AS total
         FROM usuarios
         WHERE rol = 'admin'`,
      ),
    ]);

    const mapa = new Map();

    const obtener = (ciudad) => {
      const nombre = String(ciudad || '').trim() || SIN_TIENDA;
      const clave = nombre.toLowerCase();
      let item = mapa.get(clave);

      if (!item) {
        item = {
          ciudad: nombre,
          productos: 0,
          stockInicial: 0,
          stockActual: 0,
          faltantes: 0,
          sobrantes: 0,
          nuevos: 0,
          escaneadosHoy: 0,
          importaciones: 0,
          ultimaImportacion: null,
          ultimoArchivo: null,
          usuarios: 0,
          categorias: [],
        };
        mapa.set(clave, item);
      }

      return item;
    };

    productos.rows.forEach((fila) => {
      const tienda = obtener(fila.ciudad);
      sumar(tienda, fila);
    });

    categorias.rows.forEach((fila) => {
      const tienda = obtener(fila.ciudad);
      tienda.categorias.push({
        categoria: fila.categoria || 'Otros',
        productos: Number(fila.productos || 0),
        stockInicial: Number(fila.stockInicial || 0),
        stockActual: Number(fila.stockActual || 0),
        faltantes: Number(fila.faltantes || 0),
        sobrantes: Number(fila.sobrantes || 0),
        nuevos: Number(fila.nuevos || 0),
      });
    });

    importaciones.rows.forEach((fila) => {
      const tienda = obtener(fila.ciudad);
      tienda.importaciones = Number(fila.total || 0);
      tienda.ultimaImportacion = fila.ultimaEn || null;
      tienda.ultimoArchivo = fila.ultimoArchivo || null;
    });

    usuarios.rows.forEach((fila) => {
      const tienda = obtener(fila.ciudad);
      tienda.usuarios = Number(fila.total || 0);
    });

    escaneos.rows.forEach((fila) => {
      const tienda = obtener(fila.ciudad);
      tienda.escaneadosHoy = Number(fila.total || 0);
    });

    const tiendas = [...mapa.values()]
      .map((tienda) => ({
        ...tienda,
        categorias: tienda.categorias.sort((a, b) =>
          String(a.categoria).localeCompare(String(b.categoria), 'es'),
        ),
      }))
      .sort((a, b) => {
        if (a.ciudad === SIN_TIENDA) return 1;
        if (b.ciudad === SIN_TIENDA) return -1;
        return a.ciudad.localeCompare(b.ciudad, 'es');
      });

    const totales = tiendas.reduce(
      (total, tienda) => {
        total.productos += tienda.productos;
        total.stockInicial += tienda.stockInicial;
        total.stockActual += tienda.stockActual;
        total.faltantes += tienda.faltantes;
        total.sobrantes += tienda.sobrantes;
        total.nuevos += tienda.nuevos;
        total.escaneadosHoy += tienda.escaneadosHoy;
        total.importaciones += tienda.importaciones;
        total.usuarios += tienda.usuarios;
        return total;
      },
      {
        tiendas: tiendas.filter((tienda) => tienda.ciudad !== SIN_TIENDA).length,
        productos: 0,
        stockInicial: 0,
        stockActual: 0,
        faltantes: 0,
        sobrantes: 0,
        nuevos: 0,
        escaneadosHoy: 0,
        importaciones: 0,
        usuarios: 0,
        admins: Number(admins.rows[0]?.total || 0),
      },
    );

    res.json({ totales, tiendas });
  } catch (error) {
    next(error);
  }
});

export default router;
