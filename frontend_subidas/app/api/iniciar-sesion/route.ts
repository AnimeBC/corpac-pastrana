import { cookies } from "next/headers";
import {
  CLAVE_BACKEND,
  COOKIE_SESION,
  URL_BACKEND,
} from "@/biblioteca/servidor";
import type { Usuario } from "@/biblioteca/tipos";

export async function POST(request: Request) {
  try {
    const cuerpo = (await request.json()) as {
      email?: string;
      password?: string;
    };
    const correo = String(cuerpo.email || "").trim().toLowerCase();
    const clave = String(cuerpo.password || "");

    if (!correo || !clave) {
      return Response.json(
        { error: "Escribe tu correo y contraseña." },
        { status: 400 },
      );
    }

    const respuesta = await fetch(`${URL_BACKEND}/api/auth/login`, {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        "x-api-key": CLAVE_BACKEND,
      },
      body: JSON.stringify({ email: correo, password: clave }),
      cache: "no-store",
    });

    const datos = (await respuesta.json().catch(() => ({}))) as {
      token?: string;
      usuario?: Usuario;
      error?: string;
    };

    if (!respuesta.ok) {
      return Response.json(
        { error: datos.error || "Correo o contraseña incorrectos." },
        { status: respuesta.status },
      );
    }

    if (!datos.token || datos.usuario?.rol !== "admin") {
      return Response.json(
        { error: "Solo el administrador puede entrar a este panel." },
        { status: 403 },
      );
    }

    const token = String(datos.token);
    const almacen = await cookies();
    almacen.set(COOKIE_SESION, token, {
      httpOnly: true,
      sameSite: "lax",
      secure: process.env.COOKIE_SECURE === "true",
      path: "/",
      maxAge: 60 * 60 * 24 * 30,
    });

    return Response.json({ ok: true });
  } catch (fallo) {
    console.error("Error al conectar con el backend:", fallo);
    return Response.json(
      { error: "No se pudo conectar con el servidor." },
      { status: 502 },
    );
  }
}
