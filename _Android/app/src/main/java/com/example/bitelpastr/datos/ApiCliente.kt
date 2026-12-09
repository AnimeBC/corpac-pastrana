package com.example.bitelpastr.datos

import com.example.bitelpastr.BuildConfig
import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.security.MessageDigest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

private val BASE_URL = BuildConfig.API_BASE_URL
private const val API_KEY = "PASTRANA-2026"

data class CodigoProducto(
    val codigo: String,
    val tipo: String,
    val modo: String,
    val origen: String,
)

data class Producto(
    val id: String,
    val producto: String,
    val codigo: String,
    val cantidad: Int,
    val stockActual: Int = 0,
    val estado: String,
    val categoria: String,
    val tipo: String,
    val categoriaExcel: String?,
    val marca: String?,
    val precioCompra: String?,
    val precioVenta: String?,
    val stockMinimo: String?,
    val detalle: String?,
    val almacen: String?,
    val ciudad: String?,
    val creadoEn: String?,
    val atributos: Map<String, String>,
    val codigos: List<CodigoProducto> = emptyList(),
)

data class ProductoImportado(
    val id: String,
    val productoId: String?,
    val producto: String,
    val codigo: String,
    val cantidad: Int,
    val estado: String,
    val categoria: String,
    val categoriaExcel: String?,
    val tipo: String,
    val marca: String?,
    val precioCompra: String?,
    val precioVenta: String?,
    val stockMinimo: String?,
    val detalle: String?,
    val almacen: String?,
    val imeis: String?,
    val creadoEn: String?,
)

data class CampoFormulario(
    val id: String,
    val nombre: String,
    val tipo: String,
    val opciones: List<String>,
    val categorias: List<String>,
)

data class DatosProducto(
    val producto: String,
    val codigo: String,
    val cantidad: Int,
    val estado: String,
    val categoria: String,
    val ciudad: String,
    val atributos: Map<String, String>,
)

data class ResultadoImportacion(
    val mensaje: String,
    val archivo: String,
    val ciudad: String?,
    val totalFilas: Int,
    val creados: Int,
    val actualizados: Int,
    val camposNuevos: Int,
    val camposActualizados: Int,
    val categorias: List<String>,
    val errores: List<String>,
)

data class ImportacionDuplicada(
    val archivo: String,
    val ciudad: String?,
    val creadoEn: String?,
)

data class ImportacionAdmin(
    val id: String,
    val archivo: String,
    val categoria: String,
    val ciudad: String?,
    val totalFilas: Int,
    val creados: Int,
    val actualizados: Int,
    val errores: Int,
    val creadoEn: String?,
    val productos: Int,
)

data class TotalesAdmin(
    val tiendas: Int,
    val productos: Int,
    val stockInicial: Int,
    val stockActual: Int,
    val faltantes: Int,
    val sobrantes: Int,
    val nuevos: Int,
    val escaneadosHoy: Int,
    val importaciones: Int,
    val usuarios: Int,
    val admins: Int,
)

data class CategoriaAdmin(
    val categoria: String,
    val productos: Int,
    val stockInicial: Int,
    val stockActual: Int,
    val faltantes: Int,
    val sobrantes: Int,
    val nuevos: Int,
)

data class TiendaAdmin(
    val ciudad: String,
    val productos: Int,
    val stockInicial: Int,
    val stockActual: Int,
    val faltantes: Int,
    val sobrantes: Int,
    val nuevos: Int,
    val escaneadosHoy: Int,
    val importaciones: Int,
    val ultimaImportacion: String?,
    val ultimoArchivo: String?,
    val usuarios: Int,
    val categorias: List<CategoriaAdmin>,
)

data class ResumenAdmin(
    val totales: TotalesAdmin,
    val tiendas: List<TiendaAdmin>,
)

data class ReporteAdminFila(
    val productoId: String,
    val ciudad: String?,
    val categoria: String?,
    val subgrupo: String?,
    val producto: String,
    val codigo: String,
    val imeis: String,
    val inicial: Int,
    val actual: Int,
    val escaneados: Int,
    val estado: String,
    val foto: String?,
)

data class ComparacionAdmin(
    val esperado: List<ReporteAdminFila>,
    val encontrado: List<ReporteAdminFila>,
)

data class GrupoPrevisualizacion(
    val categoria: String,
    val productos: Int,
    val stock: Int,
)

data class ProductoPrevisualizacion(
    val producto: String,
    val codigo: String,
    val categoria: String,
    val cantidad: Int,
)

data class PrevisualizacionImportacion(
    val archivo: String,
    val ciudad: String?,
    val totalFilas: Int,
    val productos: Int,
    val campos: Int,
    val stockFisico: Int,
    val servicios: Int,
    val grupos: List<GrupoPrevisualizacion>,
    val muestra: List<ProductoPrevisualizacion>,
    val errores: List<String>,
    val duplicado: Boolean,
    val importacionDuplicada: ImportacionDuplicada?,
)

data class EscaneoResultado(
    val id: String?,
    val encontrado: Boolean,
    val cantidad: Int,
    val accion: String,
    val codigo: String,
    val formato: String,
    val producto: Producto?,
    val esperado: Int,
    val escaneados: Int,
    val restantes: Int,
    val duplicado: Boolean,
    val modo: String,
    val tipoCodigo: String,
    val sesionId: String?,
    val sugerencias: List<Producto>,
    val mensaje: String? = null,
    val codigosProducto: Int = 0,
    val maxCodigos: Int = 8,
)

data class SesionEscaneo(
    val id: String,
    val categoria: String,
    val modelo: String?,
    val estado: String,
)

data class GrupoConteo(
    val nombre: String,
    val categoria: String,
    val esperado: Int,
    val escaneados: Int,
    val diferencia: Int,
)

data class ResumenEscaneo(
    val sesion: SesionEscaneo?,
    val grupos: List<GrupoConteo>,
    val totalEsperado: Int,
    val totalEscaneado: Int,
    val faltantes: Int,
    val sobrantes: Int,
)

