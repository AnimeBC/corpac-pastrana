import { llamarBackend } from "@/biblioteca/servidor";

export async function GET() {
  try {
    const respuesta = await llamarBackend("/api/usuarios");
    const texto = await respuesta.text();

    return new Response(texto || "[]", {
      status: respuesta.status,
      headers: { "Content-Type": "application/json" },
    });
  } catch {
    return Response.json(
      { error: "No se pudo cargar la lista de usuarios." },
      { status: 502 },
    );
  }
}

export async function POST(request: Request) {
  try {
    const cuerpo = await request.json();
    const respuesta = await llamarBackend("/api/usuarios", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(cuerpo),
    });
    const texto = await respuesta.text();

    return new Response(texto || "{}", {
      status: respuesta.status,
      headers: { "Content-Type": "application/json" },
    });
  } catch {
    return Response.json(
      { error: "No se pudo crear el usuario." },
      { status: 502 },
    );
  }
}
