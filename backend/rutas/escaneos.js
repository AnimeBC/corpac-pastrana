import { Router } from 'express';
import { randomUUID } from 'node:crypto';
import { consultar, transaccion } from '../datos/baseDatos.js';
import {
  columnasEscaneo,
  columnasProducto,
} from '../datos/columnas.js';
import {
  guardarCodigoDeProducto,
  modoDeCodigo,
  normalizarCodigo,
  tipoCodigoParaProducto,
  tipoDeCodigo,
} from '../utilidades/codigos.js';
import { buscarModeloTac } from '../utilidades/tac.js';
import {
  buscarNombreProductoExterno,
  operadorIccidPeru,
} from '../utilidades/productosExternos.js';
import {
  agregarFiltroCiudad,
  ciudadParaGuardar,
  esAdmin,
  puedeAccederCiudad,
} from '../seguridad/alcance.js';
import { soloAdmin } from '../seguridad/auth.js';

const router = Router();

const texto = (valor) => String(valor ?? '').trim();
const normalizar = (valor) => texto(valor).toLowerCase();

function esUuid(valor) {
  return /^[0-9a-f]{8}-[0-9a-f]{4}-[1-5][0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}$/i.test(valor);
}

function fotoIdValido(valor) {
  return esUuid(valor);
}

function codigosDeCuerpo(cuerpo) {
  const lista = [];

  if (Array.isArray(cuerpo?.codigos)) {
    lista.push(...cuerpo.codigos);
  }

  if (cuerpo?.codigo) {
    lista.push(cuerpo.codigo);
  }

  return [...new Set(lista.map(normalizarCodigo).filter(Boolean))];
}

function claveModelo(nombre) {
  return texto(nombre)
    .toUpperCase()
    .replace(/\bGB\b/g, '')
    .replace(/\s+/g, '')
    .replace(/[^A-Z0-9/+-]/g, '');
}

function modelosCoinciden(nombre, modelo) {
  if (!modelo) return true;
  return claveModelo(nombre) === claveModelo(modelo);
}

async function productoPorId(id, req) {
  if (!esUuid(id)) return null;
  const { rows } = await consultar(
    `SELECT ${columnasProducto} FROM productos WHERE id = $1`,
    [id],
  );

  const producto = rows[0] ?? null;
  if (!producto) return null;
  return puedeAccederCiudad(req, producto.ciudad) ? producto : null;
}

async function contarEscaneados(productoId, sesionId, modo) {
  if (!productoId || !sesionId) return 0;

  const consulta = modo === 'unico'
    ? `SELECT COUNT(DISTINCT codigo)::int AS total
       FROM escaneos
       WHERE producto_id = $1 AND sesion_id = $2 AND encontrado = TRUE`
    : `SELECT COUNT(*)::int AS total
       FROM escaneos
       WHERE producto_id = $1 AND sesion_id = $2 AND encontrado = TRUE`;

  const { rows } = await consultar(consulta, [productoId, sesionId]);
  return Number(rows[0]?.total ?? 0);
}

async function contarEscaneadosGlobal(productoId, modo) {
  if (!productoId) return 0;

  const consulta = modo === 'unico'
    ? `SELECT COUNT(DISTINCT codigo)::int AS total
       FROM escaneos
       WHERE producto_id = $1 AND encontrado = TRUE`
    : `SELECT COUNT(*)::int AS total
       FROM escaneos
       WHERE producto_id = $1 AND encontrado = TRUE`;

  const { rows } = await consultar(consulta, [productoId]);
  return Number(rows[0]?.total ?? 0);
}

async function actualizarStockActual(productoId, modo) {
  const actual = await contarEscaneadosGlobal(productoId, modo);
  await consultar(
    'UPDATE productos SET stock_actual = $2, actualizado_en = NOW() WHERE id = $1',
    [productoId, actual],
  );
  return actual;
}

async function sugerenciasDe(codigo, modelo, categoria, req) {
  const limpio = codigo.replace(/[\s-]/g, '');
  const prefijo = limpio.slice(0, 8);

  if (prefijo.length < 6) return [];

  const valores = [prefijo];
  const condiciones = [
    `(
       UPPER(REPLACE(TRIM(codigo), ' ', '')) LIKE $1 || '%'
       OR EXISTS (
         SELECT 1 FROM codigos c
         WHERE c.producto_id = productos.id
           AND UPPER(REPLACE(c.codigo, ' ', '')) LIKE $1 || '%'
       )
     )`,
  ];

  if (modelo && claveModelo(modelo) !== claveModelo(codigo)) {
    valores.push(`%${texto(modelo)}%`);
    condiciones.push(`LOWER(producto) LIKE LOWER($${valores.length})`);
  }

  if (categoria) {
    valores.push(categoria);
    condiciones.push(`categoria = $${valores.length}`);
  }

  agregarFiltroCiudad(req, condiciones, valores);

  const { rows } = await consultar(
    `SELECT ${columnasProducto}
     FROM productos
     WHERE ${condiciones.join(' AND ')}
     ORDER BY LOWER(producto)
     LIMIT 8`,
    valores,
  );

  return rows;
}