data class FotoSubida(
    val id: String,
    val url: String,
)

data class FotoProducto(
    val id: String,
    val url: String,
    val codigo: String?,
    val productoId: String?,
    val creadoEn: String?,
)

data class UsuarioSesion(
    val id: String,
    val email: String,
    val nombre: String,
    val rol: String,
    val ciudad: String?,
    val activo: Boolean,
)

data class SesionIniciada(
    val token: String,
    val usuario: UsuarioSesion,
)

class ApiException(
    mensaje: String,
    val codigoHttp: Int = 0,
) : Exception(mensaje)

object ApiCliente {
    @Volatile
    var token: String? = null

    @Volatile
    var alExpirarSesion: (() -> Unit)? = null

    fun configurarToken(nuevoToken: String?) {
        token = nuevoToken
    }

    suspend fun salud(): Boolean = withContext(Dispatchers.IO) {
        val conexion = abrir("GET", "/salud")
        try {
            leer(conexion)
            true
        } finally {
            conexion.disconnect()
        }
    }

    suspend fun iniciarSesion(email: String, password: String): SesionIniciada = withContext(Dispatchers.IO) {
        val cuerpo = JSONObject()
            .put("email", email)
            .put("password", password)

        val respuesta = solicitar("POST", "/api/auth/login", cuerpo)
        val json = JSONObject(respuesta)
        SesionIniciada(
            token = json.optString("token"),
            usuario = usuarioDesdeJson(json.getJSONObject("usuario")),
        )
    }

    suspend fun cerrarSesion() = withContext(Dispatchers.IO) {
        try {
            solicitar("POST", "/api/auth/salir")
        } finally {
            token = null
        }
    }

    suspend fun yo(): UsuarioSesion = withContext(Dispatchers.IO) {
        val respuesta = solicitar("GET", "/api/auth/me")
        usuarioDesdeJson(JSONObject(respuesta).getJSONObject("usuario"))
    }

    suspend fun usuarios(): List<UsuarioSesion> = withContext(Dispatchers.IO) {
        val respuesta = solicitar("GET", "/api/usuarios")
        val arreglo = JSONArray(respuesta)
        List(arreglo.length()) { indice ->
            usuarioDesdeJson(arreglo.getJSONObject(indice))
        }
    }

    suspend fun crearUsuario(
        email: String,
        nombre: String,
        password: String,
        rol: String,
        ciudad: String,
    ): UsuarioSesion = withContext(Dispatchers.IO) {
        val cuerpo = JSONObject()
            .put("email", email)
            .put("nombre", nombre)
            .put("password", password)
            .put("rol", rol)
            .put("ciudad", ciudad)

        val respuesta = solicitar("POST", "/api/usuarios", cuerpo)
        usuarioDesdeJson(JSONObject(respuesta))
    }

    suspend fun actualizarUsuario(
        id: String,
        nombre: String,
        rol: String,
        ciudad: String,
        activo: Boolean,
        password: String = "",
    ): UsuarioSesion = withContext(Dispatchers.IO) {
        val ruta = "/api/usuarios/${URLEncoder.encode(id, "UTF-8")}"
        val cuerpo = JSONObject()
            .put("nombre", nombre)
            .put("rol", rol)
            .put("ciudad", ciudad)
            .put("activo", activo)
            .put("password", password)

        val respuesta = solicitar("PUT", ruta, cuerpo)
        usuarioDesdeJson(JSONObject(respuesta))
    }
    suspend fun eliminarUsuario(id: String) = withContext(Dispatchers.IO) {
        val ruta = "/api/usuarios/${URLEncoder.encode(id, "UTF-8")}"
        solicitar("DELETE", ruta)
    }

    suspend fun importacionesAdmin(): List<ImportacionAdmin> = withContext(Dispatchers.IO) {
        val respuesta = solicitar("GET", "/api/productos/importaciones")
        val arreglo = JSONArray(respuesta)
        List(arreglo.length()) { indice ->
            importacionAdminDesdeJson(arreglo.getJSONObject(indice))
        }
    }

    suspend fun eliminarImportacion(id: String) = withContext(Dispatchers.IO) {
        val ruta = "/api/productos/importaciones/${URLEncoder.encode(id, "UTF-8")}"
        solicitar("DELETE", ruta)
    }

    suspend fun eliminarNuevoTienda(ciudad: String) = withContext(Dispatchers.IO) {
        val ruta = "/api/productos/tiendas/${URLEncoder.encode(ciudad, "UTF-8")}/nuevo"
        solicitar("DELETE", ruta)
    }

    suspend fun resumenAdmin(): ResumenAdmin = withContext(Dispatchers.IO) {
        val respuesta = solicitar("GET", "/api/admin/resumen")
        resumenAdminDesdeJson(JSONObject(respuesta))
    }

    suspend fun comparacionAdmin(ciudad: String? = null): ComparacionAdmin = withContext(Dispatchers.IO) {
        val ruta = buildString {
            append("/api/reportes/comparacion")
            if (!ciudad.isNullOrBlank()) {
                append("?ciudad=").append(URLEncoder.encode(ciudad, "UTF-8"))
            }
        }
        comparacionAdminDesdeJson(JSONObject(solicitar("GET", ruta)))
    }

    suspend fun descargarReporteExcel(
        tipo: String,
        ciudad: String? = null,
    ): ByteArray = withContext(Dispatchers.IO) {
        val ruta = buildString {
            append("/api/reportes/").append(tipo)
            if (!ciudad.isNullOrBlank()) {
                append("?ciudad=").append(URLEncoder.encode(ciudad, "UTF-8"))
            }
        }

        val conexion = abrir("GET", ruta)
        try {
            val codigo = conexion.responseCode
            if (codigo !in 200..299) {
                throw ApiException(leer(conexion), codigo)
            }
            conexion.inputStream.use { flujo -> flujo.readBytes() }
        } finally {
            conexion.disconnect()
        }
    }

