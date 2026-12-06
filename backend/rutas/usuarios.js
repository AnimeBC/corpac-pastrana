import { Router } from 'express';
import { randomUUID } from 'node:crypto';
import { consultar } from '../datos/baseDatos.js';
import { crearHashPassword } from '../seguridad/passwords.js';
import { soloAdmin, usuarioPublico } from '../seguridad/auth.js';

const router = Router();

const texto = (valor) => String(valor ?? '').trim();
const normalizarEmail = (valor) => texto(valor).toLowerCase();
const esUuid = (valor) => {
  return /^[0-9a-f]{8}-[0-9a-f]{4}-[1-5][0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}$/i.test(valor);
};

const roles = new Set(['admin', 'tienda']);

router.use(soloAdmin);

router.get('/', async (_req, res, next) => {
  try {
    const { rows } = await consultar(
      `SELECT id, email, nombre, rol, ciudad, activo,
         creado_en AS "creadoEn", actualizado_en AS "actualizadoEn"
       FROM usuarios
       ORDER BY rol DESC, LOWER(nombre), LOWER(email)`,
    );

    res.json(rows);
  } catch (error) {
    next(error);
  }
});

router.post('/', async (req, res, next) => {
  try {
    const email = normalizarEmail(req.body?.email);
    const nombre = texto(req.body?.nombre) || email;
    const password = String(req.body?.password ?? '');
    const rol = texto(req.body?.rol).toLowerCase() || 'tienda';
    const ciudad = texto(req.body?.ciudad);

    if (!email || !email.includes('@')) {
      return res.status(400).json({ error: 'Escribe un correo válido.' });
    }
    if (password.length < 6) {
      return res.status(400).json({ error: 'La contraseña debe tener al menos 6 caracteres.' });
    }
    if (!roles.has(rol)) {
      return res.status(400).json({ error: 'El rol no es válido.' });
    }
    if (rol === 'tienda' && !ciudad) {
      return res.status(400).json({ error: 'Elige la ciudad o tienda del usuario.' });
    }

    const { rows } = await consultar(
      `INSERT INTO usuarios (id, email, nombre, password_hash, rol, ciudad)
       VALUES ($1, $2, $3, $4, $5, $6)
       RETURNING id, email, nombre, rol, ciudad, activo,
         creado_en AS "creadoEn", actualizado_en AS "actualizadoEn"`,
      [
        randomUUID(),
        email,
        nombre,
        crearHashPassword(password),
        rol,
        rol === 'admin' ? null : ciudad,
      ],
    );

    res.status(201).json(rows[0]);
  } catch (error) {
    if (error?.code === '23505') {
      return res.status(409).json({ error: 'Ya existe un usuario con ese correo.' });
    }
    next(error);
  }
});

router.put('/:id', async (req, res, next) => {
  try {
    if (!esUuid(req.params.id)) {
      return res.status(404).json({ error: 'Usuario no encontrado.' });
    }

    const { rows: actuales } = await consultar(
      'SELECT id, rol, ciudad, password_hash FROM usuarios WHERE id = $1',
      [req.params.id],
    );
    if (actuales.length === 0) {
      return res.status(404).json({ error: 'Usuario no encontrado.' });
    }

    const actual = actuales[0];
    const nombre = texto(req.body?.nombre) || actual.nombre;
    const rol = texto(req.body?.rol).toLowerCase() || actual.rol;
    const ciudad = texto(req.body?.ciudad);
    const activo = req.body?.activo === undefined ? true : Boolean(req.body.activo);
    const password = String(req.body?.password ?? '');

    if (!roles.has(rol)) {
      return res.status(400).json({ error: 'El rol no es válido.' });
    }
    if (rol === 'tienda' && !ciudad && !actual.ciudad) {
      return res.status(400).json({ error: 'Elige la ciudad o tienda del usuario.' });
    }
    if (req.params.id === req.usuario.id && !activo) {
      return res.status(400).json({ error: 'No puedes desactivar tu propio usuario.' });
    }

    const { rows } = await consultar(
      `UPDATE usuarios SET
         nombre = $2,
         rol = $3,
         ciudad = $4,
         activo = $5,
         password_hash = CASE WHEN $6 = '' THEN password_hash ELSE $6 END,
         actualizado_en = NOW()
       WHERE id = $1
       RETURNING id, email, nombre, rol, ciudad, activo,
         creado_en AS "creadoEn", actualizado_en AS "actualizadoEn"`,
      [
        req.params.id,
        nombre,
        rol,
        rol === 'admin' ? null : (ciudad || actual.ciudad),
        activo,
        password ? crearHashPassword(password) : '',
      ],
    );

    res.json(rows[0]);
  } catch (error) {
    next(error);
  }
});

router.delete('/:id', async (req, res, next) => {
  try {
    if (!esUuid(req.params.id)) {
      return res.status(404).json({ error: 'Usuario no encontrado.' });
    }

    if (req.params.id === req.usuario.id) {
      return res.status(400).json({ error: 'No puedes eliminar tu propio usuario.' });
    }

    const { rows } = await consultar(
      'SELECT id, rol FROM usuarios WHERE id = $1',
      [req.params.id],
    );

    if (rows.length === 0) {
      return res.status(404).json({ error: 'Usuario no encontrado.' });
    }

    if (rows[0].rol === 'admin') {
      const { rows: admins } = await consultar(
        `SELECT COUNT(*)::int AS total FROM usuarios WHERE rol = 'admin' AND activo = TRUE`,
      );

      if (Number(admins[0]?.total || 0) <= 1) {
        return res.status(400).json({
          error: 'Debe quedar al menos un administrador activo.',
        });
      }
    }

    await consultar('DELETE FROM usuarios WHERE id = $1', [req.params.id]);

    res.json({ mensaje: 'Usuario eliminado.' });
  } catch (error) {
    next(error);
  }
});

export default router;
