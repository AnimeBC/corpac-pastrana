"use client";

import { useState } from "react";
import { useRouter } from "next/navigation";
import Icono from "./Icono";

export default function BotonSalir() {
  const router = useRouter();
  const [saliendo, setSaliendo] = useState(false);

  async function salir() {
    setSaliendo(true);
    try {
      await fetch("/api/cerrar-sesion", { method: "POST" });
    } finally {
      router.replace("/login");
      router.refresh();
    }
  }

  return (
    <button
      type="button"
      className="boton-salir"
      onClick={salir}
      disabled={saliendo}
      title="Cerrar sesión"
    >
      <Icono name="log-out-outline" />
      {saliendo ? "Saliendo..." : "Salir"}
    </button>
  );
}
