import { randomUUID } from 'node:crypto';
import { consultar } from '../datos/baseDatos.js';
import { crearHashPassword } from './passwords.js';

const ADMIN_EMAIL = String(process.env.ADMIN_EMAIL || 'prueba@gmail.com').trim().toLowerCase();
const ADMIN_PASSWORD = String(process.env.ADMIN_PASSWORD || '123456');

export async function asegurarAdmin() {
  const { rows } = await consultar(
    'SELECT id FROM usuarios WHERE LOWER(email) = LOWER($1) LIMIT 1',
    [ADMIN_EMAIL],
  );

  if (rows.length > 0) return;

  await consultar(
    `INSERT INTO usuarios (id, email, nombre, password_hash, rol, ciudad, activo)
     VALUES ($1, $2, $3, $4, 'admin', NULL, TRUE)`,
    [
      randomUUID(),
      ADMIN_EMAIL,
      'Administrador Pastrana',
      crearHashPassword(ADMIN_PASSWORD),
    ],
  );

  console.log(`Usuario administrador creado: ${ADMIN_EMAIL}`);
}
