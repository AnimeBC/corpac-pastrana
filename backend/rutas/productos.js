import { Router } from 'express';
import { createHash, randomUUID } from 'node:crypto';
import { readFileSync, unlinkSync } from 'node:fs';
import { join } from 'node:path';
import {
  consultar,
  transaccion,
} from '../datos/baseDatos.js';
import {
  columnasCampo,
  columnasProducto,
} from '../datos/columnas.js';
import { subidaExcel, carpetaSubidas } from '../utilidades/archivos.js';
import { leerProductosExcel } from '../utilidades/excel.js';
import {
  crearReporteOriginal,
  enviarWorkbook,
  expandirFilasExcel,
} from '../utilidades/excelInforme.js';
import {
  guardarCodigoDeProducto,
  modoDeCodigo,
  normalizarCodigo,
  tipoCodigoParaProducto,
} from '../utilidades/codigos.js';
import {
  agregarFiltroCiudad,
  ciudadParaGuardar,
  ciudadUsuario,
  esAdmin,
  puedeAccederCiudad,
} from '../seguridad/alcance.js';
import { soloAdmin } from '../seguridad/auth.js';

const router = Router();

const texto = (valor) => String(valor ?? '').trim();
const normalizar = (valor) => texto(valor).toLowerCase();

function tiene(cuerpo, campo) {
  return Object.prototype.hasOwnProperty.call(cuerpo ?? {}, campo);
}

function atributosDe(cuerpo) {
  const atributos = cuerpo?.atributos;
  if (!atributos || typeof atributos !== 'object' || Array.isArray(atributos)) return {};

  return Object.fromEntries(
    Object.entries(atributos).map(([clave, valor]) => [String(clave), String(valor ?? '')]),
  );
}

const mapaCategorias = [
  { claves: ['celular', 'celulares', 'smartphone', 'telefono', 'honor', 'samsung', 'redmi', 'xiaomi', 'motorola', 'tecno', 'zte', 'iphone', 'poco', 'realme'], valor: 'Celulares' },
  { claves: ['accesorio', 'accesorios', 'vidrio', 'vidrios', 'estuche', 'estuches', 'cargador', 'cable', 'audifono', 'audifonos', 'parlante', 'carcasa', 'hidrogel', 'protector', 'funda', 'forro', 'adaptador', 'memoria', 'usb', 'otg', 'soporte', 'sujetador', 'cigarrera', 'dado', 'cabeza'], valor: 'Accesorios' },
  { claves: ['ganancia', 'traslado', 'chip', 'chips', 'migracion', 'recupero', 'devolucion', 'anypay', 'bypay', 'recarga', 'pago', 'tasas', 'claro', 'servicio', 'otros', 'inventario'], valor: 'Otros' },
  { claves: ['bien', 'bienes', 'equipo', 'equipos', 'activo', 'activos'], valor: 'Bienes' },
];

function categoriaDeExcel(categoriaExcel, respaldo, nombreProducto = '') {
  const fuentes = [normalizar(categoriaExcel), normalizar(nombreProducto)].filter(Boolean);

  for (const fuente of fuentes) {
    const encontrada = mapaCategorias.find((item) => {
      return item.claves.some((clave) => fuente.includes(clave));
    });
    if (encontrada) return encontrada.valor;
  }

  return respaldo || 'Otros';
}

const clavesServicio = [
  'anypay',
  'bypay',
  'recarga',
  'pago',
  'tasas',
  'ganancia',
  'servicio',
];

function tipoDeExcel(categoriaExcel, nombreProducto = '') {
  const fuentes = [normalizar(categoriaExcel), normalizar(nombreProducto)].filter(Boolean);
  return fuentes.some((fuente) =>
    clavesServicio.some((clave) => fuente.includes(clave)),
  )
    ? 'servicio'
    : 'producto';
}

function itemDesdeCuerpo(cuerpo, actual = {}) {
  const atributos = tiene(cuerpo, 'atributos')
    ? atributosDe(cuerpo)
    : (actual.atributos ?? {});

  return {
    producto: tiene(cuerpo, 'producto') ? texto(cuerpo.producto) : actual.producto,
    codigo: tiene(cuerpo, 'codigo') ? normalizarCodigo(cuerpo.codigo) : actual.codigo,
    cantidad: tiene(cuerpo, 'cantidad') ? Number(cuerpo.cantidad) : (actual.cantidad ?? 0),
    estado: tiene(cuerpo, 'estado') ? texto(cuerpo.estado) : (actual.estado ?? ''),
    categoria: tiene(cuerpo, 'categoria') ? texto(cuerpo.categoria) : (actual.categoria ?? 'Otros'),
    tipo: tiene(cuerpo, 'tipo') ? (texto(cuerpo.tipo) || 'producto') : (actual.tipo ?? 'producto'),
    categoriaExcel: tiene(cuerpo, 'categoriaExcel') ? texto(cuerpo.categoriaExcel) : (actual.categoriaExcel ?? ''),
    marca: tiene(cuerpo, 'marca') ? texto(cuerpo.marca) : (actual.marca ?? ''),
    precioCompra: tiene(cuerpo, 'precioCompra') ? texto(cuerpo.precioCompra) : (actual.precioCompra ?? ''),
    precioVenta: tiene(cuerpo, 'precioVenta') ? texto(cuerpo.precioVenta) : (actual.precioVenta ?? ''),
    stockMinimo: tiene(cuerpo, 'stockMinimo') ? texto(cuerpo.stockMinimo) : (actual.stockMinimo ?? ''),
    detalle: tiene(cuerpo, 'detalle') ? texto(cuerpo.detalle) : (actual.detalle ?? ''),
    almacen: tiene(cuerpo, 'almacen') ? texto(cuerpo.almacen) : (actual.almacen ?? ''),
    ciudad: tiene(cuerpo, 'ciudad') ? texto(cuerpo.ciudad) : (actual.ciudad ?? ''),
    atributos,
  };
}

