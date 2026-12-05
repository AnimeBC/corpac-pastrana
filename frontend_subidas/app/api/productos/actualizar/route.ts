import { llamarBackend } from "@/biblioteca/servidor";

export async function POST(request: Request) {
  try {
    const cuerpo = (await request.json()) as { id?: string };
    const id = String(cuerpo.id || "").trim();

    if (!id) {
      return Response.json(
        { error: "Falta el producto a actualizar." },
        { status: 400 },
      );
    }

    const { id: _id, ...datos } = cuerpo;
    const respuesta = await llamarBackend(
      `/api/productos/${encodeURIComponent(id)}`,
      {
        method: "PUT",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(datos),
      },
    );
    const texto = await respuesta.text();

    return new Response(texto || "{}", {
      status: respuesta.status,
      headers: { "Content-Type": "application/json" },
    });
  } catch {
    return Response.json(
      { error: "No se pudo actualizar el producto." },
      { status: 502 },
    );
  }
}
