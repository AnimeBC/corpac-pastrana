import { llamarBackend } from "@/biblioteca/servidor";

export async function POST(request: Request) {
  let cuerpo: { ids?: unknown };

  try {
    cuerpo = (await request.json()) as { ids?: unknown };
  } catch {
    return Response.json(
      { error: "Solicitud inválida." },
      { status: 400 },
    );
  }

  const ids = Array.isArray(cuerpo.ids)
    ? cuerpo.ids.map((id) => String(id)).filter(Boolean)
    : [];

  if (ids.length === 0) {
    return Response.json(
      { error: "No indicaste los productos a eliminar." },
      { status: 400 },
    );
  }

  let eliminados = 0;
  const idsEliminados: string[] = [];
  const errores: string[] = [];

  for (const id of ids) {
    try {
      const respuesta = await llamarBackend(
        `/api/productos/${encodeURIComponent(id)}`,
        { method: "DELETE" },
      );

      if (respuesta.ok) {
        eliminados += 1;
        idsEliminados.push(id);
        continue;
      }

      const datos = (await respuesta.json().catch(() => ({}))) as {
        error?: string;
      };
      errores.push(datos.error || `No se pudo eliminar el producto ${id}.`);
    } catch {
      errores.push(`No se pudo eliminar el producto ${id}.`);
    }
  }

  return Response.json(
    {
      eliminados,
      ids: idsEliminados,
      errores,
      mensaje:
        errores.length > 0
          ? "Se eliminaron algunos productos, pero hubo errores."
          : "Productos eliminados.",
    },
    { status: errores.length > 0 ? 207 : 200 },
  );
}