function validarProducto(item) {
  if (!item.producto || !item.codigo) {
    return 'El producto y el código/IMEI son obligatorios.';
  }
  if (!Number.isFinite(item.cantidad) || item.cantidad < 0) {
    return 'La cantidad no es válida.';
  }
  return null;
}

function esUuid(valor) {
  return /^[0-9a-f]{8}-[0-9a-f]{4}-[1-5][0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}$/i.test(valor);
}

async function insertarProducto(cliente, item, origen, importacionId = null) {
  const { rows } = await cliente.query(
    `INSERT INTO productos
      (id, producto, codigo, cantidad, estado, categoria, categoria_excel, tipo, marca,
       precio_compra, precio_venta, stock_minimo, detalle, almacen, ciudad, atributos, origen, importacion_id)
     VALUES ($1,$2,$3,$4,$5,$6,$7,$8,$9,$10,$11,$12,$13,$14,$15,$16,$17,$18)
     RETURNING ${columnasProducto}`,
    [
      randomUUID(),
      item.producto,
      item.codigo,
      Math.trunc(item.cantidad),
      item.estado,
      item.categoria,
      item.categoriaExcel || null,
      item.tipo || 'producto',
      item.marca || null,
      item.precioCompra || null,
      item.precioVenta || null,
      item.stockMinimo || null,
      item.detalle || null,
      item.almacen || null,
      item.ciudad || null,
      JSON.stringify(item.atributos),
      origen,
      importacionId,
    ],
  );

  await guardarCodigoDeProducto(cliente, rows[0]);
  return rows[0];
}

async function actualizarProducto(cliente, id, item, importacionId = null, reiniciarActual = false) {
  const { rows } = await cliente.query(
    `UPDATE productos SET
       producto = $2, codigo = $3, cantidad = $4, estado = $5, categoria = $6,
       categoria_excel = $7, marca = $8, precio_compra = $9, precio_venta = $10,
       stock_minimo = $11, detalle = $12, almacen = $13, atributos = $14,
       tipo = $15, ciudad = $16, importacion_id = COALESCE($17, importacion_id),
       stock_actual = CASE WHEN $18 THEN 0 ELSE stock_actual END,
       actualizado_en = NOW()
     WHERE id = $1
     RETURNING ${columnasProducto}`,
    [
      id,
      item.producto,
      item.codigo,
      Math.trunc(item.cantidad),
      item.estado,
      item.categoria,
      item.categoriaExcel || null,
      item.marca || null,
      item.precioCompra || null,
      item.precioVenta || null,
      item.stockMinimo || null,
      item.detalle || null,
      item.almacen || null,
      JSON.stringify(item.atributos),
      item.tipo || 'producto',
      item.ciudad || null,
      importacionId,
      reiniciarActual,
    ],
  );

  await guardarCodigoDeProducto(cliente, rows[0]);
  return rows[0];
}

router.get('/', async (req, res, next) => {
  try {
    const condiciones = [];
    const valores = [];
    const categoria = normalizar(req.query.categoria);
    const buscar = normalizar(req.query.buscar);
    const ciudad = texto(req.query.ciudad);
    const importacionId = texto(req.query.importacionId);
    const soloNuevos = normalizar(req.query.nuevos) === '1' ||
      normalizar(req.query.soloNuevos) === '1';
    const stock = normalizar(req.query.stock);
    const orden = normalizar(req.query.orden);
    const limite = Math.min(Math.max(Number(req.query.limite) || 0, 0), 500);
    const offset = Math.max(Number(req.query.offset) || 0, 0);

    if (categoria) {
      valores.push(categoria);
      condiciones.push(`LOWER(categoria) = $${valores.length}`);
    }

    if (buscar) {
      valores.push(`%${buscar}%`);
      condiciones.push(`(LOWER(producto) LIKE $${valores.length} OR LOWER(codigo) LIKE $${valores.length})`);
    }

    // Solo el admin puede filtrar por otra tienda. Un usuario de tienda
    // queda encerrado en su propia ciudad por agregarFiltroCiudad().
    if (ciudad && esAdmin(req)) {
      if (normalizar(ciudad) === 'sin ciudad') {
        condiciones.push("(ciudad IS NULL OR TRIM(ciudad) = '')");
      } else {
        valores.push(ciudad);
        condiciones.push(`LOWER(ciudad) = LOWER($${valores.length})`);
      }
    }

    if (importacionId && esAdmin(req)) {
      valores.push(importacionId);
      condiciones.push(`importacion_id = $${valores.length}`);
    }

    if (soloNuevos) {
      condiciones.push(
        `EXISTS (
           SELECT 1 FROM escaneos e
           WHERE e.producto_id = productos.id
             AND e.encontrado = TRUE
         )`,
      );
    }

    if (stock === 'con') {
      condiciones.push('cantidad > 0');
    } else if (stock === 'sin') {
      condiciones.push('cantidad = 0');
    }

    agregarFiltroCiudad(req, condiciones, valores);

    const where = condiciones.length ? `WHERE ${condiciones.join(' AND ')}` : '';
    const ordenSql = orden === 'antiguos'
      ? 'creado_en ASC'
      : orden === 'nombre'
        ? 'LOWER(producto) ASC'
        : orden === 'stock'
          ? 'cantidad DESC'
          : 'creado_en DESC';

    const paginacion = limite > 0
      ? `LIMIT ${limite} OFFSET ${offset}`
      : '';

    const { rows } = await consultar(
      `SELECT ${columnasProducto} FROM productos ${where} ORDER BY ${ordenSql} ${paginacion}`,
      valores,
    );

    res.json(rows);
  } catch (error) {
    next(error);
  }
});

