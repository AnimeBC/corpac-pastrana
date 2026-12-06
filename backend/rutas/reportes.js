import { Router } from 'express';
import XLSX from 'xlsx';
import { consultar } from '../datos/baseDatos.js';
import { soloAdmin } from '../seguridad/auth.js';
import {
  crearReporteComparativo,
  crearReporteInventario,
  enviarWorkbook,
  expandirFilasExcel,
} from '../utilidades/excelInforme.js';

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
       p.id AS "productoId",
       p.codigo,
       p.precio_compra AS "precioCompra",
       p.precio_venta AS "precioVenta",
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
       p.codigo, p.cantidad, p.stock_actual, p.origen, p.importacion_id,
      p.precio_compra, p.precio_venta
     ORDER BY p.ciudad, p.categoria, subgrupo, p.producto, p.codigo`,
    valores,
  );

  return rows;
}

async function filasActual(ciudad) {
  const valores = [];
  const condiciones = ["p.tipo <> 'servicio'"];
  filtroCiudad(ciudad, valores, condiciones);

  const { rows } = await consultar(
    `SELECT
       p.ciudad,
       p.categoria,
       COALESCE(NULLIF(p.categoria_excel, ''), 'Sin subgrupo') AS subgrupo,
       p.producto,
       p.id AS "productoId",
       p.codigo,
       p.precio_compra AS "precioCompra",
       p.precio_venta AS "precioVenta",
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
         WHEN p.stock_actual > p.cantidad THEN 'EXCEDE'
         WHEN p.stock_actual >= p.cantidad THEN 'ENCONTRADO'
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
       p.codigo, p.cantidad, p.stock_actual, p.origen, p.importacion_id,
      p.precio_compra, p.precio_venta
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
       p.id AS "productoId",
       p.codigo,
       p.precio_compra AS "precioCompra",
       p.precio_venta AS "precioVenta",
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
         WHEN p.stock_actual > p.cantidad THEN 'EXCEDE'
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
       p.codigo, p.cantidad, p.stock_actual, p.origen, p.importacion_id,
      p.precio_compra, p.precio_venta
     ORDER BY p.ciudad, p.categoria, subgrupo, p.producto, p.codigo`,
    valores,
  );

  return rows;
}

async function filasNuevo(ciudad) {
  const valores = [];
  const condiciones = [
    "p.tipo <> 'servicio'",
    `EXISTS (
       SELECT 1
       FROM escaneos e
       WHERE e.producto_id = p.id
         AND e.encontrado = TRUE
     )`,
  ];
  filtroCiudad(ciudad, valores, condiciones);

  const { rows } = await consultar(
    `SELECT
       p.ciudad,
       p.categoria,
       COALESCE(NULLIF(p.categoria_excel, ''), 'Sin subgrupo') AS subgrupo,
       p.producto,
       p.id AS "productoId",
       p.codigo,
       p.precio_compra AS "precioCompra",
       p.precio_venta AS "precioVenta",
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
         WHEN p.stock_actual > p.cantidad THEN 'EXCEDE'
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
     WHERE ${condiciones.join(' AND ')}
     GROUP BY p.id, p.ciudad, p.categoria, p.categoria_excel, p.producto,
       p.codigo, p.cantidad, p.stock_actual, p.origen, p.importacion_id,
      p.precio_compra, p.precio_venta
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
    tipo === 'esperado'
      ? 'Esperado'
      : tipo === 'actual'
        ? 'Actual'
        : tipo === 'nuevo'
          ? 'Excel nuevo'
          : 'Encontrado',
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

async function responderInventario(res, tipo, ciudad, filas) {
  const filasExcel = expandirFilasExcel(filas);
  const titulos = {
    esperado: 'Inventario esperado',
    encontrado: 'Inventario encontrado',
    actual: 'Inventario actual',
    nuevo: 'Excel nuevo de la tienda',
  };

  const workbook = await crearReporteInventario({
    titulo: titulos[tipo] || 'Inventario',
    subtitulo: 'Reporte profesional generado por Inventario Pastrana',
    meta: [
      `Tienda: ${ciudad || 'Todas las tiendas'}`,
      `Fecha: ${new Date().toISOString().slice(0, 10)}`,
      `Registros: ${filasExcel.length}`,
    ],
    columnas: [
      { titulo: 'Tienda', key: 'ciudad', ancho: 17 },
      { titulo: 'Categoría', key: 'categoria', ancho: 13 },
      { titulo: 'Subgrupo', key: 'subgrupo', ancho: 17 },
      { titulo: 'Producto', key: 'producto', ancho: 32, wrap: true },
      { titulo: 'Código / IMEI', key: 'codigo', ancho: 18 },
      { titulo: 'IMEI(s)', key: 'imeis', ancho: 34, wrap: true },
      { titulo: 'Inicial', key: 'inicial', ancho: 9, tipo: 'numero' },
      { titulo: 'Actual', key: 'actual', ancho: 9, tipo: 'numero' },
      { titulo: 'Escaneados', key: 'escaneados', ancho: 11, tipo: 'numero' },
      { titulo: 'Estado', key: 'estado', ancho: 13 },
      { titulo: 'Precio compra', key: 'precioCompra', ancho: 12 },
      { titulo: 'Precio venta', key: 'precioVenta', ancho: 12 },
    ],
    filas: filasExcel,
    estadoKey: 'estado',
  });

  await enviarWorkbook(res, workbook, nombreArchivo(tipo, ciudad));
}

