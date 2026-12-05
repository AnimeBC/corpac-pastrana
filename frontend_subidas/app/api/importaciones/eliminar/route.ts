import { llamarBackend } from "@/biblioteca/servidor";

export async function POST(request: Request) {
  try {
    const cuerpo = (await request.json()) as { id?: string };
    const id = String(cuerpo.id || "").trim();

    if (!id) {
      return Response.json(
        { error: "Falta la carga a eliminar." },
        { status: 400 },
      );
    }

    const respuesta = await llamarBackend(
      `/api/productos/importaciones/${encodeURIComponent(id)}`,
      { method: "DELETE" },
    );
    const texto = await respuesta.text();

    return new Response(texto || "{}", {
      status: respuesta.status,
      headers: { "Content-Type": "application/json" },
    });
  } catch {
    return Response.json(
      { error: "No se pudo eliminar la carga de Excel." },
      { status: 502 },
    );
  }
}