async function buscarProducto(codigos, req) {
  const { rows: alias } = await consultar(
    `SELECT codigo, producto_id, tipo, modo
     FROM codigos
     WHERE REGEXP_REPLACE(UPPER(codigo), '[^A-Z0-9]', '', 'g') = ANY($1::text[])
     LIMIT 1`,
    [codigos.map(claveCodigo)],
  );

  if (alias.length > 0) {
    const producto = await productoPorId(alias[0].producto_id, req);
    if (producto) {
      return {
        producto,
        codigo: alias[0].codigo,
        tipoCodigo: alias[0].tipo,
        modo: alias[0].modo,
      };
    }
  }

  const condiciones = [
    "REGEXP_REPLACE(UPPER(codigo), '[^A-Z0-9]', '', 'g') = ANY($1::text[])",
  ];
  const valores = [codigos.map(claveCodigo)];
  agregarFiltroCiudad(req, condiciones, valores);

  const { rows: productos } = await consultar(
    `SELECT ${columnasProducto}
     FROM productos
     WHERE ${condiciones.join(' AND ')}
     LIMIT 1`,
    valores,
  );

  if (productos.length === 0) {
    return {
      producto: null,
      codigo: codigos[0],
      tipoCodigo: tipoDeCodigo(codigos[0]),
      modo: null,
    };
  }

  const producto = productos[0];
  await guardarCodigoDeProducto({ query: consultar }, producto);

  return {
    producto,
    codigo: normalizarCodigo(producto.codigo),
    tipoCodigo: tipoCodigoParaProducto(producto, producto.codigo),
    modo: modoDeCodigo(producto, producto.codigo),
  };
}

async function vincularCodigosAProducto(producto, codigos, modo) {
  if (!producto?.id || codigos.length === 0) return;

  for (const codigo of codigos) {
    const clave = claveCodigo(codigo);

    // Evita guardar dos variantes del mismo código (con o sin guiones).
    const { rows: existentes } = await consultar(
      `SELECT codigo, producto_id
       FROM codigos
       WHERE REGEXP_REPLACE(UPPER(codigo), '[^A-Z0-9]', '', 'g') = $1
       LIMIT 1`,
      [clave],
    );

    if (existentes.length > 0) {
      // Si ya pertenece a este producto, no se duplica.
      // Si pertenece a otro, la validación anterior ya debió bloquearlo.
      continue;
    }

    await consultar(
      `INSERT INTO codigos (codigo, producto_id, tipo, modo, origen)
       VALUES ($1, $2, $3, $4, 'vinculado')
       ON CONFLICT (codigo) DO UPDATE
       SET producto_id = EXCLUDED.producto_id,
           tipo = EXCLUDED.tipo,
           modo = EXCLUDED.modo
       WHERE codigos.producto_id = EXCLUDED.producto_id`,
      [
        codigo,
        producto.id,
        tipoCodigoParaProducto(producto, codigo),
        modo || 'unico',
      ],
    );
  }
}

const MAX_CODIGOS_POR_PRODUCTO = 8;

function claveCodigo(valor) {
  return normalizarCodigo(valor).replace(/[^A-Z0-9]/g, '');
}

function luhnValido(valor) {
  const digitos = String(valor ?? '').replace(/\D/g, '');
  if (!/^\d{15}$/.test(digitos)) return false;

  let suma = 0;
  let doble = false;

  for (let indice = digitos.length - 1; indice >= 0; indice -= 1) {
    let numero = Number(digitos[indice]);
    if (doble) {
      numero *= 2;
      if (numero > 9) numero -= 9;
    }
    suma += numero;
    doble = !doble;
  }

  return suma % 10 === 0;
}

async function codigoYaEscaneado(clave) {
  const { rows } = await consultar(
    `SELECT 1
     FROM escaneos e
     WHERE e.encontrado = TRUE
       AND (
         REGEXP_REPLACE(UPPER(e.codigo), '[^A-Z0-9]', '', 'g') = $1
         OR EXISTS (
           SELECT 1
           FROM jsonb_array_elements_text(e.codigos) AS c(value)
           WHERE REGEXP_REPLACE(UPPER(c.value), '[^A-Z0-9]', '', 'g') = $1
         )
       )
     LIMIT 1`,
    [clave],
  );

  return rows.length > 0;
}

async function contarCodigosProducto(productoId) {
  if (!productoId) return 0;

  const { rows } = await consultar(
    `SELECT COUNT(DISTINCT REGEXP_REPLACE(UPPER(codigo), '[^A-Z0-9]', '', 'g'))::int AS total
     FROM codigos
     WHERE producto_id = $1`,
    [productoId],
  );

  return Number(rows[0]?.total ?? 0);
}

async function buscarCodigoParecido(clave) {
  const { rows } = await consultar(
    `SELECT c.codigo, c.producto_id AS "productoId", p.producto
     FROM codigos c
     JOIN productos p ON p.id = c.producto_id
     WHERE REGEXP_REPLACE(UPPER(c.codigo), '[^A-Z0-9]', '', 'g') <> $1
       AND c.tipo <> 'ean'
       AND LENGTH(REGEXP_REPLACE(UPPER(c.codigo), '[^A-Z0-9]', '', 'g')) >= 6
       AND (
         REGEXP_REPLACE(UPPER(c.codigo), '[^A-Z0-9]', '', 'g') LIKE $1 || '%'
         OR $1 LIKE REGEXP_REPLACE(UPPER(c.codigo), '[^A-Z0-9]', '', 'g') || '%'
       )
     ORDER BY LENGTH(REGEXP_REPLACE(UPPER(c.codigo), '[^A-Z0-9]', '', 'g')) DESC
     LIMIT 1`,
    [clave],
  );

  return rows[0] ?? null;
}

