import { llamarBackend } from "@/biblioteca/servidor";

const TIPOS = new Set(["esperado", "encontrado"]);

export async function GET(
  request: Request,
  context: { params: Promise<{ tipo: string }> },
) {
  const { tipo } = await context.params;

  if (!TIPOS.has(tipo)) {
    return Response.json(
      { error: "Reporte no encontrado." },
      { status: 404 },
    );
  }

  const entrada = new URL(request.url);
  const ciudad = entrada.searchParams.get("ciudad")?.trim() || "";
  const consulta = new URLSearchParams();

  if (ciudad) consulta.set("ciudad", ciudad);

  try {
    const respuesta = await llamarBackend(
      `/api/reportes/${tipo}${consulta.toString() ? `?${consulta}` : ""}`,
    );

    if (!respuesta.ok) {
      const datos = (await respuesta.json().catch(() => ({}))) as {
        error?: string;
      };
      return Response.json(
        { error: datos.error || "No se pudo generar el reporte." },
        { status: respuesta.status },
      );
    }

    const archivo = await respuesta.arrayBuffer();

    return new Response(archivo, {
      status: respuesta.status,
      headers: {
        "Content-Type":
          respuesta.headers.get("content-type") ||
          "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
        "Content-Disposition":
          respuesta.headers.get("content-disposition") ||
          `attachment; filename="inventario-${tipo}.xlsx"`,
        "Cache-Control": "no-store",
      },
    });
  } catch {
    return Response.json(
      { error: "No se pudo conectar con el servidor para generar el reporte." },
      { status: 502 },
    );
  }
}
