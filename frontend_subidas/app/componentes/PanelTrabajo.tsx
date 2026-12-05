"use client";

import { usePathname, useRouter, useSearchParams } from "next/navigation";
import CargadorExcel from "./CargadorExcel";
import GestionUsuarios from "./GestionUsuarios";
import Icono from "./Icono";
import ListaProductos from "./ListaProductos";

type Vista = "inventario" | "cargar" | "usuarios";

export default function PanelTrabajo({
  tiendas,
  usuarioActualId,
}: {
  tiendas: readonly string[];
  usuarioActualId: string;
}) {
  const searchParams = useSearchParams();
  const router = useRouter();
  const pathname = usePathname();
  const vistaParam = searchParams.get("vista");
  const vista: Vista =
    vistaParam === "cargar"
      ? "cargar"
      : vistaParam === "usuarios"
        ? "usuarios"
        : "inventario";

  function cambiarVista(nueva: Vista) {
    const nuevos = new URLSearchParams(searchParams.toString());

    if (nueva === "inventario") nuevos.delete("vista");
    else nuevos.set("vista", nueva);

    const consulta = nuevos.toString();
    router.push(consulta ? `${pathname}?${consulta}` : pathname, {
      scroll: false,
    });
  }

  return (
    <section className="zona-trabajo">
      <div className="pestanas" role="tablist" aria-label="Panel de inventario">
        <button
          type="button"
          role="tab"
          aria-selected={vista === "inventario"}
          className={`pestana ${vista === "inventario" ? "activa" : ""}`}
          onClick={() => cambiarVista("inventario")}
        >
          <Icono name="inventory-outline" />
          Inventario
        </button>
        <button
          type="button"
          role="tab"
          aria-selected={vista === "cargar"}
          className={`pestana ${vista === "cargar" ? "activa" : ""}`}
          onClick={() => cambiarVista("cargar")}
        >
          <Icono name="cloud-upload-outline" />
          Cargar Excel
        </button>
        <button
          type="button"
          role="tab"
          aria-selected={vista === "usuarios"}
          className={`pestana ${vista === "usuarios" ? "activa" : ""}`}
          onClick={() => cambiarVista("usuarios")}
        >
          <Icono name="people-outline" />
          Usuarios
        </button>
      </div>

      {vista === "inventario" ? (
        <ListaProductos
          tiendas={tiendas}
          onCargar={() => cambiarVista("cargar")}
        />
      ) : vista === "cargar" ? (
        <CargadorExcel
          tiendas={tiendas}
          onVerInventario={() => cambiarVista("inventario")}
        />
      ) : (
        <GestionUsuarios
          tiendas={tiendas}
          usuarioActualId={usuarioActualId}
        />
      )}
    </section>
  );
}
