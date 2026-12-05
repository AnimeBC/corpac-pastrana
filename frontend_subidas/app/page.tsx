import { Suspense } from "react";
import { redirect } from "next/navigation";
import { obtenerUsuarioActual } from "@/biblioteca/servidor";
import PanelAdministrativo from "./componentes/PanelAdministrativo";
import PantallaCarga from "./componentes/PantallaCarga";

export default function Inicio() {
  return (
    <Suspense fallback={<PantallaCarga />}>
      <Contenido />
    </Suspense>
  );
}

async function Contenido() {
  const usuario = await obtenerUsuarioActual();

  if (!usuario) {
    redirect("/login");
  }

  if (usuario.rol !== "admin") {
    redirect("/login");
  }

  return <PanelAdministrativo usuario={usuario} />;
}
