"use client";

import { useEffect, useMemo, useState, useSyncExternalStore } from "react";
import { usePathname, useRouter, useSearchParams } from "next/navigation";
import type { ImportacionGrupo, Producto } from "@/biblioteca/tipos";
import EditorProducto from "./EditorProducto";
import Icono from "./Icono";

const PAGINA_MOVIL = 12;
const PAGINA_GRANDE = 32;
const CATEGORIAS = ["Celulares", "Accesorios", "Bienes", "Otros"];
const SIN_TIENDA = "Sin tienda";

function suscribirPantalla(callback: () => void) {
  const media = window.matchMedia("(min-width: 1024px)");
  media.addEventListener("change", callback);
  return () => media.removeEventListener("change", callback);
}

function leerPantallaGrande() {
  return window.matchMedia("(min-width: 1024px)").matches;
}

function leerPantallaServidor() {
  return false;
}

type ResumenSubcategoria = {
  subcategoria: string;
  productos: number;
  stock: number;
  stockActual: number;
  ids: string[];
};

type ResumenCategoria = {
  categoria: string;
  productos: number;
  stock: number;
  stockActual: number;
  ids: string[];
  subcategorias: ResumenSubcategoria[];
};

type ResumenTienda = {
  ciudad: string;
  productos: number;
  stock: number;
  stockActual: number;
  categorias: ResumenCategoria[];
  ids: string[];
};

function ciudadProducto(producto: Producto) {
  return producto.ciudad?.trim() || SIN_TIENDA;
}

function stockProducto(producto: Producto) {
  return producto.tipo === "servicio" ? 0 : producto.cantidad;
}

function stockActualProducto(producto: Producto) {
  return producto.tipo === "servicio" ? 0 : Number(producto.stockActual || 0);
}

function numero(valor: number) {
  return new Intl.NumberFormat("es-PE").format(valor);
}

function fechaProducto(creadoEn: string) {
  if (!creadoEn) return "Sin fecha";

  const fecha = new Date(creadoEn);
  if (Number.isNaN(fecha.getTime())) return "Sin fecha";

  const hoy = new Date();
  hoy.setHours(0, 0, 0, 0);
  const dia = new Date(fecha);
  dia.setHours(0, 0, 0, 0);
  const dias = Math.round((hoy.getTime() - dia.getTime()) / 86_400_000);

  if (dias <= 0) return "Hoy";
  if (dias === 1) return "Ayer";
  if (dias <= 6) return `Hace ${dias} días`;

  return new Intl.DateTimeFormat("es-PE", {
    day: "2-digit",
    month: "2-digit",
    year: "numeric",
  }).format(fecha);
}

function fechaDetalle(creadoEn: string) {
  if (!creadoEn) return "Sin fecha";
  const fecha = new Date(creadoEn);
  if (Number.isNaN(fecha.getTime())) return "Sin fecha";

  return new Intl.DateTimeFormat("es-PE", {
    day: "2-digit",
    month: "2-digit",
    year: "numeric",
    hour: "2-digit",
    minute: "2-digit",
  }).format(fecha);
}

function agruparPorFecha(productos: Producto[]) {
  const grupos = new Map<string, Producto[]>();

  for (const producto of productos) {
    const fecha = fechaProducto(producto.creadoEn);
    const lista = grupos.get(fecha) || [];
    lista.push(producto);
    grupos.set(fecha, lista);
  }

  return [...grupos.entries()];
}

function metaProducto(producto: Producto) {
  return [
    producto.categoria,
    producto.marca,
    producto.categoriaExcel,
    producto.ciudad || SIN_TIENDA,
  ].filter((valor, indice, valores): valor is string => {
    return Boolean(valor) && valores.indexOf(valor) === indice;
  });
}

function etiquetaAtributo(clave: string) {
  return clave.replaceAll("_", " ").replace(/^\w/, (letra) => letra.toUpperCase());
}

function paginasPara(total: number, actual: number) {
  if (total <= 7) {
    return Array.from({ length: total }, (_, indice) => indice + 1);
  }

  const numeros = new Set([1, total, actual - 1, actual, actual + 1]);
  const ordenados = [...numeros]
    .filter((numero) => numero >= 1 && numero <= total)
    .sort((a, b) => a - b);
  const resultado: Array<number | "..." > = [];

  for (let indice = 0; indice < ordenados.length; indice += 1) {
    const numero = ordenados[indice];
    const anterior = ordenados[indice - 1];

    if (anterior && numero - anterior > 1) resultado.push("...");
    resultado.push(numero);
  }

  return resultado;
}