async function validarCodigosEscaneo(codigos, req) {
  const claves = codigos.map(claveCodigo).filter(Boolean);

  if (claves.length === 0) return null;

  if (new Set(claves).size !== claves.length) {
    return {
      accion: 'DUPLICADO',
      mensaje: 'El mismo código aparece repetido en esta lectura. Escanea cada código una sola vez.',
      producto: null,
    };
  }

  const { rows: existentes } = await consultar(
    `SELECT c.codigo, c.producto_id AS "productoId", c.tipo, c.modo,
            p.producto, p.ciudad
     FROM codigos c
     JOIN productos p ON p.id = c.producto_id
     WHERE REGEXP_REPLACE(UPPER(c.codigo), '[^A-Z0-9]', '', 'g') = ANY($1::text[])
     UNION ALL
     SELECT p.codigo, p.id, 'otro', 'unico', p.producto, p.ciudad
     FROM productos p
     WHERE REGEXP_REPLACE(UPPER(p.codigo), '[^A-Z0-9]', '', 'g') = ANY($1::text[])`,
    [claves],
  );

  const porClave = new Map();
  const productos = new Map();

  for (const fila of existentes) {
    const clave = claveCodigo(fila.codigo);
    if (!clave) continue;

    if (fila.ciudad && !puedeAccederCiudad(req, fila.ciudad)) {
      return {
        accion: 'CONFLICTO',
        mensaje: 'Ese código pertenece a otra tienda. No se puede registrar aquí.',
        producto: null,
      };
    }

    if (!porClave.has(clave)) porClave.set(clave, fila);
    productos.set(fila.productoId, {
      id: fila.productoId,
      producto: fila.producto,
      ciudad: fila.ciudad,
    });
  }

  if (productos.size > 1) {
    return {
      accion: 'CONFLICTO',
      mensaje: 'Los códigos detectados pertenecen a productos distintos. No se mezclaron.',
      producto: null,
    };
  }

  const productoBase = productos.values().next().value ?? null;
  const productoId = productoBase?.id ?? null;
  const nuevas = [];

  for (let indice = 0; indice < codigos.length; indice += 1) {
    const codigo = codigos[indice];
    const clave = claves[indice];
    const tipo = tipoDeCodigo(codigo);

    if (tipo === 'imei' && !luhnValido(codigo)) {
      return {
        accion: 'IMEI_INVALIDO',
        mensaje: `El IMEI ${codigo} no es válido. Debe tener 15 dígitos y checksum correcto.`,
        producto: productoBase,
      };
    }

    if (tipo !== 'ean' && await codigoYaEscaneado(clave)) {
      const registrado = porClave.get(clave);
      const nombre = registrado?.producto || productoBase?.producto;
      return {
        accion: 'DUPLICADO',
        mensaje: nombre
          ? `El código ${codigo} ya está registrado en "${nombre}". No se puede volver a subir.`
          : `El código ${codigo} ya está registrado en el inventario. No se puede volver a subir.`,
        producto: registrado
          ? { id: registrado.productoId, producto: registrado.producto }
          : productoBase,
      };
    }

    if (!porClave.has(clave)) {
      nuevas.push(clave);
    }

    if (tipo !== 'ean' && clave.length >= 6) {
      const parecido = await buscarCodigoParecido(clave);
      if (parecido) {
        return {
          accion: 'PARCIAL',
          mensaje: `Parece una lectura incompleta de ${parecido.codigo} ("${parecido.producto}"). Escanea el código completo.`,
          producto: { id: parecido.productoId, producto: parecido.producto },
        };
      }
    }
  }

  const actuales = productoId ? await contarCodigosProducto(productoId) : 0;
  const totalNuevos = new Set(nuevas).size;

  if (actuales + totalNuevos > MAX_CODIGOS_POR_PRODUCTO) {
    return {
      accion: 'LIMITE_CODIGOS',
      mensaje: `El producto ya tiene ${actuales} códigos. El máximo permitido es ${MAX_CODIGOS_POR_PRODUCTO}.`,
      producto: productoBase,
    };
  }

  return null;
}

router.post('/sesiones', async (req, res, next) => {
  try {
    const categoria = texto(req.body?.categoria) || 'Otros';
    const modelo = texto(req.body?.modelo) || null;
    const id = randomUUID();

    const { rows } = await consultar(
      `INSERT INTO sesiones_escaneo (id, categoria, modelo)
       VALUES ($1, $2, $3)
       RETURNING id, categoria, modelo, estado,
         iniciada_en AS "iniciadaEn", cerrada_en AS "cerradaEn"`,
      [id, categoria, modelo],
    );

    res.status(201).json(rows[0]);
  } catch (error) {
    next(error);
  }
});

