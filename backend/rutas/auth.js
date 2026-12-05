import { Router } from 'express';
import { consultar } from '../datos/baseDatos.js';
import {
  crearToken,
  hashToken,
  requerirUsuario,
  usuarioPublico,
} from '../seguridad/auth.js';
import { verificarPassword } from '../seguridad/passwords.js';

const router = Router();

const texto = (valor) => String(valor ?? '').trim();
const normalizarEmail = (valor) => texto(valor).toLowerCase();

router.post('/login', async (req, res, next) => {
  try {
    const email = normalizarEmail(req.body?.email);
    const password = String(req.body?.password ?? '');

    if (!email || !password) {
      return res.status(400).json({ error: 'Escribe tu correo y contraseña.' });
    }

    const { rows } = await consultar(
      `SELECT id, email, nombre, rol, ciudad, activo, password_hash
       FROM usuarios
       WHERE LOWER(email) = LOWER($1)
       LIMIT 1`,
      [email],
    );

    const usuario = rows[0];
    if (!usuario || !usuario.activo || !verificarPassword(password, usuario.password_hash)) {
      return res.status(401).json({ error: 'Correo o contraseña incorrectos.' });
    }

    const token = crearToken();
    await consultar(
      `INSERT INTO sesiones_usuario (token_hash, usuario_id, expira_en)
       VALUES ($1, $2, NOW() + INTERVAL '30 days')`,
      [hashToken(token), usuario.id],
    );

    res.json({
      token,
      usuario: usuarioPublico(usuario),
    });
  } catch (error) {
    next(error);
  }
});

router.get('/me', requerirUsuario, (req, res) => {
  res.json({ usuario: usuarioPublico(req.usuario) });
});

router.post('/salir', requerirUsuario, async (req, res, next) => {
  try {
    const cabecera = String(req.get('authorization') ?? '');
    const token = cabecera.startsWith('Bearer ') ? cabecera.slice(7).trim() : '';

    if (token) {
      await consultar('DELETE FROM sesiones_usuario WHERE token_hash = $1', [hashToken(token)]);
    }

    res.json({ mensaje: 'Sesión cerrada.' });
  } catch (error) {
    next(error);
  }
});

export default router;