function crearResumen(productos: Producto[], tiendas: readonly string[]) {
  const mapa = new Map<string, ResumenTienda>();

  for (const tienda of tiendas) {
    mapa.set(tienda, {
      ciudad: tienda,
      productos: 0,
      stock: 0,
      stockActual: 0,
      categorias: [],
      ids: [],
    });
  }

  const categoriasPorTienda = new Map<string, Map<string, ResumenCategoria>>();
  const subcategoriasPorTienda = new Map<
    string,
    Map<string, ResumenSubcategoria>
  >();

  for (const producto of productos) {
    const ciudad = ciudadProducto(producto);
    const existente = mapa.get(ciudad) || {
      ciudad,
      productos: 0,
      stock: 0,
      stockActual: 0,
      categorias: [],
      ids: [],
    };

    existente.productos += 1;
    existente.stock += stockProducto(producto);
    existente.stockActual += stockActualProducto(producto);
    existente.ids.push(producto.id);
    mapa.set(ciudad, existente);

    const categoria = producto.categoria || "Otros";
    let categorias = categoriasPorTienda.get(ciudad);
    if (!categorias) {
      categorias = new Map();
      categoriasPorTienda.set(ciudad, categorias);
    }

    const actual = categorias.get(categoria) || {
      categoria,
      productos: 0,
      stock: 0,
      stockActual: 0,
      ids: [],
      subcategorias: [],
    };
    actual.productos += 1;
    actual.stock += stockProducto(producto);
    actual.stockActual += stockActualProducto(producto);
    actual.ids.push(producto.id);
    categorias.set(categoria, actual);

    const clave = `${ciudad}|${categoria}`;
    let subcategorias = subcategoriasPorTienda.get(clave);
    if (!subcategorias) {
      subcategorias = new Map();
      subcategoriasPorTienda.set(clave, subcategorias);
    }

    const nombreSubcategoria = producto.categoriaExcel?.trim() || "Sin subgrupo";
    const subcategoria = subcategorias.get(nombreSubcategoria) || {
      subcategoria: nombreSubcategoria,
      productos: 0,
      stock: 0,
      stockActual: 0,
      ids: [],
    };
    subcategoria.productos += 1;
    subcategoria.stock += stockProducto(producto);
    subcategoria.stockActual += stockActualProducto(producto);
    subcategoria.ids.push(producto.id);
    subcategorias.set(nombreSubcategoria, subcategoria);
  }

  const resultado = [...mapa.values()];

  for (const tienda of resultado) {
    const categorias = categoriasPorTienda.get(tienda.ciudad);
    tienda.categorias = categorias
      ? [...categorias.values()].sort((a, b) => {
          const posicionA = CATEGORIAS.indexOf(a.categoria);
          const posicionB = CATEGORIAS.indexOf(b.categoria);
          if (posicionA === -1 && posicionB === -1) {
            return a.categoria.localeCompare(b.categoria, "es");
          }
          if (posicionA === -1) return 1;
          if (posicionB === -1) return -1;
          return posicionA - posicionB;
        })
      : [];

    for (const categoria of tienda.categorias) {
      const subcategorias = subcategoriasPorTienda.get(
        `${tienda.ciudad}|${categoria.categoria}`,
      );
      categoria.subcategorias = subcategorias
        ? [...subcategorias.values()].sort((a, b) =>
            a.subcategoria.localeCompare(b.subcategoria, "es"),
          )
        : [];
    }

    // El total de la tienda siempre debe coincidir con sus categorías.
    tienda.productos = tienda.categorias.reduce(
      (total, categoria) => total + categoria.productos,
      0,
    );
    tienda.stock = tienda.categorias.reduce(
      (total, categoria) => total + categoria.stock,
      0,
    );
    tienda.stockActual = tienda.categorias.reduce(
      (total, categoria) => total + categoria.stockActual,
      0,
    );
    tienda.ids = tienda.categorias.flatMap((categoria) => categoria.ids);
  }

  return resultado.filter((tienda) => tienda.productos > 0);
}

