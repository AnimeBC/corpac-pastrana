import XLSX from 'xlsx';

const alias = {
  producto: ['nombre producto', 'producto', 'nombre', 'descripcion', 'modelo', 'articulo'],
  codigo: ['codigo producto', 'codigo', 'imei', 'serie', 'sku'],
  cantidad: ['stock actual', 'cantidad', 'stock', 'cantidad en stock', 'unidades'],
  estado: ['estado', 'condicion'],
  categoriaExcel: ['nombre categoria', 'codigo categoria', 'categoria', 'seccion'],
  marca: ['marca'],
  precioCompra: ['precio compra', 'precio de compra'],
  precioVenta: ['precio con igv', 'precio venta', 'precio'],
  stockMinimo: ['stock minimo'],
  detalle: ['detalle - memo', 'detalle', 'memo'],
  almacen: ['id almacen/sucursal', 'almacen', 'sucursal'],
};

const columnasBase = new Set([
  'codigo categoria',
  'nombre categoria',
  'codigo producto',
  'nombre producto',
  'stock actual',
  'estado',
  'condicion',
]);

// Opciones que no deben salir del Excel porque el archivo solo trae un valor,
// pero en la app sí necesitan alternativas para editar.
const opcionesPorCampo = {
  moneda: ['PEN', 'USD'],
  multiprecio: ['Sí', 'No'],
};

// Campos numéricos, fechas, textos largos o datos técnicos que no deben
// convertirse en listas desplegables.
const camposSinOpciones = new Set([
  'codigo_tipo_de_igv',
  'codigo_unidad_medida',
  'precio_con_igv',
  'precio_sin_igv',
  'stock_minimo',
  'detalle_memo',
  'precio_compra',
  'costo_promedio',
  'stock_valorizado',
  'marca',
  'valor_prec_1',
  'valor_prec_2',
  'valor_prec_3',
  'fecha_vencimiento',
  'peso',
]);

const normalizar = (valor) => String(valor ?? '')
  .trim()
  .toLowerCase()
  .normalize('NFD')
  .replace(/[\u0300-\u036f]/g, '')
  .replace(/\s+/g, ' ');

const claveCampo = (nombre) => normalizar(nombre)
  .replace(/[^a-z0-9]+/g, '_')
  .replace(/^_+|_+$/g, '') || 'campo';

function numero(valor) {
  const limpio = String(valor ?? '').replace(/[^\d.-]/g, '');
  const numero = Number(limpio);
  return Number.isFinite(numero) ? numero : 0;
}

function tipoDe(valores) {
  const usados = valores.map((valor) => String(valor).trim()).filter(Boolean);
  if (usados.length === 0) return 'texto';

  const todosNumeros = usados.every((valor) => {
    const limpio = String(valor).trim().replace(',', '.');
    return /^-?\d+(?:\.\d+)?$/.test(limpio);
  });

  return todosNumeros ? 'numero' : 'texto';
}

function opcionesDe(valores, campoId, tipo) {
  if (opcionesPorCampo[campoId]) return [...opcionesPorCampo[campoId]];
  if (camposSinOpciones.has(campoId)) return [];
  if (tipo === 'numero' && campoId !== 'id_almacen_sucursal') return [];

  const usados = [...new Set(valores.map((valor) => String(valor).trim()).filter(Boolean))];
  return usados.length > 0 && usados.length <= 20 ? usados : [];
}

function booleanoNormalizado(valor) {
  const normal = normalizar(valor);

  if (['no', 'false', '0', 'n'].includes(normal)) return 'No';
  if (['si', 'true', '1', 's'].includes(normal)) return 'Sí';
  return null;
}

function encontrarFilaEncabezado(matriz) {
  const conocidos = new Set(
    Object.values(alias).flat().map((valor) => normalizar(valor)),
  );
  let mejorIndice = 0;
  let mejorPuntaje = 0;

  matriz.slice(0, 20).forEach((fila, indice) => {
    const puntaje = fila.reduce((total, celda) => {
      return total + (conocidos.has(normalizar(celda)) ? 1 : 0);
    }, 0);

    if (puntaje > mejorPuntaje) {
      mejorPuntaje = puntaje;
      mejorIndice = indice;
    }
  });

  return mejorIndice;
}

