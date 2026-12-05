import { randomBytes, scryptSync, timingSafeEqual } from 'node:crypto';

const LARGO_HASH = 64;

export function crearHashPassword(password) {
  const sal = randomBytes(16).toString('hex');
  const hash = scryptSync(String(password), sal, LARGO_HASH).toString('hex');
  return `${sal}:${hash}`;
}

export function verificarPassword(password, guardado) {
  const partes = String(guardado ?? '').split(':');
  if (partes.length !== 2) return false;

  const [sal, hashGuardado] = partes;
  try {
    const intento = scryptSync(String(password), sal, LARGO_HASH);
    const esperado = Buffer.from(hashGuardado, 'hex');
    return intento.length === esperado.length && timingSafeEqual(intento, esperado);
  } catch {
    return false;
  }
}
