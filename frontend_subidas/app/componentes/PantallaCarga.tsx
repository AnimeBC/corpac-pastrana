import Image from "next/image";
import Icono from "./Icono";

export default function PantallaCarga() {
  return (
    <main className="pantalla-carga">
      <div className="carga-centro">
        <div className="carga-logo">
          <Image
            src="/logo_pastrana.png"
            alt="Pastrana"
            width={62}
            height={62}
            priority
          />
        </div>
        <p className="carga-titulo">Inventario MiBitel PSTR</p>
        <p className="carga-texto">Verificando tu sesión...</p>
        <div className="carga-barra">
          <span />
        </div>
        <Icono name="sync-outline" className="carga-icono girando" />
      </div>
    </main>
  );
}
