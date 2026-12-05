"use client";

import { useRef, useState } from "react";
import type { ChangeEvent } from "react";
import { TAMANO_MAXIMO_EXCEL } from "@/biblioteca/constantes";
import type {
  ErrorExcel,
  ResultadoImportacion,
  VistaPrevia,
} from "@/biblioteca/tipos";
import Icono from "./Icono";

function numero(valor: number) {
  return new Intl.NumberFormat("es-PE").format(Number(valor || 0));
}

function mensajeDeError(error: ErrorExcel) {
  if (typeof error === "string") return error;

  const fila = error.fila ? `Fila ${error.fila}: ` : "";
  return `${fila}${error.mensaje || "Error en el Excel."}`;
}

function mensajeDeRespuesta(cuerpo: unknown, respaldo: string) {
  if (
    cuerpo &&
    typeof cuerpo === "object" &&
    "error" in cuerpo &&
    typeof cuerpo.error === "string"
  ) {
    return cuerpo.error;
  }

  return respaldo;
}

export default function CargadorExcel({
  tiendas,
  onVerInventario,
}: {
  tiendas: readonly string[];
  onVerInventario?: () => void;
}) {
  const entradaArchivo = useRef<HTMLInputElement>(null);
  const [ciudad, setCiudad] = useState(tiendas[0] || "");
  const [archivo, setArchivo] = useState<File | null>(null);
  const [vista, setVista] = useState<VistaPrevia | null>(null);
  const [resultado, setResultado] = useState<ResultadoImportacion | null>(null);
  const [error, setError] = useState("");
  const [cargando, setCargando] = useState(false);
  const [subiendo, setSubiendo] = useState(false);

  function seleccionarArchivo(evento: ChangeEvent<HTMLInputElement>) {
    const seleccionado = evento.target.files?.[0] || null;
    setError("");
    setVista(null);
    setResultado(null);

    if (!seleccionado) {
      setArchivo(null);
      return;
    }

    if (seleccionado.size > TAMANO_MAXIMO_EXCEL) {
      setError("El archivo supera el máximo de 20 MB.");
      evento.target.value = "";
      setArchivo(null);
      return;
    }

    setArchivo(seleccionado);
  }

  function limpiar() {
    setArchivo(null);
    setVista(null);
    setResultado(null);
    setError("");
    if (entradaArchivo.current) {
      entradaArchivo.current.value = "";
    }
  }

  async function previsualizar() {
    if (!archivo || !ciudad) {
      setError("Elige la tienda y el archivo Excel.");
      return;
    }

    setCargando(true);
    setError("");
    setResultado(null);

    try {
      const formulario = new FormData();
      formulario.append("archivo", archivo);
      formulario.append("ciudad", ciudad);

      const respuesta = await fetch("/api/previsualizar", {
        method: "POST",
        body: formulario,
      });
      const datos = (await respuesta.json()) as VistaPrevia & {
        error?: string;
      };

      if (!respuesta.ok) {
        throw new Error(
          mensajeDeRespuesta(datos, "No se pudo leer el Excel."),
        );
      }

      setVista(datos);
    } catch (fallo) {
      setError(
        fallo instanceof Error ? fallo.message : "No se pudo leer el Excel.",
      );
    } finally {
      setCargando(false);
    }
  }

  async function subir() {
    if (!archivo || !ciudad) {
      setError("Elige la tienda y el archivo Excel.");
      return;
    }

    setSubiendo(true);
    setError("");

    try {
      const formulario = new FormData();
      formulario.append("archivo", archivo);
      formulario.append("ciudad", ciudad);

      const respuesta = await fetch("/api/importar", {
        method: "POST",
        body: formulario,
      });
      const datos = (await respuesta.json()) as ResultadoImportacion & {
        error?: string;
      };

      if (!respuesta.ok) {
        throw new Error(
          mensajeDeRespuesta(datos, "No se pudo importar el Excel."),
        );
      }

      setResultado(datos);
      setVista(null);
    } catch (fallo) {
      setError(
        fallo instanceof Error ? fallo.message : "No se pudo importar el Excel.",
      );
    } finally {
      setSubiendo(false);
    }
  }

  return (
    <section className="panel panel-carga">
      <div className="panel-titulo">
        <div className="panel-titulo-icono">
          <Icono name="cloud-upload-outline" />
        </div>
        <div>
          <h2>Cargar inventario por Excel</h2>
          <p>
            Selecciona la tienda, revisa la vista previa y recién después sube
            el archivo.
          </p>
        </div>
      </div>

      <div className="campo">
        <label htmlFor="tienda">Tienda destino</label>
        <select
          id="tienda"
          value={ciudad}
          onChange={(evento) => {
            setCiudad(evento.target.value);
            setVista(null);
            setResultado(null);
          }}
        >
          {tiendas.map((tienda) => (
            <option key={tienda} value={tienda}>
              {tienda}
            </option>
          ))}
        </select>
      </div>

      <label className={`selector-archivo ${archivo ? "con-archivo" : ""}`}>
        <Icono
          name={archivo ? "document-text-outline" : "cloud-upload-outline"}
        />
        <strong>{archivo ? archivo.name : "Seleccionar archivo Excel"}</strong>
        <span>
          {archivo
            ? `${(archivo.size / 1024 / 1024).toFixed(2)} MB`
            : "Formatos permitidos: XLSX, XLS o CSV. Máximo 20 MB."}
        </span>
        <input
          ref={entradaArchivo}
          type="file"
          accept=".xlsx,.xls,.csv"
          onChange={seleccionarArchivo}
          hidden
        />
      </label>

      <div className="acciones">
        <button
          type="button"
          className="boton boton-primario"
          onClick={previsualizar}
          disabled={!archivo || cargando || subiendo}
        >
          <Icono
            name={cargando ? "sync-outline" : "search-outline"}
            className={cargando ? "girando" : ""}
          />
          {cargando ? "Leyendo Excel..." : "Ver vista previa"}
        </button>

        <button
          type="button"
          className="boton boton-secundario"
          onClick={limpiar}
          disabled={cargando || subiendo}
        >
          <Icono name="trash-outline" />
          Limpiar
        </button>
      </div>

      {error && (
        <div className="alerta alerta-error" role="alert">
          <Icono name="alert-circle-outline" />
          <span>{error}</span>
        </div>
      )}

      {vista && (
        <div className="vista-previa">
          <div className="vista-encabezado">
            <div>
              <h3>Vista previa del Excel</h3>
              <p>
                {vista.archivo} · {vista.ciudad}
              </p>
            </div>
            <span className="grupo-chip">
              <Icono name="document-text-outline" />
              {numero(vista.totalFilas)} filas
            </span>
          </div>

          {vista.duplicado && (
            <div className="alerta alerta-aviso">
              <Icono name="warning-outline" />
              <span>
                Este Excel ya fue subido hoy
                {vista.importacion?.ciudad
                  ? ` para ${vista.importacion.ciudad}`
                  : ""}
                . Revisa antes de confirmar.
              </span>
            </div>
          )}

          <div className="estadisticas">
            <div className="estadistica">
              <span>Productos</span>
              <strong>{numero(vista.productos)}</strong>
            </div>
            <div className="estadistica">
              <span>Stock físico</span>
              <strong>{numero(vista.stockFisico)}</strong>
            </div>
            <div className="estadistica">
              <span>Campos</span>
              <strong>{numero(vista.campos)}</strong>
            </div>
            <div className="estadistica">
              <span>Servicios</span>
              <strong>{numero(vista.servicios)}</strong>
            </div>
            <div className="estadistica">
              <span>Grupos</span>
              <strong>{numero(vista.grupos.length)}</strong>
            </div>
          </div>

          {vista.grupos.length > 0 && (
            <div className="grupos">
              {vista.grupos.map((grupo) => (
                <span className="grupo-chip" key={grupo.categoria}>
                  {grupo.categoria}: <strong>{numero(grupo.productos)}</strong>
                </span>
              ))}
            </div>
          )}

          {vista.muestra.length > 0 && (
            <div className="tabla-envoltura">
              <table className="tabla">
                <thead>
                  <tr>
                    <th>Producto</th>
                    <th>Código</th>
                    <th>Stock</th>
                    <th>Categoría</th>
                  </tr>
                </thead>
                <tbody>
                  {vista.muestra.map((producto, indice) => (
                    <tr key={`${producto.codigo}-${indice}`}>
                      <td>{producto.producto}</td>
                      <td>{producto.codigo}</td>
                      <td>{numero(producto.cantidad)}</td>
                      <td>{producto.categoria}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}

          {vista.errores.length > 0 && (
            <ul className="lista-errores">
              {vista.errores.map((mensaje, indice) => (
                <li key={indice}>{mensajeDeError(mensaje)}</li>
              ))}
            </ul>
          )}

          <div className="acciones acciones-espaciado">
            <button
              type="button"
              className="boton boton-primario"
              onClick={subir}
              disabled={subiendo}
            >
              <Icono
                name={subiendo ? "sync-outline" : "checkmark-circle-outline"}
                className={subiendo ? "girando" : ""}
              />
              {subiendo ? "Subiendo..." : "Subir Excel"}
            </button>
            <button
              type="button"
              className="boton boton-peligro"
              onClick={limpiar}
              disabled={subiendo}
            >
              <Icono name="trash-outline" />
              Limpiar
            </button>
          </div>
        </div>
      )}

      {resultado && (
        <div className="resultado-caja">
          <h3>
            <Icono name="checkmark-circle-outline" />
            Excel importado
          </h3>
          <p>
            {resultado.mensaje} Archivo: {resultado.archivo}. Tienda:{" "}
            {resultado.ciudad}. Creados: {numero(resultado.creados)}.
            Actualizados: {numero(resultado.actualizados)}.
          </p>
          {resultado.errores.length > 0 && (
            <ul className="lista-errores">
              {resultado.errores.map((mensaje, indice) => (
                <li key={indice}>{mensajeDeError(mensaje)}</li>
              ))}
            </ul>
          )}
          {onVerInventario && (
            <div className="resultado-acciones">
              <button
                type="button"
                className="boton boton-secundario"
                onClick={onVerInventario}
              >
                <Icono name="inventory-outline" />
                Ver inventario
              </button>
            </div>
          )}
        </div>
      )}
    </section>
  );
}