router.get('/importaciones/verificar', async (req, res, next) => {
  try {
    const hash = texto(req.query.hash).toLowerCase();
    const archivo = texto(req.query.archivo);
    const ciudad = ciudadParaGuardar(req, req.query.ciudad);

    if (!hash && !archivo) {
      return res.status(400).json({ error: 'Falta el archivo o el hash para verificar.' });
    }

    const condiciones = [];
    const valores = [];

    if (hash) {
      valores.push(hash);
      condiciones.push(`hash = $${valores.length}`);
    }

    if (archivo) {
      valores.push(archivo);
      const posicionArchivo = valores.length;

      if (ciudad) {
        valores.push(ciudad);
        condiciones.push(
          `(LOWER(archivo) = LOWER($${posicionArchivo}) AND ciudad = $${valores.length})`,
        );
      } else {
        condiciones.push(`LOWER(archivo) = LOWER($${posicionArchivo})`);
      }
    }

    const { rows } = await consultar(
      `SELECT archivo, ciudad, creado_en AS "creadoEn"
       FROM importaciones
       WHERE creado_en::date = CURRENT_DATE
         AND (${condiciones.join(' OR ')})
       ORDER BY creado_en DESC
       LIMIT 1`,
      valores,
    );

    if (rows.length === 0) {
      return res.json({ duplicado: false });
    }

    res.json({ duplicado: true, importacion: rows[0] });
  } catch (error) {
    next(error);
  }
});

router.get('/importaciones', soloAdmin, async (_req, res, next) => {
  try {
    const { rows } = await consultar(
      `SELECT i.id, i.archivo, i.categoria, i.ciudad,
         i.total_filas AS "totalFilas", i.creados, i.actualizados,
         i.errores, i.creado_en AS "creadoEn",
         COALESCE((
           SELECT COUNT(*)::int
           FROM productos p
           WHERE p.importacion_id = i.id
         ), 0) AS productos
       FROM importaciones i
       ORDER BY i.creado_en DESC`,
    );

    res.json(rows);
  } catch (error) {
    next(error);
  }
});

router.delete('/importaciones/:id', soloAdmin, async (req, res, next) => {
  try {
    if (!esUuid(req.params.id)) {
      return res.status(404).json({ error: 'Carga no encontrada.' });
    }

    const resultado = await transaccion(async (cliente) => {
      const { rows: productos } = await cliente.query(
        'SELECT id, codigo FROM productos WHERE importacion_id = $1',
        [req.params.id],
      );
      const ids = [...new Set(productos.map((item) => item.id))];
      const { rows: codigosGuardados } = await cliente.query(
        'SELECT codigo, producto_id FROM codigos WHERE producto_id = ANY($1::uuid[])',
        [ids],
      );
      const codigos = [...new Set([
        ...productos.map((item) => item.codigo),
        ...codigosGuardados.map((item) => item.codigo),
      ].map((codigo) => String(codigo || '').trim().toLowerCase()).filter(Boolean))];

      const { rows: fotos } = await cliente.query(
        `SELECT id, archivo FROM fotos
         WHERE producto_id = ANY($1::uuid[])
            OR LOWER(codigo) = ANY($2::text[])
            OR EXISTS (
              SELECT 1
              FROM jsonb_array_elements_text(codigos) AS c(value)
              WHERE LOWER(c.value) = ANY($2::text[])
            )`,
        [ids, codigos],
      );

      const fotosIds = [...new Set(fotos.map((item) => item.id))];

      await cliente.query(
        `DELETE FROM escaneos
         WHERE producto_id = ANY($1::uuid[])
            OR LOWER(codigo) = ANY($2::text[])
            OR EXISTS (
              SELECT 1
              FROM jsonb_array_elements_text(escaneos.codigos) AS c(value)
              WHERE LOWER(c.value) = ANY($2::text[])
            )`,
        [ids, codigos],
      );

      if (fotosIds.length > 0) {
        await cliente.query(
          'DELETE FROM fotos WHERE id = ANY($1::uuid[])',
          [fotosIds],
        );
      }

      const eliminados = await cliente.query(
        'DELETE FROM productos WHERE importacion_id = $1 RETURNING id',
        [req.params.id],
      );
      const importacion = await cliente.query(
        'DELETE FROM importaciones WHERE id = $1 RETURNING id',
        [req.params.id],
      );

      return {
        eliminados: eliminados.rowCount,
        encontrada: importacion.rowCount > 0,
        archivos: fotos.map((item) => item.archivo).filter(Boolean),
      };
    });

    if (!resultado.encontrada) {
      return res.status(404).json({ error: 'Carga no encontrada.' });
    }

    for (const archivo of resultado.archivos) {
      try {
        unlinkSync(join(carpetaSubidas, archivo));
      } catch {
        // Si el archivo ya no existe, se continúa.
      }
    }

    res.json({
      mensaje: 'Carga eliminada con sus productos, escaneos e imágenes.',
      eliminados: resultado.eliminados,
      imagenes: resultado.archivos.length,
    });
  } catch (error) {
    next(error);
  }
});

