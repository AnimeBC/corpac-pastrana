"use client";

import { useState } from "react";
import type { FormEvent } from "react";
import type { Producto } from "@/biblioteca/tipos";
import Icono from "./Icono";

const CATEGORIAS = ["Celulares", "Accesorios", "Bienes", "Otros"];

export default function EditorProducto({
  producto,
  tiendas,
  onClose,
  onSaved,
}: {
  producto: Producto;
  tiendas: readonly string[];
  onClose: () => void;
  onSaved: (producto: Producto) => void;
}) {
  const [form, setForm] = useState({
    producto: producto.producto,
    codigo: producto.codigo,
    cantidad: String(producto.cantidad ?? 0),
    estado: producto.estado || "",
    categoria: producto.categoria || "Otros",
    tipo: producto.tipo || "producto",
    categoriaExcel: producto.categoriaExcel || "",
    marca: producto.marca || "",
    precioCompra: producto.precioCompra || "",
    precioVenta: producto.precioVenta || "",
    stockMinimo: producto.stockMinimo || "",
    detalle: producto.detalle || "",
    almacen: producto.almacen || "",
    ciudad: producto.ciudad || "",
  });
  const [error, setError] = useState("");
  const [guardando, setGuardando] = useState(false);

  function cambiar(campo: keyof typeof form, valor: string) {
    setForm((actual) => ({ ...actual, [campo]: valor }));
  }

  async function guardar(evento: FormEvent<HTMLFormElement>) {
    evento.preventDefault();
    setError("");

    if (!form.producto.trim() || !form.codigo.trim()) {
      setError("El nombre y el código/IMEI son obligatorios.");
      return;
    }

    const cantidad = Number(form.cantidad);
    if (!Number.isFinite(cantidad) || cantidad < 0) {
      setError("La cantidad debe ser un número igual o mayor a cero.");
      return;
    }

    setGuardando(true);

    try {
      const respuesta = await fetch("/api/productos/actualizar", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          id: producto.id,
          producto: form.producto.trim(),
          codigo: form.codigo.trim(),
          cantidad: Math.trunc(cantidad),
          estado: form.estado.trim(),
          categoria: form.categoria,
          tipo: form.tipo,
          categoriaExcel: form.categoriaExcel.trim(),
          marca: form.marca.trim(),
          precioCompra: form.precioCompra.trim(),
          precioVenta: form.precioVenta.trim(),
          stockMinimo: form.stockMinimo.trim(),
          detalle: form.detalle.trim(),
          almacen: form.almacen.trim(),
          ciudad: form.ciudad,
          atributos: producto.atributos || {},
        }),
      });
      const datos = (await respuesta.json()) as Producto & { error?: string };

      if (!respuesta.ok) {
        throw new Error(datos.error || "No se pudo actualizar el producto.");
      }

      onSaved(datos);
    } catch (fallo) {
      setError(
        fallo instanceof Error
          ? fallo.message
          : "No se pudo actualizar el producto.",
      );
    } finally {
      setGuardando(false);
    }
  }

  return (
    <div className="modal-fondo" role="presentation">
      <section
        className="modal-panel modal-producto"
        role="dialog"
        aria-modal="true"
        aria-labelledby="titulo-editar-producto"
      >
        <header className="modal-cabecera">
          <div>
            <h2 id="titulo-editar-producto">Editar producto</h2>
            <p>{producto.producto}</p>
          </div>
          <button
            type="button"
            className="boton-icono boton-icono-mini"
            onClick={onClose}
            aria-label="Cerrar"
          >
            <Icono name="close-outline" />
          </button>
        </header>

        <form onSubmit={guardar} className="formulario-producto">
          <div className="form-grid">
            <label className="campo-form ancho-2">
              <span>Producto</span>
              <input
                value={form.producto}
                onChange={(e) => cambiar("producto", e.target.value)}
                required
              />
            </label>

            <label className="campo-form ancho-2">
              <span>Código / IMEI</span>
              <input
                value={form.codigo}
                onChange={(e) => cambiar("codigo", e.target.value)}
                required
              />
            </label>

            <label className="campo-form">
              <span>Cantidad / stock</span>
              <input
                type="number"
                min="0"
                step="1"
                value={form.cantidad}
                onChange={(e) => cambiar("cantidad", e.target.value)}
              />
            </label>

            <label className="campo-form">
              <span>Tipo</span>
              <select
                value={form.tipo}
                onChange={(e) => cambiar("tipo", e.target.value)}
              >
                <option value="producto">Producto</option>
                <option value="servicio">Servicio</option>
              </select>
            </label>

            <label className="campo-form">
              <span>Categoría</span>
              <select
                value={form.categoria}
                onChange={(e) => cambiar("categoria", e.target.value)}
              >
                {CATEGORIAS.map((categoria) => (
                  <option key={categoria} value={categoria}>
                    {categoria}
                  </option>
                ))}
              </select>
            </label>

            <label className="campo-form">
              <span>Subgrupo del Excel</span>
              <input
                value={form.categoriaExcel}
                onChange={(e) => cambiar("categoriaExcel", e.target.value)}
                placeholder="ACCESORIOS, VIDRIO..."
              />
            </label>

            <label className="campo-form">
              <span>Marca</span>
              <input
                value={form.marca}
                onChange={(e) => cambiar("marca", e.target.value)}
              />
            </label>

            <label className="campo-form">
              <span>Estado</span>
              <input
                value={form.estado}
                onChange={(e) => cambiar("estado", e.target.value)}
                placeholder="Nuevo, usado..."
              />
            </label>

            <label className="campo-form">
              <span>Tienda</span>
              <select
                value={form.ciudad}
                onChange={(e) => cambiar("ciudad", e.target.value)}
              >
                <option value="">Sin tienda</option>
                {tiendas.map((tienda) => (
                  <option key={tienda} value={tienda}>
                    {tienda}
                  </option>
                ))}
              </select>
            </label>

            <label className="campo-form">
              <span>Almacén</span>
              <input
                value={form.almacen}
                onChange={(e) => cambiar("almacen", e.target.value)}
              />
            </label>

            <label className="campo-form">
              <span>Precio compra</span>
              <input
                value={form.precioCompra}
                onChange={(e) => cambiar("precioCompra", e.target.value)}
                placeholder="S/ 0.00"
              />
            </label>

            <label className="campo-form">
              <span>Precio venta</span>
              <input
                value={form.precioVenta}
                onChange={(e) => cambiar("precioVenta", e.target.value)}
                placeholder="S/ 0.00"
              />
            </label>

            <label className="campo-form">
              <span>Stock mínimo</span>
              <input
                value={form.stockMinimo}
                onChange={(e) => cambiar("stockMinimo", e.target.value)}
              />
            </label>

            <label className="campo-form ancho-2">
              <span>Detalle</span>
              <textarea
                rows={3}
                value={form.detalle}
                onChange={(e) => cambiar("detalle", e.target.value)}
              />
            </label>
          </div>

          {error && (
            <div className="alerta alerta-error" role="alert">
              <Icono name="alert-circle-outline" />
              <span>{error}</span>
            </div>
          )}

          <footer className="modal-acciones">
            <button
              type="button"
              className="boton boton-secundario"
              onClick={onClose}
              disabled={guardando}
            >
              Cancelar
            </button>
            <button
              type="submit"
              className="boton boton-primario"
              disabled={guardando}
            >
              <Icono
                name={guardando ? "sync-outline" : "checkmark-circle-outline"}
                className={guardando ? "girando" : ""}
              />
              {guardando ? "Guardando..." : "Guardar cambios"}
            </button>
          </footer>
        </form>
      </section>
    </div>
  );
}