export function leerProductosExcel(ruta, categoriaPorDefecto = 'Otros') {
  const libro = XLSX.readFile(ruta, { cellDates: true });
  const primeraHoja = libro.SheetNames[0];
  const hoja = libro.Sheets[primeraHoja];

  if (!hoja) throw new Error('El Excel no tiene hojas para leer.');

  const matriz = XLSX.utils.sheet_to_json(hoja, {
    header: 1,
    defval: '',
    blankrows: false,
  });

  if (matriz.length === 0) throw new Error('El Excel está vacío.');

  const indiceEncabezado = encontrarFilaEncabezado(matriz);
  const encabezados = matriz[indiceEncabezado].map((valor, indice) => {
    return String(valor ?? '').trim() || `COLUMNA ${indice + 1}`;
  });
  const filasDatos = matriz.slice(indiceEncabezado + 1);

  const buscarIndice = (campo) => {
    for (const opcion of alias[campo]) {
      const indice = encabezados.findIndex(
        (encabezado) => normalizar(encabezado) === opcion,
      );
      if (indice >= 0) return indice;
    }
    return -1;
  };

  const indices = {
    producto: buscarIndice('producto'),
    codigo: buscarIndice('codigo'),
    cantidad: buscarIndice('cantidad'),
    estado: buscarIndice('estado'),
    categoriaExcel: buscarIndice('categoriaExcel'),
    marca: buscarIndice('marca'),
    precioCompra: buscarIndice('precioCompra'),
    precioVenta: buscarIndice('precioVenta'),
    stockMinimo: buscarIndice('stockMinimo'),
    detalle: buscarIndice('detalle'),
    almacen: buscarIndice('almacen'),
  };

  const campos = new Map();
  encabezados.forEach((nombre) => {
    const normal = normalizar(nombre);
    if (columnasBase.has(normal)) return;

    const id = claveCampo(nombre);
    if (!id || campos.has(id)) return;

    campos.set(id, {
      id,
      nombre,
      valores: [],
      indice: encabezados.findIndex((encabezado) => claveCampo(encabezado) === id),
    });
  });

  const productos = [];
  const errores = [];

  filasDatos.forEach((fila, posicion) => {
    const numeroFila = posicion + indiceEncabezado + 2;
    const valor = (indice) => indice >= 0 ? String(fila[indice] ?? '').trim() : '';

    const producto = valor(indices.producto);
    const codigo = valor(indices.codigo);

    if (!producto && !codigo) return;

    if (!producto || !codigo) {
      errores.push({ fila: numeroFila, mensaje: 'Falta el producto o el código/IMEI.' });
      return;
    }

    const cantidadCruda = valor(indices.cantidad);
    const cantidad = cantidadCruda === '' ? 0 : numero(cantidadCruda);

    if (!Number.isFinite(cantidad) || cantidad < 0) {
      errores.push({ fila: numeroFila, mensaje: 'La cantidad no es válida.' });
      return;
    }

    const atributos = {};
    campos.forEach((campo) => {
      let dato = valor(campo.indice);

      if (campo.id === 'multiprecio') {
        const booleano = booleanoNormalizado(dato);
        if (booleano) dato = booleano;
      }

      campo.valores.push(dato);
      if (dato !== '') atributos[campo.id] = dato;
    });

    productos.push({
      fila: numeroFila,
      producto,
      codigo,
      cantidad: Math.trunc(cantidad),
      estado: valor(indices.estado),
      categoria: categoriaPorDefecto,
      categoriaExcel: valor(indices.categoriaExcel),
      marca: valor(indices.marca),
      precioCompra: valor(indices.precioCompra),
      precioVenta: valor(indices.precioVenta),
      stockMinimo: valor(indices.stockMinimo),
      detalle: valor(indices.detalle),
      almacen: valor(indices.almacen),
      atributos,
    });
  });

  const definiciones = [...campos.values()]
    .filter((campo) => campo.valores.some((valor) => String(valor).trim() !== ''))
    .map((campo) => {
      const tipo = tipoDe(campo.valores);
      return {
        id: campo.id,
        nombre: campo.nombre,
        tipo,
        opciones: opcionesDe(campo.valores, campo.id, tipo),
      };
    });

  return {
    productos,
    campos: definiciones,
    errores,
    totalFilas: Math.max(0, filasDatos.length),
  };
}
