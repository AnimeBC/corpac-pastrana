import ExcelJS from 'exceljs';

const PALETA = {
  negro: 'FF24313D',
  grafito: 'FF2E3C49',
  plomo: 'FF9AA7B4',
  plata: 'FFE4E9EE',
  blanco: 'FFFFFFFF',
  texto: 'FF25313B',
  borde: 'FFDCE3E9',
  azul: 'FF4F708C',
  verde: 'FF5E8B73',
  rojo: 'FFA65C5C',
  naranja: 'FFA88455',
  amarillo: 'FFB9A46F',
  fondoSuave: 'FFF7F9FB',
  fondoAlterno: 'FFEFF3F6',
  encabezado: 'FF3D4C5C',
};

function numero(valor) {
  const n = Number(valor);
  return Number.isFinite(n) ? n : 0;
}

const COLUMNAS_OPCIONALES = new Set([
  'precioCompra',
  'precioVenta',
  'marca',
  'detalle',
  'almacen',
  'stockMinimo',
]);

function repartir(total, partes, indice) {
  const cantidad = Math.max(0, Math.trunc(numero(total)));
  const tamano = Math.max(1, partes);
  const base = Math.floor(cantidad / tamano);
  const resto = cantidad % tamano;
  return base + (indice < resto ? 1 : 0);
}

export function expandirFilasExcel(filas) {
  return filas.flatMap((fila) => {
    const categoria = String(fila.categoria || '').toLowerCase();
    const imeis = String(fila.imeis || fila.codigo || '')
      .split('|')
      .map((codigo) => codigo.trim())
      .filter(Boolean);
    const esChip = categoria === 'otros' &&
      (imeis.length > 1 || /chip/i.test(String(fila.producto || '')));

    if (!esChip || imeis.length <= 1) return [fila];

    const inicialTotal = fila.inicial ?? fila.cantidad ?? 0;
    const actualTotal = fila.actual ?? fila.stockActual ?? 0;
    const escaneadosTotal = fila.escaneados ?? 0;

    return imeis.map((codigo, indice) => ({
      ...fila,
      codigo,
      imeis: codigo,
      cantidad: repartir(inicialTotal, imeis.length, indice),
      inicial: repartir(inicialTotal, imeis.length, indice),
      actual: repartir(actualTotal, imeis.length, indice),
      stockActual: repartir(actualTotal, imeis.length, indice),
      escaneados: repartir(escaneadosTotal, imeis.length, indice),
    }));
  });
}

function filtrarColumnasOpcionales(columnas, filas) {
  return columnas.filter((columna) => {
    if (!COLUMNAS_OPCIONALES.has(columna.key)) return true;
    return filas.some((fila) => String(fila[columna.key] ?? '').trim() !== '');
  });
}

function ajustarAnchos(hoja, columnas, filas, filaEncabezado) {
  columnas.forEach((columna, indice) => {
    const largoEncabezado = String(columna.titulo || '').length;
    const largoContenido = filas.reduce((mayor, fila) => {
      return Math.max(mayor, String(fila[columna.key] ?? '').length);
    }, largoEncabezado);
    const maximo = columna.tipo === 'numero' ? 14 : 42;
    const minimo = columna.tipo === 'numero' ? 10 : 12;
    hoja.getColumn(indice + 1).width = Math.max(
      minimo,
      Math.min(maximo, largoContenido + 2),
    );
  });
  hoja.getRow(filaEncabezado).height = 34;
}

function colorEstado(estado) {
  const texto = String(estado || '').toUpperCase();
  if (texto.includes('FALTANTE')) return { fondo: 'FFF7ECEC', texto: 'FF8F4F4F' };
  if (texto.includes('EXCEDE') || texto.includes('PARCIAL')) {
    return { fondo: 'FFF8F2E8', texto: 'FF8A6D3B' };
  }
  if (texto.includes('NUEVO')) return { fondo: 'FFEDF2F7', texto: 'FF4F6F8C' };
  if (texto.includes('ENCONTRADO')) return { fondo: 'FFEDF5F0', texto: 'FF4F7A61' };
  return { fondo: PALETA.fondoSuave, texto: PALETA.texto };
}

