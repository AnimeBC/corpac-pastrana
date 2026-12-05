export const esAdmin = (req) => req.usuario?.rol === 'admin';

export const ciudadUsuario = (req) => String(req.usuario?.ciudad ?? '').trim();

export function agregarFiltroCiudad(req, condiciones, valores, alias = '') {
  if (esAdmin(req)) return;

  const ciudad = ciudadUsuario(req);
  if (!ciudad) {
    // Un usuario de tienda sin tienda asignada no debe ver productos sueltos.
    condiciones.push('FALSE');
    return;
  }

  const campo = alias ? `${alias}.ciudad` : 'ciudad';
  valores.push(ciudad);
  condiciones.push(`LOWER(${campo}) = LOWER($${valores.length})`);
}

export function puedeAccederCiudad(req, ciudad) {
  if (esAdmin(req)) return true;

  const ciudadPropia = ciudadUsuario(req);
  if (!ciudadPropia) return false;
  return String(ciudad ?? '').trim().toLowerCase() === ciudadPropia.toLowerCase();
}

export function ciudadParaGuardar(req, ciudadSolicitada) {
  return esAdmin(req) ? String(ciudadSolicitada ?? '').trim() : ciudadUsuario(req);
}