export default function ListaProductos({
  tiendas,
  onCargar,
}: {
  tiendas: readonly string[];
  onCargar?: () => void;
}) {
  const searchParams = useSearchParams();
  const router = useRouter();
  const pathname = usePathname();

  const [productos, setProductos] = useState<Producto[]>([]);
  const [importaciones, setImportaciones] = useState<ImportacionGrupo[]>([]);
  const [cargando, setCargando] = useState(true);
  const [error, setError] = useState("");
  const [mensaje, setMensaje] = useState("");
  const [recarga, setRecarga] = useState(0);
  const [busqueda, setBusqueda] = useState(
    () => searchParams.get("buscar") || "",
  );
  const [abierto, setAbierto] = useState<string | null>(null);
  const [editando, setEditando] = useState<Producto | null>(null);
  const [eliminando, setEliminando] = useState(false);
  const [descargandoReporte, setDescargandoReporte] = useState("");

  const ciudad = searchParams.get("tienda") || "";
  const categoria = searchParams.get("categoria") || "";
  const subcategoria = searchParams.get("subgrupo") || "";
  const stock = searchParams.get("stock") || "todos";
  const orden = searchParams.get("orden") || "recientes";
  const busquedaUrl = searchParams.get("buscar") || "";
  const pantallaGrande = useSyncExternalStore(
    suscribirPantalla,
    leerPantallaGrande,
    leerPantallaServidor,
  );
  const tamanoPagina = pantallaGrande ? PAGINA_GRANDE : PAGINA_MOVIL;
  const pagina = Math.max(1, Number(searchParams.get("pagina")) || 1);

  useEffect(() => {
    let activo = true;
    const control = new AbortController();

    async function cargarTodo() {
      setCargando(true);
      setError("");
      setMensaje("");

      try {
        const lista: Producto[] = [];
        let offset = 0;

        while (activo) {
          const respuesta = await fetch(
            `/api/productos?limite=500&offset=${offset}&orden=recientes`,
            { signal: control.signal, cache: "no-store" },
          );
          const datos = (await respuesta.json()) as
            | Producto[]
            | { error?: string };

          if (!respuesta.ok) {
            throw new Error(
              !Array.isArray(datos) && datos.error
                ? datos.error
                : "No se pudo cargar el inventario.",
            );
          }

          const pagina = Array.isArray(datos) ? datos : [];
          lista.push(...pagina);

          if (pagina.length < 500) break;
          offset += 500;

          if (offset >= 5000) break;
        }

        if (activo) setProductos(lista);
      } catch (fallo) {
        if (control.signal.aborted || !activo) return;
        setProductos([]);
        setError(
          fallo instanceof Error
            ? fallo.message
            : "No se pudo cargar el inventario.",
        );
      } finally {
        if (activo && !control.signal.aborted) setCargando(false);
      }
    }

    cargarTodo();

    return () => {
      activo = false;
      control.abort();
    };
  }, [recarga]);

  useEffect(() => {
    let activo = true;

    async function cargarCargas() {
      try {
        const respuesta = await fetch("/api/importaciones", {
          cache: "no-store",
        });
        if (!respuesta.ok) return;
        const datos = (await respuesta.json()) as ImportacionGrupo[];
        if (activo && Array.isArray(datos)) setImportaciones(datos);
      } catch {
        if (activo) setImportaciones([]);
      }
    }

    cargarCargas();
    return () => {
      activo = false;
    };
  }, [recarga]);

  const resumenTiendas = useMemo(
    () => crearResumen(productos, tiendas),
    [productos, tiendas],
  );

  const tiendaActual = useMemo(() => {
    return resumenTiendas.find((tienda) => tienda.ciudad === ciudad) || null;
  }, [resumenTiendas, ciudad]);

  const categoriasTienda = tiendaActual?.categorias || [];
  const categoriaActual =
    categoriasTienda.find((grupo) => grupo.categoria === categoria) || null;
  const subcategorias = categoriaActual?.subcategorias || [];
  const subcategoriasVisibles = subcategorias.filter((grupo) => {
    return (
      grupo.subcategoria.trim().toLowerCase() !== categoria.trim().toLowerCase()
    );
  });
  const cargasCiudad = useMemo(
    () => importaciones.filter((carga) => carga.ciudad === ciudad),
    [importaciones, ciudad],
  );
  const sinCarga = useMemo(
    () =>
      productos.filter(
        (producto) =>
          ciudadProducto(producto) === ciudad && !producto.importacionId,
      ),
    [productos, ciudad],
  );

  function navegar(
    cambios: Record<string, string | null>,
    reemplazar = false,
  ) {
    const nuevos = new URLSearchParams(searchParams.toString());

    for (const [clave, valor] of Object.entries(cambios)) {
      if (valor === null || valor === "") nuevos.delete(clave);
      else nuevos.set(clave, valor);
    }

    const consulta = nuevos.toString();
    const destino = consulta ? `${pathname}?${consulta}` : pathname;

    if (reemplazar) router.replace(destino, { scroll: false });
    else router.push(destino, { scroll: false });
  }

  useEffect(() => {
    setBusqueda(busquedaUrl);
  }, [busquedaUrl]);

  useEffect(() => {
    if (busqueda.trim() === busquedaUrl) return;

    const temporizador = window.setTimeout(() => {
      const nuevos = new URLSearchParams(searchParams.toString());
      const texto = busqueda.trim();

      if (texto) nuevos.set("buscar", texto);
      else nuevos.delete("buscar");
      nuevos.delete("pagina");

      const consulta = nuevos.toString();
      router.push(consulta ? `${pathname}?${consulta}` : pathname, {
        scroll: false,
      });
    }, 300);

    return () => window.clearTimeout(temporizador);
  }, [busqueda, busquedaUrl, searchParams, pathname, router]);

  useEffect(() => {
    setAbierto(null);
  }, [ciudad, categoria, subcategoria, busquedaUrl, stock, orden]);

  useEffect(() => {
    if (ciudad && !tiendaActual && !cargando) {
      navegar({ tienda: null, categoria: null, subgrupo: null }, true);
    }
  }, [ciudad, tiendaActual, cargando]);

  useEffect(() => {
    if (categoria && !categoriaActual && !cargando) {
      navegar({ categoria: null, subgrupo: null }, true);
    }
  }, [categoria, categoriaActual, cargando]);

  useEffect(() => {
    if (
      subcategoria &&
      !subcategoriasVisibles.some(
        (grupo) => grupo.subcategoria === subcategoria,
      ) &&
      !cargando
    ) {
      navegar({ subgrupo: null }, true);
    }
  }, [subcategoria, subcategoriasVisibles, cargando]);

  const filtrados = useMemo(() => {
    if (!ciudad) return [];

    const termino = busqueda.trim().toLowerCase();
    const lista = productos.filter((producto) => {
      if (ciudadProducto(producto) !== ciudad) return false;
      if (categoria && (producto.categoria || "Otros") !== categoria) return false;
      if (
        subcategoria &&
        (producto.categoriaExcel?.trim() || "Sin subgrupo") !== subcategoria
      ) {
        return false;
      }
      if (stock === "con" && stockActualProducto(producto) <= 0) return false;
      if (stock === "sin" && stockActualProducto(producto) > 0) return false;

      if (!termino) return true;

      return [
        producto.producto,
        producto.codigo,
        producto.marca,
        producto.categoria,
        producto.categoriaExcel,
        producto.ciudad,
      ]
        .filter(Boolean)
        .some((valor) => String(valor).toLowerCase().includes(termino));
    });

    return [...lista].sort((a, b) => {
      if (orden === "nombre") {
        return a.producto.localeCompare(b.producto, "es");
      }
      if (orden === "codigo") {
        return a.codigo.localeCompare(b.codigo, "es");
      }
      if (orden === "stock") {
        return stockActualProducto(b) - stockActualProducto(a);
      }

      const fechaA = new Date(a.creadoEn).getTime() || 0;
      const fechaB = new Date(b.creadoEn).getTime() || 0;
      return orden === "antiguos" ? fechaA - fechaB : fechaB - fechaA;
    });
  }, [productos, ciudad, categoria, subcategoria, busqueda, stock, orden]);

  const totalPaginas = Math.max(1, Math.ceil(filtrados.length / tamanoPagina));
  const paginaActual = Math.min(pagina, totalPaginas);
  const inicio = (paginaActual - 1) * tamanoPagina;
  const visiblesProductos = filtrados.slice(inicio, inicio + tamanoPagina);
  const desde = filtrados.length === 0 ? 0 : inicio + 1;
  const hasta = inicio + visiblesProductos.length;
  const grupos = agruparPorFecha(visiblesProductos);

  useEffect(() => {
    if (!cargando && pagina > totalPaginas) {
      navegar(
        { pagina: totalPaginas === 1 ? null : String(totalPaginas) },
        true,
      );
    }
  }, [pagina, totalPaginas, cargando]);

  function irPagina(numero: number) {
    navegar({ pagina: numero === 1 ? null : String(numero) });
    window.scrollTo({ top: 0, behavior: "smooth" });
  }

  function abrirTienda(nombre: string) {
    navegar({
      tienda: nombre,
      categoria: null,
      subgrupo: null,
      buscar: null,
      stock: null,
      orden: null,
      pagina: null,
    });
    setBusqueda("");
    setMensaje("");
    setError("");
    window.scrollTo({ top: 0, behavior: "smooth" });
  }

  function volverTiendas() {
    navegar({
      tienda: null,
      categoria: null,
      subgrupo: null,
      buscar: null,
      stock: null,
      orden: null,
      pagina: null,
    });
    setBusqueda("");
    setMensaje("");
    setError("");
    window.scrollTo({ top: 0, behavior: "smooth" });
  }

  async function eliminar(ids: string[], etiqueta: string) {
    if (ids.length === 0 || eliminando) return;

    const confirmado = window.confirm(
      `¿Eliminar ${etiqueta}?\n\nSe borrarán ${ids.length} productos y no se puede deshacer.`,
    );
    if (!confirmado) return;

    setEliminando(true);
    setError("");
    setMensaje("");
    const borrados = new Set<string>();
    const errores: string[] = [];

    try {
      for (let indice = 0; indice < ids.length; indice += 30) {
        const lote = ids.slice(indice, indice + 30);
        const respuesta = await fetch("/api/productos/eliminar", {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify({ ids: lote }),
        });
        const datos = (await respuesta.json()) as {
          ids?: string[];
          errores?: string[];
          error?: string;
        };

        if (!respuesta.ok && respuesta.status !== 207) {
          throw new Error(datos.error || "No se pudieron eliminar los productos.");
        }

        for (const id of datos.ids || []) borrados.add(id);
        for (const mensaje of datos.errores || []) errores.push(mensaje);
      }

      const restantes = productos.filter((producto) => !borrados.has(producto.id));
      setProductos(restantes);

      if (ciudad && !restantes.some((producto) => ciudadProducto(producto) === ciudad)) {
        navegar(
          {
            tienda: null,
            categoria: null,
            subgrupo: null,
            buscar: null,
            stock: null,
            orden: null,
            pagina: null,
          },
          true,
        );
      } else if (
        categoria &&
        !restantes.some(
          (producto) =>
            ciudadProducto(producto) === ciudad &&
            (producto.categoria || "Otros") === categoria,
        )
      ) {
        navegar({ categoria: null, subgrupo: null, pagina: null }, true);
      } else if (
        subcategoria &&
        !restantes.some(
          (producto) =>
            ciudadProducto(producto) === ciudad &&
            (producto.categoria || "Otros") === categoria &&
            (producto.categoriaExcel?.trim() || "Sin subgrupo") === subcategoria,
        )
      ) {
        navegar({ subgrupo: null, pagina: null }, true);
      }

      if (errores.length > 0) {
        setError(errores.slice(0, 5).join(" "));
      }
      if (borrados.size > 0) {
        setMensaje(
          `${borrados.size} producto${borrados.size === 1 ? "" : "s"} eliminado${
            borrados.size === 1 ? "" : "s"
          }.`,
        );
      }
    } catch (fallo) {
      setError(
        fallo instanceof Error
          ? fallo.message
          : "No se pudieron eliminar los productos.",
      );
    } finally {
      setEliminando(false);
    }
  }

  function guardarProducto(actualizado: Producto) {
    setProductos((actuales) =>
      actuales.map((producto) =>
        producto.id === actualizado.id ? actualizado : producto,
      ),
    );
    setEditando(null);
    setAbierto(null);
    setMensaje("Producto actualizado.");
  }

  async function eliminarCarga(carga: ImportacionGrupo) {
    if (eliminando) return;

    const confirmado = window.confirm(
      `¿Eliminar la carga "${carga.archivo}"?\n\nSe borrarán ${carga.productos} productos y no se puede deshacer.`,
    );
    if (!confirmado) return;

    setEliminando(true);
    setError("");
    setMensaje("");

    try {
      const respuesta = await fetch("/api/importaciones/eliminar", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ id: carga.id }),
      });
      const datos = (await respuesta.json()) as { error?: string };

      if (!respuesta.ok) {
        throw new Error(datos.error || "No se pudo eliminar la carga.");
      }

      setProductos((actuales) =>
        actuales.filter(
          (producto) => producto.importacionId !== carga.id,
        ),
      );
      setImportaciones((actuales) =>
        actuales.filter((item) => item.id !== carga.id),
      );
      setMensaje(`Carga "${carga.archivo}" eliminada.`);
    } catch (fallo) {
      setError(
        fallo instanceof Error
          ? fallo.message
          : "No se pudo eliminar la carga.",
      );
    } finally {
      setEliminando(false);
    }
  }

  async function descargarReporte(tipo: "esperado" | "encontrado") {
    if (descargandoReporte) return;

    setDescargandoReporte(tipo);
    setError("");
    setMensaje("");

    try {
      const parametros = new URLSearchParams();
      if (ciudad) parametros.set("ciudad", ciudad);

      const respuesta = await fetch(
        `/api/reportes/${tipo}${parametros.toString() ? `?${parametros}` : ""}`,
        { cache: "no-store" },
      );

      if (!respuesta.ok) {
        const datos = (await respuesta.json().catch(() => ({}))) as {
          error?: string;
        };
        throw new Error(datos.error || "No se pudo generar el Excel.");
      }

      const archivo = await respuesta.blob();
      const disposicion = respuesta.headers.get("content-disposition") || "";
      const nombre =
        disposicion.match(/filename="([^"]+)"/i)?.[1] ||
        `inventario-${tipo}.xlsx`;
      const url = URL.createObjectURL(archivo);
      const enlace = document.createElement("a");

      enlace.href = url;
      enlace.download = nombre;
      document.body.appendChild(enlace);
      enlace.click();
      enlace.remove();
      URL.revokeObjectURL(url);
      setMensaje(`Excel de ${tipo} descargado.`);
    } catch (fallo) {
      setError(
        fallo instanceof Error
          ? fallo.message
          : "No se pudo descargar el Excel.",
      );
    } finally {
      setDescargandoReporte("");
    }
  }

  if (!ciudad) {
    return (
      <section className="panel panel-inventario">
        <div className="vista-cabecera">
          <div>
            <h2>Tiendas</h2>
            <p>Elige una tienda para ver sus grupos de inventario.</p>
          </div>
          <button
            type="button"
            className="boton-icono boton-icono-mini"
            onClick={() => setRecarga((valor) => valor + 1)}
            disabled={cargando}
            title="Actualizar tiendas"
            aria-label="Actualizar tiendas"
          >
            <Icono
              name="refresh-outline"
              className={cargando ? "girando" : ""}
            />
          </button>
        </div>

        {error && (
          <div className="alerta alerta-error" role="alert">
            <Icono name="alert-circle-outline" />
            <span>{error}</span>
          </div>
        )}
        {mensaje && (
          <div className="alerta alerta-exito" role="status">
            <Icono name="checkmark-circle-outline" />
            <span>{mensaje}</span>
          </div>
        )}

        {cargando ? (
          <div className="tiendas-grid" aria-hidden="true">
            {Array.from({ length: 6 }).map((_, indice) => (
              <div className="tienda-esqueleto" key={indice} />
            ))}
          </div>
        ) : productos.length === 0 ? (
          <div className="sin-productos">
            <Icono name="inventory-outline" />
            <strong>No hay productos cargados.</strong>
            <span>Sube un Excel para empezar a cargar productos.</span>
            {onCargar && (
              <button
                type="button"
                className="boton boton-secundario"
                onClick={onCargar}
              >
                <Icono name="cloud-upload-outline" />
                Cargar Excel
              </button>
            )}
          </div>
        ) : (
          <div className="tiendas-grid">
            {resumenTiendas.map((tienda) => (
              <article className="tienda-card" key={tienda.ciudad}>
                <button
                  type="button"
                  className="tienda-abrir"
                  onClick={() => abrirTienda(tienda.ciudad)}
                >
                  <div className="tienda-icono">
                    <Icono name="storefront-outline" />
                  </div>
                  <div className="tienda-datos">
                    <strong>{tienda.ciudad}</strong>
                    <span>
                      {numero(tienda.productos)} productos · inicial{" "}
                      {numero(tienda.stock)} · actual{" "}
                      {numero(tienda.stockActual)}
                    </span>
                    <div className="tienda-categorias">
                      {tienda.categorias.length > 0 ? (
                        tienda.categorias.slice(0, 4).map((grupo) => (
                          <em key={grupo.categoria}>
                            {grupo.categoria} {numero(grupo.productos)}
                          </em>
                        ))
                      ) : (
                        <em className="vacia">Sin inventario</em>
                      )}
                    </div>
                  </div>
                  <Icono
                    name="chevron-down-outline"
                    className="tienda-flecha"
                  />
                </button>

                {tienda.productos > 0 && (
                  <button
                    type="button"
                    className="grupo-eliminar"
                    disabled={eliminando}
                    onClick={() => eliminar(tienda.ids, `la tienda ${tienda.ciudad}`)}
                    title="Eliminar toda la tienda"
                    aria-label={`Eliminar toda la tienda ${tienda.ciudad}`}
                  >
                    <Icono name="trash-outline" />
                  </button>
                )}
              </article>
            ))}
          </div>
        )}
      </section>
    );
  }

  const totalStock = tiendaActual?.stock || 0;
  const totalActual = tiendaActual?.stockActual || 0;

  return (
    <section className="panel panel-inventario">
      <div className="tienda-cabecera">
        <button type="button" className="volver" onClick={volverTiendas}>
          <Icono name="arrow-back-outline" />
          Tiendas
        </button>
        <div className="tienda-titulo">
          <h2>{ciudad}</h2>
          <span>
            {numero(filtrados.length)} productos · inicial{" "}
            {numero(totalStock)} · actual {numero(totalActual)}
          </span>
        </div>
        <button
          type="button"
          className="grupo-eliminar grupo-eliminar-texto"
          disabled={eliminando || (tiendaActual?.productos || 0) === 0}
          onClick={() =>
            tiendaActual &&
            eliminar(tiendaActual.ids, `la tienda ${tiendaActual.ciudad}`)
          }
          title="Eliminar toda la tienda"
        >
          <Icono name="trash-outline" />
          Eliminar tienda
        </button>
      </div>

      <div className="acciones acciones-espaciado">
        <button
          type="button"
          className="boton boton-secundario"
          disabled={Boolean(descargandoReporte)}
          onClick={() => descargarReporte("esperado")}
          title="Descargar el Excel de lo que debía haber"
        >
          <Icono name="document-text-outline" />
          {descargandoReporte === "esperado"
            ? "Generando..."
            : "Excel esperado"}
        </button>
        <button
          type="button"
          className="boton boton-secundario"
          disabled={Boolean(descargandoReporte)}
          onClick={() => descargarReporte("encontrado")}
          title="Descargar el Excel de lo escaneado y los equipos nuevos"
        >
          <Icono name="document-text-outline" />
          {descargandoReporte === "encontrado"
            ? "Generando..."
            : "Excel encontrado"}
        </button>
      </div>

      {error && (
        <div className="alerta alerta-error" role="alert">
          <Icono name="alert-circle-outline" />
          <span>{error}</span>
        </div>
      )}
      {mensaje && (
        <div className="alerta alerta-exito" role="status">
          <Icono name="checkmark-circle-outline" />
          <span>{mensaje}</span>
        </div>
      )}

      {(cargasCiudad.length > 0 || sinCarga.length > 0) && (
        <div className="bloque-cargas">
          <div className="subtitulo-grupos">
            <span>Cargas de Excel</span>
            <small>
              {cargasCiudad.length + (sinCarga.length > 0 ? 1 : 0)} cargas
            </small>
          </div>
          <div className="cargas-grid">
            {cargasCiudad.map((carga) => (
              <article className="carga-card" key={carga.id}>
                <div className="carga-icono">
                  <Icono name="document-text-outline" />
                </div>
                <div className="carga-datos">
                  <strong>{carga.archivo}</strong>
                  <span>
                    {fechaDetalle(carga.creadoEn)} · {numero(carga.productos)}{" "}
                    productos
                  </span>
                </div>
                <button
                  type="button"
                  className="grupo-eliminar"
                  disabled={eliminando}
                  onClick={() => eliminarCarga(carga)}
                  title="Eliminar esta carga completa"
                  aria-label={`Eliminar la carga ${carga.archivo}`}
                >
                  <Icono name="trash-outline" />
                </button>
              </article>
            ))}

            {sinCarga.length > 0 && (
              <article className="carga-card carga-anterior">
                <div className="carga-icono">
                  <Icono name="document-text-outline" />
                </div>
                <div className="carga-datos">
                  <strong>Carga anterior</strong>
                  <span>{numero(sinCarga.length)} productos sin carga asignada</span>
                </div>
                <button
                  type="button"
                  className="grupo-eliminar"
                  disabled={eliminando}
                  onClick={() =>
                    eliminar(
                      sinCarga.map((producto) => producto.id),
                      "la carga anterior",
                    )
                  }
                  title="Eliminar la carga anterior completa"
                  aria-label="Eliminar la carga anterior completa"
                >
                  <Icono name="trash-outline" />
                </button>
              </article>
            )}
          </div>
        </div>
      )}

      <div className="subgrupos">
        <article className={`categoria-card ${categoria === "" ? "activa" : ""}`}>
          <button
            type="button"
            className="categoria-abrir"
            onClick={() => {
              navegar({ categoria: null, subgrupo: null, pagina: null });
            }}
          >
            <strong>Todas las categorías</strong>
            <span>
              {numero(tiendaActual?.productos || 0)} productos · inicial{" "}
              {numero(totalStock)} · actual {numero(totalActual)}
            </span>
          </button>
        </article>

        {categoriasTienda.map((grupo) => (
          <article
            className={`categoria-card ${
              categoria === grupo.categoria ? "activa" : ""
            }`}
            key={grupo.categoria}
          >
            <button
              type="button"
              className="categoria-abrir"
              onClick={() => {
                navegar({
                  categoria: grupo.categoria,
                  subgrupo: null,
                  pagina: null,
                });
              }}
            >
              <strong>{grupo.categoria}</strong>
              <span>
                {numero(grupo.productos)} productos · inicial{" "}
                {numero(grupo.stock)} · actual {numero(grupo.stockActual)}
              </span>
            </button>
            <button
              type="button"
              className="grupo-eliminar"
              disabled={eliminando}
              onClick={() =>
                eliminar(
                  grupo.ids,
                  `la categoría ${grupo.categoria} de ${ciudad}`,
                )
              }
              title={`Eliminar ${grupo.categoria}`}
              aria-label={`Eliminar la categoría ${grupo.categoria}`}
            >
              <Icono name="trash-outline" />
            </button>
          </article>
        ))}
      </div>

      {categoria && categoriaActual && subcategoriasVisibles.length > 0 && (
        <div className="bloque-subgrupos">
          <div className="subtitulo-grupos">
            <span>Subgrupos de {categoria}</span>
            <small>{numero(categoriaActual.productos)} productos</small>
          </div>
          <div className="subgrupos">
            <article
              className={`categoria-card ${subcategoria === "" ? "activa" : ""}`}
            >
              <button
                type="button"
                className="categoria-abrir"
                onClick={() => navegar({ subgrupo: null, pagina: null })}
              >
                <strong>Todos</strong>
                <span>
                  {numero(categoriaActual.productos)} productos · inicial{" "}
                  {numero(categoriaActual.stock)} · actual{" "}
                  {numero(categoriaActual.stockActual)}
                </span>
              </button>
            </article>

            {subcategoriasVisibles.map((grupo) => (
              <article
                className={`categoria-card ${
                  subcategoria === grupo.subcategoria ? "activa" : ""
                }`}
                key={grupo.subcategoria}
              >
                <button
                  type="button"
                  className="categoria-abrir"
                  onClick={() =>
                    navegar({ subgrupo: grupo.subcategoria, pagina: null })
                  }
                >
                  <strong>{grupo.subcategoria}</strong>
                  <span>
                    {numero(grupo.productos)} productos · inicial{" "}
                    {numero(grupo.stock)} · actual {numero(grupo.stockActual)}
                  </span>
                </button>
                <button
                  type="button"
                  className="grupo-eliminar"
                  disabled={eliminando}
                  onClick={() =>
                    eliminar(
                      grupo.ids,
                      `el subgrupo ${grupo.subcategoria} de ${categoria}`,
                    )
                  }
                  title={`Eliminar ${grupo.subcategoria}`}
                  aria-label={`Eliminar el subgrupo ${grupo.subcategoria}`}
                >
                  <Icono name="trash-outline" />
                </button>
              </article>
            ))}
          </div>
        </div>
      )}

      <div className="filtros filtros-tienda">
        <div className="buscador">
          <Icono name="search-outline" />
          <input
            type="search"
            value={busqueda}
            onChange={(evento) => setBusqueda(evento.target.value)}
            placeholder="Buscar producto, IMEI o código..."
            aria-label="Buscar producto o código"
          />
          {busqueda && (
            <button
              type="button"
              className="buscador-limpiar"
              onClick={() => setBusqueda("")}
              aria-label="Limpiar búsqueda"
            >
              <Icono name="close-outline" />
            </button>
          )}
        </div>

        <label className="filtro">
          <span>Stock actual</span>
          <select
            value={stock}
            onChange={(e) =>
              navegar({
                stock: e.target.value === "todos" ? null : e.target.value,
                pagina: null,
              })
            }
          >
            <option value="todos">Todos</option>
            <option value="con">Con stock</option>
            <option value="sin">Sin stock</option>
          </select>
        </label>

        <label className="filtro">
          <span>Orden</span>
          <select
            value={orden}
            onChange={(e) =>
              navegar({
                orden: e.target.value === "recientes" ? null : e.target.value,
                pagina: null,
              })
            }
          >
            <option value="recientes">Recientes</option>
            <option value="antiguos">Antiguos</option>
            <option value="nombre">Nombre</option>
            <option value="codigo">IMEI / código</option>
            <option value="stock">Mayor stock</option>
          </select>
        </label>
      </div>

      <div className="resumen-lista">
        <span aria-live="polite">
          {cargando
            ? "Cargando productos..."
            : `${filtrados.length} producto${filtrados.length === 1 ? "" : "s"}`}
        </span>
        <div className="resumen-acciones">
          {(busqueda ||
            categoria ||
            subcategoria ||
            stock !== "todos" ||
            orden !== "recientes") && (
            <button
              type="button"
              className="limpiar-filtros"
              onClick={() => {
                setBusqueda("");
                navegar({
                  categoria: null,
                  subgrupo: null,
                  buscar: null,
                  stock: null,
                  orden: null,
                  pagina: null,
                });
              }}
            >
              <Icono name="close-outline" />
              Limpiar filtros
            </button>
          )}
          <button
            type="button"
            className="boton-icono boton-icono-mini"
            onClick={() => setRecarga((valor) => valor + 1)}
            disabled={cargando || eliminando}
            title="Actualizar inventario"
            aria-label="Actualizar inventario"
          >
            <Icono
              name="refresh-outline"
              className={cargando ? "girando" : ""}
            />
          </button>
        </div>
      </div>

      {cargando ? (
        <div className="productos-grid" aria-hidden="true">
          {Array.from({ length: 6 }).map((_, indice) => (
            <div className="producto-esqueleto" key={indice} />
          ))}
        </div>
      ) : filtrados.length === 0 ? (
        <div className="sin-productos">
          <Icono name="inventory-outline" />
          <strong>
            {categoria
              ? `No hay productos en ${categoria}.`
              : "No hay productos con esos filtros."}
          </strong>
          <span>Prueba cambiando la búsqueda, la categoría o el stock.</span>
        </div>
      ) : (
        <>
          {grupos.map(([fecha, items]) => (
            <div className="grupo-productos" key={fecha}>
              <div className="grupo-fecha">
                <span>{fecha}</span>
                <small>{items.length}</small>
              </div>

              <div className="productos-grid">
                {items.map((producto) => {
                  const estaAbierto = abierto === producto.id;
                  const atributos = Object.entries(producto.atributos || {});

                  return (
                    <article
                      className={`producto-card ${estaAbierto ? "abierto" : ""}`}
                      key={producto.id}
                    >
                      <div className="producto-foto">
                        <Icono name="image-outline" />
                      </div>

                      <div className="producto-cuerpo">
                        <div className="producto-fila">
                          <div className="producto-titulo">
                            <h3>{producto.producto}</h3>
                            <p>
                              {producto.codigo
                                ? `${
                                    producto.categoria === "Celulares"
                                      ? "IMEI"
                                      : "Código"
                                  }: ${producto.codigo}`
                                : "Sin código / IMEI"}
                            </p>
                          </div>
                          <span
                            className={`producto-stock ${
                              producto.tipo === "servicio"
                                ? "servicio"
                                : stockActualProducto(producto) <= 0
                                  ? "sin-stock"
                                  : ""
                            }`}
                          >
                            {producto.tipo === "servicio"
                              ? "Servicio"
                              : `Actual ${stockActualProducto(producto)}`}
                          </span>
                        </div>

                        <div className="producto-meta">
                          {metaProducto(producto).map((valor) => (
                            <span key={valor}>{valor}</span>
                          ))}
                        </div>

                        <button
                          type="button"
                          className="producto-toggle"
                          onClick={() =>
                            setAbierto(estaAbierto ? null : producto.id)
                          }
                          aria-expanded={estaAbierto}
                        >
                          {estaAbierto ? "Ocultar detalle" : "Ver detalle"}
                          <Icono
                            name={
                              estaAbierto
                                ? "chevron-up-outline"
                                : "chevron-down-outline"
                            }
                          />
                        </button>

                        {estaAbierto && (
                          <dl className="producto-detalle">
                            <div>
                              <dt>
                                {producto.categoria === "Celulares"
                                  ? "IMEI"
                                  : "Código"}
                              </dt>
                              <dd>{producto.codigo || "Sin código"}</dd>
                            </div>
                            <div>
                              <dt>Stock inicial Excel</dt>
                              <dd>{stockProducto(producto)}</dd>
                            </div>
                            <div>
                              <dt>Stock actual</dt>
                              <dd>{stockActualProducto(producto)}</dd>
                            </div>
                            <div>
                              <dt>Diferencia</dt>
                              <dd>
                                {stockActualProducto(producto) -
                                  stockProducto(producto)}
                              </dd>
                            </div>
                            <div>
                              <dt>Registrado</dt>
                              <dd>{fechaDetalle(producto.creadoEn)}</dd>
                            </div>
                            <div>
                              <dt>Estado</dt>
                              <dd>{producto.estado || "Sin estado"}</dd>
                            </div>
                            <div>
                              <dt>Origen</dt>
                              <dd>{producto.origen || "Sin origen"}</dd>
                            </div>
                            {producto.almacen && (
                              <div>
                                <dt>Almacén</dt>
                                <dd>{producto.almacen}</dd>
                              </div>
                            )}
                            {producto.precioCompra && (
                              <div>
                                <dt>Precio compra</dt>
                                <dd>S/ {producto.precioCompra}</dd>
                              </div>
                            )}
                            {producto.precioVenta && (
                              <div>
                                <dt>Precio venta</dt>
                                <dd>S/ {producto.precioVenta}</dd>
                              </div>
                            )}
                            {producto.stockMinimo && (
                              <div>
                                <dt>Stock mínimo</dt>
                                <dd>{producto.stockMinimo}</dd>
                              </div>
                            )}
                            {producto.detalle && (
                              <div className="detalle-ancho">
                                <dt>Detalle</dt>
                                <dd>{producto.detalle}</dd>
                              </div>
                            )}
                            {atributos.map(([clave, valor]) => (
                              <div key={clave}>
                                <dt>{etiquetaAtributo(clave)}</dt>
                                <dd>{valor}</dd>
                              </div>
                            ))}
                            <div className="producto-acciones detalle-ancho">
                              <button
                                type="button"
                                className="boton-mini"
                                onClick={() => setEditando(producto)}
                              >
                                <Icono name="create-outline" />
                                Editar
                              </button>
                              <button
                                type="button"
                                className="boton-mini-peligro"
                                disabled={eliminando}
                                onClick={() =>
                                  eliminar([producto.id], producto.producto)
                                }
                              >
                                <Icono name="trash-outline" />
                                Eliminar
                              </button>
                            </div>
                          </dl>
                        )}
                      </div>
                    </article>
                  );
                })}
              </div>
            </div>
          ))}

          {totalPaginas > 1 && (
            <nav className="paginacion" aria-label="Paginación de productos">
              <div className="paginacion-info">
                <strong>
                  Página {paginaActual} de {totalPaginas}
                </strong>
                <span>
                  Mostrando {desde}–{hasta} de {filtrados.length} productos ·{" "}
                  {tamanoPagina} por página
                </span>
              </div>

              <div className="paginacion-controles">
                <button
                  type="button"
                  className="pagina-flecha"
                  onClick={() => irPagina(paginaActual - 1)}
                  disabled={paginaActual <= 1}
                  aria-label="Página anterior"
                >
                  <Icono name="arrow-back-outline" />
                  <span>Anterior</span>
                </button>

                <div className="pagina-numeros">
                  {paginasPara(totalPaginas, paginaActual).map(
                    (numero, indice) =>
                      numero === "..." ? (
                        <span
                          className="pagina-puntos"
                          key={`puntos-${indice}`}
                        >
                          …
                        </span>
                      ) : (
                        <button
                          type="button"
                          className={`pagina-numero ${
                            numero === paginaActual ? "activa" : ""
                          }`}
                          key={numero}
                          onClick={() => irPagina(numero)}
                          aria-current={
                            numero === paginaActual ? "page" : undefined
                          }
                        >
                          {numero}
                        </button>
                      ),
                  )}
                </div>

                <button
                  type="button"
                  className="pagina-flecha"
                  onClick={() => irPagina(paginaActual + 1)}
                  disabled={paginaActual >= totalPaginas}
                  aria-label="Página siguiente"
                >
                  <span>Siguiente</span>
                  <Icono name="arrow-forward-outline" />
                </button>
              </div>
            </nav>
          )}
        </>
      )}

      {editando && (
        <EditorProducto
          producto={editando}
          tiendas={tiendas}
          onClose={() => setEditando(null)}
          onSaved={guardarProducto}
        />
      )}
    </section>
  );
}
