export type Usuario = {
  id: string;
  email: string;
  nombre: string;
  rol: string;
  ciudad?: string | null;
  activo?: boolean;
};

export type UsuarioAdmin = Usuario & {
  creadoEn?: string | null;
  actualizadoEn?: string | null;
};

export type Producto = {
  id: string;
  producto: string;
  codigo: string;
  cantidad: number;
  estado: string;
  categoria: string;
  tipo: string;
  categoriaExcel: string | null;
  marca: string | null;
  precioCompra: string | null;
  precioVenta: string | null;
  stockMinimo: string | null;
  stockActual: number;
  detalle: string | null;
  almacen: string | null;
  ciudad: string | null;
  atributos: Record<string, string>;
  origen: string | null;
  importacionId?: string | null;
  creadoEn: string;
  actualizadoEn: string | null;
};

export type ImportacionGrupo = {
  id: string;
  archivo: string;
  categoria: string;
  ciudad: string | null;
  totalFilas: number;
  creados: number;
  actualizados: number;
  errores: ErrorExcel[];
  creadoEn: string;
  productos: number;
};

export type GrupoVista = {
  categoria: string;
  productos: number;
  stock: number;
};

export type MuestraProducto = {
  producto: string;
  codigo: string;
  categoria: string;
  cantidad: number;
};

export type ErrorExcel = string | {
  fila?: number | null;
  mensaje?: string;
};

export type ImportacionPrevia = {
  archivo: string;
  ciudad: string;
  creadoEn: string;
};

export type VistaPrevia = {
  archivo: string;
  ciudad: string;
  totalFilas: number;
  productos: number;
  campos: number;
  stockFisico: number;
  servicios: number;
  grupos: GrupoVista[];
  muestra: MuestraProducto[];
  errores: ErrorExcel[];
  duplicado: boolean;
  importacion: ImportacionPrevia | null;
};

export type ResultadoImportacion = {
  mensaje: string;
  archivo: string;
  ciudad: string;
  totalFilas: number;
  creados: number;
  actualizados: number;
  camposNuevos: number;
  camposActualizados: number;
  categorias: string[];
  errores: ErrorExcel[];
  importacionId?: string;
};
