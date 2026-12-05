import { llamarBackend } from "@/biblioteca/servidor";

const PARAMETROS = [
  "categoria",
  "buscar",
  "ciudad",
  "stock",
  "orden",
  "limite",
  "offset",
];

export async function GET(request: Request) {
  const entrada = new URL(request.url);
  const salida = new URLSearchParams();

  for (const nombre of PARAMETROS) {
    const valor = entrada.searchParams.get(nombre);
    if (valor !== null && valor.trim() !== "") {
      salida.set(nombre, valor.trim());
    }
  }

  if (!salida.has("limite")) {
    salida.set("limite", "30");
  }

  try {
    const consulta = salida.toString();
    const respuesta = await llamarBackend(
      `/api/productos${consulta ? `?${consulta}` : ""}`,
    );
    const texto = await respuesta.text();

    return new Response(texto || "[]", {
      status: respuesta.status,
      headers: {
        "Content-Type":
          respuesta.headers.get("content-type") || "application/json",
        "Cache-Control": "no-store",
      },
    });
  } catch {
    return Response.json(
      { error: "No se pudo cargar la lista de productos." },
      { status: 502 },
    );
  }
}
