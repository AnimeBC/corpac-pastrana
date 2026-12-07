/**
 * Utilidades para códigos escaneados.
 *
 * El identificador no se amarra a IMEI: puede ser IMEI, EAN, serial o un
 * código interno. Solo se normaliza para comparar y se etiqueta el tipo.
 */

export function normalizarCodigo(valor) {
  return String(valor ?? '')
    .replace(/[\u0000-\u001F\u007F]/g, ' ')
    .replace(/\s+/g, ' ')
    .trim()
    .toUpperCase();
}

export function tipoDeCodigo(codigo) {
  const limpio = normalizarCodigo(codigo).replace(/[\s-]/g, '');

  if (/^8951\d{15}$/.test(limpio)) return 'iccid';
  if (/^\d{15}$/.test(limpio)) return 'imei';
  if (/^\d{8}$/.test(limpio) || /^\d{12,14}$/.test(limpio)) return 'ean';
  return 'otro';
}

export function tipoCodigoParaProducto(producto, codigo) {
  const tipo = tipoDeCodigo(codigo);
  if (producto?.categoria !== 'Celulares' && tipo === 'imei') return 'interno';
  return tipo;
}

export function modoDeCodigo(producto, codigo) {
  const tipo = tipoCodigoParaProducto(producto, codigo);

  // ICCID de chip e IMEI de celular = una unidad por caja.
  // EAN del fabricante = se repite en todas las cajas.
  if (tipo === 'iccid' || tipo === 'imei') return 'unico';
  if (producto?.categoria === 'Celulares' && tipo === 'otro') return 'unico';
  return 'repetido';
}

/**
 * Guarda el código del producto en la tabla de códigos, si todavía no existe.
 * No cambia un alias que ya esté vinculado a otro producto.
 */
export async function guardarCodigoDeProducto(cliente, producto) {
  const codigo = normalizarCodigo(producto?.codigo);
  if (!codigo || !producto?.id) return;

  const tipo = tipoCodigoParaProducto(producto, codigo);
  const modo = modoDeCodigo(producto, codigo);

  await cliente.query(
    `INSERT INTO codigos (codigo, producto_id, tipo, modo, origen)
     VALUES ($1, $2, $3, $4, 'producto')
     ON CONFLICT (codigo) DO UPDATE
     SET producto_id = EXCLUDED.producto_id,
         tipo = EXCLUDED.tipo,
         modo = EXCLUDED.modo`,
    [codigo, producto.id, tipo, modo],
  );
}