function escribirGraficoCeldas(hoja, fila, titulo, datos) {
  hoja.mergeCells(fila, 1, fila, 8);
  const celdaTitulo = hoja.getCell(fila, 1);
  celdaTitulo.value = titulo;
  celdaTitulo.font = { name: 'Arial', size: 12, bold: true, color: { argb: PALETA.blanco } };
  celdaTitulo.fill = { type: 'pattern', pattern: 'solid', fgColor: { argb: PALETA.grafito } };
  celdaTitulo.alignment = { vertical: 'middle', horizontal: 'left', indent: 1 };
  hoja.getRow(fila).height = 24;

  const maximo = Math.max(1, ...datos.map((item) => item.valor));
  const colores = [PALETA.azul, PALETA.verde, PALETA.rojo, PALETA.naranja, PALETA.amarillo];

  datos.forEach((item, indice) => {
    const numeroFila = fila + 1 + indice;
    const bloques = item.valor > 0
      ? Math.max(1, Math.round((item.valor / maximo) * 28))
      : 0;
    const barra = '█'.repeat(bloques) || '—';

    hoja.getCell(numeroFila, 1).value = item.etiqueta;
    hoja.getCell(numeroFila, 1).font = {
      name: 'Arial',
      size: 10,
      bold: true,
      color: { argb: PALETA.texto },
    };
    hoja.getCell(numeroFila, 1).alignment = { vertical: 'middle', indent: 1 };

    hoja.mergeCells(numeroFila, 2, numeroFila, 7);
    const celdaBarra = hoja.getCell(numeroFila, 2);
    celdaBarra.value = barra;
    celdaBarra.font = {
      name: 'Arial',
      size: 12,
      color: { argb: colores[indice % colores.length] },
    };
    celdaBarra.alignment = { vertical: 'middle', horizontal: 'left' };

    hoja.getCell(numeroFila, 8).value = item.valor;
    hoja.getCell(numeroFila, 8).font = {
      name: 'Arial',
      size: 11,
      bold: true,
      color: { argb: PALETA.texto },
    };
    hoja.getCell(numeroFila, 8).alignment = { vertical: 'middle', horizontal: 'right' };
    hoja.getCell(numeroFila, 8).numFmt = '#,##0';
    hoja.getRow(numeroFila).height = 21;
  });

  return fila + datos.length + 2;
}

function escribirTablaResumen(hoja, fila, titulo, columnas, filas) {
  hoja.mergeCells(fila, 1, fila, 8);
  const celdaTitulo = hoja.getCell(fila, 1);
  celdaTitulo.value = titulo;
  celdaTitulo.font = { name: 'Arial', size: 12, bold: true, color: { argb: PALETA.blanco } };
  celdaTitulo.fill = { type: 'pattern', pattern: 'solid', fgColor: { argb: PALETA.grafito } };
  celdaTitulo.alignment = { vertical: 'middle', horizontal: 'left', indent: 1 };
  hoja.getRow(fila).height = 24;

  const filaCabecera = fila + 1;
  columnas.forEach((columna, indice) => {
    const celda = hoja.getCell(filaCabecera, indice + 1);
    celda.value = columna.titulo;
    celda.font = { name: 'Arial', size: 9, bold: true, color: { argb: PALETA.blanco } };
    celda.fill = { type: 'pattern', pattern: 'solid', fgColor: { argb: PALETA.encabezado } };
    celda.alignment = { vertical: 'middle', horizontal: 'center' };
    borde(celda, PALETA.encabezado);
  });
  hoja.getRow(filaCabecera).height = 22;

  filas.forEach((filaDato, indiceFila) => {
    const numeroFila = filaCabecera + 1 + indiceFila;
    const fondo = indiceFila % 2 === 0 ? PALETA.blanco : PALETA.fondoAlterno;
    columnas.forEach((columna, indice) => {
      const celda = hoja.getCell(numeroFila, indice + 1);
      const valor = filaDato[columna.key];
      celda.value = columna.tipo === 'numero' ? numero(valor) : (valor ?? '');
      celda.font = { name: 'Arial', size: 9, color: { argb: PALETA.texto } };
      celda.fill = { type: 'pattern', pattern: 'solid', fgColor: { argb: fondo } };
      celda.alignment = {
        vertical: 'middle',
        horizontal: columna.tipo === 'numero' ? 'right' : 'left',
        indent: columna.tipo === 'numero' ? 0 : 1,
      };
      if (columna.tipo === 'numero') celda.numFmt = '#,##0';
      borde(celda);
    });
    hoja.getRow(numeroFila).height = 19;
  });

  return filaCabecera + filas.length + 2;
}

