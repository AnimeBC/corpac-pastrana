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

export const subidaFoto = multer({
  storage: almacen(carpetaFotos, 'foto', fotos),
  limits: { fileSize: 15 * 1024 * 1024 },
  fileFilter: validarExtension(fotos, 'La foto debe ser JPG, JPEG o PNG.'),
});

export const subidaExcel = multer({
  storage: almacen(carpetaExcel, 'excel', hojas),
  limits: { fileSize: 20 * 1024 * 1024 },
  fileFilter: validarExtension(hojas, 'El archivo debe ser XLSX, XLS o CSV.'),
});