    suspend fun productosImportacion(importacionId: String): List<ProductoImportado> =
        withContext(Dispatchers.IO) {
            val ruta = "/api/productos/importaciones/" +
                URLEncoder.encode(importacionId, "UTF-8") +
                "/productos"
            val arreglo = JSONArray(solicitar("GET", ruta))
            List(arreglo.length()) { indice ->
                productoImportadoDesdeJson(arreglo.getJSONObject(indice))
            }
        }

    suspend fun descargarExcelImportacion(importacionId: String): ByteArray =
        withContext(Dispatchers.IO) {
            val ruta = "/api/productos/importaciones/" +
                URLEncoder.encode(importacionId, "UTF-8") +
                "/excel"
            val conexion = abrir("GET", ruta)
            try {
                val codigo = conexion.responseCode
                if (codigo !in 200..299) {
                    throw ApiException(leer(conexion), codigo)
                }
                conexion.inputStream.use { flujo -> flujo.readBytes() }
            } finally {
                conexion.disconnect()
            }
        }

    suspend fun descargarReporteComparativo(
        ciudad: String,
        importacionId: String,
    ): ByteArray = withContext(Dispatchers.IO) {
        val ruta = buildString {
            append("/api/reportes/comparativo?ciudad=")
                .append(URLEncoder.encode(ciudad, "UTF-8"))
            append("&importacionId=")
                .append(URLEncoder.encode(importacionId, "UTF-8"))
        }
        val conexion = abrir("GET", ruta)
        try {
            val codigo = conexion.responseCode
            if (codigo !in 200..299) {
                throw ApiException(leer(conexion), codigo)
            }
            conexion.inputStream.use { flujo -> flujo.readBytes() }
        } finally {
            conexion.disconnect()
        }
    }

    suspend fun productos(
        categoria: String? = null,
        buscar: String? = null,
        ciudad: String? = null,
        importacionId: String? = null,
        soloNuevos: Boolean = false,
        stock: String? = null,
        orden: String? = null,
        limite: Int? = null,
        offset: Int = 0,
    ): List<Producto> = withContext(Dispatchers.IO) {
        val parametros = mutableListOf<String>()

        if (!categoria.isNullOrBlank()) {
            parametros.add("categoria=${URLEncoder.encode(categoria, "UTF-8")}")
        }
        if (!buscar.isNullOrBlank()) {
            parametros.add("buscar=${URLEncoder.encode(buscar, "UTF-8")}")
        }
        if (!ciudad.isNullOrBlank()) {
            parametros.add("ciudad=${URLEncoder.encode(ciudad, "UTF-8")}")
        }
        if (!importacionId.isNullOrBlank()) {
            parametros.add("importacionId=${URLEncoder.encode(importacionId, "UTF-8")}")
        }
        if (soloNuevos) {
            parametros.add("nuevos=1")
        }
        if (!stock.isNullOrBlank()) {
            parametros.add("stock=${URLEncoder.encode(stock, "UTF-8")}")
        }
        if (!orden.isNullOrBlank()) {
            parametros.add("orden=${URLEncoder.encode(orden, "UTF-8")}")
        }
        if (limite != null && limite > 0) {
            parametros.add("limite=$limite")
            parametros.add("offset=${offset.coerceAtLeast(0)}")
        }

        val consulta = if (parametros.isEmpty()) "" else "?${parametros.joinToString("&")}"
        val respuesta = solicitar("GET", "/api/productos$consulta")
        val arreglo = JSONArray(respuesta)
        List(arreglo.length()) { indice ->
            productoDesdeJson(arreglo.getJSONObject(indice))
        }
    }

    suspend fun producto(id: String): Producto = withContext(Dispatchers.IO) {
        val respuesta = solicitar("GET", "/api/productos/${URLEncoder.encode(id, "UTF-8")}")
        productoDesdeJson(JSONObject(respuesta))
    }

    suspend fun campos(categoria: String): List<CampoFormulario> = withContext(Dispatchers.IO) {
        val ruta = "/api/campos?categoria=${URLEncoder.encode(categoria, "UTF-8")}"
        val respuesta = solicitar("GET", ruta)
        val arreglo = JSONArray(respuesta)
        List(arreglo.length()) { indice ->
            campoDesdeJson(arreglo.getJSONObject(indice))
        }
    }

    suspend fun crearProducto(datos: DatosProducto): Producto = withContext(Dispatchers.IO) {
        val respuesta = solicitar("POST", "/api/productos", cuerpoProducto(datos))
        productoDesdeJson(JSONObject(respuesta))
    }

    suspend fun actualizarProducto(id: String, datos: DatosProducto): Producto = withContext(Dispatchers.IO) {
        val ruta = "/api/productos/${URLEncoder.encode(id, "UTF-8")}"
        val respuesta = solicitar("PUT", ruta, cuerpoProducto(datos))
        productoDesdeJson(JSONObject(respuesta))
    }

    suspend fun eliminarProducto(id: String) = withContext(Dispatchers.IO) {
        solicitar("DELETE", "/api/productos/${URLEncoder.encode(id, "UTF-8")}")
    }

    suspend fun importarExcel(
        contexto: Context,
        uri: Uri,
        categoria: String,
        ciudad: String,
    ): ResultadoImportacion = withContext(Dispatchers.IO) {
        val nombre = nombreArchivo(contexto, uri)
        val tipoContenido = tipoArchivo(contexto, uri)
        val bytes = contexto.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            ?: throw ApiException("No se pudo leer el archivo seleccionado.")

        val frontera = "----Pastrana${System.currentTimeMillis()}"
        val conexion = abrir("POST", "/api/productos/importar")
        conexion.setRequestProperty(
            "Content-Type",
            "multipart/form-data; boundary=$frontera",
        )
        conexion.doOutput = true

        conexion.outputStream.buffered().use { salida ->
            fun escribir(texto: String) {
                salida.write(texto.toByteArray(Charsets.UTF_8))
            }

            escribir("--$frontera\r\n")
            escribir("Content-Disposition: form-data; name=\"categoria\"\r\n\r\n")
            escribir(categoria)
            escribir("\r\n--$frontera\r\n")
            escribir("Content-Disposition: form-data; name=\"ciudad\"\r\n\r\n")
            escribir(ciudad)
            escribir("\r\n--$frontera\r\n")
            escribir("Content-Disposition: form-data; name=\"archivo\"; filename=\"$nombre\"\r\n")
            escribir("Content-Type: $tipoContenido\r\n\r\n")
            salida.write(bytes)
            escribir("\r\n--$frontera--\r\n")
        }

        try {
            resultadoImportacionDesdeJson(JSONObject(leer(conexion)))
        } finally {
            conexion.disconnect()
        }
    }

