export const columnasProducto = `
  id, producto, codigo, cantidad, estado, categoria, tipo,
  categoria_excel AS "categoriaExcel",
  marca,
  precio_compra AS "precioCompra",
  precio_venta AS "precioVenta",
  stock_minimo AS "stockMinimo",
  stock_actual AS "stockActual",
  detalle, almacen, ciudad, atributos, origen,
  importacion_id AS "importacionId",
  creado_en AS "creadoEn",
  actualizado_en AS "actualizadoEn"
`;

export const columnasCampo = `
  id, nombre, tipo, opciones, categorias,
  creado_en AS "creadoEn",
  actualizado_en AS "actualizadoEn"
`;

export const columnasFoto = `
  id, archivo, codigo, codigos,
  producto_id AS "productoId",
  categoria, ciudad,
  creado_en AS "creadoEn"
`;

export const columnasEscaneo = `
  id, codigo, modelo, formato,
  foto_id AS "fotoId",
  sesion_id AS "sesionId",
  modo, codigos,
  encontrado,
  producto_id AS "productoId",
  cantidad, accion,
  creado_en AS "creadoEn"
`;