router.get('/sesiones/:id', async (req, res, next) => {
  try {
    if (!esUuid(req.params.id)) {
      return res.status(404).json({ error: 'Sesión no encontrada.' });
    }

    const { rows: sesiones } = await consultar(
      `SELECT id, categoria, modelo, estado,
         iniciada_en AS "iniciadaEn", cerrada_en AS "cerradaEn"
       FROM sesiones_escaneo WHERE id = $1`,
      [req.params.id],
    );

    if (sesiones.length === 0) {
      return res.status(404).json({ error: 'Sesión no encontrada.' });
    }

    const sesion = sesiones[0];
    const condiciones = [
      'categoria = $1',
      "tipo <> 'servicio'",
    ];
    const valores = [sesion.categoria];
    agregarFiltroCiudad(req, condiciones, valores);

    const { rows: todos } = await consultar(
      `SELECT ${columnasProducto}
       FROM productos
       WHERE ${condiciones.join(' AND ')}
       ORDER BY LOWER(producto)`,
      valores,
    );

    const productos = sesion.modelo
      ? todos.filter((producto) => claveModelo(producto.producto) === claveModelo(sesion.modelo))
      : todos;

    const { rows: escaneos } = await consultar(
      `SELECT producto_id AS "productoId", codigo, modo
       FROM escaneos
       WHERE sesion_id = $1
         AND producto_id IS NOT NULL
         AND encontrado = TRUE`,
      [sesion.id],
    );

    const productosPorId = new Map(productos.map((producto) => [producto.id, producto]));
    const grupos = new Map();

    for (const producto of productos) {
      const clave = claveModelo(producto.producto) || producto.producto;
      const grupo = grupos.get(clave) ?? {
        nombre: producto.producto,
        categoria: producto.categoria,
        esperado: 0,
        unicos: new Set(),
        repetidos: 0,
      };

      grupo.esperado += Number(producto.cantidad ?? 0);
      grupos.set(clave, grupo);
    }

    for (const escaneo of escaneos) {
      const producto = productosPorId.get(escaneo.productoId);
      if (!producto) continue;

      const clave = claveModelo(producto.producto) || producto.producto;
      const grupo = grupos.get(clave) ?? {
        nombre: producto.producto,
        categoria: producto.categoria,
        esperado: 0,
        unicos: new Set(),
        repetidos: 0,
      };

      if (escaneo.modo === 'unico') {
        grupo.unicos.add(escaneo.codigo);
      } else {
        grupo.repetidos += 1;
      }

      grupos.set(clave, grupo);
    }

    const lista = [...grupos.values()]
      .map((grupo) => {
        const escaneados = grupo.unicos.size + grupo.repetidos;
        return {
          nombre: grupo.nombre,
          categoria: grupo.categoria,
          esperado: grupo.esperado,
          escaneados,
          diferencia: escaneados - grupo.esperado,
        };
      })
      .sort((a, b) => Math.abs(b.diferencia) - Math.abs(a.diferencia));

    const totalEsperado = lista.reduce((suma, grupo) => suma + grupo.esperado, 0);
    const totalEscaneado = lista.reduce((suma, grupo) => suma + grupo.escaneados, 0);

    res.json({
      sesion,
      grupos: lista,
      totalEsperado,
      totalEscaneado,
      faltantes: lista.filter((grupo) => grupo.diferencia < 0).length,
      sobrantes: lista.filter((grupo) => grupo.diferencia > 0).length,
    });
  } catch (error) {
    next(error);
  }
});

router.post('/sesiones/:id/cerrar', async (req, res, next) => {
  try {
    if (!esUuid(req.params.id)) {
      return res.status(404).json({ error: 'Sesión no encontrada.' });
    }

    const { rows } = await consultar(
      `UPDATE sesiones_escaneo
       SET estado = 'cerrada', cerrada_en = NOW()
       WHERE id = $1
       RETURNING id, categoria, modelo, estado,
         iniciada_en AS "iniciadaEn", cerrada_en AS "cerradaEn"`,
      [req.params.id],
    );

    if (rows.length === 0) {
      return res.status(404).json({ error: 'Sesión no encontrada.' });
    }

    res.json(rows[0]);
  } catch (error) {
    next(error);
  }
});

router.post('/vincular', async (req, res, next) => {
  try {
    const codigos = codigosDeCuerpo(req.body);
    const productoId = texto(req.body?.productoId);

    if (codigos.length === 0) {
      return res.status(400).json({ error: 'Falta el código escaneado.' });
    }

    const producto = await productoPorId(productoId, req);
    if (!producto) {
      return res.status(404).json({ error: 'Producto no encontrado.' });
    }

    const bloqueo = await validarCodigosEscaneo(codigos, req);
    if (bloqueo) {
      return res.status(409).json({ error: bloqueo.mensaje });
    }

    const modo = texto(req.body?.modo) || modoDeCodigo(producto, codigos[0]);

    const resultado = await transaccion(async (cliente) => {
      for (const codigo of codigos) {
        const { rows: existentes } = await cliente.query(
          `SELECT c.codigo, c.producto_id, p.producto
           FROM codigos c
           JOIN productos p ON p.id = c.producto_id
           WHERE c.codigo = $1`,
          [codigo],
        );

        if (existentes.length > 0 && existentes[0].producto_id !== producto.id) {
          return {
            conflicto: true,
            mensaje: `El código ${codigo} ya está vinculado a "${existentes[0].producto}".`,
            producto: existentes[0].producto,
          };
        }
      }

      for (const codigo of codigos) {
        await cliente.query(
          `INSERT INTO codigos (codigo, producto_id, tipo, modo, origen)
           VALUES ($1, $2, $3, $4, 'vinculado')
           ON CONFLICT (codigo) DO UPDATE
           SET producto_id = EXCLUDED.producto_id,
               tipo = EXCLUDED.tipo,
               modo = EXCLUDED.modo`,
          [codigo, producto.id, tipoCodigoParaProducto(producto, codigo), modo],
        );
      }

      return { conflicto: false };
    });

    if (resultado.conflicto) {
      return res.status(409).json({
        error: resultado.mensaje,
        producto: resultado.producto,
      });
    }

    res.status(201).json({
      mensaje: 'Código vinculado.',
      producto,
      codigos,
      modo,
    });
  } catch (error) {
    next(error);
  }
});

