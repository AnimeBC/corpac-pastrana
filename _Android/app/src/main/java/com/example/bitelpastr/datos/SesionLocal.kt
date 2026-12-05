package com.example.bitelpastr.datos

import android.content.Context

data class SesionGuardada(
    val token: String,
    val usuario: UsuarioSesion,
)

object SesionLocal {
    private const val ARCHIVO = "pastrana_sesion"

    fun guardar(
        contexto: Context,
        sesion: SesionGuardada,
        recordarme: Boolean,
        contrasena: String = "",
    ) {
        val editor = contexto.getSharedPreferences(ARCHIVO, Context.MODE_PRIVATE)
            .edit()
            .putString("email", sesion.usuario.email)
            .putBoolean("recordarme", recordarme)
            // La sesión se mantiene abierta aunque no se marque "Recordarme".
            .putString("token", sesion.token)
            .putString("id", sesion.usuario.id)
            .putString("nombre", sesion.usuario.nombre)
            .putString("rol", sesion.usuario.rol)
            .putString("ciudad", sesion.usuario.ciudad)
            .putBoolean("activo", sesion.usuario.activo)

        if (recordarme && contrasena.isNotBlank()) {
            // Solo se guarda la contraseña si el usuario pidió recordarla.
            editor.putString("contrasena", contrasena)
        } else if (!recordarme) {
            editor.remove("contrasena")
        }

        editor.apply()
    }

    // Renueva solo los datos de la sesión sin tocar las credenciales recordadas.
    fun actualizarSesion(contexto: Context, sesion: SesionGuardada) {
        contexto.getSharedPreferences(ARCHIVO, Context.MODE_PRIVATE)
            .edit()
            .putString("email", sesion.usuario.email)
            .putString("token", sesion.token)
            .putString("id", sesion.usuario.id)
            .putString("nombre", sesion.usuario.nombre)
            .putString("rol", sesion.usuario.rol)
            .putString("ciudad", sesion.usuario.ciudad)
            .putBoolean("activo", sesion.usuario.activo)
            .apply()
    }

    fun leer(contexto: Context): SesionGuardada? {
        val datos = contexto.getSharedPreferences(ARCHIVO, Context.MODE_PRIVATE)
        val token = datos.getString("token", null)?.takeIf { it.isNotBlank() } ?: return null
        val id = datos.getString("id", null)?.takeIf { it.isNotBlank() } ?: return null

        return SesionGuardada(
            token = token,
            usuario = UsuarioSesion(
                id = id,
                email = datos.getString("email", "").orEmpty(),
                nombre = datos.getString("nombre", "").orEmpty(),
                rol = datos.getString("rol", "tienda").orEmpty(),
                ciudad = datos.getString("ciudad", null),
                activo = datos.getBoolean("activo", true),
            ),
        )
    }

    fun emailGuardado(contexto: Context): String {
        return contexto.getSharedPreferences(ARCHIVO, Context.MODE_PRIVATE)
            .getString("email", "")
            .orEmpty()
    }

    fun contrasenaGuardada(contexto: Context): String {
        return contexto.getSharedPreferences(ARCHIVO, Context.MODE_PRIVATE)
            .getString("contrasena", "")
            .orEmpty()
    }

    fun recordarmeGuardado(contexto: Context): Boolean {
        return contexto.getSharedPreferences(ARCHIVO, Context.MODE_PRIVATE)
            .getBoolean("recordarme", false)
    }

    // Cierra la sesión, pero conserva correo/contraseña si se marcó "Recordarme".
    fun cerrarSesion(contexto: Context) {
        contexto.getSharedPreferences(ARCHIVO, Context.MODE_PRIVATE)
            .edit()
            .remove("token")
            .remove("id")
            .remove("nombre")
            .remove("rol")
            .remove("ciudad")
            .remove("activo")
            .apply()
    }

    fun borrar(contexto: Context) {
        contexto.getSharedPreferences(ARCHIVO, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .apply()
    }
}
