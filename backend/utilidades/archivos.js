import multer from 'multer';
import { randomUUID } from 'node:crypto';
import { mkdirSync } from 'node:fs';
import { dirname, extname, join } from 'node:path';
import { fileURLToPath } from 'node:url';

const raiz = join(dirname(fileURLToPath(import.meta.url)), '..');

export const carpetaSubidas = join(raiz, 'subidas');
export const carpetaFotos = join(carpetaSubidas, 'fotos');
export const carpetaExcel = join(carpetaSubidas, 'excel');

[carpetaFotos, carpetaExcel].forEach((carpeta) => {
  mkdirSync(carpeta, { recursive: true });
});

function almacen(carpeta, prefijo, extensiones) {
  return multer.diskStorage({
    destination: (_req, _file, cb) => cb(null, carpeta),
    filename: (_req, file, cb) => {
      const extension = extname(file.originalname).toLowerCase();
      const segura = extensiones.includes(extension) ? extension : '';
      cb(null, `${prefijo}-${Date.now()}-${randomUUID()}${segura}`);
    },
  });
}

function validarExtension(extensiones, mensaje) {
  return (_req, file, cb) => {
    const extension = extname(file.originalname).toLowerCase();
    if (!extensiones.includes(extension)) {
      cb(new Error(mensaje));
      return;
    }
    cb(null, true);
  };
}

const fotos = ['.jpg', '.jpeg', '.png'];
const hojas = ['.xlsx', '.xls', '.csv'];
const tiposExcel = new Set([
  'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet',
  'application/vnd.ms-excel',
  'text/csv',
  'text/comma-separated-values',
]);

function validarExcel(_req, file, cb) {
  const extension = extname(file.originalname).toLowerCase();
  const tipo = String(file.mimetype || '').toLowerCase();

  if (hojas.includes(extension)) {
    cb(null, true);
    return;
  }

  // Algunos celulares entregan nombres internos sin extensión, por ejemplo
  // "msf:1000034104". El contenido se valida al leerlo con XLSX.
  if (!extension && (tiposExcel.has(tipo) || tipo === 'application/octet-stream')) {
    cb(null, true);
    return;
  }

  cb(new Error('El archivo debe ser XLSX, XLS o CSV.'));
}

export const subidaFoto = multer({
  storage: almacen(carpetaFotos, 'foto', fotos),
  limits: { fileSize: 15 * 1024 * 1024 },
  fileFilter: validarExtension(fotos, 'La foto debe ser JPG, JPEG o PNG.'),
});

export const subidaExcel = multer({
  storage: almacen(carpetaExcel, 'excel', hojas),
  limits: { fileSize: 20 * 1024 * 1024 },
  fileFilter: validarExcel,
});
