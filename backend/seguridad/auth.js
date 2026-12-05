import { createHash, randomBytes } from 'node:crypto';
import { consultar } from '../datos/baseDatos.js';

export function crearToken() {
  return randomBytes(32).toString('hex');
}

export function hashToken(token) {
  return createHash('sha256').update(String(token)).digest('hex');
}

export function usuarioPublico(usuario) {
  if (!usuario) return null;

  return {
    id: usuario.id,
    email: usuario.email,
    nombre: usuario.nombre,
    rol: usuario.rol,
    ciudad: usuario.ciudad,
    activo: usuario.activo,
  };
}

export async function requerirUsuario(req, res, next) {
  try {
    const cabecera = String(req.get('authorization') ?? '');
    const token = cabecera.startsWith('Bearer ') ? cabecera.slice(7).trim() : '';

    if (!token) {
      return res.status(401).json({ error: 'Inicia sesión para continuar.' });
    }

    const { rows } = await consultar(
      `SELECT u.id, u.email, u.nombre, u.rol, u.ciudad, u.activo
       FROM sesiones_usuario s
       JOIN usuarios u ON u.id = s.usuario_id
       WHERE s.token_hash = $1
         AND s.expira_en > NOW()
         AND u.activo = TRUE
       LIMIT 1`,
      [hashToken(token)],
    );

    if (rows.length === 0) {
      return res.status(401).json({ error: 'La sesión venció. Vuelve a iniciar sesión.' });
    }

    req.usuario = rows[0];
    next();
  } catch (error) {
    next(error);
  }
}

export function soloAdmin(req, res, next) {
  if (req.usuario?.rol !== 'admin') {
    return res.status(403).json({ error: 'Solo el administrador puede hacer esto.' });
  }

  next();
}
