import { llamarBackend } from "./servidor";

export async function reenviarExcel(request: Request, rutaBackend: string) {
  const entrada = await request.formData();
  const archivo = entrada.get("archivo");
  const ciudad = String(entrada.get("ciudad") || "").trim();

  if (!archivo || typeof archivo === "string") {
    return Response.json(
      { error: "Falta el archivo Excel." },
      { status: 400 },
    );
  }

  const formulario = new FormData();
  formulario.append("archivo", archivo, archivo.name);
  formulario.append("ciudad", ciudad);

  try {
    const respuesta = await llamarBackend(rutaBackend, {
      method: "POST",
      body: formulario,
    });

    const texto = await respuesta.text();
    return new Response(texto || "{}", {
      status: respuesta.status,
      headers: {
        "Content-Type":
          respuesta.headers.get("content-type") || "application/json",
      },
    });
  } catch {
    return Response.json(
      { error: "No se pudo conectar con el servidor." },
      { status: 502 },
    );
  }
}