router.get('/importaciones/:id/productos', soloAdmin, async (req, res, next) => {
  try {
    if (!esUuid(req.params.id)) {
      return res.status(404).json({ error: 'Carga no encontrada.' });
    }

    const { rows } = await consultar(
      `SELECT id, producto_id AS "productoId", producto, codigo, cantidad,
         estado, categoria, categoria_excel AS "categoriaExcel", tipo,
         marca, precio_compra AS "precioCompra", precio_venta AS "precioVenta",
         stock_minimo AS "stockMinimo", detalle, almacen, atributos, imeis,
         creado_en AS "creadoEn"
       FROM importacion_productos
       WHERE importacion_id = $1
       ORDER BY producto, codigo`,
      [req.params.id],
    );

    res.json(rows);
  } catch (error) {
    next(error);
  }
});

router.get('/importaciones/:id/excel', soloAdmin, async (req, res, next) => {
  try {
    if (!esUuid(req.params.id)) {
      return res.status(404).json({ error: 'Carga no encontrada.' });
    }

    const { rows: originales } = await consultar(
      `SELECT producto, codigo, imeis, cantidad, estado, categoria,
         categoria_excel AS "categoriaExcel", tipo, marca,
         precio_compra AS "precioCompra", precio_venta AS "precioVenta",
         stock_minimo AS "stockMinimo", detalle, almacen
       FROM importacion_productos
       WHERE importacion_id = $1
       ORDER BY producto, codigo`,
      [req.params.id],
    );

    const workbook = await crearReporteOriginal({
      titulo: 'Excel subido',
      subtitulo: 'Copia original del Excel cargado',
      meta: [
        `Registros: ${originales.length}`,
        `Fecha: ${new Date().toISOString().slice(0, 10)}`,
      ],
      filas: expandirFilasExcel(originales),
    });

    return enviarWorkbook(
      res,
      workbook,
      `excel-subido-${new Date().toISOString().slice(0, 10)}.xlsx`,
    );
  } catch (error) {
    next(error);
  }
});

router.delete('/tiendas/:ciudad/nuevo', soloAdmin, async (req, res, next) => {
  try {
    const ciudad = texto(req.params.ciudad);
    if (!ciudad) {
      return res.status(400).json({ error: 'Indica la tienda.' });
    }

    const resultado = await transaccion(async (cliente) => {
      const { rows: productos } = await cliente.query(
        `SELECT id, codigo, COALESCE(origen, 'excel') AS origen
         FROM productos
         WHERE LOWER(ciudad) = LOWER($1)`,
        [ciudad],
      );
      const ids = productos.map((item) => item.id);
      const { rows: codigosGuardados } = await cliente.query(
        'SELECT codigo, producto_id FROM codigos WHERE producto_id = ANY($1::uuid[])',
        [ids],
      );
      const codigos = [...new Set([
        ...productos.map((item) => item.codigo),
        ...codigosGuardados.map((item) => item.codigo),
      ].map((codigo) => String(codigo || '').trim().toLowerCase()).filter(Boolean))];
      const nuevos = productos.filter((item) => item.origen === 'escaneo');
      const nuevosIds = nuevos.map((item) => item.id);
      const nuevosCodigos = [...new Set([
        ...nuevos.map((item) => item.codigo),
        ...codigosGuardados
          .filter((item) => nuevosIds.includes(item.producto_id))
          .map((item) => item.codigo),
      ].map((codigo) => String(codigo || '').trim().toLowerCase()).filter(Boolean))];

      const { rows: fotos } = await cliente.query(
        `SELECT DISTINCT f.id, f.archivo
         FROM fotos f
         WHERE f.producto_id = ANY($1::uuid[])
            OR LOWER(f.codigo) = ANY($2::text[])
            OR EXISTS (
              SELECT 1
              FROM jsonb_array_elements_text(f.codigos) AS c(value)
              WHERE LOWER(c.value) = ANY($2::text[])
            )
            OR EXISTS (
              SELECT 1
              FROM escaneos e
              WHERE e.foto_id = f.id
                AND (
                  e.producto_id = ANY($3::uuid[])
                  OR LOWER(e.codigo) = ANY($4::text[])
                  OR EXISTS (
                    SELECT 1
                    FROM jsonb_array_elements_text(e.codigos) AS ec(value)
                    WHERE LOWER(ec.value) = ANY($4::text[])
                  )
                )
            )`,
        [nuevosIds, nuevosCodigos, ids, codigos],
      );
      const fotosIds = fotos.map((item) => item.id);

      await cliente.query(
        `DELETE FROM escaneos
         WHERE producto_id = ANY($1::uuid[])
            OR LOWER(codigo) = ANY($2::text[])
            OR EXISTS (
              SELECT 1
              FROM jsonb_array_elements_text(escaneos.codigos) AS c(value)
              WHERE LOWER(c.value) = ANY($2::text[])
            )`,
        [ids, codigos],
      );

      await cliente.query(
        `DELETE FROM codigos
         WHERE origen = 'escaneo'
           AND producto_id = ANY($1::uuid[])`,
        [ids],
      );

      if (fotosIds.length > 0) {
        await cliente.query(
          'DELETE FROM fotos WHERE id = ANY($1::uuid[])',
          [fotosIds],
        );
      }

      if (nuevosIds.length > 0) {
        await cliente.query(
          'DELETE FROM productos WHERE id = ANY($1::uuid[])',
          [nuevosIds],
        );
      }

      await cliente.query(
        `UPDATE productos
         SET stock_actual = 0, actualizado_en = NOW()
         WHERE LOWER(ciudad) = LOWER($1)`,
        [ciudad],
      );

      return {
        productos: nuevosIds.length,
        imagenes: fotos.map((item) => item.archivo).filter(Boolean),
      };
    });

    for (const archivo of resultado.imagenes) {
      try {
        unlinkSync(join(carpetaSubidas, archivo));
      } catch {
        // Archivo ya eliminado.
      }
    }

    res.json({
      mensaje: 'Excel nuevo eliminado con sus cambios e imágenes.',
      productos: resultado.productos,
      imagenes: resultado.imagenes.length,
    });
  } catch (error) {
    next(error);
  }
});

