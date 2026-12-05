import { readFileSync } from 'node:fs';
import { dirname, join } from 'node:path';
import { fileURLToPath } from 'node:url';

// Catálogo TAC de MoazEb (MIT), usado solo para identificar marca/modelo
// de un IMEI. Se carga una vez y queda en memoria.
const archivoTac = join(
  dirname(fileURLToPath(import.meta.url)),
  '..',
  'datos',
  'tac_full.csv',
);

let cache = null;

function parsearLinea(linea) {
  const campos = [];
  let actual = '';
  let comillas = false;

  for (let indice = 0; indice < linea.length; indice += 1) {
    const caracter = linea[indice];

    if (caracter === '"') {
      if (comillas && linea[indice + 1] === '"') {
        actual += '"';
        indice += 1;
      } else {
        comillas = !comillas;
      }
    } else if (caracter === ',' && !comillas) {
      campos.push(actual);
      actual = '';
    } else {
      actual += caracter;
    }
  }

  campos.push(actual);
  return campos;
}

function cargarCatalogo() {
  if (cache) return cache;

  cache = new Map();

  try {
    const contenido = readFileSync(archivoTac, 'utf8');
    const lineas = contenido.split(/\r?\n/);

    for (let indice = 1; indice < lineas.length; indice += 1) {
      const linea = lineas[indice].trim();
      if (!linea) continue;

      const campos = parsearLinea(linea);
      const marca = String(campos[0] || '').trim();
      const tac = String(campos[1] || '').trim().padStart(8, '0');
      const specs = String(campos[2] || '').trim();

      if (!tac || !specs) continue;

      const nombre = specs.split(',')[0].trim();
      cache.set(tac, {
        marca: marca || 'SIN MARCA',
        producto: nombre || specs,
        modelo: specs,
      });
    }
  } catch {
    // Si falta el catálogo, la app sigue funcionando con el nombre genérico.
  }

  return cache;
}

export function buscarModeloTac(imei) {
  const limpio = String(imei ?? '').replace(/\D/g, '');
  if (limpio.length < 8) return null;

  const tac = limpio.slice(0, 8);
  const datos = cargarCatalogo().get(tac);
  if (!datos) return null;

  return {
    marca: datos.marca,
    producto: datos.producto,
    modelo: datos.modelo,
  };
}
