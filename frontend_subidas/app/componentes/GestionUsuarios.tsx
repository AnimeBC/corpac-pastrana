"use client";

import { useEffect, useMemo, useState } from "react";
import type { FormEvent } from "react";
import type { UsuarioAdmin } from "@/biblioteca/tipos";
import Icono from "./Icono";

const ROLES = [
  { valor: "tienda", titulo: "Tienda", detalle: "Solo su inventario" },
  { valor: "admin", titulo: "Administrador", detalle: "Todas las tiendas" },
];

export default function GestionUsuarios({
  tiendas,
  usuarioActualId,
}: {
  tiendas: readonly string[];
  usuarioActualId: string;
}) {
  const [usuarios, setUsuarios] = useState<UsuarioAdmin[]>([]);
  const [cargando, setCargando] = useState(true);
  const [error, setError] = useState("");
  const [mensaje, setMensaje] = useState("");
  const [busqueda, setBusqueda] = useState("");
  const [recarga, setRecarga] = useState(0);
  const [modo, setModo] = useState<"crear" | "editar" | null>(null);
  const [editando, setEditando] = useState<UsuarioAdmin | null>(null);
  const [guardando, setGuardando] = useState(false);
  const [form, setForm] = useState({
    email: "",
    nombre: "",
    password: "",
    rol: "tienda",
    ciudad: tiendas[0] || "",
    activo: true,
  });

  useEffect(() => {
    let activo = true;

    async function cargar() {
      setCargando(true);
      setError("");

      try {
        const respuesta = await fetch("/api/usuarios", { cache: "no-store" });
        const datos = (await respuesta.json()) as UsuarioAdmin[] | { error?: string };

        if (!respuesta.ok) {
          throw new Error(
            !Array.isArray(datos) && datos.error
              ? datos.error
              : "No se pudieron cargar los usuarios.",
          );
        }

        if (activo) setUsuarios(Array.isArray(datos) ? datos : []);
      } catch (fallo) {
        if (!activo) return;
        setUsuarios([]);
        setError(
          fallo instanceof Error
            ? fallo.message
            : "No se pudieron cargar los usuarios.",
        );
      } finally {
        if (activo) setCargando(false);
      }
    }

    cargar();
    return () => {
      activo = false;
    };
  }, [recarga]);

  const filtrados = useMemo(() => {
    const termino = busqueda.trim().toLowerCase();
    if (!termino) return usuarios;

    return usuarios.filter((usuario) =>
      [usuario.nombre, usuario.email, usuario.ciudad, usuario.rol]
        .filter(Boolean)
        .some((valor) => String(valor).toLowerCase().includes(termino)),
    );
  }, [usuarios, busqueda]);

  const totalAdmin = usuarios.filter((usuario) => usuario.rol === "admin").length;
  const totalTienda = usuarios.filter((usuario) => usuario.rol === "tienda").length;

  function abrirNuevo() {
    setEditando(null);
    setModo("crear");
    setError("");
    setMensaje("");
    setForm({
      email: "",
      nombre: "",
      password: "",
      rol: "tienda",
      ciudad: tiendas[0] || "",
      activo: true,
    });
  }

  function abrirEditar(usuario: UsuarioAdmin) {
    setEditando(usuario);
    setModo("editar");
    setError("");
    setMensaje("");
    setForm({
      email: usuario.email,
      nombre: usuario.nombre || "",
      password: "",
      rol: usuario.rol || "tienda",
      ciudad: usuario.ciudad || tiendas[0] || "",
      activo: Boolean(usuario.activo),
    });
  }

  function cerrar() {
    if (guardando) return;
    setModo(null);
    setEditando(null);
  }

  async function guardar(evento: FormEvent<HTMLFormElement>) {
    evento.preventDefault();
    setError("");

    if (modo === "crear" && !form.email.trim()) {
      setError("Escribe el correo del usuario.");
      return;
    }
    if (modo === "crear" && form.password.length < 6) {
      setError("La contraseña debe tener al menos 6 caracteres.");
      return;
    }
    if (modo === "editar" && form.password && form.password.length < 6) {
      setError("La nueva contraseña debe tener al menos 6 caracteres.");
      return;
    }
    if (form.rol === "tienda" && !form.ciudad) {
      setError("Elige la tienda del usuario.");
      return;
    }

    setGuardando(true);

    try {
      const esEdicion = modo === "editar" && editando;
      const respuesta = await fetch(
        esEdicion ? "/api/usuarios/actualizar" : "/api/usuarios",
        {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify(
            esEdicion
              ? {
                  id: editando.id,
                  nombre: form.nombre.trim() || editando.email,
                  rol: form.rol,
                  ciudad: form.rol === "admin" ? "" : form.ciudad,
                  activo:
                    editando.id === usuarioActualId ? true : form.activo,
                  password: form.password,
                }
              : {
                  email: form.email.trim().toLowerCase(),
                  nombre: form.nombre.trim() || form.email.trim().toLowerCase(),
                  password: form.password,
                  rol: form.rol,
                  ciudad: form.rol === "admin" ? "" : form.ciudad,
                },
          ),
        },
      );
      const datos = (await respuesta.json()) as UsuarioAdmin & {
        error?: string;
      };

      if (!respuesta.ok) {
        throw new Error(datos.error || "No se pudo guardar el usuario.");
      }

      setMensaje(esEdicion ? "Usuario actualizado." : "Usuario creado.");
      setModo(null);
      setEditando(null);
      setRecarga((valor) => valor + 1);
    } catch (fallo) {
      setError(
        fallo instanceof Error
          ? fallo.message
          : "No se pudo guardar el usuario.",
      );
    } finally {
      setGuardando(false);
    }
  }

  async function alternarActivo(usuario: UsuarioAdmin) {
    if (usuario.id === usuarioActualId) return;
    if (
      usuario.activo &&
      !window.confirm(`¿Desactivar a ${usuario.nombre || usuario.email}?`)
    ) {
      return;
    }

    setError("");
    setMensaje("");

    try {
      const respuesta = await fetch("/api/usuarios/actualizar", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          id: usuario.id,
          nombre: usuario.nombre,
          rol: usuario.rol,
          ciudad: usuario.ciudad || "",
          activo: !usuario.activo,
          password: "",
        }),
      });
      const datos = (await respuesta.json()) as { error?: string };

      if (!respuesta.ok) {
        throw new Error(datos.error || "No se pudo cambiar el estado.");
      }

      setMensaje(
        usuario.activo ? "Usuario desactivado." : "Usuario activado.",
      );
      setRecarga((valor) => valor + 1);
    } catch (fallo) {
      setError(
        fallo instanceof Error
          ? fallo.message
          : "No se pudo cambiar el estado.",
      );
    }
  }

  return (
    <section className="panel panel-inventario">
      <div className="vista-cabecera">
        <div>
          <h2>Usuarios</h2>
          <p>
            {usuarios.length} usuarios · {totalAdmin} admin · {totalTienda} tienda
          </p>
        </div>
        <div className="resumen-acciones">
          <button
            type="button"
            className="boton-icono boton-icono-mini"
            onClick={() => setRecarga((valor) => valor + 1)}
            disabled={cargando}
            title="Actualizar usuarios"
            aria-label="Actualizar usuarios"
          >
            <Icono name="refresh-outline" className={cargando ? "girando" : ""} />
          </button>
          <button type="button" className="boton boton-primario boton-compacto" onClick={abrirNuevo}>
            <Icono name="person-add-outline" />
            Nuevo usuario
          </button>
        </div>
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

      <div className="buscador buscador-usuarios">
        <Icono name="search-outline" />
        <input
          type="search"
          value={busqueda}
          onChange={(evento) => setBusqueda(evento.target.value)}
          placeholder="Buscar nombre, correo o tienda..."
          aria-label="Buscar usuario"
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

      {cargando ? (
        <div className="usuarios-grid" aria-hidden="true">
          {Array.from({ length: 4 }).map((_, indice) => (
            <div className="usuario-esqueleto" key={indice} />
          ))}
        </div>
      ) : filtrados.length === 0 ? (
        <div className="sin-productos">
          <Icono name="people-outline" />
          <strong>No hay usuarios con esa búsqueda.</strong>
        </div>
      ) : (
        <div className="usuarios-grid">
          {filtrados.map((usuario) => {
            const propio = usuario.id === usuarioActualId;
            const iniciales = (usuario.nombre || usuario.email)
              .split(/\s+/)
              .slice(0, 2)
              .map((parte) => parte[0]?.toUpperCase())
              .join("");

            return (
              <article className="usuario-card" key={usuario.id}>
                <div className="usuario-avatar">{iniciales || "U"}</div>
                <div className="usuario-datos">
                  <div className="usuario-linea">
                    <strong>{usuario.nombre || usuario.email}</strong>
                    {propio && <span className="usuario-tu">Tú</span>}
                    <span
                      className={`usuario-estado ${
                        usuario.activo ? "activo" : "inactivo"
                      }`}
                    >
                      {usuario.activo ? "Activo" : "Inactivo"}
                    </span>
                  </div>
                  <span className="usuario-email">{usuario.email}</span>
                  <div className="usuario-etiquetas">
                    <span className={`usuario-rol ${usuario.rol}`}>
                      {usuario.rol === "admin" ? "Administrador" : "Tienda"}
                    </span>
                    <span>{usuario.ciudad || "Todas las tiendas"}</span>
                  </div>
                </div>
                <div className="usuario-acciones">
                  <button
                    type="button"
                    className="boton-mini"
                    onClick={() => abrirEditar(usuario)}
                  >
                    <Icono name="create-outline" />
                    Editar
                  </button>
                  <button
                    type="button"
                    className={`boton-mini ${
                      usuario.activo ? "boton-mini-peligro" : ""
                    }`}
                    onClick={() => alternarActivo(usuario)}
                    disabled={propio}
                    title={
                      propio
                        ? "No puedes desactivar tu propio usuario"
                        : usuario.activo
                          ? "Desactivar usuario"
                          : "Activar usuario"
                    }
                  >
                    <Icono name="power-outline" />
                    {usuario.activo ? "Desactivar" : "Activar"}
                  </button>
                </div>
              </article>
            );
          })}
        </div>
      )}

      {modo && (
        <div className="modal-fondo" role="presentation">
          <section
            className="modal-panel"
            role="dialog"
            aria-modal="true"
            aria-labelledby="titulo-usuario"
          >
            <header className="modal-cabecera">
              <div>
                <h2 id="titulo-usuario">
                  {modo === "crear" ? "Nuevo usuario" : "Editar usuario"}
                </h2>
                <p>
                  {modo === "crear"
                    ? "Crea una cuenta de tienda o administrador."
                    : editando?.email}
                </p>
              </div>
              <button
                type="button"
                className="boton-icono boton-icono-mini"
                onClick={cerrar}
                aria-label="Cerrar"
              >
                <Icono name="close-outline" />
              </button>
            </header>

            <form onSubmit={guardar} className="formulario-usuario">
              <div className="form-grid">
                <label className="campo-form ancho-2">
                  <span>Correo</span>
                  <input
                    type="email"
                    value={form.email}
                    onChange={(e) =>
                      setForm((actual) => ({ ...actual, email: e.target.value }))
                    }
                    disabled={modo === "editar"}
                    required={modo === "crear"}
                  />
                </label>

                <label className="campo-form">
                  <span>Nombre</span>
                  <input
                    value={form.nombre}
                    onChange={(e) =>
                      setForm((actual) => ({ ...actual, nombre: e.target.value }))
                    }
                    placeholder="Nombre del usuario"
                  />
                </label>

                <label className="campo-form">
                  <span>
                    {modo === "crear" ? "Contraseña" : "Nueva contraseña"}
                  </span>
                  <input
                    type="password"
                    value={form.password}
                    onChange={(e) =>
                      setForm((actual) => ({
                        ...actual,
                        password: e.target.value,
                      }))
                    }
                    placeholder={
                      modo === "crear" ? "Mínimo 6 caracteres" : "Dejar vacío"
                    }
                    required={modo === "crear"}
                  />
                </label>

                <label className="campo-form">
                  <span>Rol</span>
                  <select
                    value={form.rol}
                    onChange={(e) =>
                      setForm((actual) => ({ ...actual, rol: e.target.value }))
                    }
                    disabled={editando?.id === usuarioActualId}
                  >
                    {ROLES.map((rol) => (
                      <option key={rol.valor} value={rol.valor}>
                        {rol.titulo} — {rol.detalle}
                      </option>
                    ))}
                  </select>
                </label>

                {form.rol === "tienda" && (
                  <label className="campo-form">
                    <span>Tienda</span>
                    <select
                      value={form.ciudad}
                      onChange={(e) =>
                        setForm((actual) => ({
                          ...actual,
                          ciudad: e.target.value,
                        }))
                      }
                    >
                      {tiendas.map((tienda) => (
                        <option key={tienda} value={tienda}>
                          {tienda}
                        </option>
                      ))}
                    </select>
                  </label>
                )}

                {modo === "editar" && (
                  <label className="campo-form casilla">
                    <input
                      type="checkbox"
                      checked={form.activo}
                      onChange={(e) =>
                        setForm((actual) => ({
                          ...actual,
                          activo: e.target.checked,
                        }))
                      }
                      disabled={editando?.id === usuarioActualId}
                    />
                    <span>Usuario activo</span>
                  </label>
                )}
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
                  onClick={cerrar}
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
                  {guardando ? "Guardando..." : "Guardar usuario"}
                </button>
              </footer>
            </form>
          </section>
        </div>
      )}
    </section>
  );
}