function resumenPorCategoria(filas) {
  const mapa = new Map();
  filas.forEach((fila) => {
    const categoria = fila.categoria || 'Otros';
    const actual = mapa.get(categoria) || {
      categoria,
      productos: 0,
      inicial: 0,
      actual: 0,
      faltan: 0,
      exceden: 0,
    };
    actual.productos += 1;
    actual.inicial += numero(fila.inicial ?? fila.cantidad);
    actual.actual += numero(fila.actual ?? fila.stockActual);
    actual.faltan += Math.max(
      numero(fila.inicial ?? fila.cantidad) - numero(fila.actual ?? fila.stockActual),
      0,
    );
    actual.exceden += Math.max(
      numero(fila.actual ?? fila.stockActual) - numero(fila.inicial ?? fila.cantidad),
      0,
    );
    mapa.set(categoria, actual);
  });
  return [...mapa.values()].sort((a, b) =>
    a.categoria.localeCompare(b.categoria, 'es'),
  );
}

function escribirResumenCategorias(hoja, fila, filas) {
  const categorias = resumenPorCategoria(filas);
  return escribirTablaResumen(
    hoja,
    fila,
    'Distribución por categoría',
    [
      { titulo: 'Categoría', key: 'categoria' },
      { titulo: 'Productos', key: 'productos', tipo: 'numero' },
      { titulo: 'Inicial', key: 'inicial', tipo: 'numero' },
      { titulo: 'Actual', key: 'actual', tipo: 'numero' },
      { titulo: 'Faltan', key: 'faltan', tipo: 'numero' },
      { titulo: 'Exceden', key: 'exceden', tipo: 'numero' },
    ],
    categorias,
  );
}

function escribirResumenEstados(hoja, fila, filas) {
  const mapa = new Map();
  filas.forEach((filaDato) => {
    const estado = String(filaDato.estado || 'SIN ESTADO').toUpperCase();
    mapa.set(estado, (mapa.get(estado) || 0) + 1);
  });
  const estados = [...mapa.entries()]
    .map(([estado, productos]) => ({ estado, productos }))
    .sort((a, b) => b.productos - a.productos);

  return escribirTablaResumen(
    hoja,
    fila,
    'Resumen por estado',
    [
      { titulo: 'Estado', key: 'estado' },
      { titulo: 'Productos', key: 'productos', tipo: 'numero' },
    ],
    estados,
  );
}

function escribirResumenDiferencias(hoja, fila, faltantes, extras) {
  const mapa = new Map();
  faltantes.forEach((item) => {
    const categoria = item.categoria || 'Otros';
    const actual = mapa.get(categoria) || { categoria, faltan: 0, nuevos: 0 };
    actual.faltan += 1;
    mapa.set(categoria, actual);
  });
  extras.forEach((item) => {
    const categoria = item.categoria || 'Otros';
    const actual = mapa.get(categoria) || { categoria, faltan: 0, nuevos: 0 };
    actual.nuevos += 1;
    mapa.set(categoria, actual);
  });
  const filas = [...mapa.values()].sort((a, b) =>
    a.categoria.localeCompare(b.categoria, 'es'),
  );

  return escribirTablaResumen(
    hoja,
    fila,
    'Diferencias por categoría',
    [
      { titulo: 'Categoría', key: 'categoria' },
      { titulo: 'Faltan', key: 'faltan', tipo: 'numero' },
      { titulo: 'Nuevos', key: 'nuevos', tipo: 'numero' },
    ],
    filas,
  );
}

function configurarHoja(hoja, anchos, congelarFila = 5, congelarColumnas = 0) {
  hoja.properties.defaultRowHeight = 19;
  if (congelarFila > 0 || congelarColumnas > 0) {
    hoja.views = [{
      state: 'frozen',
      ySplit: Math.max(0, congelarFila),
      xSplit: Math.max(0, congelarColumnas),
      showGridLines: false,
    }];
  } else {
    hoja.views = [{ showGridLines: false }];
  }
  hoja.columns = anchos.map((width) => ({ width }));
  hoja.pageSetup = {
    orientation: 'landscape',
    fitToPage: true,
    fitToWidth: 1,
    fitToHeight: 0,
    margins: { left: 0.35, right: 0.35, top: 0.5, bottom: 0.5, header: 0.2, footer: 0.2 },
  };
  hoja.headerFooter = {
    oddFooter: '&LPastrana&CPágina &P de &N&RInventario',
  };
}