    suspend fun previsualizarExcel(
        contexto: Context,
        uri: Uri,
        ciudad: String,
    ): PrevisualizacionImportacion = withContext(Dispatchers.IO) {
        val nombre = nombreArchivo(contexto, uri)
        val tipoContenido = tipoArchivo(contexto, uri)
        val bytes = contexto.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            ?: throw ApiException("No se pudo leer el archivo seleccionado.")

        val frontera = "----PastranaPreview${System.currentTimeMillis()}"
        val conexion = abrir("POST", "/api/productos/importar/previsualizar")
        conexion.setRequestProperty(
            "Content-Type",
            "multipart/form-data; boundary=$frontera",
        )
        conexion.doOutput = true

        conexion.outputStream.buffered().use { salida ->
            fun escribir(texto: String) {
                salida.write(texto.toByteArray(Charsets.UTF_8))
            }

            escribir("--$frontera\r\n")
            escribir("Content-Disposition: form-data; name=\"ciudad\"\r\n\r\n")
            escribir(ciudad)
            escribir("\r\n--$frontera\r\n")
            escribir("Content-Disposition: form-data; name=\"archivo\"; filename=\"$nombre\"\r\n")
            escribir("Content-Type: $tipoContenido\r\n\r\n")
            salida.write(bytes)
            escribir("\r\n--$frontera--\r\n")
        }

        try {
            previsualizacionDesdeJson(JSONObject(leer(conexion)))
        } finally {
            conexion.disconnect()
        }
    }

    suspend fun verificarImportacion(
        contexto: Context,
        uri: Uri,
        archivo: String,
        ciudad: String,
    ): ImportacionDuplicada? = withContext(Dispatchers.IO) {
        val hash = hashArchivo(contexto, uri)
        val consulta = buildString {
            append("/api/productos/importaciones/verificar")
            append("?hash=").append(URLEncoder.encode(hash, "UTF-8"))
            append("&archivo=").append(URLEncoder.encode(archivo, "UTF-8"))
            append("&ciudad=").append(URLEncoder.encode(ciudad, "UTF-8"))
        }

        val respuesta = JSONObject(solicitar("GET", consulta))
        if (!respuesta.optBoolean("duplicado")) {
            return@withContext null
        }

        val importacion = respuesta.optJSONObject("importacion")
        ImportacionDuplicada(
            archivo = importacion?.optString("archivo").orEmpty().ifBlank { archivo },
            ciudad = importacion?.textoOpcional("ciudad"),
            creadoEn = importacion?.textoOpcional("creadoEn"),
        )
    }

    private fun hashArchivo(contexto: Context, uri: Uri): String {
        val digest = MessageDigest.getInstance("SHA-256")
        contexto.contentResolver.openInputStream(uri)?.use { entrada ->
            val buffer = ByteArray(8192)
            while (true) {
                val leidos = entrada.read(buffer)
                if (leidos <= 0) break
                digest.update(buffer, 0, leidos)
            }
        } ?: throw ApiException("No se pudo leer el archivo seleccionado.")

        return digest.digest().joinToString("") { byte ->
            (byte.toInt() and 0xff).toString(16).padStart(2, '0')
        }
    }

    suspend fun subirFoto(
        archivo: File,
        codigo: String? = null,
        categoria: String? = null,
        ciudad: String? = null,
        productoId: String? = null,
        codigos: List<String> = emptyList(),
    ): FotoSubida = withContext(Dispatchers.IO) {
        val bytes = archivo.readBytes()
        val frontera = "----PastranaFoto${System.currentTimeMillis()}"
        val conexion = abrir("POST", "/api/fotos")
        conexion.setRequestProperty(
            "Content-Type",
            "multipart/form-data; boundary=$frontera",
        )
        conexion.doOutput = true

        conexion.outputStream.buffered().use { salida ->
            fun escribir(texto: String) {
                salida.write(texto.toByteArray(Charsets.UTF_8))
            }

            escribir("--$frontera\r\n")
            escribir("Content-Disposition: form-data; name=\"foto\"; filename=\"${archivo.name}\"\r\n")
            escribir("Content-Type: image/jpeg\r\n\r\n")
            salida.write(bytes)
            escribir("\r\n--$frontera\r\n")
            escribir("Content-Disposition: form-data; name=\"codigo\"\r\n\r\n")
            escribir(codigo.orEmpty())
            escribir("\r\n--$frontera\r\n")
            escribir("Content-Disposition: form-data; name=\"categoria\"\r\n\r\n")
            escribir(categoria.orEmpty())
            escribir("\r\n--$frontera\r\n")
            escribir("Content-Disposition: form-data; name=\"ciudad\"\r\n\r\n")
            escribir(ciudad.orEmpty())
            escribir("\r\n--$frontera\r\n")
            escribir("Content-Disposition: form-data; name=\"productoId\"\r\n\r\n")
            escribir(productoId.orEmpty())
            escribir("\r\n--$frontera\r\n")
            escribir("Content-Disposition: form-data; name=\"codigos\"\r\n\r\n")
            escribir(JSONArray(codigos).toString())
            escribir("\r\n--$frontera--\r\n")
        }

        try {
            val json = JSONObject(leer(conexion))
            FotoSubida(
                id = json.optString("id"),
                url = json.optString("url"),
            )
        } finally {
            conexion.disconnect()
        }
    }