router.get('/:id', async (req, res, next) => {
  try {
    if (!esUuid(req.params.id)) return res.status(404).json({ error: 'Producto no encontrado.' });

    const { rows } = await consultar(
      `SELECT ${columnasProducto} FROM productos WHERE id = $1`,
      [req.params.id],
    );

    if (rows.length === 0) return res.status(404).json({ error: 'Producto no encontrado.' });
    if (!puedeAccederCiudad(req, rows[0].ciudad)) {
      return res.status(403).json({ error: 'No tienes acceso a ese producto.' });
    }

    const { rows: codigos } = await consultar(
      `SELECT codigo, tipo, modo, origen
       FROM codigos
       WHERE producto_id = $1
       ORDER BY creado_en, codigo`,
      [req.params.id],
    );

    res.json({ ...rows[0], codigos });
  } catch (error) {
    next(error);
  }
});

router.post('/', soloAdmin, async (req, res, next) => {
  try {
    const item = itemDesdeCuerpo(req.body);
    item.ciudad = ciudadParaGuardar(req, item.ciudad);

    if (!esAdmin(req) && !item.ciudad) {
      return res.status(403).json({ error: 'Tu usuario no tiene una tienda asignada.' });
    }

    const error = validarProducto(item);
    if (error) return res.status(400).json({ error });

    const repetido = await consultar(
      'SELECT 1 FROM productos WHERE LOWER(codigo) = LOWER($1) LIMIT 1',
      [item.codigo],
    );
    if (repetido.rows.length > 0) {
      return res.status(409).json({ error: 'Ya existe un producto con ese código/IMEI.' });
    }

    const producto = await transaccion((cliente) => insertarProducto(cliente, item, 'manual'));
    res.status(201).json(producto);
  } catch (error) {
    next(error);
  }
});

router.put('/:id/codigos/:codigo', soloAdmin, async (req, res, next) => {
  try {
    if (!esUuid(req.params.id)) {
      return res.status(404).json({ error: 'Producto no encontrado.' });
    }

    const codigoActual = normalizarCodigo(req.params.codigo);
    const codigoNuevo = normalizarCodigo(req.body?.codigo);
    if (!codigoActual || !codigoNuevo) {
      return res.status(400).json({ error: 'Escribe el nuevo código o ICCID.' });
    }

    const { rows: productos } = await consultar(
      `SELECT ${columnasProducto} FROM productos WHERE id = $1 LIMIT 1`,
      [req.params.id],
    );
    const producto = productos[0];
    if (!producto) {
      return res.status(404).json({ error: 'Producto no encontrado.' });
    }
    if (!puedeAccederCiudad(req, producto.ciudad)) {
      return res.status(403).json({ error: 'No tienes acceso a ese producto.' });
    }

    const { rows: actuales } = await consultar(
      `SELECT codigo FROM codigos
       WHERE producto_id = $1 AND LOWER(codigo) = LOWER($2)
       LIMIT 1`,
      [producto.id, codigoActual],
    );
    if (actuales.length === 0) {
      return res.status(404).json({ error: 'Ese código no pertenece al producto.' });
    }

    const { rows: ocupados } = await consultar(
      `SELECT p.producto
       FROM codigos c
       JOIN productos p ON p.id = c.producto_id
       WHERE LOWER(c.codigo) = LOWER($1) AND c.producto_id <> $2
       LIMIT 1`,
      [codigoNuevo, producto.id],
    );
    if (ocupados.length > 0) {
      return res.status(409).json({
        error: `El código ya está registrado en "${ocupados[0].producto}".`,
      });
    }

    const modo = modoDeCodigo(producto, codigoNuevo);
    await transaccion(async (cliente) => {
      await cliente.query(
        `UPDATE codigos
         SET codigo = $1, tipo = $2, modo = $3
         WHERE producto_id = $4 AND LOWER(codigo) = LOWER($5)`,
        [
          codigoNuevo,
          tipoCodigoParaProducto(producto, codigoNuevo),
          modo,
          producto.id,
          codigoActual,
        ],
      );

      await cliente.query(
        `UPDATE productos
         SET codigo = CASE WHEN LOWER(codigo) = LOWER($2) THEN $1 ELSE codigo END,
             actualizado_en = NOW()
         WHERE id = $3`,
        [codigoNuevo, codigoActual, producto.id],
      );

      await cliente.query(
        `UPDATE fotos
         SET codigo = $1
         WHERE producto_id = $2 AND LOWER(codigo) = LOWER($3)`,
        [codigoNuevo, producto.id, codigoActual],
      );
    });

    const { rows: actualizado } = await consultar(
      `SELECT ${columnasProducto} FROM productos WHERE id = $1`,
      [producto.id],
    );
    const { rows: codigos } = await consultar(
      `SELECT codigo, tipo, modo, origen
       FROM codigos WHERE producto_id = $1 ORDER BY creado_en, codigo`,
      [producto.id],
    );

    res.json({ ...actualizado[0], codigos });
  } catch (error) {
    next(error);
  }
});