function borde(celda, color = PALETA.borde) {
  celda.border = {
    top: { style: 'thin', color: { argb: color } },
    left: { style: 'thin', color: { argb: color } },
    bottom: { style: 'thin', color: { argb: color } },
    right: { style: 'thin', color: { argb: color } },
  };
}

function escribirPortada(hoja, titulo, subtitulo, meta, columnas, ancho = columnas.length) {
  const ultima = Math.max(1, ancho);

  hoja.mergeCells(1, 1, 1, ultima);
  const celdaTitulo = hoja.getCell(1, 1);
  celdaTitulo.value = titulo;
  celdaTitulo.font = { name: 'Arial', size: 20, bold: true, color: { argb: PALETA.blanco } };
  celdaTitulo.fill = { type: 'pattern', pattern: 'solid', fgColor: { argb: PALETA.negro } };
  celdaTitulo.alignment = { vertical: 'middle', horizontal: 'left', indent: 1 };
  hoja.getRow(1).height = 38;

  hoja.mergeCells(2, 1, 2, ultima);
  const celdaSubtitulo = hoja.getCell(2, 1);
  celdaSubtitulo.value = subtitulo;
  celdaSubtitulo.font = { name: 'Arial', size: 11, color: { argb: PALETA.plomo } };
  celdaSubtitulo.fill = { type: 'pattern', pattern: 'solid', fgColor: { argb: PALETA.grafito } };
  celdaSubtitulo.alignment = { vertical: 'middle', horizontal: 'left', indent: 1 };
  hoja.getRow(2).height = 24;

  hoja.mergeCells(3, 1, 3, ultima);
  const celdaMeta = hoja.getCell(3, 1);
  celdaMeta.value = meta.filter(Boolean).join('   ·   ');
  celdaMeta.font = { name: 'Arial', size: 10, color: { argb: 'FF6B7280' } };
  celdaMeta.fill = { type: 'pattern', pattern: 'solid', fgColor: { argb: PALETA.fondoSuave } };
  celdaMeta.alignment = { vertical: 'middle', horizontal: 'left', indent: 1 };
  hoja.getRow(3).height = 22;
}

function escribirKpis(hoja, kpis, fila = 5) {
  const columnas = Math.max(2, Math.min(4, kpis.length));
  const ancho = Math.max(1, Math.floor(8 / columnas));
  let indice = 0;

  for (const kpi of kpis) {
    const columna = 1 + (indice % columnas) * ancho;
    const filaActual = fila + Math.floor(indice / columnas) * 4;
    const columnaFinal = Math.min(8, columna + ancho - 1);

    hoja.mergeCells(filaActual, columna, filaActual, columnaFinal);
    const etiqueta = hoja.getCell(filaActual, columna);
    etiqueta.value = kpi.etiqueta;
    etiqueta.font = { name: 'Arial', size: 10, bold: true, color: { argb: PALETA.plomo } };
    etiqueta.fill = { type: 'pattern', pattern: 'solid', fgColor: { argb: PALETA.grafito } };
    etiqueta.alignment = { vertical: 'middle', horizontal: 'left', indent: 1 };
    borde(etiqueta, PALETA.grafito);

    hoja.mergeCells(filaActual + 1, columna, filaActual + 2, columnaFinal);
    const valor = hoja.getCell(filaActual + 1, columna);
    valor.value = kpi.formula
      ? { formula: kpi.formula, result: numero(kpi.valor) }
      : kpi.valor;
    valor.font = { name: 'Arial', size: 22, bold: true, color: { argb: kpi.color || PALETA.texto } };
    valor.fill = { type: 'pattern', pattern: 'solid', fgColor: { argb: PALETA.blanco } };
    valor.alignment = { vertical: 'middle', horizontal: 'left', indent: 1 };
    valor.numFmt = '#,##0';
    borde(valor);

    hoja.getRow(filaActual).height = 22;
    hoja.getRow(filaActual + 1).height = 26;
    hoja.getRow(filaActual + 2).height = 12;
    indice += 1;
  }

  return fila + Math.ceil(kpis.length / columnas) * 4 + 1;
}