router.post('/agregar', soloAdmin, async (req, res, next) => {
  try {
    const codigo = normalizarCodigo(req.body?.codigo);
    const categoria = texto(req.body?.categoria) || 'Celulares';
    const baseId = texto(req.body?.baseId);

    if (!codigo) {
      return res.status(400).json({ error: 'Falta el código escaneado.' });
    }

    const bloqueo = await validarCodigosEscaneo([codigo], req);
    if (bloqueo) {
      return res.status(409).json({ error: bloqueo.mensaje });
    }

    const { rows: existentes } = await consultar(
      `SELECT p.producto
       FROM productos p
       WHERE REGEXP_REPLACE(UPPER(p.codigo), '[^A-Z0-9]', '', 'g') = $1
       UNION ALL
       SELECT p.producto
       FROM codigos c
       JOIN productos p ON p.id = c.producto_id
       WHERE REGEXP_REPLACE(UPPER(c.codigo), '[^A-Z0-9]', '', 'g') = $1
       LIMIT 1`,
      [claveCodigo(codigo)],
    );

    if (existentes.length > 0) {
      return res.status(409).json({
        error: `El código ya está registrado en "${existentes[0].producto}".`,
      });
    }

    const base = baseId ? await productoPorId(baseId, req) : null;
    const nombre = texto(req.body?.producto) || base?.producto;
    const ciudad = ciudadParaGuardar(
      req,
      req.body?.ciudad || base?.ciudad || '',
    );

    if (!nombre) {
      return res.status(400).json({ error: 'Falta el nombre del modelo o producto.' });
    }

    if (!esAdmin(req) && !ciudad) {
      return res.status(403).json({ error: 'Tu usuario no tiene una tienda asignada.' });
    }

    const producto = await transaccion(async (cliente) => {
      const id = randomUUID();
      const { rows } = await cliente.query(
        `INSERT INTO productos
          (id, producto, codigo, cantidad, estado, categoria, tipo, categoria_excel,
           marca, precio_compra, precio_venta, stock_minimo, detalle, almacen, ciudad,
           atributos, stock_actual, origen)
         VALUES ($1,$2,$3,1,$4,$5,'producto',$6,$7,$8,$9,$10,$11,$12,$13,$14,1,'escaneo')
         RETURNING ${columnasProducto}`,
        [
          id,
          nombre,
          codigo,
          base?.estado ?? '',
          base?.categoria ?? categoria,
          base?.categoriaExcel ?? null,
          base?.marca ?? null,
          base?.precioCompra ?? null,
          base?.precioVenta ?? null,
          base?.stockMinimo ?? null,
          base?.detalle ?? null,
          base?.almacen ?? null,
          ciudad || null,
          JSON.stringify(base?.atributos ?? {}),
        ],
      );

      await guardarCodigoDeProducto(cliente, rows[0]);
      return rows[0];
    });

    res.status(201).json({
      mensaje: 'Producto agregado con stock 1.',
      producto,
    });
  } catch (error) {
    next(error);
  }
});

router.post('/ajustar', soloAdmin, async (req, res, next) => {
  try {
    const productoId = texto(req.body?.productoId);
    const cantidad = Number(req.body?.cantidad);

    if (!esUuid(productoId)) {
      return res.status(404).json({ error: 'Producto no encontrado.' });
    }

    if (!Number.isInteger(cantidad) || cantidad < 0) {
      return res.status(400).json({ error: 'La cantidad no es válida.' });
    }

    const permitido = await productoPorId(productoId, req);
    if (!permitido) {
      return res.status(404).json({ error: 'Producto no encontrado.' });
    }

    const { rows } = await consultar(
      `UPDATE productos
       SET stock_actual = $2, actualizado_en = NOW()
       WHERE id = $1
       RETURNING ${columnasProducto}`,
      [productoId, cantidad],
    );

    if (rows.length === 0) {
      return res.status(404).json({ error: 'Producto no encontrado.' });
    }

    res.json({
      mensaje: 'Stock ajustado.',
      producto: rows[0],
    });
  } catch (error) {
    next(error);
  }
});