    suspend fun fotosProducto(productoId: String): List<FotoProducto> = withContext(Dispatchers.IO) {
        val ruta = "/api/fotos?productoId=${URLEncoder.encode(productoId, "UTF-8")}"
        val respuesta = solicitar("GET", ruta)
        val arreglo = JSONArray(respuesta)
        List(arreglo.length()) { indice ->
            val json = arreglo.getJSONObject(indice)
            FotoProducto(
                id = json.optString("id"),
                url = json.optString("url"),
                codigo = json.optString("codigo").takeIf { it.isNotBlank() },
                productoId = json.optString("productoId").takeIf { it.isNotBlank() },
                creadoEn = json.optString("creadoEn").takeIf { it.isNotBlank() },
            )
        }
    }

    suspend fun actualizarCodigoProducto(
        productoId: String,
        codigo: String,
    ): Producto = withContext(Dispatchers.IO) {
        val ruta = "/api/productos/${URLEncoder.encode(productoId, "UTF-8")}/codigo"
        val cuerpo = JSONObject().put("codigo", codigo)
        val respuesta = solicitar("PUT", ruta, cuerpo)
        productoDesdeJson(JSONObject(respuesta))
    }

    suspend fun actualizarCodigoDeProducto(
        productoId: String,
        codigoActual: String,
        codigoNuevo: String,
    ): Producto = withContext(Dispatchers.IO) {
        val ruta = "/api/productos/${URLEncoder.encode(productoId, "UTF-8")}" +
            "/codigos/${URLEncoder.encode(codigoActual, "UTF-8")}"
        val cuerpo = JSONObject().put("codigo", codigoNuevo)
        val respuesta = solicitar("PUT", ruta, cuerpo)
        productoDesdeJson(JSONObject(respuesta))
    }

    suspend fun eliminarCodigoDeProducto(
        productoId: String,
        codigo: String,
    ) = withContext(Dispatchers.IO) {
        val ruta = "/api/productos/${URLEncoder.encode(productoId, "UTF-8")}" +
            "/codigos/${URLEncoder.encode(codigo, "UTF-8")}"
        solicitar("DELETE", ruta)
    }

    fun urlFoto(ruta: String): String {
        if (ruta.isBlank()) return ""
        if (ruta.startsWith("http://", ignoreCase = true) ||
            ruta.startsWith("https://", ignoreCase = true)
        ) {
            return ruta
        }
        return BASE_URL + if (ruta.startsWith("/")) ruta else "/$ruta"
    }

    suspend fun iniciarSesionEscaneo(
        categoria: String,
        modelo: String? = null,
    ): SesionEscaneo = withContext(Dispatchers.IO) {
        val cuerpo = JSONObject()
            .put("categoria", categoria)
            .put("modelo", modelo ?: "")

        val respuesta = solicitar("POST", "/api/escaneos/sesiones", cuerpo)
        sesionDesdeJson(JSONObject(respuesta))
    }

    suspend fun resumenSesion(id: String): ResumenEscaneo = withContext(Dispatchers.IO) {
        val ruta = "/api/escaneos/sesiones/${URLEncoder.encode(id, "UTF-8")}"
        val respuesta = solicitar("GET", ruta)
        resumenDesdeJson(JSONObject(respuesta))
    }

    suspend fun compararEscaneo(
        codigo: String,
        formato: String,
        modelo: String? = null,
        codigos: List<String> = emptyList(),
        sesionId: String? = null,
        ciudad: String? = null,
        categoria: String? = null,
    ): EscaneoResultado = withContext(Dispatchers.IO) {
        val arregloCodigos = JSONArray()
        (listOf(codigo) + codigos)
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinct()
            .forEach { arregloCodigos.put(it) }

        val cuerpo = JSONObject()
            .put("codigo", codigo)
            .put("codigos", arregloCodigos)
            .put("formato", formato)
            .put("modelo", modelo ?: "")
            .put("sesionId", sesionId ?: "")
            .put("ciudad", ciudad ?: "")
            .put("categoria", categoria ?: "")

        val respuesta = solicitar("POST", "/api/escaneos", cuerpo)
        escaneoDesdeJson(JSONObject(respuesta))
    }

    suspend fun deshacerEscaneo(id: String) = withContext(Dispatchers.IO) {        val ruta = "/api/escaneos/${URLEncoder.encode(id, "UTF-8")}"
        solicitar("DELETE", ruta)
    }

    suspend fun vincularCodigo(
        codigo: String,
        productoId: String,
        modo: String? = null,
    ): Producto = withContext(Dispatchers.IO) {
        val cuerpo = JSONObject()
            .put("codigo", codigo)
            .put("productoId", productoId)
            .put("modo", modo ?: "")

        val respuesta = solicitar("POST", "/api/escaneos/vincular", cuerpo)
        productoDesdeJson(JSONObject(respuesta).getJSONObject("producto"))
    }

    suspend fun agregarEscaneado(
        codigo: String,
        producto: String,
        categoria: String,
        baseId: String? = null,
    ): Producto = withContext(Dispatchers.IO) {
        val cuerpo = JSONObject()
            .put("codigo", codigo)
            .put("producto", producto)
            .put("categoria", categoria)
            .put("baseId", baseId ?: "")

        val respuesta = solicitar("POST", "/api/escaneos/agregar", cuerpo)
        productoDesdeJson(JSONObject(respuesta).getJSONObject("producto"))
    }

    suspend fun ajustarStock(productoId: String, cantidad: Int): Producto = withContext(Dispatchers.IO) {
        val cuerpo = JSONObject()
            .put("productoId", productoId)
            .put("cantidad", cantidad)

        val respuesta = solicitar("POST", "/api/escaneos/ajustar", cuerpo)
        productoDesdeJson(JSONObject(respuesta).getJSONObject("producto"))
    }

    private fun cuerpoProducto(datos: DatosProducto): JSONObject {
        return JSONObject()
            .put("producto", datos.producto)
            .put("codigo", datos.codigo)
            .put("cantidad", datos.cantidad)
            .put("estado", datos.estado)
            .put("categoria", datos.categoria)
            .put("ciudad", datos.ciudad)
            .put("atributos", JSONObject(datos.atributos))
    }

