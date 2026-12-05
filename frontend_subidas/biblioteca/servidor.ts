import { cookies } from "next/headers";
import type { Usuario } from "./tipos";

export const URL_BACKEND = (
  process.env.BACKEND_URL ||
  "http://127.0.0.1:17321"
).replace(/\/$/, "");

export const CLAVE_BACKEND =
  process.env.BACKEND_API_KEY || "PASTRANA-2026";

export const COOKIE_SESION = "pastrana_token";

export async function obtenerToken() {
  const almacen = await cookies();
  return almacen.get(COOKIE_SESION)?.value || "";
}

export async function llamarBackend(
  ruta: string,
  opciones: RequestInit = {},
) {
  const token = await obtenerToken();
  const cabeceras = new Headers(opciones.headers);

  cabeceras.set("x-api-key", CLAVE_BACKEND);
  if (token) {
    cabeceras.set("Authorization", `Bearer ${token}`);
  }

  return fetch(`${URL_BACKEND}${ruta}`, {
    ...opciones,
    headers: cabeceras,
    cache: "no-store",
  });
}

export async function obtenerUsuarioActual(): Promise<Usuario | null> {
  try {
    const respuesta = await llamarBackend("/api/auth/me");
    if (!respuesta.ok) return null;

    const datos = (await respuesta.json()) as { usuario?: Usuario };
    return datos.usuario || null;
  } catch {
    return null;
  }
}
