function limpiar(valor) {
  return String(valor ?? '').trim();
}

async function consultarOpenFoodFacts(codigo) {
  const url = `https://world.openfoodfacts.org/api/v2/product/${encodeURIComponent(codigo)}.json?fields=product_name,brands,categories`;
  const respuesta = await fetch(url, {
    signal: AbortSignal.timeout(5000),
    headers: { 'User-Agent': 'InventarioPastrana/1.0' },
  });

  if (!respuesta.ok) return null;

  const datos = await respuesta.json();
  if (datos?.status !== 1 || !datos.product) return null;

  const nombre = limpiar(datos.product.product_name);
  const marca = limpiar(datos.product.brands).split(',')[0].trim();
  if (!nombre && !marca) return null;

  return {
    producto: nombre || marca,
    marca: marca || null,
  };
}

async function consultarUpcItemDb(codigo) {
  const url = `https://api.upcitemdb.com/prod/trial/lookup?upc=${encodeURIComponent(codigo)}`;
  const respuesta = await fetch(url, {
    signal: AbortSignal.timeout(5000),
    headers: { 'User-Agent': 'InventarioPastrana/1.0' },
  });

  if (!respuesta.ok) return null;

  const datos = await respuesta.json();
  const item = datos?.items?.[0];
  if (!item) return null;

  const nombre = limpiar(item.title);
  const marca = limpiar(item.brand);
  if (!nombre && !marca) return null;

  return {
    producto: nombre || marca,
    marca: marca || null,
  };
}

export async function buscarNombreProductoExterno(codigo) {
  const limpio = limpiar(codigo);
  if (!/^\d{8,14}$/.test(limpio)) return null;

  for (const consulta of [consultarOpenFoodFacts, consultarUpcItemDb]) {
    try {
      const resultado = await consulta(limpio);
      if (resultado) return resultado;
    } catch {
      // Si una fuente falla o bloquea, se intenta la siguiente.
    }
  }

  return null;
}

export function operadorIccidPeru(codigo) {
  const limpio = limpiar(codigo);
  if (!/^8951\d{15}$/.test(limpio)) return null;

  if (limpio.startsWith('895115')) return 'BITEL';
  if (limpio.startsWith('895110')) return 'CLARO';
  if (limpio.startsWith('895106')) return 'MOVISTAR';
  if (limpio.startsWith('895117')) return 'ENTEL';
  return null;
}