router.post('/', async (req, res, next) => {
  try {
    const codigos = codigosDeCuerpo(req.body);

    if (codigos.length === 0) {
      return res.status(400).json({ error: 'Falta el código escaneado.' });
    }

    const principal = codigos[0];
    const modelo = texto(req.body?.modelo);
    const formato = texto(req.body?.formato) || 'DESCONOCIDO';
    const sesionId = texto(req.body?.sesionId);
    const fotoId = texto(req.body?.fotoId);

    let sesion = null;

    if (esUuid(sesionId)) {
      const { rows } = await consultar(
        `SELECT id, categoria, modelo, estado
         FROM sesiones_escaneo WHERE id = $1`,
        [sesionId],
      );
      sesion = rows[0] ?? null;
    }

    const bloqueo = await validarCodigosEscaneo(codigos, req);

    if (bloqueo) {
      const codigosProducto = bloqueo.producto?.id
        ? await contarCodigosProducto(bloqueo.producto.id)
        : 0;

      return res.status(201).json({
        id: null,
        codigo: principal,
        modelo: modelo || null,
        formato,
        sesionId: sesion?.id ?? null,
        modo: 'unico',
        encontrado: false,
        cantidad: 0,
        accion: bloqueo.accion,
        creadoEn: new Date().toISOString(),
        nuevo: false,
        producto: bloqueo.producto ?? null,
        esperado: 0,
        escaneados: 0,
        restantes: 0,
        duplicado: true,
        tipoCodigo: tipoDeCodigo(principal),
        sugerencias: [],
        mensaje: bloqueo.mensaje,
        codigosProducto,
        maxCodigos: MAX_CODIGOS_POR_PRODUCTO,
      });
    }

    const encontrado = await buscarProducto(codigos, req);
    let producto = encontrado.producto;
    let modo = encontrado.modo;
    let codigoUsado = encontrado.codigo;
    let productoNuevo = false;

    // Todos los códigos de una misma caja/celular deben pertenecer a un
    // solo producto. Si alguno ya está vinculado a otro producto, no se
    // mezclan: se devuelve una alerta de conflicto.
    const clavesCodigos = codigos.map(claveCodigo).filter(Boolean);
    const { rows: enlacesCodigos } = await consultar(
      `SELECT producto_id
       FROM codigos
       WHERE REGEXP_REPLACE(UPPER(codigo), '[^A-Z0-9]', '', 'g') = ANY($1::text[])`,
      [clavesCodigos],
    );
    const { rows: directosCodigos } = await consultar(
      `SELECT id
       FROM productos
       WHERE REGEXP_REPLACE(UPPER(codigo), '[^A-Z0-9]', '', 'g') = ANY($1::text[])`,
      [clavesCodigos],
    );
    const productosDeCodigos = new Set(
      [
        ...enlacesCodigos.map((item) => item.producto_id),
        ...directosCodigos.map((item) => item.id),
      ].filter(Boolean),
    );

    if (productosDeCodigos.size > 1) {
      return res.status(201).json({
        id: null,
        codigo: principal,
        modelo: modelo || null,
        formato,
        sesionId: sesion?.id ?? null,
        modo: 'unico',
        encontrado: false,
        cantidad: 0,
        accion: 'CONFLICTO',
        creadoEn: new Date().toISOString(),
        nuevo: false,
        producto: null,
        esperado: 0,
        escaneados: 0,
        restantes: 0,
        duplicado: false,
        tipoCodigo: tipoDeCodigo(principal),
        sugerencias: [],
        mensaje: 'Los códigos detectados pertenecen a productos distintos.',
      });
    }

    if (producto && !modo) {
      modo = modoDeCodigo(producto, codigoUsado);
    }

    // Si el producto no vino en el Excel, se crea igual como producto nuevo
    // para que no se pierda. Todos los códigos de la caja quedan vinculados
    // a ese mismo producto y luego se marca como nuevo/raro en el reporte.
    const categoriaEscaneo = sesion?.categoria || texto(req.body?.categoria) || 'Otros';
    const imeiParaModelo = codigos.find((codigo) => tipoDeCodigo(codigo) === 'imei');
    const modeloImei = imeiParaModelo ? buscarModeloTac(imeiParaModelo) : null;
    let nombreNuevo = modeloImei?.producto || (
      categoriaEscaneo === 'Celulares'
        ? 'CELULAR NUEVO'
        : 'PRODUCTO NUEVO'
    );
    let marcaNueva = modeloImei?.marca ?? null;
    let iccidNuevo = null;

    if (categoriaEscaneo === 'Otros') {
      iccidNuevo = codigos.find((codigo) => operadorIccidPeru(codigo)) || null;
      if (iccidNuevo) {
        const operador = operadorIccidPeru(iccidNuevo) || 'SIM';
        nombreNuevo = `CHIP ${operador}`;
        marcaNueva = operador;
      }
    } else if (categoriaEscaneo !== 'Celulares') {
      const externo = await buscarNombreProductoExterno(principal);
      if (externo) {
        nombreNuevo = externo.producto;
        marcaNueva = externo.marca;
      }
    }

    // El escáner es libre: puede crear productos nuevos desde cualquier
    // sección, no solo chips de la sección "Otros". La validación anterior
    // ya rechazó códigos duplicados, parciales o inválidos.
    const puedeCrear = true;

    if (
      !producto &&
      productosDeCodigos.size === 0 &&
      puedeCrear
    ) {
      const ciudadNueva = ciudadParaGuardar(req, req.body?.ciudad);

      if (ciudadNueva) {
        // Los chips se agrupan por operador en un solo producto:
        // CHIP BITEL, CHIP CLARO, CHIP MOVISTAR o CHIP ENTEL.
        // Así no se crea un producto por cada ICCID.
        let grupoProducto = null;
        // Solo los chips se guardan en un único producto por operador.
        // Bienes y accesorios se crean por unidad y la app los agrupa
        // visualmente en una carpeta cuando comparten nombre/tipo.
        if (categoriaEscaneo === 'Otros' && iccidNuevo) {
          const { rows: grupos } = await consultar(
            `SELECT ${columnasProducto}
             FROM productos
             WHERE LOWER(categoria) = LOWER($1)
               AND LOWER(producto) = LOWER($2)
               AND LOWER(ciudad) = LOWER($3)
             LIMIT 1`,
            [categoriaEscaneo, nombreNuevo, ciudadNueva],
          );
          grupoProducto = grupos[0] ?? null;
        }

        if (grupoProducto) {
          producto = grupoProducto;
          const modoGrupo = categoriaEscaneo === 'Otros'
            ? 'unico'
            : modoDeCodigo(producto, principal);
          await vincularCodigosAProducto(producto, codigos, modoGrupo);
          encontrado.producto = producto;
          encontrado.codigo = principal;
          encontrado.tipoCodigo = tipoDeCodigo(principal);
          encontrado.modo = modoGrupo;
          codigoUsado = principal;
          modo = modoGrupo;
        } else {
          const { rows: ocupados } = await consultar(
            'SELECT id FROM productos WHERE LOWER(codigo) = LOWER($1) LIMIT 1',
            [principal],
          );

          if (ocupados.length === 0) {
            const { rows: creados } = await consultar(
              `INSERT INTO productos
                (id, producto, codigo, cantidad, estado, categoria, tipo,
                 categoria_excel, marca, ciudad, atributos, stock_actual, origen)
               VALUES ($1, $2, $3, 0, '', $4, 'producto',
                 NULL, $5, $6, '{}'::jsonb, 0, 'escaneo')
               RETURNING ${columnasProducto}`,
              [
                randomUUID(),
                nombreNuevo,
                principal,
                categoriaEscaneo,
                marcaNueva,
                ciudadNueva,
              ],
            );

            producto = creados[0] ?? null;

            if (producto) {
              const modoNuevo = categoriaEscaneo === 'Otros'
                ? 'unico'
                : modoDeCodigo(producto, principal);
              await guardarCodigoDeProducto({ query: consultar }, producto);
              await vincularCodigosAProducto(producto, codigos, modoNuevo);
              encontrado.producto = producto;
              encontrado.codigo = principal;
              encontrado.tipoCodigo = tipoDeCodigo(principal);
              encontrado.modo = modoNuevo;
              codigoUsado = principal;
              modo = modoNuevo;
              productoNuevo = true;
            }
          }
        }
      }
    }

    // En celulares, el primer equipo escaneado define el modelo del conteo.
    // Así se avisa si aparece un IMEI de otro modelo y el resumen queda acotado.
    if (
      sesion &&
      !productoNuevo &&
      !sesion.modelo &&
      sesion.categoria === 'Celulares' &&
      producto?.categoria === 'Celulares'
    ) {
      await consultar(
        'UPDATE sesiones_escaneo SET modelo = $2 WHERE id = $1',
        [sesion.id, producto.producto],
      );
      sesion.modelo = producto.producto;
    }

    let duplicado = false;
    let accion = 'NO_REGISTRADO';

    if (!producto) {
      accion = 'NO_REGISTRADO';
    } else if (producto.tipo === 'servicio') {
      accion = 'SERVICIO';
    } else if (sesion?.categoria && producto.categoria !== sesion.categoria) {
      accion = 'OTRA_CATEGORIA';
    } else if (
      !productoNuevo &&
      sesion?.modelo &&
      !modelosCoinciden(producto.producto, sesion.modelo)
    ) {
      accion = 'OTRO_MODELO';
    } else if (sesion?.id) {
      const { rows: anteriores } = await consultar(
        `SELECT id, creado_en
         FROM escaneos
         WHERE sesion_id = $1
           AND encontrado = TRUE
           AND (
             codigo = ANY($2::text[])
             OR codigos ?| $2::text[]
           )
         ORDER BY creado_en DESC
         LIMIT 1`,
        [sesion.id, codigos],
      );

      if (anteriores.length > 0) {
        const reciente = Date.now() - new Date(anteriores[0].creado_en).getTime() < 1200;

        if (modo === 'unico' || reciente) {
          duplicado = true;
          accion = 'DUPLICADO';
        }
      }
    }

    let sugerencias = [];
    if (!producto) {
      sugerencias = await sugerenciasDe(principal, modelo, sesion?.categoria, req);
    }

    let registro = null;

    if (!duplicado && accion !== 'OTRO_MODELO' && accion !== 'OTRA_CATEGORIA') {
      const { rows } = await consultar(
        `INSERT INTO escaneos
          (id, codigo, modelo, formato, foto_id, sesion_id, modo, codigos,
           encontrado, producto_id, cantidad, accion)
         VALUES ($1,$2,$3,$4,$5,$6,$7,$8,$9,$10,$11,$12)
         RETURNING ${columnasEscaneo}`,
        [
          randomUUID(),
          codigoUsado || principal,
          modelo || null,
          formato,
          fotoIdValido(fotoId) ? fotoId : null,
          sesion?.id ?? null,
          modo ?? 'unico',
          JSON.stringify(codigos),
          Boolean(producto),
          producto?.id ?? null,
          Number(producto?.cantidad ?? 0),
          accion,
        ],
      );
      registro = rows[0];
    }

    let escaneados = 0;
    let esperado = Number(producto?.cantidad ?? 0);

    if (producto && sesion?.id) {
      escaneados = await contarEscaneados(producto.id, sesion.id, modo ?? 'unico');
    } else if (producto && !duplicado) {
      escaneados = 1;
    }

    if (!duplicado) {
      if (!producto) {
        accion = 'NO_REGISTRADO';
      } else if (producto.tipo === 'servicio') {
        accion = 'SERVICIO';
      } else if (accion === 'OTRO_MODELO') {
        accion = 'OTRO_MODELO';
      } else if (accion === 'OTRA_CATEGORIA') {
        accion = 'OTRA_CATEGORIA';
      } else if (esperado <= 0) {
        // El producto existe, pero el Excel no le dio stock. No se bloquea:
        // se registra igual y el admin verá la diferencia al comparar.
        accion = 'DIFERENCIA';
      } else if (escaneados > esperado) {
        // Se escaneó más de lo que decía el Excel. Tampoco se bloquea.
        accion = 'EXCEDE';
      } else if (escaneados >= esperado) {
        accion = 'EN_STOCK';
      } else {
        accion = 'EN_PROGRESO';
      }
    }

    if (productoNuevo && !duplicado) {
      accion = 'NUEVO';
    }

    if (
      producto &&
      !productoNuevo &&
      !duplicado &&
      accion !== 'OTRO_MODELO' &&
      accion !== 'OTRA_CATEGORIA' &&
      accion !== 'CONFLICTO'
    ) {
      await vincularCodigosAProducto(producto, codigos, modo ?? 'unico');
    }

    if (registro && registro.accion !== accion) {
      await consultar('UPDATE escaneos SET accion = $2 WHERE id = $1', [registro.id, accion]);
      registro.accion = accion;
    }

    if (registro && producto && producto.tipo !== 'servicio') {
      const actual = await actualizarStockActual(producto.id, modo ?? 'unico');
      producto.stockActual = actual;
    }

    const codigosProducto = producto
      ? await contarCodigosProducto(producto.id)
      : 0;

    res.status(201).json({
      ...(registro ?? {
        id: null,
        codigo: codigoUsado || principal,
        modelo: modelo || null,
        formato,
        sesionId: sesion?.id ?? null,
        modo: modo ?? 'unico',
        encontrado: Boolean(producto),
        cantidad: esperado,
        accion,
        creadoEn: new Date().toISOString(),
      }),
      accion,
      nuevo: productoNuevo,
      producto,
      esperado,
      escaneados,
      restantes: esperado - escaneados,
      duplicado,
      tipoCodigo: encontrado.tipoCodigo,
      modo: modo ?? 'unico',
      sugerencias,
      sesionId: sesion?.id ?? null,
      mensaje: duplicado
        ? `El código ${principal} ya fue escaneado en este conteo. No se sumó otra unidad.`
        : null,
      codigosProducto,
      maxCodigos: MAX_CODIGOS_POR_PRODUCTO,
    });
  } catch (error) {
    next(error);
  }
});

