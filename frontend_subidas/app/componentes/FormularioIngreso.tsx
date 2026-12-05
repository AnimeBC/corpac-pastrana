"use client";

import Image from "next/image";
import { useState } from "react";
import type { FormEvent } from "react";
import { useRouter } from "next/navigation";
import Icono from "./Icono";

export default function FormularioIngreso() {
  const router = useRouter();
  const [correo, setCorreo] = useState("");
  const [clave, setClave] = useState("");
  const [verClave, setVerClave] = useState(false);
  const [error, setError] = useState("");
  const [cargando, setCargando] = useState(false);

  async function ingresar(evento: FormEvent<HTMLFormElement>) {
    evento.preventDefault();
    setError("");

    if (!correo.trim() || !clave) {
      setError("Escribe tu correo y contraseña.");
      return;
    }

    setCargando(true);

    try {
      const respuesta = await fetch("/api/iniciar-sesion", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ email: correo.trim(), password: clave }),
      });

      const datos = (await respuesta.json()) as { error?: string };

      if (!respuesta.ok) {
        throw new Error(datos.error || "No se pudo iniciar sesión.");
      }

      router.replace("/");
      router.refresh();
    } catch (fallo) {
      setError(
        fallo instanceof Error ? fallo.message : "No se pudo iniciar sesión.",
      );
    } finally {
      setCargando(false);
    }
  }

  return (
    <main className="pantalla-ingreso">
      <section className="tarjeta-ingreso">
        <div className="logo-ingreso">
          <Image
            src="/logo_pastrana.png"
            alt="Pastrana"
            width={68}
            height={68}
            priority
          />
        </div>

        <h1>Inventario MiBitel PSTR</h1>
        <p className="subtitulo">
          Acceso administrativo para carga de inventario
        </p>

        <form onSubmit={ingresar}>
          <div className="campo">
            <label htmlFor="correo">Correo</label>
            <div className="campo-con-icono">
              <Icono name="mail-outline" />
              <input
                id="correo"
                type="email"
                autoComplete="email"
                placeholder="admin@pastrana.pe"
                value={correo}
                onChange={(evento) => setCorreo(evento.target.value)}
              />
            </div>
          </div>

          <div className="campo">
            <label htmlFor="clave">Contraseña</label>
            <div className="campo-con-icono">
              <Icono name="lock-closed-outline" />
              <input
                id="clave"
                type={verClave ? "text" : "password"}
                autoComplete="current-password"
                placeholder="Tu contraseña"
                value={clave}
                onChange={(evento) => setClave(evento.target.value)}
              />
              <button
                type="button"
                className="boton-ojo"
                aria-label={
                  verClave ? "Ocultar contraseña" : "Mostrar contraseña"
                }
                onClick={() => setVerClave(!verClave)}
              >
                <Icono name={verClave ? "eye-off-outline" : "eye-outline"} />
              </button>
            </div>
          </div>

          {error && (
            <div className="alerta alerta-error" role="alert">
              <Icono name="alert-circle-outline" />
              <span>{error}</span>
            </div>
          )}

          <button
            type="submit"
            className="boton boton-primario boton-ancho"
            disabled={cargando}
          >
            {cargando ? (
              <>
                <Icono name="sync-outline" className="girando" />
                Ingresando...
              </>
            ) : (
              <>
                <Icono name="log-in-outline" />
                Ingresar al panel
              </>
            )}
          </button>
        </form>
      </section>
    </main>
  );
}