router.delete('/:id/codigos/:codigo', soloAdmin, async (req, res, next) => {
  try {
    if (!esUuid(req.params.id)) {
      return res.status(404).json({ error: 'Producto no encontrado.' });
    }

    const codigo = normalizarCodigo(req.params.codigo);
    const { rows: productos } = await consultar(
      `SELECT ${columnasProducto} FROM productos WHERE id = $1 LIMIT 1`,
      [req.params.id],
    );
    const producto = productos[0];
    if (!producto) {
      return res.status(404).json({ error: 'Producto no encontrado.' });
    }
    if (!puedeAccederCiudad(req, producto.ciudad)) {
      return res.status(403).json({ error: 'No tienes acceso a ese producto.' });
    }

    const { rowCount } = await consultar(
      `DELETE FROM codigos
       WHERE producto_id = $1 AND LOWER(codigo) = LOWER($2)`,
      [producto.id, codigo],
    );
    if (rowCount === 0) {
      return res.status(404).json({ error: 'Ese código no pertenece al producto.' });
    }

    const { rows: siguiente } = await consultar(
      `SELECT codigo FROM codigos
       WHERE producto_id = $1
       ORDER BY creado_en, codigo
       LIMIT 1`,
      [producto.id],
    );

    await consultar(
      `UPDATE productos
       SET codigo = CASE WHEN LOWER(codigo) = LOWER($2) THEN $1 ELSE codigo END,
           actualizado_en = NOW()
       WHERE id = $3`,
      [siguiente[0]?.codigo ?? '', codigo, producto.id],
    );

    res.json({ mensaje: 'Código eliminado.', productoId: producto.id, codigo });
  } catch (error) {
    next(error);
  }
});

router.put('/:id/codigo', async (req, res, next) => {
  try {
    if (!esUuid(req.params.id)) {
      return res.status(404).json({ error: 'Producto no encontrado.' });
    }

    const nuevoCodigo = normalizarCodigo(req.body?.codigo);
    if (!nuevoCodigo) {
      return res.status(400).json({ error: 'Escribe el nuevo código o IMEI.' });
    }

    const { rows: actuales } = await consultar(
      `SELECT ${columnasProducto} FROM productos WHERE id = $1 LIMIT 1`,
      [req.params.id],
    );
    const actual = actuales[0];
    if (!actual) return res.status(404).json({ error: 'Producto no encontrado.' });
    if (!puedeAccederCiudad(req, actual.ciudad)) {
      return res.status(403).json({ error: 'No tienes acceso a ese producto.' });
    }

    const repetido = await consultar(
      'SELECT 1 FROM productos WHERE LOWER(codigo) = LOWER($1) AND id <> $2 LIMIT 1',
      [nuevoCodigo, req.params.id],
    );
    if (repetido.rows.length > 0) {
      return res.status(409).json({ error: 'Ese código/IMEI ya pertenece a otro producto.' });
    }

    const aliasAjeno = await consultar(
      `SELECT 1 FROM codigos
       WHERE LOWER(codigo) = LOWER($1) AND producto_id <> $2
       LIMIT 1`,
      [nuevoCodigo, req.params.id],
    );
    if (aliasAjeno.rows.length > 0) {
      return res.status(409).json({ error: 'Ese código ya está vinculado a otro producto.' });
    }

    const producto = await transaccion(async (cliente) => {
      await cliente.query(
        `DELETE FROM codigos
         WHERE producto_id = $1
           AND LOWER(codigo) = LOWER($2)
           AND origen = 'producto'`,
        [req.params.id, actual.codigo],
      );

      const { rows } = await cliente.query(
        `UPDATE productos
         SET codigo = $2, actualizado_en = NOW()
         WHERE id = $1
         RETURNING ${columnasProducto}`,
        [req.params.id, nuevoCodigo],
      );

      await guardarCodigoDeProducto(cliente, rows[0]);
      return rows[0];
    });

    res.json(producto);
  } catch (error) {
    next(error);
  }
});

router.put('/:id', soloAdmin, async (req, res, next) => {
  try {
    if (!esUuid(req.params.id)) return res.status(404).json({ error: 'Producto no encontrado.' });

    const actual = await consultar(
      `SELECT ${columnasProducto} FROM productos WHERE id = $1`,
      [req.params.id],
    );
    if (actual.rows.length === 0) return res.status(404).json({ error: 'Producto no encontrado.' });
    if (!puedeAccederCiudad(req, actual.rows[0].ciudad)) {
      return res.status(403).json({ error: 'No tienes acceso a ese producto.' });
    }

    const item = itemDesdeCuerpo(req.body, actual.rows[0]);
    item.ciudad = esAdmin(req) ? item.ciudad : actual.rows[0].ciudad;
    const error = validarProducto(item);
    if (error) return res.status(400).json({ error });

    const repetido = await consultar(
      'SELECT 1 FROM productos WHERE LOWER(codigo) = LOWER($1) AND id <> $2 LIMIT 1',
      [item.codigo, req.params.id],
    );
    if (repetido.rows.length > 0) {
      return res.status(409).json({ error: 'Ya existe otro producto con ese código/IMEI.' });
    }

    const producto = await transaccion((cliente) => {
      return actualizarProducto(cliente, req.params.id, item);
    });
    res.json(producto);
  } catch (error) {
    next(error);
  }
});