function escribirTabla(hoja, columnas, filas, estadoKey = 'estado', filaInicio = 5) {
  const ultimaColumna = columnas.length;
  const indiceEstado = typeof estadoKey === 'number'
    ? estadoKey
    : columnas.findIndex((columna) => columna.key === estadoKey);

  columnas.forEach((columna, indice) => {
    const celda = hoja.getCell(filaInicio, indice + 1);
    celda.value = columna.titulo;
    celda.font = { name: 'Arial', size: 10, bold: true, color: { argb: PALETA.blanco } };
    celda.fill = { type: 'pattern', pattern: 'solid', fgColor: { argb: PALETA.encabezado } };
    celda.alignment = { vertical: 'middle', horizontal: 'center', wrapText: true };
    borde(celda, PALETA.encabezado);
  });
  hoja.getRow(filaInicio).height = 34;

  filas.forEach((fila, indiceFila) => {
    const numeroFila = filaInicio + 1 + indiceFila;
    const fondo = indiceFila % 2 === 0 ? PALETA.blanco : PALETA.fondoAlterno;

    columnas.forEach((columna, indiceColumna) => {
      const celda = hoja.getCell(numeroFila, indiceColumna + 1);
      const valorOriginal = fila[columna.key];
      const valor = columna.formula
        ? { formula: columna.formula(numeroFila) }
        : (columna.tipo === 'numero' ? numero(valorOriginal) : (valorOriginal ?? ''));

      celda.value = valor;
      celda.font = { name: 'Arial', size: 10, color: { argb: PALETA.texto } };
      celda.fill = { type: 'pattern', pattern: 'solid', fgColor: { argb: fondo } };
      celda.alignment = {
        vertical: 'middle',
        horizontal: columna.alineacion || (columna.tipo === 'numero' ? 'right' : 'left'),
        wrapText: Boolean(columna.wrap),
      };
      if (columna.tipo === 'numero') celda.numFmt = '#,##0';

      if (indiceColumna === indiceEstado) {
        const estilo = colorEstado(valorOriginal);
        celda.fill = { type: 'pattern', pattern: 'solid', fgColor: { argb: estilo.fondo } };
        celda.font = { name: 'Arial', size: 10, bold: true, color: { argb: estilo.texto } };
      }

      borde(celda);
    });

    hoja.getRow(numeroFila).height = 21;
  });

  const columnasNumericas = columnas.filter((columna) => columna.tipo === 'numero');

  if (columnasNumericas.length > 0) {
    const filaTotal = filaInicio + filas.length + 1;
    hoja.mergeCells(filaTotal, 1, filaTotal, Math.max(1, ultimaColumna - 1));
    const celdaTotal = hoja.getCell(filaTotal, 1);
    celdaTotal.value = 'TOTAL';
    celdaTotal.font = { name: 'Arial', size: 11, bold: true, color: { argb: PALETA.blanco } };
    celdaTotal.fill = { type: 'pattern', pattern: 'solid', fgColor: { argb: PALETA.negro } };
    celdaTotal.alignment = { vertical: 'middle', horizontal: 'right', indent: 1 };

    columnas.forEach((columna, indiceColumna) => {
      if (columna.tipo !== 'numero') return;
      const letra = hoja.getColumn(indiceColumna + 1).letter;
      const suma = filas.reduce(
        (total, fila) => total + numero(fila[columna.key]),
        0,
      );
      const celda = hoja.getCell(filaTotal, indiceColumna + 1);
      celda.value = {
        formula: `SUM(${letra}${filaInicio + 1}:${letra}${filaInicio + filas.length})`,
        result: suma,
      };
      celda.font = { name: 'Arial', size: 11, bold: true, color: { argb: PALETA.blanco } };
      celda.fill = { type: 'pattern', pattern: 'solid', fgColor: { argb: PALETA.negro } };
      celda.alignment = { vertical: 'middle', horizontal: 'right' };
      celda.numFmt = '#,##0';
      borde(celda, PALETA.negro);
    });
    hoja.getRow(filaTotal).height = 24;
  }

  hoja.autoFilter = {
    from: { row: filaInicio, column: 1 },
    to: { row: filaInicio, column: ultimaColumna },
  };

  ajustarAnchos(hoja, columnas, filas, filaInicio);
}