    private suspend fun solicitar(
        metodo: String,
        ruta: String,
        cuerpo: JSONObject? = null,
    ): String = withContext(Dispatchers.IO) {
        val conexion = abrir(metodo, ruta)

        try {
            if (cuerpo != null) {
                conexion.doOutput = true
                conexion.setRequestProperty("Content-Type", "application/json; charset=utf-8")
                conexion.outputStream.use { salida ->
                    salida.write(cuerpo.toString().toByteArray(Charsets.UTF_8))
                }
            }

            leer(conexion)
        } finally {
            conexion.disconnect()
        }
    }

    private fun abrir(metodo: String, ruta: String): HttpURLConnection {
        return (URL("$BASE_URL$ruta").openConnection() as HttpURLConnection).apply {
            requestMethod = metodo
            connectTimeout = 10_000
            readTimeout = 30_000
            useCaches = false
            setRequestProperty("Accept", "application/json")
            setRequestProperty("Cache-Control", "no-cache, no-store")
            setRequestProperty("x-api-key", API_KEY)
            token?.takeIf { it.isNotBlank() }?.let { valor ->
                setRequestProperty("Authorization", "Bearer $valor")
            }
        }
    }

    private fun leer(conexion: HttpURLConnection): String {
        val codigo = conexion.responseCode
        val flujo = if (codigo in 200..299) conexion.inputStream else conexion.errorStream
        val texto = flujo?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()

        if (codigo !in 200..299) {
            val mensaje = try {
                JSONObject(texto).optString("error", "Error HTTP $codigo")
            } catch (_: Exception) {
                texto.ifBlank { "Error HTTP $codigo" }
            }

            val esLogin = conexion.url.path.endsWith("/api/auth/login")

            if (codigo == 401 && !esLogin) {
                token = null
                alExpirarSesion?.invoke()
            }

            throw ApiException(mensaje, codigo)
        }

        return texto
    }

    private fun nombreArchivo(contexto: Context, uri: Uri): String {
        var nombre = uri.lastPathSegment ?: "archivo.xlsx"

        try {
            contexto.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val indice = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (indice >= 0 && cursor.moveToFirst()) {
                    nombre = cursor.getString(indice)?.takeIf { it.isNotBlank() } ?: nombre
                }
            }
        } catch (_: Exception) {
            // Si el proveedor no expone el nombre, se usa el último segmento.
        }

        val extension = extensionArchivo(contexto, uri, nombre)
        val base = nombre
            .replace(Regex("""[\\/:*?"<>|]"""), "_")
            .trim()
            .ifBlank { "excel" }
        val extensionActual = base.substringAfterLast('.', "").lowercase()

        return if (extensionActual in setOf("xlsx", "xls", "csv")) {
            base
        } else {
            "$base$extension"
        }
    }

    private fun tipoArchivo(contexto: Context, uri: Uri): String {
        return try {
            contexto.contentResolver.getType(uri)
                ?.takeIf { it.isNotBlank() }
                ?: "application/octet-stream"
        } catch (_: Exception) {
            "application/octet-stream"
        }
    }

    private fun extensionArchivo(
        contexto: Context,
        uri: Uri,
        nombre: String,
    ): String {
        val actual = nombre.substringAfterLast('.', "").lowercase()
        if (actual in setOf("xlsx", "xls", "csv")) return ".$actual"

        val tipo = tipoArchivo(contexto, uri).lowercase()
        return when {
            "spreadsheetml" in tipo -> ".xlsx"
            "ms-excel" in tipo -> ".xls"
            "csv" in tipo -> ".csv"
            else -> ".xlsx"
        }
    }
}

private fun JSONObject.textoOpcional(clave: String): String? {
    if (!has(clave) || isNull(clave)) return null
    return optString(clave).takeIf { it.isNotBlank() }
}

private fun JSONArray.aTextos(): List<String> {
    return List(length()) { indice -> optString(indice) }
}

private fun productoImportadoDesdeJson(json: JSONObject): ProductoImportado {
    return ProductoImportado(
        id = json.optString("id"),
        productoId = json.textoOpcional("productoId"),
        producto = json.optString("producto"),
        codigo = json.optString("codigo"),
        cantidad = json.optInt("cantidad"),
        estado = json.optString("estado"),
        categoria = json.optString("categoria", "Otros"),
        categoriaExcel = json.textoOpcional("categoriaExcel"),
        tipo = json.optString("tipo", "producto"),
        marca = json.textoOpcional("marca"),
        precioCompra = json.textoOpcional("precioCompra"),
        precioVenta = json.textoOpcional("precioVenta"),
        stockMinimo = json.textoOpcional("stockMinimo"),
        detalle = json.textoOpcional("detalle"),
        almacen = json.textoOpcional("almacen"),
        imeis = json.textoOpcional("imeis"),
        creadoEn = json.textoOpcional("creadoEn"),
    )
}

private fun productoDesdeJson(json: JSONObject): Producto {
    val atributos = mutableMapOf<String, String>()
    json.optJSONObject("atributos")?.let { objeto ->
        objeto.keys().forEach { clave ->
            atributos[clave] = objeto.optString(clave)
        }
    }

    return Producto(
        id = json.optString("id"),
        producto = json.optString("producto"),
        codigo = json.optString("codigo"),
        cantidad = json.optInt("cantidad"),
        stockActual = json.optInt("stockActual"),
        estado = json.optString("estado"),
        categoria = json.optString("categoria"),
        tipo = json.optString("tipo", "producto"),
        categoriaExcel = json.textoOpcional("categoriaExcel"),
        marca = json.textoOpcional("marca"),
        precioCompra = json.textoOpcional("precioCompra"),
        precioVenta = json.textoOpcional("precioVenta"),
        stockMinimo = json.textoOpcional("stockMinimo"),
        detalle = json.textoOpcional("detalle"),
        almacen = json.textoOpcional("almacen"),
        ciudad = json.textoOpcional("ciudad"),
        creadoEn = json.textoOpcional("creadoEn"),
        atributos = atributos,
        codigos = json.optJSONArray("codigos")?.let { arreglo ->
            List(arreglo.length()) { indice ->
                val item = arreglo.optJSONObject(indice) ?: JSONObject()
                CodigoProducto(
                    codigo = item.optString("codigo"),
                    tipo = item.optString("tipo", "otro"),
                    modo = item.optString("modo", "unico"),
                    origen = item.optString("origen", "vinculado"),
                )
            }
        }.orEmpty(),
    )
}