router.get('/comparacion', soloAdmin, async (req, res, next) => {
  try {
    const ciudad = texto(req.query.ciudad);
    const [esperado, encontrado] = await Promise.all([
      filasEsperado(ciudad),
      filasEncontrado(ciudad),
    ]);

    res.json({ esperado, encontrado });
  } catch (error) {
    next(error);
  }
});

router.get('/comparativo', soloAdmin, async (req, res, next) => {
  try {
    const ciudad = texto(req.query.ciudad);
    const importacionId = texto(req.query.importacionId);

    if (!importacionId) {
      return res.status(400).json({ error: 'Falta la importación a comparar.' });
    }

    const { rows: original } = await consultar(
      `SELECT producto, codigo, imeis, cantidad, categoria,
         categoria_excel AS "categoriaExcel", estado, tipo, marca,
         precio_compra AS "precioCompra", precio_venta AS "precioVenta",
         stock_minimo AS "stockMinimo", detalle, almacen
       FROM importacion_productos
       WHERE importacion_id = $1
       ORDER BY producto, codigo`,
      [importacionId],
    );

    if (original.length === 0) {
      return res.status(404).json({ error: 'No hay productos en ese Excel subido.' });
    }

    const nuevo = await filasNuevo(ciudad);
    const originalExcel = expandirFilasExcel(original);
    const nuevoExcel = expandirFilasExcel(nuevo);
    const codigosOriginal = new Set(
      originalExcel.map((item) => String(item.codigo || '').trim().toLowerCase()),
    );
    const codigosNuevo = new Set(
      nuevoExcel.map((item) => String(item.codigo || '').trim().toLowerCase()),
    );

    const coinciden = originalExcel.filter((item) =>
      codigosNuevo.has(String(item.codigo || '').trim().toLowerCase()),
    ).length;
    const faltan = originalExcel.length - coinciden;
    const extras = nuevoExcel.filter((item) =>
      !codigosOriginal.has(String(item.codigo || '').trim().toLowerCase()),
    ).length;

    const faltantesList = originalExcel.filter((item) =>
      !codigosNuevo.has(String(item.codigo || '').trim().toLowerCase()),
    );
    const extrasList = nuevoExcel.filter((item) =>
      !codigosOriginal.has(String(item.codigo || '').trim().toLowerCase()),
    );

    const workbook = await crearReporteComparativo({
      ciudad,
      fecha: new Date().toISOString().slice(0, 10),
      original: originalExcel,
      nuevo: nuevoExcel,
      faltantes: faltantesList,
      extras: extrasList,
      nombreArchivo: nombreArchivo('comparativo', ciudad),
    });

    return enviarWorkbook(res, workbook, nombreArchivo('comparativo', ciudad));

    const libro = XLSX.utils.book_new();

    const resumen = [
      ['Reporte comparativo de inventario'],
      ['Tienda', ciudad || 'Todas'],
      ['Fecha', new Date().toISOString().slice(0, 10)],
      [],
      ['Indicador', 'Cantidad'],
      ['Productos del Excel subido', original.length],
      ['Productos del Excel nuevo', nuevo.length],
      ['Coinciden', coinciden],
      ['Faltan', faltan],
      ['Nuevos / extras', extras],
    ];
    const hojaResumen = XLSX.utils.aoa_to_sheet(resumen);
    hojaResumen['!cols'] = [{ wch: 34 }, { wch: 18 }];
    XLSX.utils.book_append_sheet(libro, hojaResumen, 'Resumen');

    const cabeceras = [
      'Producto', 'Código / IMEI', 'IMEI(s)', 'Cantidad', 'Categoría',
      'Subcategoría', 'Estado', 'Marca', 'Precio compra', 'Precio venta',
    ];
    const filaOriginal = original.map((item) => [
      item.producto || '',
      item.codigo || '',
      item.imeis || item.codigo || '',
      Number(item.cantidad || 0),
      item.categoria || '',
      item.categoria_excel || '',
      item.estado || '',
      item.marca || '',
      item.precio_compra || '',
      item.precio_venta || '',
    ]);
    const hojaOriginal = XLSX.utils.aoa_to_sheet([cabeceras, ...filaOriginal]);
    hojaOriginal['!cols'] = [
      { wch: 38 }, { wch: 20 }, { wch: 46 }, { wch: 12 }, { wch: 14 },
      { wch: 20 }, { wch: 14 }, { wch: 16 }, { wch: 14 }, { wch: 14 },
    ];
    XLSX.utils.book_append_sheet(libro, hojaOriginal, 'Excel subido');

    const filaNuevo = nuevo.map((item) => [
      item.producto || '',
      item.codigo || '',
      item.imeis || item.codigo || '',
      Number(item.inicial || 0),
      Number(item.actual || 0),
      Number(item.escaneados || 0),
      item.estado || '',
      item.categoria || '',
      item.subgrupo || '',
      item.ciudad || '',
    ]);
    const hojaNuevo = XLSX.utils.aoa_to_sheet([
      ['Producto', 'Código / IMEI', 'IMEI(s)', 'Inicial', 'Actual', 'Escaneados', 'Estado', 'Categoría', 'Subgrupo', 'Tienda'],
      ...filaNuevo,
    ]);
    hojaNuevo['!cols'] = [
      { wch: 38 }, { wch: 20 }, { wch: 46 }, { wch: 10 }, { wch: 10 },
      { wch: 12 }, { wch: 15 }, { wch: 14 }, { wch: 20 }, { wch: 20 },
    ];
    XLSX.utils.book_append_sheet(libro, hojaNuevo, 'Excel nuevo');

    const diferencias = [
      ...original
        .filter((item) => !codigosNuevo.has(String(item.codigo || '').trim().toLowerCase()))
        .map((item) => ['FALTA', item.producto, item.codigo, item.categoria]),
      ...nuevo
        .filter((item) => !codigosOriginal.has(String(item.codigo || '').trim().toLowerCase()))
        .map((item) => ['NUEVO / EXTRA', item.producto, item.codigo, item.categoria]),
    ];
    const hojaDiferencias = XLSX.utils.aoa_to_sheet([
      ['Diferencia', 'Producto', 'Código / IMEI', 'Categoría'],
      ...diferencias,
    ]);
    hojaDiferencias['!cols'] = [{ wch: 18 }, { wch: 38 }, { wch: 20 }, { wch: 16 }];
    XLSX.utils.book_append_sheet(libro, hojaDiferencias, 'Diferencias');

    const archivo = XLSX.write(libro, { bookType: 'xlsx', type: 'buffer' });
    const nombre = `comparativo-${ciudad ? ciudad.replace(/[^a-zA-Z0-9]+/g, '-') : 'todas'}-${new Date().toISOString().slice(0, 10)}.xlsx`;

    res.setHeader(
      'Content-Type',
      'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet',
    );
    res.setHeader('Content-Disposition', `attachment; filename="${nombre}"`);
    res.send(archivo);
  } catch (error) {
    next(error);
  }
});

router.get('/nuevo', soloAdmin, async (req, res, next) => {
  try {
    const ciudad = texto(req.query.ciudad);
    const filas = await filasNuevo(ciudad);
    await responderInventario(res, 'nuevo', ciudad, filas);
  } catch (error) {
    next(error);
  }
});

router.get('/actual', soloAdmin, async (req, res, next) => {
  try {
    const ciudad = texto(req.query.ciudad);
    const filas = await filasActual(ciudad);
    await responderInventario(res, 'actual', ciudad, filas);
  } catch (error) {
    next(error);
  }
});

router.get('/esperado', soloAdmin, async (req, res, next) => {
  try {
    const ciudad = texto(req.query.ciudad);
    const filas = await filasEsperado(ciudad);
    await responderInventario(res, 'esperado', ciudad, filas);
  } catch (error) {
    next(error);
  }
});

router.get('/encontrado', soloAdmin, async (req, res, next) => {
  try {
    const ciudad = texto(req.query.ciudad);
    const filas = await filasEncontrado(ciudad);
    await responderInventario(res, 'encontrado', ciudad, filas);
  } catch (error) {
    next(error);
  }
});

export default router;