export async function crearReporteInventario({
  titulo,
  subtitulo,
  meta,
  columnas,
  filas,
  estadoKey = 'estado',
  nombreDatos = 'Datos',
}) {
  const workbook = new ExcelJS.Workbook();
  workbook.creator = 'Pastrana Inventario';
  workbook.created = new Date();
  workbook.calcProperties.fullCalcOnLoad = true;
  const columnasVisibles = filtrarColumnasOpcionales(columnas, filas);

  const resumen = workbook.addWorksheet('Resumen', {
    views: [{ showGridLines: false }],
    pageSetup: { orientation: 'portrait', fitToPage: true, fitToWidth: 1, fitToHeight: 0 },
  });
  configurarHoja(resumen, Array(12).fill(18), 0);
  escribirPortada(resumen, titulo, subtitulo, meta, columnasVisibles, 8);

  const totalInicial = filas.reduce((total, fila) => total + numero(fila.inicial), 0);
  const totalActual = filas.reduce((total, fila) => total + numero(fila.actual), 0);
  const faltan = filas.reduce(
    (total, fila) => total + Math.max(numero(fila.inicial) - numero(fila.actual), 0),
    0,
  );
  const exceden = filas.reduce(
    (total, fila) => total + Math.max(numero(fila.actual) - numero(fila.inicial), 0),
    0,
  );

  const columnaProducto = columnasVisibles.findIndex((columna) => columna.key === 'producto') + 1;
  const columnaInicial = columnasVisibles.findIndex((columna) => columna.key === 'inicial') + 1;
  const columnaActual = columnasVisibles.findIndex((columna) => columna.key === 'actual') + 1;
  const finDatos = 5 + Math.max(filas.length, 1);
  const letra = (indice) => String.fromCharCode(64 + indice);
  const rango = (indice) =>
    `'${nombreDatos}'!${letra(indice)}6:${letra(indice)}${finDatos}`;

  const siguienteFila = escribirKpis(resumen, [
    {
      etiqueta: 'PRODUCTOS',
      formula: columnaProducto > 0 ? `COUNTA(${rango(columnaProducto)})` : null,
      valor: filas.length,
      color: PALETA.texto,
    },
    {
      etiqueta: 'STOCK INICIAL',
      formula: columnaInicial > 0 ? `SUM(${rango(columnaInicial)})` : null,
      valor: totalInicial,
      color: PALETA.azul,
    },
    {
      etiqueta: 'STOCK ACTUAL',
      formula: columnaActual > 0 ? `SUM(${rango(columnaActual)})` : null,
      valor: totalActual,
      color: PALETA.verde,
    },
    { etiqueta: 'FALTAN', valor: faltan, color: PALETA.rojo },
  ]);

  const finGrafico = escribirGraficoCeldas(
    resumen,
    siguienteFila,
    'Resumen visual',
    [
      { etiqueta: 'Inicial', valor: totalInicial },
      { etiqueta: 'Actual', valor: totalActual },
      { etiqueta: 'Faltan', valor: faltan },
      { etiqueta: 'Exceden', valor: exceden },
    ],
  );

  const finCategorias = escribirResumenCategorias(resumen, finGrafico, filas);
  const finEstados = escribirResumenEstados(resumen, finCategorias, filas);
  const categoriasResumen = resumenPorCategoria(filas);
  const usarActualCategoria = categoriasResumen.some((item) => item.actual > 0);
  const finGraficoCategorias = escribirGraficoCeldas(
    resumen,
    finEstados,
    'Productos por categoría',
    categoriasResumen.map((item) => ({
      etiqueta: item.categoria,
      valor: usarActualCategoria ? item.actual : item.inicial,
    })),
  );

  resumen.mergeCells(finGraficoCategorias, 1, finGraficoCategorias + 1, 8);
  const nota = resumen.getCell(finGraficoCategorias, 1);
  nota.value = 'Este reporte fue generado automáticamente por Inventario Pastrana. Usa la hoja Datos para filtrar y revisar el detalle.';
  nota.font = { name: 'Arial', size: 10, italic: true, color: { argb: 'FF6B7280' } };
  nota.alignment = { vertical: 'middle', horizontal: 'left', wrapText: true, indent: 1 };

  const datos = workbook.addWorksheet(nombreDatos, {
    views: [{ state: 'frozen', ySplit: 5, showGridLines: false }],
  });
  configurarHoja(datos, columnasVisibles.map((columna) => columna.ancho || 16), 5, 2);
  escribirPortada(datos, titulo, subtitulo, meta, columnasVisibles);
  escribirTabla(datos, columnasVisibles, filas, estadoKey);

  return workbook;
}