private fun campoDesdeJson(json: JSONObject): CampoFormulario {
    return CampoFormulario(
        id = json.optString("id"),
        nombre = json.optString("nombre"),
        tipo = json.optString("tipo", "texto"),
        opciones = json.optJSONArray("opciones")?.aTextos().orEmpty(),
        categorias = json.optJSONArray("categorias")?.aTextos().orEmpty(),
    )
}

private fun resultadoImportacionDesdeJson(json: JSONObject): ResultadoImportacion {
    val errores = mutableListOf<String>()
    json.optJSONArray("errores")?.let { arreglo ->
        for (indice in 0 until arreglo.length()) {
            val error = arreglo.optJSONObject(indice)
            errores.add(
                if (error != null) {
                    "Fila ${error.optInt("fila")}: ${error.optString("mensaje")}"
                } else {
                    arreglo.optString(indice)
                },
            )
        }
    }

    return ResultadoImportacion(
        mensaje = json.optString("mensaje", "Excel importado."),
        archivo = json.optString("archivo"),
        ciudad = json.textoOpcional("ciudad"),
        totalFilas = json.optInt("totalFilas"),
        creados = json.optInt("creados"),
        actualizados = json.optInt("actualizados"),
        camposNuevos = json.optInt("camposNuevos"),
        camposActualizados = json.optInt("camposActualizados"),
        categorias = json.optJSONArray("categorias")?.aTextos().orEmpty(),
        errores = errores,
    )
}

private fun usuarioDesdeJson(json: JSONObject): UsuarioSesion {
    return UsuarioSesion(
        id = json.optString("id"),
        email = json.optString("email"),
        nombre = json.optString("nombre"),
        rol = json.optString("rol", "tienda"),
        ciudad = json.textoOpcional("ciudad"),
        activo = json.optBoolean("activo", true),
    )
}

private fun importacionAdminDesdeJson(json: JSONObject): ImportacionAdmin {
    val errores = when (val valor = json.opt("errores")) {
        is JSONArray -> valor.length()
        is Number -> valor.toInt()
        is String -> runCatching { JSONArray(valor).length() }.getOrDefault(0)
        else -> 0
    }

    return ImportacionAdmin(
        id = json.optString("id"),
        archivo = json.optString("archivo"),
        categoria = json.optString("categoria"),
        ciudad = json.textoOpcional("ciudad"),
        totalFilas = json.optInt("totalFilas"),
        creados = json.optInt("creados"),
        actualizados = json.optInt("actualizados"),
        errores = errores,
        creadoEn = json.textoOpcional("creadoEn"),
        productos = json.optInt("productos"),
    )
}

private fun categoriaAdminDesdeJson(json: JSONObject): CategoriaAdmin {
    return CategoriaAdmin(
        categoria = json.optString("categoria", "Otros"),
        productos = json.optInt("productos"),
        stockInicial = json.optInt("stockInicial"),
        stockActual = json.optInt("stockActual"),
        faltantes = json.optInt("faltantes"),
        sobrantes = json.optInt("sobrantes"),
        nuevos = json.optInt("nuevos"),
    )
}

private fun tiendaAdminDesdeJson(json: JSONObject): TiendaAdmin {
    val categorias = mutableListOf<CategoriaAdmin>()
    json.optJSONArray("categorias")?.let { arreglo ->
        for (indice in 0 until arreglo.length()) {
            arreglo.optJSONObject(indice)?.let { categorias.add(categoriaAdminDesdeJson(it)) }
        }
    }

    return TiendaAdmin(
        ciudad = json.optString("ciudad"),
        productos = json.optInt("productos"),
        stockInicial = json.optInt("stockInicial"),
        stockActual = json.optInt("stockActual"),
        faltantes = json.optInt("faltantes"),
        sobrantes = json.optInt("sobrantes"),
        nuevos = json.optInt("nuevos"),
        escaneadosHoy = json.optInt("escaneadosHoy"),
        importaciones = json.optInt("importaciones"),
        ultimaImportacion = json.textoOpcional("ultimaImportacion"),
        ultimoArchivo = json.textoOpcional("ultimoArchivo"),
        usuarios = json.optInt("usuarios"),
        categorias = categorias,
    )
}

private fun resumenAdminDesdeJson(json: JSONObject): ResumenAdmin {
    val totalesJson = json.optJSONObject("totales") ?: JSONObject()
    val totales = TotalesAdmin(
        tiendas = totalesJson.optInt("tiendas"),
        productos = totalesJson.optInt("productos"),
        stockInicial = totalesJson.optInt("stockInicial"),
        stockActual = totalesJson.optInt("stockActual"),
        faltantes = totalesJson.optInt("faltantes"),
        sobrantes = totalesJson.optInt("sobrantes"),
        nuevos = totalesJson.optInt("nuevos"),
        escaneadosHoy = totalesJson.optInt("escaneadosHoy"),
        importaciones = totalesJson.optInt("importaciones"),
        usuarios = totalesJson.optInt("usuarios"),
        admins = totalesJson.optInt("admins"),
    )

    val tiendas = mutableListOf<TiendaAdmin>()
    json.optJSONArray("tiendas")?.let { arreglo ->
        for (indice in 0 until arreglo.length()) {
            arreglo.optJSONObject(indice)?.let { tiendas.add(tiendaAdminDesdeJson(it)) }
        }
    }

    return ResumenAdmin(totales = totales, tiendas = tiendas)
}

