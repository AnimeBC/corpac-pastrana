import Image from "next/image";
import { TIENDAS } from "@/biblioteca/constantes";
import type { Usuario } from "@/biblioteca/tipos";
import BotonSalir from "./BotonSalir";
import PanelTrabajo from "./PanelTrabajo";

export default function PanelAdministrativo({
  usuario,
}: {
  usuario: Usuario;
}) {
  return (
    <>
      <header className="cabecera">
        <div className="marca">
          <div className="marca-logo">
            <Image
              src="/logo_pastrana.png"
              alt="Pastrana"
              width={38}
              height={38}
              priority
            />
          </div>
          <div className="marca-texto">
            <strong>Inventario MiBitel PSTR</strong>
          </div>
        </div>

        <div className="sesion">
          <div className="sesion-datos">
            <strong>{usuario.nombre || "Administrador"}</strong>
            <span>{usuario.email}</span>
          </div>
          <BotonSalir />
        </div>
      </header>

      <main className="contenedor">
        <PanelTrabajo tiendas={TIENDAS} usuarioActualId={usuario.id} />
      </main>
    </>
  );
}