router.delete('/:id', soloAdmin, async (req, res, next) => {
  try {
    if (!esUuid(req.params.id)) return res.status(404).json({ error: 'Producto no encontrado.' });

    const { rows: actuales } = await consultar(
      `SELECT ${columnasProducto} FROM productos WHERE id = $1`,
      [req.params.id],
    );

    if (actuales.length === 0) return res.status(404).json({ error: 'Producto no encontrado.' });
    if (!puedeAccederCiudad(req, actuales[0].ciudad)) {
      return res.status(403).json({ error: 'No tienes acceso a ese producto.' });
    }

    const resultado = await transaccion(async (cliente) => {
      const { rows: codigosGuardados } = await cliente.query(
        'SELECT codigo FROM codigos WHERE producto_id = $1',
        [req.params.id],
      );
      const codigos = [...new Set([
        actuales[0].codigo,
        ...codigosGuardados.map((item) => item.codigo),
      ].map((codigo) => String(codigo || '').trim().toLowerCase()).filter(Boolean))];

      const { rows: fotos } = await cliente.query(
        `SELECT id, archivo
         FROM fotos
         WHERE producto_id = $1
            OR LOWER(codigo) = ANY($2::text[])
            OR EXISTS (
              SELECT 1
              FROM jsonb_array_elements_text(codigos) AS c(value)
              WHERE LOWER(c.value) = ANY($2::text[])
            )`,
        [req.params.id, codigos],
      );
      const fotosIds = fotos.map((item) => item.id);

      await cliente.query(
        `DELETE FROM escaneos
         WHERE producto_id = $1
            OR LOWER(codigo) = ANY($2::text[])
            OR EXISTS (
              SELECT 1
              FROM jsonb_array_elements_text(escaneos.codigos) AS c(value)
              WHERE LOWER(c.value) = ANY($2::text[])
            )`,
        [req.params.id, codigos],
      );

      if (fotosIds.length > 0) {
        await cliente.query(
          'DELETE FROM fotos WHERE id = ANY($1::uuid[])',
          [fotosIds],
        );
      }

      const { rows } = await cliente.query(
        `DELETE FROM productos WHERE id = $1 RETURNING ${columnasProducto}`,
        [req.params.id],
      );

      if (rows.length === 0) return null;

      return {
        producto: rows[0],
        imagenes: fotos.map((item) => item.archivo).filter(Boolean),
      };
    });

    if (!resultado) return res.status(404).json({ error: 'Producto no encontrado.' });

    for (const archivo of resultado.imagenes) {
      try {
        unlinkSync(join(carpetaSubidas, archivo));
      } catch {
        // El archivo ya no existe.
      }
    }

    res.json({
      mensaje: 'Producto eliminado con sus escaneos e imágenes.',
      producto: resultado.producto,
      imagenes: resultado.imagenes.length,
    });
  } catch (error) {
    next(error);
  }
});

router.post('/importar/previsualizar', soloAdmin, subidaExcel.single('archivo'), async (req, res, next) => {
  if (!req.file) {
    return res.status(400).json({ error: 'Falta el archivo Excel.' });
  }

  try {
    const ciudad = ciudadParaGuardar(req, req.body?.ciudad);

    if (!ciudad) {
      return res.status(400).json({ error: 'Indica para qué ciudad es el Excel.' });
    }

    const hash = createHash('sha256')
      .update(readFileSync(req.file.path))
      .digest('hex');

    const { rows: repetidas } = await consultar(
      `SELECT archivo, ciudad, creado_en AS "creadoEn"
       FROM importaciones
       WHERE creado_en::date = CURRENT_DATE
         AND hash = $1
       ORDER BY creado_en DESC
       LIMIT 1`,
      [hash],
    );

    const { productos, campos, errores, totalFilas } = leerProductosExcel(
      req.file.path,
      'Otros',
    );

    const grupos = new Map();
    let stockFisico = 0;
    let servicios = 0;

    productos.forEach((item) => {
      const categoria = categoriaDeExcel(item.categoriaExcel, 'Otros', item.producto);
      const tipo = tipoDeExcel(item.categoriaExcel, item.producto);
      const stock = tipo === 'servicio' ? 0 : item.cantidad;

      if (tipo === 'servicio') servicios += 1;
      stockFisico += stock;

      const grupo = grupos.get(categoria) ?? { categoria, productos: 0, stock: 0 };
      grupo.productos += 1;
      grupo.stock += stock;
      grupos.set(categoria, grupo);
    });

    res.json({
      archivo: req.file.originalname,
      ciudad,
      totalFilas,
      productos: productos.length,
      campos: campos.length,
      stockFisico,
      servicios,
      grupos: [...grupos.values()].sort((a, b) => a.categoria.localeCompare(b.categoria)),
      muestra: productos.map((item) => ({
        producto: item.producto,
        codigo: item.codigo,
        categoria: categoriaDeExcel(item.categoriaExcel, 'Otros', item.producto),
        cantidad: tipoDeExcel(item.categoriaExcel, item.producto) === 'servicio' ? 0 : item.cantidad,
      })),
      errores,
      duplicado: repetidas.length > 0,
      importacion: repetidas[0] ?? null,
    });
  } catch (error) {
    next(error);
  } finally {
    if (req.file?.path) {
      try {
        unlinkSync(req.file.path);
      } catch {
        // El archivo ya no existe.
      }
    }
  }
});