private fun reporteAdminFilaDesdeJson(json: JSONObject): ReporteAdminFila {
    return ReporteAdminFila(
        productoId = json.optString("productoId"),
        ciudad = json.textoOpcional("ciudad"),
        categoria = json.textoOpcional("categoria"),
        subgrupo = json.textoOpcional("subgrupo"),
        producto = json.optString("producto"),
        codigo = json.optString("codigo"),
        imeis = json.optString("imeis"),
        inicial = json.optInt("inicial"),
        actual = json.optInt("actual"),
        escaneados = json.optInt("escaneados"),
        estado = json.optString("estado"),
        foto = json.textoOpcional("foto"),
    )
}

private fun comparacionAdminDesdeJson(json: JSONObject): ComparacionAdmin {
    fun filas(nombre: String): List<ReporteAdminFila> {
        val lista = mutableListOf<ReporteAdminFila>()
        json.optJSONArray(nombre)?.let { arreglo ->
            for (indice in 0 until arreglo.length()) {
                arreglo.optJSONObject(indice)?.let { lista.add(reporteAdminFilaDesdeJson(it)) }
            }
        }
        return lista
    }

    return ComparacionAdmin(
        esperado = filas("esperado"),
        encontrado = filas("encontrado"),
    )
}

private fun previsualizacionDesdeJson(json: JSONObject): PrevisualizacionImportacion {
    val grupos = mutableListOf<GrupoPrevisualizacion>()
    json.optJSONArray("grupos")?.let { arreglo ->
        for (indice in 0 until arreglo.length()) {
            val grupo = arreglo.optJSONObject(indice) ?: continue
            grupos.add(
                GrupoPrevisualizacion(
                    categoria = grupo.optString("categoria"),
                    productos = grupo.optInt("productos"),
                    stock = grupo.optInt("stock"),
                ),
            )
        }
    }

    val muestra = mutableListOf<ProductoPrevisualizacion>()
    json.optJSONArray("muestra")?.let { arreglo ->
        for (indice in 0 until arreglo.length()) {
            val item = arreglo.optJSONObject(indice) ?: continue
            muestra.add(
                ProductoPrevisualizacion(
                    producto = item.optString("producto"),
                    codigo = item.optString("codigo"),
                    categoria = item.optString("categoria"),
                    cantidad = item.optInt("cantidad"),
                ),
            )
        }
    }

    val errores = mutableListOf<String>()
    json.optJSONArray("errores")?.let { arreglo ->
        for (indice in 0 until arreglo.length()) {
            val error = arreglo.optJSONObject(indice)
            errores.add(
                if (error != null) {
                    "Fila ${error.optInt("fila")}: ${error.optString("mensaje")}"
                } else {
                    arreglo.optString(indice)
                },
            )
        }
    }

    return PrevisualizacionImportacion(
        archivo = json.optString("archivo"),
        ciudad = json.textoOpcional("ciudad"),
        totalFilas = json.optInt("totalFilas"),
        productos = json.optInt("productos"),
        campos = json.optInt("campos"),
        stockFisico = json.optInt("stockFisico"),
        servicios = json.optInt("servicios"),
        grupos = grupos,
        muestra = muestra,
        errores = errores,
        duplicado = json.optBoolean("duplicado"),
        importacionDuplicada = json.optJSONObject("importacion")?.let { importacion ->
            ImportacionDuplicada(
                archivo = importacion.optString("archivo"),
                ciudad = importacion.textoOpcional("ciudad"),
                creadoEn = importacion.textoOpcional("creadoEn"),
            )
        },
    )
}

private fun escaneoDesdeJson(json: JSONObject): EscaneoResultado {
    val sugerencias = mutableListOf<Producto>()
    json.optJSONArray("sugerencias")?.let { arreglo ->
        for (indice in 0 until arreglo.length()) {
            arreglo.optJSONObject(indice)?.let { sugerencias.add(productoDesdeJson(it)) }
        }
    }

    return EscaneoResultado(
        id = json.textoOpcional("id"),
        encontrado = json.optBoolean("encontrado"),
        cantidad = json.optInt("cantidad"),
        accion = json.optString("accion"),
        codigo = json.optString("codigo"),
        formato = json.optString("formato"),
        producto = json.optJSONObject("producto")?.let { productoDesdeJson(it) },
        esperado = json.optInt("esperado"),
        escaneados = json.optInt("escaneados"),
        restantes = json.optInt("restantes"),
        duplicado = json.optBoolean("duplicado"),
        modo = json.optString("modo", "unico"),
        tipoCodigo = json.optString("tipoCodigo", "otro"),
        sesionId = json.textoOpcional("sesionId"),
        sugerencias = sugerencias,
        mensaje = json.textoOpcional("mensaje"),
        codigosProducto = json.optInt("codigosProducto", 0),
        maxCodigos = json.optInt("maxCodigos", 8),
    )
}

private fun sesionDesdeJson(json: JSONObject): SesionEscaneo {
    return SesionEscaneo(
        id = json.optString("id"),
        categoria = json.optString("categoria"),
        modelo = json.textoOpcional("modelo"),
        estado = json.optString("estado", "abierta"),
    )
}

private fun resumenDesdeJson(json: JSONObject): ResumenEscaneo {
    val grupos = mutableListOf<GrupoConteo>()
    json.optJSONArray("grupos")?.let { arreglo ->
        for (indice in 0 until arreglo.length()) {
            val grupo = arreglo.optJSONObject(indice) ?: continue
            grupos.add(
                GrupoConteo(
                    nombre = grupo.optString("nombre"),
                    categoria = grupo.optString("categoria"),
                    esperado = grupo.optInt("esperado"),
                    escaneados = grupo.optInt("escaneados"),
                    diferencia = grupo.optInt("diferencia"),
                ),
            )
        }
    }

    return ResumenEscaneo(
        sesion = json.optJSONObject("sesion")?.let { sesionDesdeJson(it) },
        grupos = grupos,
        totalEsperado = json.optInt("totalEsperado"),
        totalEscaneado = json.optInt("totalEscaneado"),
        faltantes = json.optInt("faltantes"),
        sobrantes = json.optInt("sobrantes"),
    )
}
