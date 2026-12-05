import { cookies } from "next/headers";
import {
  COOKIE_SESION,
  llamarBackend,
} from "@/biblioteca/servidor";

export async function POST() {
  try {
    await llamarBackend("/api/auth/salir", { method: "POST" });
  } catch {
    // La sesión local se cierra igual.
  }

  const almacen = await cookies();
  almacen.delete(COOKIE_SESION);

  return Response.json({ ok: true });
}
