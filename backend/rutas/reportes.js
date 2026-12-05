import { Router } from 'express';
import XLSX from 'xlsx';
import { consultar } from '../datos/baseDatos.js';
import { soloAdmin } from '../seguridad/auth.js';

const router = Router();
const texto = (valor) => String(valor ?? '').trim();
const HOY = "(NOW() AT TIME ZONE 'America/Lima')::date";

function filtroCiudad(ciudad, valores, condiciones) {
  if (!ciudad) return;
  valores.push(ciudad);
  condiciones.push(`LOWER(p.ciudad) = LOWER($${valores.length})`);
}

async function filasEsperado(ciudad) {
  const valores = [];
  const condiciones = [
    "p.tipo <> 'servicio'",
    "COALESCE(p.origen, 'excel') <> 'escaneo'",
  ];
  filtroCiudad(ciudad, valores, condiciones);

  const { rows } = await consultar(
    `SELECT
       p.ciudad,
       p.categoria,
       COALESCE(NULLIF(p.categoria_excel, ''), 'Sin subgrupo') AS subgrupo,
       p.producto,
       p.codigo,
       COALESCE((
         SELECT STRING_AGG(c.codigo, ' | ' ORDER BY c.codigo)
         FROM codigos c
         WHERE c.producto_id = p.id
       ), p.codigo) AS imeis,
       p.cantidad AS inicial,
       p.stock_actual AS actual,
       COUNT(e.id)::int AS escaneados,
       CASE
         WHEN p.cantidad > 0 AND p.stock_actual >= p.cantidad THEN 'ENCONTRADO'
         WHEN p.stock_actual > 0 THEN 'PARCIAL'
         ELSE 'FALTANTE'
       END AS estado,
       COALESCE((
         SELECT '/archivos/' || f.archivo
         FROM fotos f
         WHERE f.producto_id = p.id
         ORDER BY f.creado_en DESC
         LIMIT 1
       ), '') AS foto
     FROM productos p
     LEFT JOIN escaneos e
       ON e.producto_id = p.id
      AND e.encontrado = TRUE
      AND e.creado_en >= ${HOY}
      AND e.creado_en < ${HOY} + INTERVAL '1 day'
     WHERE ${condiciones.join(' AND ')}
     GROUP BY p.id, p.ciudad, p.categoria, p.categoria_excel, p.producto,
       p.codigo, p.cantidad, p.stock_actual, p.origen, p.importacion_id
     ORDER BY p.ciudad, p.categoria, subgrupo, p.producto, p.codigo`,
    valores,
  );

  return rows;
}

async function filasEncontrado(ciudad) {
  const valores = [];
  const condiciones = [
    "p.tipo <> 'servicio'",
    `EXISTS (
       SELECT 1
       FROM escaneos e
       WHERE e.producto_id = p.id
         AND e.encontrado = TRUE
         AND e.creado_en >= ${HOY}
         AND e.creado_en < ${HOY} + INTERVAL '1 day'
     )`,
  ];
  filtroCiudad(ciudad, valores, condiciones);

  const { rows } = await consultar(
    `SELECT
       p.ciudad,
       p.categoria,
       COALESCE(NULLIF(p.categoria_excel, ''), 'Sin subgrupo') AS subgrupo,
       p.producto,
       p.codigo,
       COALESCE((
         SELECT STRING_AGG(c.codigo, ' | ' ORDER BY c.codigo)
         FROM codigos c
         WHERE c.producto_id = p.id
       ), p.codigo) AS imeis,
       p.cantidad AS inicial,
       p.stock_actual AS actual,
       COUNT(e.id)::int AS escaneados,
       CASE
         WHEN COALESCE(p.origen, 'excel') = 'escaneo' OR p.importacion_id IS NULL THEN 'NUEVO / RARO'
         WHEN p.stock_actual > p.cantidad THEN 'SOBRANTE'
         WHEN p.stock_actual >= p.cantidad THEN 'ENCONTRADO'
         ELSE 'PARCIAL'
       END AS estado,
       COALESCE((
         SELECT '/archivos/' || f.archivo
         FROM fotos f
         WHERE f.producto_id = p.id
         ORDER BY f.creado_en DESC
         LIMIT 1
       ), '') AS foto
     FROM productos p
     JOIN escaneos e
       ON e.producto_id = p.id
      AND e.encontrado = TRUE
      AND e.creado_en >= ${HOY}
      AND e.creado_en < ${HOY} + INTERVAL '1 day'
     WHERE ${condiciones.join(' AND ')}
     GROUP BY p.id, p.ciudad, p.categoria, p.categoria_excel, p.producto,
       p.codigo, p.cantidad, p.stock_actual, p.origen, p.importacion_id
     ORDER BY p.ciudad, p.categoria, subgrupo, p.producto, p.codigo`,
    valores,
  );

  return rows;
}

function nombreArchivo(tipo, ciudad) {
  const fecha = new Intl.DateTimeFormat('en-CA', {
    timeZone: 'America/Lima',
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
  }).format(new Date());
  const tienda = texto(ciudad)
    .normalize('NFD')
    .replace(/[\u0300-\u036f]/g, '')
    .replace(/[^a-zA-Z0-9]+/g, '-')
    .replace(/^-+|-+$/g, '')
    .toLowerCase() || 'todas';

  return `inventario-${tipo}-${tienda}-${fecha}.xlsx`;
}

function enviarExcel(res, tipo, ciudad, filas) {
  const cabeceras = [
    'Tienda',
    'Categoría',
    'Subgrupo',
    'Producto',
    'Código / IMEI principal',
    'IMEI(s) asociados al producto',
    'Stock inicial Excel',
    'Stock actual',
    'Escaneados hoy',
    'Estado',
    'Foto',
  ];

  const datos = filas.map((fila) => [
    fila.ciudad || '',
    fila.categoria || '',
    fila.subgrupo || '',
    fila.producto || '',
    fila.codigo || '',
    fila.imeis || '',
    Number(fila.inicial || 0),
    Number(fila.actual || 0),
    Number(fila.escaneados || 0),
    fila.estado || '',
    fila.foto || '',
  ]);

  const hoja = XLSX.utils.aoa_to_sheet([cabeceras, ...datos]);
  hoja['!cols'] = [
    { wch: 20 },
    { wch: 14 },
    { wch: 20 },
    { wch: 34 },
    { wch: 18 },
    { wch: 44 },
    { wch: 18 },
    { wch: 18 },
    { wch: 14 },
    { wch: 15 },
    { wch: 42 },
  ];

  const libro = XLSX.utils.book_new();
  XLSX.utils.book_append_sheet(
    libro,
    hoja,
    tipo === 'esperado' ? 'Esperado' : 'Encontrado',
  );

  const archivo = XLSX.write(libro, { bookType: 'xlsx', type: 'buffer' });
  const nombre = nombreArchivo(tipo, ciudad);

  res.setHeader(
    'Content-Type',
    'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet',
  );
  res.setHeader('Content-Disposition', `attachment; filename="${nombre}"`);
  res.send(archivo);
}

router.get('/esperado', soloAdmin, async (req, res, next) => {
  try {
    const ciudad = texto(req.query.ciudad);
    const filas = await filasEsperado(ciudad);
    enviarExcel(res, 'esperado', ciudad, filas);
  } catch (error) {
    next(error);
  }
});

router.get('/encontrado', soloAdmin, async (req, res, next) => {
  try {
    const ciudad = texto(req.query.ciudad);
    const filas = await filasEncontrado(ciudad);
    enviarExcel(res, 'encontrado', ciudad, filas);
  } catch (error) {
    next(error);
  }
});

export default router;