export async function crearReporteOriginal({
  titulo = 'Excel subido',
  subtitulo = 'Productos originales del Excel',
  meta,
  filas,
  nombreArchivo,
}) {
  return crearReporteInventario({
    titulo,
    subtitulo,
    meta,
    filas: filas.map((fila) => ({
      ...fila,
      inicial: fila.cantidad,
      actual: 0,
      estado: 'ORIGINAL',
    })),
    columnas: [
      { titulo: 'Producto', key: 'producto', ancho: 32, wrap: true },
      { titulo: 'Código / IMEI', key: 'codigo', ancho: 18 },
      { titulo: 'IMEI(s)', key: 'imeis', ancho: 34, wrap: true },
      { titulo: 'Cantidad Excel', key: 'cantidad', ancho: 11, tipo: 'numero' },
      { titulo: 'Categoría', key: 'categoria', ancho: 13 },
      { titulo: 'Subcategoría', key: 'categoriaExcel', ancho: 17 },
      { titulo: 'Estado', key: 'estado', ancho: 12 },
      { titulo: 'Marca', key: 'marca', ancho: 14 },
      { titulo: 'Precio compra', key: 'precioCompra', ancho: 12 },
      { titulo: 'Precio venta', key: 'precioVenta', ancho: 12 },
    ],
    estadoKey: 6,
  });
}