router.delete('/:id', async (req, res, next) => {
  try {
    if (!esUuid(req.params.id)) {
      return res.status(404).json({ error: 'Escaneo no encontrado.' });
    }

    const { rows } = await consultar(
      `DELETE FROM escaneos
       WHERE id = $1
       RETURNING id, producto_id AS "productoId", modo`,
      [req.params.id],
    );

    if (rows.length === 0) {
      return res.status(404).json({ error: 'Escaneo no encontrado.' });
    }

    if (rows[0].productoId) {
      await actualizarStockActual(rows[0].productoId, rows[0].modo || 'unico');
    }

    res.json({ mensaje: 'Escaneo deshecho.', id: rows[0].id });
  } catch (error) {
    next(error);
  }
});

router.get('/', async (req, res, next) => {
  try {
    const codigo = normalizarCodigo(req.query.codigo);
    const condiciones = [];
    const valores = [];

    if (codigo) {
      valores.push(codigo);
      condiciones.push(`codigo = $${valores.length}`);
    }

    if (!esAdmin(req)) {
      const { rows: permitidos } = await consultar(
        'SELECT id FROM productos WHERE LOWER(ciudad) = LOWER($1)',
        [String(req.usuario?.ciudad ?? '')],
      );

      if (permitidos.length === 0) return res.json([]);

      valores.push(permitidos.map((fila) => fila.id));
      condiciones.push(`producto_id = ANY($${valores.length}::uuid[])`);
    }

    const where = condiciones.length ? `WHERE ${condiciones.join(' AND ')}` : '';
    const { rows } = await consultar(
      `SELECT ${columnasEscaneo}
       FROM escaneos ${where}
       ORDER BY creado_en DESC
       LIMIT 1000`,
      valores,
    );

    res.json(rows);
  } catch (error) {
    next(error);
  }
});

export default router;
