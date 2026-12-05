import { llamarBackend } from "@/biblioteca/servidor";

export async function GET() {
  try {
    const respuesta = await llamarBackend("/api/productos/importaciones");
    const texto = await respuesta.text();

    return new Response(texto || "[]", {
      status: respuesta.status,
      headers: { "Content-Type": "application/json" },
    });
  } catch {
    return Response.json(
      { error: "No se pudieron cargar las cargas de Excel." },
      { status: 502 },
    );
  }
}
