import { reenviarExcel } from "@/biblioteca/reenviar";

export async function POST(request: Request) {
  return reenviarExcel(request, "/api/productos/importar/previsualizar");
}