router.post('/importar', soloAdmin, subidaExcel.single('archivo'), async (req, res, next) => {
  if (!req.file) {
    return res.status(400).json({ error: 'Falta el archivo Excel.' });
  }

  try {
    const categoria = texto(req.body?.categoria) || 'Otros';
    const ciudad = ciudadParaGuardar(req, req.body?.ciudad);

    if (!ciudad) {
      return res.status(400).json({ error: 'Indica para qué ciudad es el Excel.' });
    }

    const hash = createHash('sha256')
      .update(readFileSync(req.file.path))
      .digest('hex');

    const { rows: repetidas } = await consultar(
      `SELECT archivo, ciudad, creado_en AS "creadoEn"
       FROM importaciones
       WHERE creado_en::date = CURRENT_DATE
         AND hash = $1
       ORDER BY creado_en DESC
       LIMIT 1`,
      [hash],
    );

    if (repetidas.length > 0) {
      return res.status(409).json({
        error: `Ese Excel ya se subió hoy${repetidas[0].ciudad ? ` para ${repetidas[0].ciudad}` : ''}.`,
        duplicado: true,
        importacion: repetidas[0],
      });
    }

    const { productos, campos, errores, totalFilas } = leerProductosExcel(req.file.path, categoria);

    if (productos.length === 0) {
      return res.status(400).json({
        error: 'No se encontraron productos válidos en el Excel.',
        errores,
      });
    }

    const categoriasImportadas = new Set(
      productos.map((item) => categoriaDeExcel(item.categoriaExcel, categoria, item.producto)),
    );
    const importacionId = randomUUID();

    const resultado = await transaccion(async (cliente) => {
      let creados = 0;
      let actualizados = 0;
      let camposNuevos = 0;
      let camposActualizados = 0;

      for (const campo of campos) {
        const existente = await cliente.query(
          `SELECT ${columnasCampo} FROM campos WHERE id = $1`,
          [campo.id],
        );

        if (existente.rows.length === 0) {
          await cliente.query(
            `INSERT INTO campos (id, nombre, tipo, opciones, categorias)
             VALUES ($1, $2, $3, $4, $5)`,
            [campo.id, campo.nombre, campo.tipo, JSON.stringify(campo.opciones), [...categoriasImportadas]],
          );
          camposNuevos += 1;
        } else {
          const actual = existente.rows[0];
          const categorias = [...new Set([
            ...(Array.isArray(actual.categorias) ? actual.categorias : []),
            ...categoriasImportadas,
          ])];
          const opcionesUnicas = new Map();

          if (campo.opciones.length > 0) {
            [...(Array.isArray(actual.opciones) ? actual.opciones : []), ...campo.opciones]
              .forEach((opcion) => {
                opcionesUnicas.set(String(opcion).trim().toLowerCase(), opcion);
              });
          }

          const opciones = [...opcionesUnicas.values()].slice(0, 80);

          await cliente.query(
            `UPDATE campos SET nombre = $2, tipo = $3, opciones = $4,
             categorias = $5, actualizado_en = NOW() WHERE id = $1`,
            [campo.id, campo.nombre, campo.tipo, JSON.stringify(opciones), categorias],
          );
          camposActualizados += 1;
        }
      }

      for (const item of productos) {
        item.codigo = normalizarCodigo(item.codigo);
        item.categoria = categoriaDeExcel(item.categoriaExcel, categoria, item.producto);
        item.tipo = tipoDeExcel(item.categoriaExcel, item.producto);
        item.ciudad = ciudad;

        // Pagos, recargas, tasas y ganancias no son stock físico.
        if (item.tipo === 'servicio') item.cantidad = 0;

        const existente = await cliente.query(
          'SELECT id, producto FROM productos WHERE LOWER(codigo) = LOWER($1) LIMIT 1',
          [item.codigo],
        );

        if (existente.rows.length > 0) {
          const productoActual = existente.rows[0].producto;

          if (normalizar(productoActual) !== normalizar(item.producto)) {
            errores.push({
              fila: item.fila ?? null,
              mensaje: `El código ${item.codigo} ya pertenece a "${productoActual}" y no se cambió por "${item.producto}".`,
            });
            continue;
          }

          await actualizarProducto(cliente, existente.rows[0].id, item, importacionId, true);
          actualizados += 1;
        } else {
          await insertarProducto(cliente, item, 'excel', importacionId);
          creados += 1;
        }
      }

      await cliente.query(
        `INSERT INTO importaciones
          (id, archivo, categoria, ciudad, hash, total_filas, creados, actualizados,
           campos_nuevos, campos_actualizados, errores)
         VALUES ($1,$2,$3,$4,$5,$6,$7,$8,$9,$10,$11)`,
        [
          importacionId,
          req.file.originalname,
          categoria,
          ciudad,
          hash,
          totalFilas,
          creados,
          actualizados,
          camposNuevos,
          camposActualizados,
          JSON.stringify(errores),
        ],
      );

      for (const item of productos) {
        const categoriaOriginal = item.categoria
          || categoriaDeExcel(item.categoriaExcel, categoria, item.producto);
        const tipoOriginal = item.tipo
          || tipoDeExcel(item.categoriaExcel, item.producto);

        await cliente.query(
          `INSERT INTO importacion_productos
            (id, importacion_id, producto_id, producto, codigo, cantidad, estado,
             categoria, categoria_excel, tipo, marca, precio_compra, precio_venta,
             stock_minimo, detalle, almacen, atributos, imeis)
           VALUES ($1,$2,$3,$4,$5,$6,$7,$8,$9,$10,$11,$12,$13,$14,$15,$16,$17,$18)`,
          [
            randomUUID(),
            importacionId,
            null,
            item.producto,
            item.codigo,
            Number(item.cantidad || 0),
            item.estado || '',
            categoriaOriginal,
            item.categoriaExcel || null,
            tipoOriginal,
            item.marca || null,
            item.precioCompra || null,
            item.precioVenta || null,
            item.stockMinimo || null,
            item.detalle || null,
            item.almacen || null,
            JSON.stringify(item.atributos ?? {}),
            item.codigo,
          ],
        );
      }

      return {
        importacionId,
        creados,
        actualizados,
        camposNuevos,
        camposActualizados,
      };
    });

    res.json({
      mensaje: 'Excel importado.',
      archivo: req.file.originalname,
      ciudad,
      totalFilas,
      ...resultado,
      categorias: [...categoriasImportadas],
      errores,
    });
  } catch (error) {
    next(error);
  } finally {
    if (req.file?.path) {
      try {
        unlinkSync(req.file.path);
      } catch {
        // El archivo ya no existe.
      }
    }
  }
});

export default router;
