import { Router } from 'express';
import { randomUUID } from 'node:crypto';
import { unlinkSync } from 'node:fs';
import { consultar } from '../datos/baseDatos.js';
import { columnasFoto } from '../datos/columnas.js';
import { subidaFoto } from '../utilidades/archivos.js';
import {
  agregarFiltroCiudad,
  ciudadParaGuardar,
  esAdmin,
  puedeAccederCiudad,
} from '../seguridad/alcance.js';

const router = Router();

const texto = (valor) => String(valor ?? '').trim();
const conUrl = (foto) => ({ ...foto, url: `/archivos/${foto.archivo}` });
const esUuid = (valor) => {
  return /^[0-9a-f]{8}-[0-9a-f]{4}-[1-5][0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}$/i.test(valor);
};

function codigosDe(valor) {
  if (Array.isArray(valor)) {
    return valor.map((codigo) => texto(codigo)).filter(Boolean);
  }
  if (typeof valor === 'string' && valor.trim()) {
    try {
      const lista = JSON.parse(valor);
      if (Array.isArray(lista)) {
        return lista.map((codigo) => texto(codigo)).filter(Boolean);
      }
    } catch {
      // Si no es JSON, se toma como un único código.
    }
    return [texto(valor)].filter(Boolean);
  }
  return [];
}

router.post('/', subidaFoto.single('foto'), async (req, res, next) => {
  if (!req.file) {
    return res.status(400).json({ error: 'Falta la foto.' });
  }

  try {
    const codigoSolicitado = texto(req.body?.codigo);
    const productoIdSolicitado = texto(req.body?.productoId);
    const codigos = codigosDe(req.body?.codigos);
    let producto = null;

    if (productoIdSolicitado) {
      if (!esUuid(productoIdSolicitado)) {
        return res.status(400).json({ error: 'El producto de la foto no es válido.' });
      }

      const { rows } = await consultar(
        'SELECT id, codigo, categoria, ciudad FROM productos WHERE id = $1 LIMIT 1',
        [productoIdSolicitado],
      );
      producto = rows[0] ?? null;

      if (!producto) {
        return res.status(404).json({ error: 'Producto no encontrado.' });
      }
      if (!puedeAccederCiudad(req, producto.ciudad)) {
        return res.status(403).json({ error: 'No tienes acceso a ese producto.' });
      }
    }

    if (!producto && codigoSolicitado) {
      const { rows } = await consultar(
        `SELECT p.id, p.codigo, p.categoria, p.ciudad
         FROM productos p
         WHERE LOWER(p.codigo) = LOWER($1)
            OR EXISTS (
              SELECT 1 FROM codigos c
              WHERE c.producto_id = p.id
                AND LOWER(c.codigo) = LOWER($1)
            )
         LIMIT 1`,
        [codigoSolicitado],
      );
      producto = rows[0] ?? null;

      if (producto && !puedeAccederCiudad(req, producto.ciudad)) {
        return res.status(403).json({ error: 'No tienes acceso a ese producto.' });
      }
    }

    const ciudad = producto
      ? producto.ciudad
      : ciudadParaGuardar(req, req.body?.ciudad);

    if (!esAdmin(req) && !ciudad) {
      return res.status(403).json({ error: 'Tu usuario no tiene una tienda asignada.' });
    }

    const codigo = codigoSolicitado || producto?.codigo || null;
    const listaCodigos = [...new Set(
      [codigo, ...codigos].map((valor) => texto(valor)).filter(Boolean),
    )];

    const { rows } = await consultar(
      `INSERT INTO fotos
        (id, archivo, codigo, codigos, producto_id, categoria, ciudad)
       VALUES ($1, $2, $3, $4::jsonb, $5, $6, $7)
       RETURNING ${columnasFoto}`,
      [
        randomUUID(),
        `fotos/${req.file.filename}`,
        codigo,
        JSON.stringify(listaCodigos),
        producto?.id ?? null,
        texto(req.body?.categoria) || producto?.categoria || null,
        ciudad || null,
      ],
    );

    res.status(201).json(conUrl(rows[0]));
  } catch (error) {
    try {
      unlinkSync(req.file.path);
    } catch {
      // Si el archivo ya no existe, no hay nada que borrar.
    }
    next(error);
  }
});

router.get('/', async (req, res, next) => {
  try {
    const codigo = texto(req.query.codigo);
    const productoId = texto(req.query.productoId);
    const condiciones = [];
    const valores = [];

    if (codigo) {
      valores.push(codigo);
      condiciones.push(`LOWER(codigo) = LOWER($${valores.length})`);
    }

    if (productoId) {
      if (!esUuid(productoId)) {
        return res.status(400).json({ error: 'El producto de la foto no es válido.' });
      }
      valores.push(productoId);
      condiciones.push(`producto_id = $${valores.length}`);
    }

    agregarFiltroCiudad(req, condiciones, valores);
    const where = condiciones.length ? `WHERE ${condiciones.join(' AND ')}` : '';

    const { rows } = await consultar(
      `SELECT ${columnasFoto} FROM fotos ${where} ORDER BY creado_en DESC LIMIT 500`,
      valores,
    );

    res.json(rows.map(conUrl));
  } catch (error) {
    next(error);
  }
});

export default router;