export async function crearReporteComparativo({
  ciudad,
  fecha,
  original,
  nuevo,
  faltantes,
  extras,
  nombreArchivo,
}) {
  const workbook = new ExcelJS.Workbook();
  workbook.creator = 'Pastrana Inventario';
  workbook.created = new Date();
  workbook.calcProperties.fullCalcOnLoad = true;

  const resumen = workbook.addWorksheet('Resumen', {
    views: [{ showGridLines: false }],
    pageSetup: { orientation: 'portrait', fitToPage: true, fitToWidth: 1, fitToHeight: 0 },
  });
  configurarHoja(resumen, Array(12).fill(18), 0);
  escribirPortada(
    resumen,
    'Reporte comparativo',
    'Excel subido vs. Excel nuevo de la tienda',
    [`Tienda: ${ciudad || 'Todas'}`, `Fecha: ${fecha}`],
    new Array(8).fill({}),
  );

  const coinciden = original.length - faltantes.length;
  const finOriginal = 5 + Math.max(original.length, 1);
  const finNuevo = 5 + Math.max(nuevo.length, 1);
  const siguienteFila = escribirKpis(resumen, [
    {
      etiqueta: 'EXCEL SUBIDO',
      formula: `COUNTA('Excel subido'!A6:A${finOriginal})`,
      valor: original.length,
      color: PALETA.azul,
    },
    {
      etiqueta: 'EXCEL NUEVO',
      formula: `COUNTA('Excel nuevo'!A6:A${finNuevo})`,
      valor: nuevo.length,
      color: PALETA.verde,
    },
    { etiqueta: 'COINCIDEN', valor: coinciden, color: PALETA.verde },
    { etiqueta: 'FALTAN', valor: faltantes.length, color: PALETA.rojo },
  ]);

  const finGrafico = escribirGraficoCeldas(
    resumen,
    siguienteFila,
    'Resumen visual',
    [
      { etiqueta: 'Subido', valor: original.length },
      { etiqueta: 'Nuevo', valor: nuevo.length },
      { etiqueta: 'Coinciden', valor: coinciden },
      { etiqueta: 'Faltan', valor: faltantes.length },
      { etiqueta: 'Nuevos', valor: extras.length },
    ],
  );

  const finDiferencias = escribirResumenDiferencias(
    resumen,
    finGrafico,
    faltantes,
    extras,
  );

  resumen.mergeCells(finDiferencias, 1, finDiferencias + 1, 8);
  const nota = resumen.getCell(finDiferencias, 1);
  nota.value = 'El Excel subido es el original. El Excel nuevo se arma con los cambios realizados por la tienda (fotos, IMEI y escaneos).';
  nota.font = { name: 'Arial', size: 10, italic: false, color: { argb: 'FF4B5563' } };
  nota.fill = { type: 'pattern', pattern: 'solid', fgColor: { argb: PALETA.fondoSuave } };
  nota.alignment = { vertical: 'middle', horizontal: 'left', wrapText: true, indent: 1 };
  borde(nota);

  const hojaOriginal = workbook.addWorksheet('Excel subido', {
    views: [{ state: 'frozen', ySplit: 5, showGridLines: false }],
  });
  configurarHoja(hojaOriginal, [34, 18, 32, 11, 13, 18, 13, 14, 12, 12], 5, 2);
  escribirPortada(hojaOriginal, 'Excel subido', 'Copia original del Excel', [`Tienda: ${ciudad}`, `Fecha: ${fecha}`], new Array(10).fill({}));
  escribirTabla(
    hojaOriginal,
    [
      { titulo: 'Producto', key: 'producto', ancho: 38, wrap: true },
      { titulo: 'Código / IMEI', key: 'codigo', ancho: 20 },
      { titulo: 'IMEI(s)', key: 'imeis', ancho: 42, wrap: true },
      { titulo: 'Cantidad', key: 'cantidad', ancho: 12, tipo: 'numero' },
      { titulo: 'Categoría', key: 'categoria', ancho: 14 },
      { titulo: 'Subcategoría', key: 'categoriaExcel', ancho: 20 },
      { titulo: 'Estado', key: 'estado', ancho: 14 },
      { titulo: 'Marca', key: 'marca', ancho: 16 },
    ],
    original,
    6,
  );

  const hojaNuevo = workbook.addWorksheet('Excel nuevo', {
    views: [{ state: 'frozen', ySplit: 5, showGridLines: false }],
  });
  configurarHoja(hojaNuevo, [34, 18, 32, 11, 11, 11, 13, 13, 18, 18], 5, 2);
  escribirPortada(hojaNuevo, 'Excel nuevo', 'Cambios realizados por la tienda', [`Tienda: ${ciudad}`, `Fecha: ${fecha}`], new Array(10).fill({}));
  escribirTabla(
    hojaNuevo,
    [
      { titulo: 'Producto', key: 'producto', ancho: 38, wrap: true },
      { titulo: 'Código / IMEI', key: 'codigo', ancho: 20 },
      { titulo: 'IMEI(s)', key: 'imeis', ancho: 42, wrap: true },
      { titulo: 'Inicial', key: 'inicial', ancho: 10, tipo: 'numero' },
      { titulo: 'Actual', key: 'actual', ancho: 10, tipo: 'numero' },
      { titulo: 'Escaneados', key: 'escaneados', ancho: 12, tipo: 'numero' },
      { titulo: 'Estado', key: 'estado', ancho: 14 },
      { titulo: 'Categoría', key: 'categoria', ancho: 14 },
      { titulo: 'Subgrupo', key: 'subgrupo', ancho: 20 },
      { titulo: 'Tienda', key: 'ciudad', ancho: 20 },
    ],
    nuevo,
    6,
  );

  const hojaDiferencias = workbook.addWorksheet('Diferencias', {
    views: [{ state: 'frozen', ySplit: 5, showGridLines: false }],
  });
  configurarHoja(hojaDiferencias, [17, 34, 18, 15], 5, 2);
  escribirPortada(hojaDiferencias, 'Diferencias', 'Faltantes y nuevos', [`Tienda: ${ciudad}`, `Fecha: ${fecha}`], new Array(4).fill({}));
  const filasDiferencias = [
    ...faltantes.map((item) => ({
      diferencia: 'FALTA',
      producto: item.producto,
      codigo: item.codigo,
      categoria: item.categoria,
    })),
    ...extras.map((item) => ({
      diferencia: 'NUEVO',
      producto: item.producto,
      codigo: item.codigo,
      categoria: item.categoria,
    })),
  ];
  escribirTabla(
    hojaDiferencias,
    [
      { titulo: 'Diferencia', key: 'diferencia', ancho: 18 },
      { titulo: 'Producto', key: 'producto', ancho: 38, wrap: true },
      { titulo: 'Código / IMEI', key: 'codigo', ancho: 20 },
      { titulo: 'Categoría', key: 'categoria', ancho: 16 },
    ],
    filasDiferencias,
    0,
  );

  return workbook;
}

export async function enviarWorkbook(res, workbook, nombre) {
  const buffer = await workbook.xlsx.writeBuffer();
  res.setHeader(
    'Content-Type',
    'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet',
  );
  res.setHeader('Content-Disposition', `attachment; filename="${nombre}"`);
  res.send(Buffer.from(buffer));
}
