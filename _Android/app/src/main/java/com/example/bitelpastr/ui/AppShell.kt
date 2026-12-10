package com.example.bitelpastr.ui

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import android.provider.OpenableColumns
import android.provider.Settings
import android.provider.DocumentsContract
import android.util.Size
import android.view.MotionEvent
import android.Manifest
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.AspectRatio
import androidx.camera.core.CameraControl
import androidx.camera.core.CameraSelector
import androidx.camera.core.FocusMeteringAction
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items as itemsLista
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.outlined.AddCircle
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Headphones
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Logout
import androidx.compose.material.icons.outlined.ManageAccounts
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material.icons.outlined.Sort
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.TrendingDown
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.example.bitelpastr.R
import com.example.bitelpastr.datos.ApiCliente
import com.example.bitelpastr.datos.CampoFormulario
import com.example.bitelpastr.datos.CategoriaAdmin
import com.example.bitelpastr.datos.ComparacionAdmin
import com.example.bitelpastr.datos.DatosProducto
import com.example.bitelpastr.datos.EscaneoResultado
import com.example.bitelpastr.datos.FotoProducto
import com.example.bitelpastr.datos.GrupoConteo
import com.example.bitelpastr.datos.ImportacionAdmin
import com.example.bitelpastr.datos.PrevisualizacionImportacion
import com.example.bitelpastr.datos.Producto
import com.example.bitelpastr.datos.ProductoImportado
import com.example.bitelpastr.datos.ProductoPrevisualizacion
import com.example.bitelpastr.datos.ReporteAdminFila
import com.example.bitelpastr.datos.ResumenAdmin
import com.example.bitelpastr.datos.ResumenEscaneo
import com.example.bitelpastr.datos.ResultadoImportacion
import com.example.bitelpastr.datos.SesionEscaneo
import com.example.bitelpastr.datos.TiendaAdmin
import com.example.bitelpastr.datos.TotalesAdmin
import com.example.bitelpastr.datos.UsuarioSesion
import com.example.bitelpastr.ui.theme.Grafito
import com.example.bitelpastr.ui.theme.GrafitoProfundo
import com.example.bitelpastr.ui.theme.GrafitoSuave
import com.example.bitelpastr.ui.theme.Plata
import com.example.bitelpastr.ui.theme.PlataClara
import java.io.File
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import org.json.JSONObject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Secciones del inventario. Cada sección muestra directamente su lista de
 * productos; no hay una pantalla intermedia de "Ver productos".
 */
enum class Seccion(
    val titulo: String,
    val descripcion: String,
    val icono: ImageVector,
) {
    CELULARES(
        titulo = "Celulares",
        descripcion = "Celulares registrados y control por IMEI.",
        icono = Icons.Outlined.Smartphone,
    ),
    BIENES(
        titulo = "Bienes",
        descripcion = "Bienes y equipos de la empresa.",
        icono = Icons.Outlined.Category,
    ),
    ACCESORIOS(
        titulo = "Accesorios",
        descripcion = "Accesorios y complementos del inventario.",
        icono = Icons.Outlined.Headphones,
    ),
    OTROS(
        titulo = "Otros",
        descripcion = "Chips, pagos, recargas y otros registros.",
        icono = Icons.Outlined.MoreHoriz,
    ),
}

private fun seccionPorNombre(nombre: String, respaldo: Seccion): Seccion {
    return Seccion.entries.firstOrNull { it.name == nombre } ?: respaldo
}

// Evita lanzar acciones sobre una pantalla que ya salió de composición.
private fun CoroutineScope.lanzarSiActivo(block: suspend CoroutineScope.() -> Unit) {
    if (isActive) launch(block = block)
}

/**
 * Estructura principal: cabecera superior, menú lateral deslizable y barra inferior
 * con la acción principal para tomar la foto del producto.
 */
@Composable
fun AppShell(
    usuario: UsuarioSesion,
    productosIniciales: List<Producto>? = null,
    onSalir: () -> Unit,
) {
    if (ApiCliente.token.isNullOrBlank()) {
        LaunchedEffect(Unit) {
            onSalir()
        }

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "Sesión requerida. Volviendo al inicio de sesión...",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        return
    }

    val esAdmin = usuario.rol == "admin"
    if (esAdmin) {
        AdminShell(usuario = usuario, onSalir = onSalir)
        return
    }

    val estadoCajon = rememberDrawerState(DrawerValue.Closed)
    val alcance = rememberCoroutineScope()
    val contexto = LocalContext.current
    val cicloVida = (contexto as? LifecycleOwner)?.lifecycle
    var permisoCamara by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                contexto,
                Manifest.permission.CAMERA,
            ) == PackageManager.PERMISSION_GRANTED,
        )
    }
    val lanzadorPermisoCamara = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { concedido ->
        permisoCamara = concedido
    }

    LaunchedEffect(Unit) {
        if (!permisoCamara) {
            lanzadorPermisoCamara.launch(Manifest.permission.CAMERA)
        }
    }

    DisposableEffect(cicloVida) {
        if (cicloVida == null) {
            onDispose { }
        } else {
            val observador = LifecycleEventObserver { _, evento ->
                if (evento == Lifecycle.Event.ON_RESUME) {
                    permisoCamara = ContextCompat.checkSelfPermission(
                        contexto,
                        Manifest.permission.CAMERA,
                    ) == PackageManager.PERMISSION_GRANTED
                }
            }
            cicloVida.addObserver(observador)
            onDispose {
                cicloVida.removeObserver(observador)
            }
        }
    }

    var seccionGuardada by rememberSaveable { mutableStateOf(Seccion.CELULARES.name) }
    var enFoto by rememberSaveable { mutableStateOf(false) }
    var fotoSesion by rememberSaveable { mutableStateOf(0) }
    var enFotoProducto by rememberSaveable { mutableStateOf(false) }
    var productoFotoId by rememberSaveable { mutableStateOf<String?>(null) }
    var enImportar by rememberSaveable { mutableStateOf(false) }
    var enFormulario by rememberSaveable { mutableStateOf(false) }
    var enCarga by rememberSaveable { mutableStateOf(false) }
    var enDetalle by rememberSaveable { mutableStateOf(false) }
    var enUsuarios by rememberSaveable { mutableStateOf(false) }
    var productoDetalle by rememberSaveable { mutableStateOf<String?>(null) }
    var editarDesdeDetalle by rememberSaveable { mutableStateOf(false) }
    var productoEditando by rememberSaveable { mutableStateOf<String?>(null) }
    var metodoCarga by rememberSaveable { mutableStateOf("") }
    var ciudadCarga by rememberSaveable { mutableStateOf("") }
    var pasoCarga by rememberSaveable { mutableStateOf(1) }
    var ciudadImportar by rememberSaveable { mutableStateOf("") }
    var ciudadFormulario by rememberSaveable { mutableStateOf("") }
    var ciudadFoto by rememberSaveable { mutableStateOf("") }
    var fotoDesdeCarga by rememberSaveable { mutableStateOf(false) }
    val seccionActual = seccionPorNombre(seccionGuardada, Seccion.CELULARES)

    fun cerrarCajon() {
        alcance.lanzarSiActivo { estadoCajon.close() }
    }

    fun abrirCarga() {
        enCarga = true
        enFotoProducto = false
        productoFotoId = null
        enImportar = false
        enFormulario = false
        enDetalle = false
        enUsuarios = false
        enFoto = false
        productoEditando = null
        productoDetalle = null
        editarDesdeDetalle = false
        metodoCarga = ""
        ciudadCarga = usuario.ciudad.orEmpty()
        pasoCarga = 1
        cerrarCajon()
    }

    fun abrirUsuarios() {
        enUsuarios = true
        enFotoProducto = false
        productoFotoId = null
        enCarga = false
        enImportar = false
        enFormulario = false
        enDetalle = false
        enFoto = false
        productoEditando = null
        productoDetalle = null
        editarDesdeDetalle = false
        cerrarCajon()
    }

    fun abrirImportar(ciudad: String) {
        ciudadImportar = ciudad
        enImportar = true
        enFotoProducto = false
        productoFotoId = null
        enFormulario = false
        enCarga = false
        enDetalle = false
        enUsuarios = false
        enFoto = false
        productoEditando = null
        productoDetalle = null
        editarDesdeDetalle = false
        cerrarCajon()
    }

    fun abrirFormulario(ciudad: String? = null) {
        ciudadFormulario = ciudad.orEmpty()
        enFormulario = true
        enFotoProducto = false
        productoFotoId = null
        enImportar = false
        enCarga = false
        enDetalle = false
        enFoto = false
        productoEditando = null
        productoDetalle = null
        editarDesdeDetalle = false
        cerrarCajon()
    }

    fun abrirFoto(ciudad: String, desdeCarga: Boolean) {
        ciudadFoto = ciudad
        fotoDesdeCarga = desdeCarga
        fotoSesion += 1
        enFoto = true
        enFotoProducto = false
        productoFotoId = null
        enFormulario = false
        enImportar = false
        enCarga = false
        enDetalle = false
        productoEditando = null
        productoDetalle = null
        editarDesdeDetalle = false
        cerrarCajon()
    }

    fun abrirFotoProducto(id: String) {
        productoFotoId = id
        enFotoProducto = true
        enFoto = false
        enFormulario = false
        enImportar = false
        enCarga = false
        enUsuarios = false
        cerrarCajon()
    }

    fun abrirDetalle(id: String) {
        productoDetalle = id
        enDetalle = true
        enFotoProducto = false
        productoFotoId = null
        enFormulario = false
        enImportar = false
        enCarga = false
        enFoto = false
        productoEditando = null
        editarDesdeDetalle = false
        cerrarCajon()
    }

    fun abrirEdicion(id: String, desdeDetalle: Boolean = false) {
        productoEditando = id
        editarDesdeDetalle = desdeDetalle
        enFotoProducto = false
        productoFotoId = null
        ciudadFormulario = ""
        enFormulario = true
        enDetalle = false
        enImportar = false
        enCarga = false
        enFoto = false
        cerrarCajon()
    }

    fun volverAtras() {
        when {
            enFotoProducto -> {
                enFotoProducto = false
                productoFotoId = null
            }
            enUsuarios -> enUsuarios = false
            enFormulario -> {
                enFormulario = false
                if (productoEditando == null) {
                    enCarga = true
                    pasoCarga = if (esAdmin) 2 else 1
                } else if (editarDesdeDetalle) {
                    enDetalle = true
                }
                productoEditando = null
                editarDesdeDetalle = false
            }
            enDetalle -> {
                enDetalle = false
                productoDetalle = null
            }
            enImportar -> {
                enImportar = false
                enCarga = true
                pasoCarga = if (esAdmin) 2 else 1
            }
            enCarga -> enCarga = false
            enFoto -> {
                enFoto = false
                if (fotoDesdeCarga) {
                    enCarga = true
                    pasoCarga = if (esAdmin) 2 else 1
                    fotoDesdeCarga = false
                }
            }
        }
    }

    BackHandler(
        enabled = estadoCajon.isOpen || enFoto || enFotoProducto || enImportar || enFormulario || enCarga || enDetalle || enUsuarios,
    ) {
        if (estadoCajon.isOpen) {
            cerrarCajon()
        } else {
            volverAtras()
        }
    }

    ModalNavigationDrawer(
        drawerState = estadoCajon,
        gesturesEnabled = true,
        drawerContent = {
            ModalDrawerSheet(
                drawerState = estadoCajon,
                modifier = Modifier.width(300.dp),
                drawerContainerColor = MaterialTheme.colorScheme.surface,
                drawerContentColor = MaterialTheme.colorScheme.onSurface,
                // Los insets se manejan dentro del cajón para que su cabecera
                // negra cubra también la barra de estado.
                windowInsets = WindowInsets(0, 0, 0, 0),
            ) {
                CajonLateral(
                    seleccionada = seccionActual,
                    usuario = usuario,
                    esAdmin = esAdmin,
                    onUsuarios = { abrirUsuarios() },
                    onSalir = onSalir,
                    onCerrar = { cerrarCajon() },
                    onElegir = { elegida ->
                        seccionGuardada = elegida.name
                        enFoto = false
                        enFotoProducto = false
                        productoFotoId = null
                        enImportar = false
                        enFormulario = false
                        enCarga = false
                        enDetalle = false
                        enUsuarios = false
                        productoEditando = null
                        productoDetalle = null
                        editarDesdeDetalle = false
                        cerrarCajon()
                    },
                )
            }
        },
    ) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                CabeceraSuperior(
                    centro = if (esAdmin) {
                        "Todas las tiendas"
                    } else {
                        usuario.ciudad?.takeIf { it.isNotBlank() } ?: "Sin tienda asignada"
                    },
                    esAdmin = esAdmin,
                    onAbrirCajon = { alcance.lanzarSiActivo { estadoCajon.open() } },
                    onVolver = if (enImportar || enFoto || enFotoProducto || enFormulario || enCarga || enDetalle || enUsuarios) {
                        {
                            volverAtras()
                        }
                    } else {
                        null
                    },
                    mostrarCarga = !enImportar && !enFoto && !enFotoProducto && !enFormulario && !enCarga && !enDetalle && !enUsuarios,
                    onCargar = { abrirCarga() },
                )
            },
            bottomBar = {
                BarraInferior(
                    seccionActual = seccionActual,
                    enFoto = enFoto,
                    onSeleccionar = { elegida ->
                        seccionGuardada = elegida.name
                        enFoto = false
                        enFotoProducto = false
                        productoFotoId = null
                        enImportar = false
                        enFormulario = false
                        enCarga = false
                        enDetalle = false
                        enUsuarios = false
                        productoEditando = null
                        productoDetalle = null
                        editarDesdeDetalle = false
                    },
                    onTomarFoto = {
                        abrirFoto(usuario.ciudad.orEmpty(), desdeCarga = false)
                    },
                )
            },
        ) { relleno ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(relleno),
            ) {
                when {
                    enFotoProducto -> PantallaFotoProducto(
                        productoId = productoFotoId,
                        permisoCamara = permisoCamara,
                        onPedirPermiso = {
                            lanzadorPermisoCamara.launch(Manifest.permission.CAMERA)
                        },
                        onAbrirAjustes = {
                            try {
                                contexto.startActivity(
                                    Intent(
                                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                        Uri.parse("package:${contexto.packageName}"),
                                    ),
                                )
                            } catch (_: Exception) {
                                // Si el teléfono no tiene la pantalla de ajustes, no hacemos nada.
                            }
                        },
                    )
                    enCarga -> PantallaCarga(
                        paso = pasoCarga,
                        metodo = metodoCarga,
                        ciudad = ciudadCarga,
                        ciudadFija = if (esAdmin) null else usuario.ciudad.orEmpty(),
                        esAdmin = esAdmin,
                        onMetodo = { metodo ->
                            metodoCarga = metodo

                            if (esAdmin) {
                                pasoCarga = 2
                            } else {
                                val tienda = usuario.ciudad.orEmpty()

                                if (tienda.isBlank()) {
                                    pasoCarga = 2
                                } else {
                                    when (metodo) {
                                        "excel" -> abrirImportar(tienda)
                                        "form" -> abrirFormulario(tienda)
                                        "foto" -> abrirFoto(tienda, desdeCarga = true)
                                    }
                                }
                            }
                        },
                        onCiudad = { ciudad ->
                            if (esAdmin) ciudadCarga = ciudad
                        },
                        onAtras = { pasoCarga = 1 },
                        onSiguiente = {
                            when (metodoCarga) {
                                "excel" -> abrirImportar(ciudadCarga)
                                "form" -> abrirFormulario(ciudadCarga)
                                "foto" -> abrirFoto(ciudadCarga, desdeCarga = true)
                            }
                        },
                    )
                    enImportar -> PantallaImportar(
                        ciudad = ciudadImportar,
                    )
                    enFormulario -> PantallaFormulario(
                        categoriaInicial = seccionActual,
                        productoId = productoEditando,
                        ciudadInicial = ciudadFormulario,
                    )
                    enDetalle -> PantallaDetalleProducto(
                        productoId = productoDetalle,
                        esAdmin = esAdmin,
                        onEditar = { abrirEdicion(it, desdeDetalle = true) },
                        onTomarFoto = { abrirFotoProducto(it) },
                        onEliminado = {
                            enDetalle = false
                            productoDetalle = null
                        },
                    )
                    enUsuarios -> PantallaUsuarios(
                        usuarioActual = usuario,
                    )
                    enFoto -> key(fotoSesion) {
                        PantallaFoto(
                            categoria = seccionActual,
                            ciudad = ciudadFoto,
                            esAdmin = esAdmin,
                            permisoCamara = permisoCamara,
                            onPedirPermiso = {
                                lanzadorPermisoCamara.launch(Manifest.permission.CAMERA)
                            },
                            onAbrirAjustes = {
                                try {
                                    contexto.startActivity(
                                        Intent(
                                            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                            Uri.parse("package:${contexto.packageName}"),
                                        ),
                                    )
                                } catch (_: Exception) {
                                    // Si el teléfono no tiene la pantalla de ajustes, no hacemos nada.
                                }
                            },
                        )
                    }
                    else -> PantallaProductos(
                        categoria = seccionActual,
                        esAdmin = esAdmin,
                        productosIniciales = productosIniciales,
                        onVer = { abrirDetalle(it) },
                        onEditar = { abrirEdicion(it) },
                        onFoto = { abrirFotoProducto(it) },
                    )
                }
            }
        }
    }
}

@Composable
private fun CabeceraSuperior(
    centro: String,
    esAdmin: Boolean,
    onAbrirCajon: () -> Unit,
    onVolver: (() -> Unit)?,
    mostrarCarga: Boolean,
    onCargar: () -> Unit,
) {
    val fondo = GrafitoProfundo
    val volviendo = onVolver != null

    Surface(color = fondo, contentColor = Color.White) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .padding(start = 2.dp, end = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onVolver ?: onAbrirCajon) {
                    Icon(
                        imageVector = if (volviendo) {
                            Icons.AutoMirrored.Filled.ArrowBack
                        } else {
                            Icons.Filled.Menu
                        },
                        contentDescription = if (volviendo) "Volver" else "Abrir menú",
                        tint = Color.White,
                    )
                }

                Spacer(modifier = Modifier.width(4.dp))

                Text(
                    text = centro,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Medium,
                    color = Plata,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                )

                Image(
                    painter = painterResource(R.drawable.logo_pastrana),
                    contentDescription = "Logotipo de Pastrana",
                    modifier = Modifier
                        .height(28.dp)
                        .widthIn(max = 120.dp),
                    contentScale = ContentScale.Fit,
                    colorFilter = ColorFilter.tint(Color.White),
                )
            }

            HorizontalDivider(thickness = 1.dp, color = Plata.copy(alpha = 0.35f))

            if (mostrarCarga && esAdmin) {
                BarraCargaProductos(esAdmin = true, onClick = onCargar)
            }
        }
    }
}

/**
 * Acción fija debajo de la cabecera para entrar al centro de carga de productos.
 */
@Composable
private fun BarraCargaProductos(
    esAdmin: Boolean,
    onClick: () -> Unit,
) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outline.copy(alpha = 0.65f),
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 1.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 8.dp)
            .heightIn(min = 62.dp),
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(
                    MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.12f),
                    CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Outlined.AddCircle,
                contentDescription = null,
                modifier = Modifier.size(23.dp),
            )
        }

        Spacer(modifier = Modifier.width(11.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (esAdmin) "Cargar inventario" else "Actualizar producto",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = if (esAdmin) {
                    "Excel, formulario o foto"
                } else {
                    "Cambiar foto e IMEI"
                },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f),
            )
        }

        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            modifier = Modifier.size(22.dp),
        )
    }
}

@Composable
private fun CajonLateral(
    seleccionada: Seccion,
    usuario: UsuarioSesion,
    esAdmin: Boolean,
    onUsuarios: () -> Unit,
    onSalir: () -> Unit,
    onCerrar: () -> Unit,
    onElegir: (Seccion) -> Unit,
) {
    val fondo = GrafitoProfundo

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
    ) {
        Surface(color = fondo, contentColor = Color.White) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 22.dp, top = 20.dp, end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Image(
                        painter = painterResource(R.drawable.logo_pastrana),
                        contentDescription = "Logotipo de Pastrana",
                        modifier = Modifier.height(54.dp),
                        contentScale = ContentScale.Fit,
                        colorFilter = ColorFilter.tint(Color.White),
                    )

                    Spacer(modifier = Modifier.weight(1f))

                    IconButton(onClick = onCerrar) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Cerrar menú",
                            tint = Color.White,
                        )
                    }
                }

                Text(
                    text = "Control de inventario",
                    style = MaterialTheme.typography.bodySmall,
                    color = Plata,
                    modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 14.dp),
                )

                Surface(
                    color = Color.White.copy(alpha = 0.07f),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = usuario.nombre.ifBlank { usuario.email },
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White,
                                maxLines = 1,
                            )
                            Text(
                                text = if (esAdmin) {
                                    "Administrador"
                                } else {
                                    "Tienda: ${usuario.ciudad ?: "Sin asignar"}"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = Plata,
                                maxLines = 1,
                            )
                        }
                        IconButton(onClick = onSalir) {
                            Icon(
                                imageVector = Icons.Outlined.Logout,
                                contentDescription = "Cerrar sesión",
                                tint = Plata,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }

        HorizontalDivider(thickness = 1.dp, color = Plata.copy(alpha = 0.35f))

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
        ) {
            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "SECCIONES",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 24.dp, bottom = 6.dp),
            )

            Seccion.entries.forEach { seccion ->
                NavigationDrawerItem(
                    label = {
                        Text(
                            text = seccion.titulo,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = if (seccion == seleccionada) {
                                FontWeight.SemiBold
                            } else {
                                FontWeight.Normal
                            },
                        )
                    },
                    icon = {
                        Icon(
                            imageVector = seccion.icono,
                            contentDescription = null,
                        )
                    },
                    selected = seccion == seleccionada,
                    onClick = { onElegir(seccion) },
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = NavigationDrawerItemDefaults.colors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.onPrimary,
                        selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                        unselectedContainerColor = Color.Transparent,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                )
            }

            if (esAdmin) {
                Spacer(modifier = Modifier.height(10.dp))
                NavigationDrawerItem(
                    label = {
                        Text(
                            text = "Usuarios",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Medium,
                        )
                    },
                    icon = {
                        Icon(
                            imageVector = Icons.Outlined.ManageAccounts,
                            contentDescription = null,
                        )
                    },
                    selected = false,
                    onClick = onUsuarios,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = NavigationDrawerItemDefaults.colors(
                        unselectedContainerColor = Color.Transparent,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        OutlinedButton(
            onClick = {
                onCerrar()
                onSalir()
            },
            shape = RoundedCornerShape(50),
            border = BorderStroke(
                1.dp,
                MaterialTheme.colorScheme.error.copy(alpha = 0.55f),
            ),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.error,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .height(46.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.Logout,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Cerrar sesión",
                fontWeight = FontWeight.SemiBold,
            )
        }

        Text(
            text = "Pastrana S.A.C. · v1.0",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 10.dp),
        )
    }
}

/**
 * Barra inferior: accesos rápidos a las secciones principales y, al centro,
 * la acción principal para tomar la foto del producto.
 */
@Composable
private fun BarraInferior(
    seccionActual: Seccion,
    enFoto: Boolean,
    onSeleccionar: (Seccion) -> Unit,
    onTomarFoto: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 12.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding(),
        ) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(82.dp)
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ItemBarraInferior(
                    seccion = Seccion.CELULARES,
                    seleccionada = !enFoto && seccionActual == Seccion.CELULARES,
                    onClick = { onSeleccionar(Seccion.CELULARES) },
                    modifier = Modifier.weight(1f),
                )
                ItemBarraInferior(
                    seccion = Seccion.BIENES,
                    seleccionada = !enFoto && seccionActual == Seccion.BIENES,
                    onClick = { onSeleccionar(Seccion.BIENES) },
                    modifier = Modifier.weight(1f),
                )

                BotonFoto(
                    activo = enFoto,
                    onClick = onTomarFoto,
                    modifier = Modifier.weight(1.4f),
                )

                ItemBarraInferior(
                    seccion = Seccion.ACCESORIOS,
                    seleccionada = !enFoto && seccionActual == Seccion.ACCESORIOS,
                    onClick = { onSeleccionar(Seccion.ACCESORIOS) },
                    modifier = Modifier.weight(1f),
                )
                ItemBarraInferior(
                    seccion = Seccion.OTROS,
                    seleccionada = !enFoto && seccionActual == Seccion.OTROS,
                    onClick = { onSeleccionar(Seccion.OTROS) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun ItemBarraInferior(
    seccion: Seccion,
    seleccionada: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorTexto = if (seleccionada) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Column(
        modifier = modifier
            .fillMaxHeight()
            .selectable(
                selected = seleccionada,
                onClick = onClick,
                role = Role.Tab,
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .height(30.dp)
                .widthIn(min = 46.dp)
                .background(
                    color = if (seleccionada) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        Color.Transparent
                    },
                    shape = RoundedCornerShape(50),
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = seccion.icono,
                contentDescription = null,
                modifier = Modifier.size(22.dp),
                tint = if (seleccionada) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    colorTexto
                },
            )
        }

        Spacer(modifier = Modifier.height(3.dp))

        Text(
            text = seccion.titulo,
            style = MaterialTheme.typography.labelSmall,
            color = colorTexto,
            fontWeight = if (seleccionada) FontWeight.SemiBold else FontWeight.Normal,
            maxLines = 1,
        )
    }
}

@Composable
private fun BotonFoto(
    activo: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxHeight(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(58.dp)
                .border(
                    width = 2.dp,
                    color = if (activo) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        Color.Transparent
                    },
                    shape = CircleShape,
                )
                .padding(4.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary)
                .clickable(
                    role = Role.Button,
                    onClickLabel = "Escanear",
                    onClick = onClick,
                )
                .semantics {
                    contentDescription = "Escanear"
                },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Outlined.QrCodeScanner,
                contentDescription = null,
                modifier = Modifier.size(28.dp),
                tint = MaterialTheme.colorScheme.onPrimary,
            )
        }

        Spacer(modifier = Modifier.height(3.dp))

        Text(
            text = "Escanear",
            style = MaterialTheme.typography.labelSmall,
            color = if (activo) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            fontWeight = if (activo) FontWeight.SemiBold else FontWeight.Medium,
            maxLines = 1,
        )
    }
}

private data class CodigoLeido(
    val formato: String,
    val valor: String,
    val centroX: Float? = null,
    val centroY: Float? = null,
)

private fun nombreFormatoBarcode(formato: Int): String = when (formato) {
    Barcode.FORMAT_QR_CODE -> "QR"
    Barcode.FORMAT_CODE_128 -> "Code 128"
    Barcode.FORMAT_CODE_39 -> "Code 39"
    Barcode.FORMAT_CODE_93 -> "Code 93"
    Barcode.FORMAT_CODABAR -> "Codabar"
    Barcode.FORMAT_DATA_MATRIX -> "Data Matrix"
    Barcode.FORMAT_EAN_13 -> "EAN-13"
    Barcode.FORMAT_EAN_8 -> "EAN-8"
    Barcode.FORMAT_ITF -> "ITF"
    Barcode.FORMAT_UPC_A -> "UPC-A"
    Barcode.FORMAT_UPC_E -> "UPC-E"
    Barcode.FORMAT_PDF417 -> "PDF417"
    Barcode.FORMAT_AZTEC -> "Aztec"
    else -> "Código"
}

private fun modeloDesdeCodigo(valor: String): String {
    val texto = valor.trim()

    if (texto.startsWith("{")) {
        try {
            val json = JSONObject(texto)
            val claves = listOf(
                "modelo",
                "model",
                "producto",
                "product",
                "nombre",
                "name",
                "imei",
                "sku",
                "codigo",
            )
            claves.forEach { clave ->
                val dato = json.optString(clave)
                if (dato.isNotBlank()) return dato
            }
        } catch (_: Exception) {
            // Si no es un JSON válido, se usa el contenido completo.
        }
    }

    if (texto.startsWith("http://", ignoreCase = true) ||
        texto.startsWith("https://", ignoreCase = true)
    ) {
        val uri = Uri.parse(texto)
        val claves = listOf("modelo", "model", "producto", "product", "imei", "sku", "codigo")
        claves.forEach { clave ->
            val dato = uri.getQueryParameter(clave)
            if (!dato.isNullOrBlank()) return dato
        }
        val ultimo = uri.lastPathSegment
        if (!ultimo.isNullOrBlank()) return ultimo
    }

    return texto
}

@Composable
private fun PantallaFoto(
    categoria: Seccion,
    ciudad: String,
    esAdmin: Boolean,
    permisoCamara: Boolean,
    onPedirPermiso: () -> Unit,
    onAbrirAjustes: () -> Unit,
) {
    if (!permisoCamara) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            val forma = RoundedCornerShape(18.dp)

            Surface(
                shape = forma,
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, forma),
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.PhotoCamera,
                            contentDescription = null,
                            modifier = Modifier.size(32.dp),
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "Permiso de cámara",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Para tomar fotos de los productos, permite el acceso a la cámara.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = onPedirPermiso,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.55f),
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.PhotoCamera,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Permitir cámara")
                    }

                    TextButton(onClick = onAbrirAjustes) {
                        Text("Abrir ajustes")
                    }
                }
            }
        }
    } else {
        ContenidoCamara(categoria, ciudad, esAdmin)
    }
}

@Composable
private fun PantallaFotoProducto(
    productoId: String?,
    permisoCamara: Boolean,
    onPedirPermiso: () -> Unit,
    onAbrirAjustes: () -> Unit,
) {
    if (!permisoCamara) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            val forma = RoundedCornerShape(18.dp)

            Surface(
                shape = forma,
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, forma),
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PhotoCamera,
                        contentDescription = null,
                        modifier = Modifier.size(42.dp),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Permiso de cámara",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Permite la cámara para tomar o cambiar la foto del producto.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = onPedirPermiso,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.PhotoCamera,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Permitir cámara")
                    }
                    TextButton(onClick = onAbrirAjustes) {
                        Text("Abrir ajustes")
                    }
                }
            }
        }
        return
    }

    ContenidoCamaraProducto(productoId)
}

@Composable
private fun ContenidoCamaraProducto(productoId: String?) {
    val contexto = LocalContext.current
    val alcance = rememberCoroutineScope()
    val lifecycleOwner = contexto as LifecycleOwner
    val previewView = remember {
        PreviewView(contexto).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
        }
    }
    val proveedorFuturo = remember { ProcessCameraProvider.getInstance(contexto) }
    val preview = remember { Preview.Builder().build() }
    val capturador = remember {
        ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY)
            .setJpegQuality(100)
            .setFlashMode(ImageCapture.FLASH_MODE_AUTO)
            .build()
    }
    var proveedorCamara by remember { mutableStateOf<ProcessCameraProvider?>(null) }
    var producto by remember { mutableStateOf<Producto?>(null) }
    var cargandoProducto by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var camaraLista by remember { mutableStateOf(false) }
    var capturando by remember { mutableStateOf(false) }
    var mensaje by remember { mutableStateOf<String?>(null) }
    var fotoBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var fotoPendiente by remember { mutableStateOf<File?>(null) }
    var codigosPendientes by remember { mutableStateOf<List<CodigoLeido>>(emptyList()) }
    var subiendoProducto by remember { mutableStateOf(false) }

    LaunchedEffect(productoId) {
        if (productoId == null) {
            error = "No se eligió ningún producto."
            cargandoProducto = false
            return@LaunchedEffect
        }

        try {
            producto = ApiCliente.producto(productoId)
        } catch (fallo: Exception) {
            error = fallo.message ?: "No se pudo cargar el producto."
        } finally {
            cargandoProducto = false
        }
    }

    DisposableEffect(lifecycleOwner) {
        var activo = true
        val ejecutor = ContextCompat.getMainExecutor(contexto)
        val listener = Runnable {
            if (!activo) return@Runnable
            try {
                val proveedor = proveedorFuturo.get()
                proveedorCamara = proveedor
                preview.setSurfaceProvider(previewView.surfaceProvider)
                preview.targetRotation = previewView.display?.rotation ?: 0
                proveedor.unbindAll()
                proveedor.bindToLifecycle(
                    lifecycleOwner,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    capturador,
                )
                camaraLista = true
            } catch (_: Exception) {
                error = "No se pudo iniciar la cámara."
            }
        }

        proveedorFuturo.addListener(listener, ejecutor)

        onDispose {
            activo = false
            proveedorCamara?.unbindAll()
        }
    }

    fun capturar() {
        if (capturando) return
        if (producto == null) return

        try {
            val carpeta = File(contexto.filesDir, "fotos").apply { mkdirs() }
            val archivo = File(carpeta, "producto_${System.currentTimeMillis()}.jpg")
            val opciones = ImageCapture.OutputFileOptions.Builder(archivo).build()

            capturando = true
            error = null
            mensaje = null
            capturador.targetRotation = previewView.display?.rotation ?: 0

            capturador.takePicture(
                opciones,
                ContextCompat.getMainExecutor(contexto),
                object : ImageCapture.OnImageSavedCallback {
                    override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                        capturando = false
                        fotoBitmap = BitmapFactory.decodeFile(archivo.absolutePath)
                        fotoPendiente = archivo
                        codigosPendientes = emptyList()
                        mensaje = null

                        val escaner = BarcodeScanning.getClient()
                        try {
                            val opcionesFoto = BitmapFactory.Options().apply {
                                inSampleSize = 2
                            }
                            val foto = BitmapFactory.decodeFile(
                                archivo.absolutePath,
                                opcionesFoto,
                            )
                            if (foto != null) {
                                val recorte = 0.85f
                                val ancho = (foto.width * recorte).toInt().coerceAtLeast(1)
                                val alto = (foto.height * recorte).toInt().coerceAtLeast(1)
                                val izquierda = (foto.width - ancho) / 2
                                val arriba = (foto.height - alto) / 2
                                val centrada = Bitmap.createBitmap(
                                    foto,
                                    izquierda,
                                    arriba,
                                    ancho,
                                    alto,
                                )
                                val imagen = InputImage.fromBitmap(centrada, 0)
                                escaner.process(imagen)
                                    .addOnSuccessListener { codigos ->
                                        codigosPendientes = codigos.mapNotNull { codigo ->
                                            val valor = codigo.rawValue ?: codigo.displayValue
                                            if (valor.isNullOrBlank()) {
                                                null
                                            } else {
                                                CodigoLeido(
                                                    formato = nombreFormatoBarcode(codigo.format),
                                                    valor = valor.trim(),
                                                )
                                            }
                                        }.distinctBy { codigo -> codigo.valor }
                                    }
                                    .addOnCompleteListener {
                                        escaner.close()
                                    }
                            } else {
                                escaner.close()
                            }
                        } catch (_: Exception) {
                            escaner.close()
                        }
                    }

                    override fun onError(exception: ImageCaptureException) {
                        capturando = false
                        error = "No se pudo guardar la foto. Inténtalo otra vez."
                    }
                },
            )
        } catch (_: Exception) {
            capturando = false
            error = "No se pudo tomar la foto. Inténtalo otra vez."
        }
    }

    fun descartarFotoProducto() {
        fotoPendiente = null
        codigosPendientes = emptyList()
        fotoBitmap = null
        mensaje = null
        error = null
    }

    fun subirFotoProducto() {
        val actual = producto ?: return
        val archivo = fotoPendiente ?: return
        if (subiendoProducto) return

        subiendoProducto = true
        error = null

        alcance.lanzarSiActivo {
            try {
                val codigoDetectado = codigosPendientes
                    .map { codigo -> codigo.valor }
                    .firstOrNull { valor -> valor.filter(Char::isDigit).length == 15 }
                    ?: codigosPendientes.firstOrNull()?.valor

                ApiCliente.subirFoto(
                    archivo = archivo,
                    codigo = codigoDetectado ?: actual.codigo,
                    categoria = actual.categoria,
                    ciudad = actual.ciudad,
                    productoId = actual.id,
                    codigos = codigosPendientes.map { codigo -> codigo.valor },
                )

                codigosPendientes.forEach { codigo ->
                    runCatching {
                        ApiCliente.vincularCodigo(codigo.valor, actual.id)
                    }
                }

                if (codigoDetectado != null && codigoDetectado != actual.codigo) {
                    producto = ApiCliente.actualizarCodigoProducto(actual.id, codigoDetectado)
                    mensaje = "Foto e IMEI actualizados: $codigoDetectado"
                } else {
                    mensaje = "Foto actualizada."
                }
            } catch (fallo: Exception) {
                error = fallo.message ?: "No se pudo subir la foto."
            } finally {
                fotoPendiente = null
                codigosPendientes = emptyList()
                subiendoProducto = false
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 16.dp),
    ) {
        Text(
            text = "Foto del producto",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
        )

        producto?.let { actual ->
            Text(
                text = "${actual.producto} · ${actual.codigo}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(20.dp))
                .background(GrafitoProfundo),
        ) {
            AndroidView(
                factory = { previewView },
                modifier = Modifier.fillMaxSize(),
            )

            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(220.dp)
                    .border(
                        width = 2.dp,
                        color = Color.White.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(18.dp),
                    ),
            )

            fotoBitmap?.let { foto ->
                Image(
                    bitmap = foto.asImageBitmap(),
                    contentDescription = "Foto capturada",
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(12.dp)
                        .size(86.dp)
                        .clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop,
                )
            }

            if (cargandoProducto) {
                Surface(
                    modifier = Modifier.align(Alignment.Center),
                    shape = RoundedCornerShape(50),
                    color = Color.Black.copy(alpha = 0.6f),
                ) {
                    Text(
                        text = "Cargando producto...",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (!capturando && fotoPendiente == null && fotoBitmap == null) {
            Button(
                onClick = { capturar() },
                enabled = camaraLista && !capturando && producto != null,
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.PhotoCamera,
                    contentDescription = null,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (capturando) "Guardando..." else "Capturar foto")
            }
        }

        fotoPendiente?.let {
            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                        RoundedCornerShape(16.dp),
                    ),
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = if (codigosPendientes.isEmpty()) {
                            "Foto capturada"
                        } else {
                            "${codigosPendientes.size} código(s) detectados"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    codigosPendientes.forEach { codigo ->
                        Text(
                            text = "${codigo.formato.uppercase()} · ${codigo.valor}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }

                    if (codigosPendientes.isEmpty()) {
                        Text(
                            text = "No se detectaron códigos. Se cambiará solo la foto.",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedButton(
                            onClick = { descartarFotoProducto() },
                            enabled = !subiendoProducto,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.QrCodeScanner,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("De nuevo")
                        }

                        Button(
                            onClick = { subirFotoProducto() },
                            enabled = !subiendoProducto,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp),
                        ) {
                            if (subiendoProducto) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Outlined.UploadFile,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text("Subir")
                            }
                        }
                    }
                }
            }
        }

        error?.let { texto ->
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = texto,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
            )
        }

        mensaje?.let { texto ->
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = texto,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun ContenidoCamara(categoria: Seccion, ciudad: String, esAdmin: Boolean) {
    var verHistorial by remember { mutableStateOf(false) }
    var categoriaEfectiva by remember(categoria) { mutableStateOf(categoria) }
    BackHandler(enabled = verHistorial) {
        verHistorial = false
    }

    if (verHistorial) {
        HistorialFotos(onCerrar = { verHistorial = false })
        return
    }

    val contexto = LocalContext.current
    val alcance = rememberCoroutineScope()
    val lifecycleOwner = contexto as LifecycleOwner
    val previewView = remember {
        PreviewView(contexto).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
        }
    }
    val proveedorFuturo = remember { ProcessCameraProvider.getInstance(contexto) }
    val preview = remember {
        Preview.Builder()
            .setTargetAspectRatio(AspectRatio.RATIO_4_3)
            .build()
    }
    val capturador = remember {
        ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY)
            .setJpegQuality(100)
            .setFlashMode(ImageCapture.FLASH_MODE_AUTO)
            .setTargetResolution(Size(1600, 1200))
            .build()
    }
    var proveedorCamara by remember { mutableStateOf<ProcessCameraProvider?>(null) }
    var camaraLista by remember { mutableStateOf(false) }
    var capturando by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var ultimaFoto by remember { mutableStateOf<String?>(null) }
    var codigosDetectados by remember { mutableStateOf<List<CodigoLeido>>(emptyList()) }
    var fotoPendiente by remember { mutableStateOf<File?>(null) }
    var codigosPendientes by remember { mutableStateOf<List<CodigoLeido>>(emptyList()) }
    var codigosEncuadre by remember { mutableStateOf<List<CodigoLeido>>(emptyList()) }
    var ultimosCodigosCapturados by remember { mutableStateOf<Set<String>>(emptySet()) }
    var codigosRecientes by remember {
        mutableStateOf<Map<String, Pair<CodigoLeido, Long>>>(emptyMap())
    }
    var ultimoCodigoEnVivo by remember { mutableStateOf(0L) }
    var controlCamara by remember { mutableStateOf<CameraControl?>(null) }
    var analisisActivo by remember { mutableStateOf(true) }
    var subiendoProducto by remember { mutableStateOf(false) }
    var qrError by remember { mutableStateOf<String?>(null) }
    var ultimaClave by remember { mutableStateOf<String?>(null) }
    var ultimoCodigo by remember { mutableStateOf<String?>(null) }
    var ultimoTiempo by remember { mutableStateOf(0L) }
    var sesion by remember { mutableStateOf<SesionEscaneo?>(null) }
    var resultado by remember { mutableStateOf<EscaneoResultado?>(null) }
    var resultadosEscaneo by remember { mutableStateOf<List<EscaneoResultado>>(emptyList()) }
    var erroresEscaneo by remember { mutableStateOf<List<String>>(emptyList()) }
    var mostrarAlertas by remember { mutableStateOf(false) }
    var resumen by remember { mutableStateOf<ResumenEscaneo?>(null) }
    var mostrarResumen by remember { mutableStateOf(false) }
    var mostrarVincular by remember { mutableStateOf(false) }
    var productosCategoria by remember { mutableStateOf<List<Producto>>(emptyList()) }
    var busquedaProducto by remember { mutableStateOf("") }
    var cargandoProductos by remember { mutableStateOf(false) }
    var ajustePendiente by remember { mutableStateOf<Pair<Producto, Int>?>(null) }
    var mensajeConteo by remember { mutableStateOf<String?>(null) }
    var errorComparacion by remember { mutableStateOf<String?>(null) }
    val analisis = remember {
        ImageAnalysis.Builder()
            .setTargetResolution(Size(1280, 960))
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
            .build()
    }
    val opcionesEscaner = remember {
        BarcodeScannerOptions.Builder()
            .setBarcodeFormats(
                Barcode.FORMAT_EAN_13,
                Barcode.FORMAT_EAN_8,
                Barcode.FORMAT_UPC_A,
                Barcode.FORMAT_CODE_128,
                Barcode.FORMAT_CODE_39,
                Barcode.FORMAT_QR_CODE,
            )
            .build()
    }
    val escaner = remember { BarcodeScanning.getClient(opcionesEscaner) }
    val ejecutorAnalisis = remember { Executors.newSingleThreadExecutor() }
    val procesando = remember { AtomicBoolean(false) }

    LaunchedEffect(categoria) {
        try {
            sesion = ApiCliente.iniciarSesionEscaneo(categoria.titulo)
        } catch (fallo: Exception) {
            qrError = fallo.message ?: "No se pudo iniciar el conteo."
        }
    }

    fun procesarLeidos(leidos: List<CodigoLeido>) {
        val principal = leidos.firstOrNull() ?: return
        errorComparacion = null
        mensajeConteo = null
        alcance.lanzarSiActivo {
            try {
                resultado = ApiCliente.compararEscaneo(
                    codigo = principal.valor,
                    formato = principal.formato,
                    codigos = leidos.map { it.valor },
                    sesionId = sesion?.id,
                    ciudad = ciudad,
                    categoria = categoria.titulo,
                )
            } catch (fallo: Exception) {
                errorComparacion = fallo.message ?: "No se pudo comparar con el inventario."
            }
        }
    }

    fun repetirEscaneo() {
        val actual = resultado ?: return
        procesarLeidos(
            listOf(
                CodigoLeido(
                    formato = actual.formato.ifBlank { "OTRO" },
                    valor = actual.codigo,
                ),
            ),
        )
    }

    fun descartarFotoPendiente() {
        analisisActivo = true
        fotoPendiente = null
        codigosPendientes = emptyList()
        codigosEncuadre = emptyList()
        codigosDetectados = emptyList()
        codigosRecientes = emptyMap()
        ultimosCodigosCapturados = emptySet()
        ultimaFoto = null
        resultado = null
        resultadosEscaneo = emptyList()
        erroresEscaneo = emptyList()
        mostrarAlertas = false
        errorComparacion = null
        mensajeConteo = null
        qrError = null
    }

    fun subirProductoPendiente() {
        val archivo = fotoPendiente ?: return
        if (codigosPendientes.isEmpty()) {
            qrError = "No hay códigos detectados. Escanea de nuevo."
            return
        }

        val faltantes = codigosEncuadre.filterNot { delEncuadre ->
            codigosPendientes.any { pendiente ->
                claveCodigo(pendiente.valor) == claveCodigo(delEncuadre.valor)
            }
        }
        if (faltantes.isNotEmpty()) {
            qrError = "Faltan ${faltantes.size} código(s) del encuadre. Escanea de nuevo."
            return
        }

        val codigosParaSubir = codigosPendientes
        val categoriaEnvio = categoriaSegunCodigos(categoria, codigosParaSubir)
        categoriaEfectiva = categoriaEnvio
        subiendoProducto = true
        errorComparacion = null
        mensajeConteo = null
        resultadosEscaneo = emptyList()
        erroresEscaneo = emptyList()
        mostrarAlertas = false

        alcance.lanzarSiActivo {
            try {
                // La categoría se decide por el código de la foto: chip, celular
                // o accesorio/bien. Así no queda pegado a la sección anterior.
                var sesionEnvio = sesion
                if (sesionEnvio?.categoria != categoriaEnvio.titulo) {
                    sesionEnvio = ApiCliente.iniciarSesionEscaneo(categoriaEnvio.titulo)
                    sesion = sesionEnvio
                }

                // Todos los IMEI de la foto pertenecen a la misma caja/celular.
                // El backend los asocia a un solo producto.
                val encontrado = ApiCliente.compararEscaneo(
                    codigo = codigosParaSubir.first().valor,
                    formato = codigosParaSubir.first().formato,
                    codigos = codigosParaSubir.map { codigo -> codigo.valor },
                    sesionId = sesionEnvio?.id,
                    ciudad = ciudad,
                    categoria = categoriaEnvio.titulo,
                )

                val esDuplicado = encontrado.duplicado ||
                    encontrado.accion == "DUPLICADO" ||
                    encontrado.accion == "CONFLICTO"

                resultado = encontrado
                resultadosEscaneo = listOf(encontrado)
                erroresEscaneo = emptyList()

                if (esDuplicado) {
                    mostrarAlertas = true
                    mensajeConteo = encontrado.mensaje
                        ?: "No se subió: el código ya está registrado o no es válido."
                } else {
                    val productoEncontrado = encontrado.producto

                    try {
                        ApiCliente.subirFoto(
                            archivo = archivo,
                            codigo = codigosParaSubir.first().valor,
                            categoria = productoEncontrado?.categoria ?: categoriaEnvio.titulo,
                            ciudad = ciudad,
                            productoId = productoEncontrado?.id,
                            codigos = codigosParaSubir.map { codigo -> codigo.valor },
                        )
                        mensajeConteo = "Se registró la caja con ${codigosParaSubir.size} código(s) y su foto."
                    } catch (fallo: Exception) {
                        errorComparacion = fallo.message
                            ?: "Se registró el conteo, pero no se pudo subir la foto."
                    }
                }
            } catch (fallo: Exception) {
                resultado = null
                resultadosEscaneo = emptyList()
                erroresEscaneo = listOf(fallo.message ?: "No se pudo registrar la caja.")
                mostrarAlertas = true
                errorComparacion = fallo.message ?: "No se pudo comparar con el inventario."
            } finally {
                analisisActivo = true
                fotoPendiente = null
                codigosPendientes = emptyList()
                codigosEncuadre = emptyList()
                codigosDetectados = emptyList()
                codigosRecientes = emptyMap()
                ultimaClave = null
                ultimaFoto = null
                subiendoProducto = false
            }
        }
    }

    fun abrirResumen() {
        val id = sesion?.id
        if (id == null) {
            qrError = "Todavía no se inició el conteo."
            return
        }

        alcance.lanzarSiActivo {
            try {
                resumen = ApiCliente.resumenSesion(id)
                mostrarResumen = true
            } catch (fallo: Exception) {
                qrError = fallo.message ?: "No se pudo cargar el resumen."
            }
        }
    }

    fun nuevoConteo() {
        analisisActivo = true
        resultado = null
        resultadosEscaneo = emptyList()
        erroresEscaneo = emptyList()
        mostrarAlertas = false
        codigosRecientes = emptyMap()
        resumen = null
        mostrarResumen = false
        mostrarVincular = false
        busquedaProducto = ""
        codigosDetectados = emptyList()
        codigosEncuadre = emptyList()
        ultimosCodigosCapturados = emptySet()
        fotoPendiente = null
        codigosPendientes = emptyList()
        subiendoProducto = false
        ultimaFoto = null
        ultimaClave = null
        ultimoCodigo = null
        qrError = null
        mensajeConteo = null
        sesion = null

        alcance.lanzarSiActivo {
            try {
                sesion = ApiCliente.iniciarSesionEscaneo(categoria.titulo)
                mensajeConteo = "Conteo nuevo iniciado."
            } catch (fallo: Exception) {
                qrError = fallo.message ?: "No se pudo iniciar el conteo."
            }
        }
    }

    fun abrirVincular() {
        mostrarVincular = true
        if (productosCategoria.isNotEmpty() || cargandoProductos) return

        cargandoProductos = true
        alcance.lanzarSiActivo {
            try {
                productosCategoria = ApiCliente.productos(
                    categoria = categoria.titulo,
                    limite = 300,
                )
            } catch (fallo: Exception) {
                qrError = fallo.message ?: "No se pudo cargar la lista de productos."
            } finally {
                cargandoProductos = false
            }
        }
    }

    fun vincularCon(producto: Producto) {
        val actual = resultado ?: return
        alcance.lanzarSiActivo {
            try {
                ApiCliente.vincularCodigo(actual.codigo, producto.id)
                mostrarVincular = false
                repetirEscaneo()
            } catch (fallo: Exception) {
                qrError = fallo.message ?: "No se pudo vincular el código."
            }
        }
    }

    fun agregarCon(base: Producto) {
        val actual = resultado ?: return
        alcance.lanzarSiActivo {
            try {
                ApiCliente.agregarEscaneado(
                    codigo = actual.codigo,
                    producto = base.producto,
                    categoria = categoria.titulo,
                    baseId = base.id,
                )
                mostrarVincular = false
                repetirEscaneo()
            } catch (fallo: Exception) {
                qrError = fallo.message ?: "No se pudo agregar el producto."
            }
        }
    }

    fun deshacer() {
        val id = resultado?.id ?: return
        alcance.lanzarSiActivo {
            try {
                ApiCliente.deshacerEscaneo(id)
                resultado = null
                mensajeConteo = "Escaneo deshecho."
                if (mostrarResumen) abrirResumen()
            } catch (fallo: Exception) {
                qrError = fallo.message ?: "No se pudo deshacer el escaneo."
            }
        }
    }

    fun ajustarStock(producto: Producto, cantidad: Int) {
        alcance.lanzarSiActivo {
            try {
                ApiCliente.ajustarStock(producto.id, cantidad)
                ajustePendiente = null
                resultado = null
                mensajeConteo = "Stock ajustado a $cantidad."
                if (mostrarResumen) abrirResumen()
            } catch (fallo: Exception) {
                qrError = fallo.message ?: "No se pudo ajustar el stock."
            }
        }
    }

    DisposableEffect(Unit) {
        analisis.setAnalyzer(ejecutorAnalisis) { imagen ->
            if (!analisisActivo) {
                imagen.close()
            } else if (!procesando.compareAndSet(false, true)) {
                imagen.close()
            } else {
                val mediaImage = imagen.image
                if (mediaImage == null) {
                    procesando.set(false)
                    imagen.close()
                } else {
                    val input = InputImage.fromMediaImage(
                        mediaImage,
                        imagen.imageInfo.rotationDegrees,
                    )

                    escaner.process(input)
                        .addOnSuccessListener { codigos ->
                            qrError = null

                            val leidos = codigos.mapNotNull { codigo ->
                                val valor = codigo.rawValue ?: codigo.displayValue
                                if (valor.isNullOrBlank()) {
                                    null
                                } else {
                                    val centro = centroBarcode(
                                        codigo,
                                        mediaImage.width,
                                        mediaImage.height,
                                    )
                                    CodigoLeido(
                                        formato = nombreFormatoBarcode(codigo.format),
                                        valor = valor,
                                        centroX = centro?.first,
                                        centroY = centro?.second,
                                    )
                                }
                            }

                            val unicos = leidos.distinctBy { codigo -> codigo.valor }
                            val ahora = System.currentTimeMillis()

                            // Se acumulan los códigos vistos durante los
                            // últimos 2.5 s: si una barra se pierde un frame,
                            // no desaparece del conteo de la caja.
                            val recientes = codigosRecientes
                                .filterValues { (_, tiempo) -> ahora - tiempo < 2500 }
                                .toMutableMap()

                            unicos.forEach { codigo ->
                                recientes[claveCodigo(codigo.valor)] = codigo to ahora
                            }
                            if (unicos.isNotEmpty()) {
                                ultimoCodigoEnVivo = ahora
                            }

                            val union = if (
                                unicos.isEmpty() &&
                                ahora - ultimoCodigoEnVivo > 1100
                            ) {
                                emptyList()
                            } else {
                                unirCodigos(
                                    recientes.values.map { (codigo, _) -> codigo },
                                )
                            }
                            val categoriaDetectada = categoriaSegunCodigos(categoria, union)
                            categoriaEfectiva = categoriaDetectada
                            val seleccionados = codigosSegunCategoria(
                                categoriaDetectada,
                                union,
                            )

                            codigosRecientes = if (union.isEmpty()) emptyMap() else recientes

                            if (seleccionados.isNotEmpty()) {
                                val firma = seleccionados
                                    .map { codigo -> claveCodigo(codigo.valor) }
                                    .toSet()
                                val firmaActual = codigosDetectados
                                    .map { codigo -> claveCodigo(codigo.valor) }
                                    .toSet()

                                if (firma != firmaActual) {
                                    codigosDetectados = seleccionados
                                    ultimaClave = seleccionados.first().valor
                                    ultimoCodigo = seleccionados.first().valor
                                    ultimoTiempo = ahora
                                }
                                qrError = null
                            } else {
                                ultimaClave = null
                                codigosDetectados = emptyList()
                            }
                        }
                        .addOnFailureListener {
                            qrError = "No se pudo leer el código. Inténtalo otra vez."
                        }
                        .addOnCompleteListener {
                            procesando.set(false)
                            imagen.close()
                        }
                }
            }
        }

        onDispose {
            analisis.clearAnalyzer()
            escaner.close()
            ejecutorAnalisis.shutdown()
        }
    }

    DisposableEffect(lifecycleOwner) {
        var activo = true
        val ejecutor = ContextCompat.getMainExecutor(contexto)
        val listener = Runnable {
            if (activo) {
                try {
                    val proveedor = proveedorFuturo.get()
                    proveedorCamara = proveedor

                    preview.setSurfaceProvider(previewView.surfaceProvider)
                    preview.targetRotation = previewView.display?.rotation ?: 0

                    proveedor.unbindAll()
                    val camara = proveedor.bindToLifecycle(
                        lifecycleOwner,
                        CameraSelector.DEFAULT_BACK_CAMERA,
                        preview,
                        capturador,
                        analisis,
                    )
                    controlCamara = camara.cameraControl
                    previewView.setOnTouchListener { vista, evento ->
                        if (evento.action == MotionEvent.ACTION_UP) {
                            val punto = previewView.meteringPointFactory
                                .createPoint(evento.x, evento.y)
                            controlCamara?.startFocusAndMetering(
                                FocusMeteringAction.Builder(
                                    punto,
                                    FocusMeteringAction.FLAG_AF or FocusMeteringAction.FLAG_AE,
                                ).build(),
                            )
                            vista.performClick()
                        }
                        true
                    }
                    camaraLista = true
                } catch (_: Exception) {
                    error = "No se pudo iniciar la cámara."
                }
            }
        }

        proveedorFuturo.addListener(listener, ejecutor)

        onDispose {
            activo = false
            previewView.setOnTouchListener(null)
            controlCamara = null
            proveedorCamara?.unbindAll()
        }
    }

    fun capturar() {
        if (capturando) return

        val codigosDelEncuadre = codigosDetectados
        try {
            val carpeta = File(contexto.filesDir, "fotos").apply { mkdirs() }
            val archivo = File(carpeta, "producto_${System.currentTimeMillis()}.jpg")
            val opciones = ImageCapture.OutputFileOptions.Builder(archivo).build()

            capturando = true
            analisisActivo = false
            error = null
            ultimaFoto = null
            resultadosEscaneo = emptyList()
            erroresEscaneo = emptyList()
            mostrarAlertas = false
            codigosEncuadre = codigosDelEncuadre
            ultimosCodigosCapturados = codigosDelEncuadre
                .map { codigo -> claveCodigo(codigo.valor) }
                .toSet()

            capturador.targetRotation = previewView.display?.rotation ?: 0

            capturador.takePicture(
                opciones,
                ContextCompat.getMainExecutor(contexto),
                object : ImageCapture.OnImageSavedCallback {
                    override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                        ultimaFoto = archivo.absolutePath

                        // Se analiza la foto completa y también rotada. Así
                        // se detectan códigos que en vivo no alcanzaron a leerse
                        // o que quedaron de lado en la captura.
                        mensajeConteo = "Verificando los códigos de la captura..."
                        val escanerFoto = BarcodeScanning.getClient(opcionesEscaner)
                        try {
                            val opcionesFoto = BitmapFactory.Options().apply {
                                inSampleSize = 1
                            }
                            val foto = BitmapFactory.decodeFile(archivo.absolutePath, opcionesFoto)
                            if (foto == null) {
                                escanerFoto.close()
                                capturando = false
                                analisisActivo = true
                                ultimaFoto = null
                                ultimosCodigosCapturados = emptySet()
                                error = "No se pudo leer la foto. Inténtalo otra vez."
                            } else {
                                val variantes = mutableListOf(foto)
                                listOf(90, 180, 270).forEach { grados ->
                                    val matriz = Matrix().apply { postRotate(grados.toFloat()) }
                                    variantes += Bitmap.createBitmap(
                                        foto,
                                        0,
                                        0,
                                        foto.width,
                                        foto.height,
                                        matriz,
                                        true,
                                    )
                                }

                                val encontrados = mutableListOf<CodigoLeido>()
                                var indiceVariante = 0

                                fun completarAnalisis(base: List<CodigoLeido>) {
                                    val unidos = unirCodigos(base + codigosDelEncuadre)
                                    val categoriaFinal = categoriaSegunCodigos(categoria, unidos)
                                    categoriaEfectiva = categoriaFinal
                                    val leidos = codigosSegunCategoria(
                                        categoriaFinal,
                                        unidos,
                                    )

                                    codigosDetectados = leidos
                                    codigosPendientes = leidos
                                    ultimosCodigosCapturados = leidos
                                        .map { codigo -> claveCodigo(codigo.valor) }
                                        .toSet()
                                    fotoPendiente = archivo
                                    resultado = null
                                    capturando = false
                                    mensajeConteo = if (leidos.isEmpty()) {
                                        "No se detectaron códigos en la captura. Escanea de nuevo."
                                    } else {
                                        "${leidos.size} código(s) detectados. Revisa que no falte ninguno."
                                    }

                                    escanerFoto.close()
                                    variantes.forEach { variante ->
                                        if (variante !== foto) variante.recycle()
                                    }
                                    foto.recycle()
                                }

                                fun finalizarAnalisisConTexto() {
                                    mensajeConteo = "Verificando texto de la captura..."
                                    val reconocedor = TextRecognition.getClient(
                                        TextRecognizerOptions.DEFAULT_OPTIONS,
                                    )
                                    reconocedor.process(
                                        InputImage.fromFilePath(
                                            contexto,
                                            Uri.fromFile(archivo),
                                        ),
                                    )
                                        .addOnSuccessListener { texto ->
                                            completarAnalisis(
                                                encontrados + extraerCodigosDeTexto(texto.text),
                                            )
                                        }
                                        .addOnFailureListener {
                                            completarAnalisis(encontrados)
                                        }
                                        .addOnCompleteListener {
                                            reconocedor.close()
                                        }
                                }

                                fun finalizarAnalisis() {
                                    // Une lo leído en la captura con lo que la
                                    // cámara ya había detectado en vivo.
                                    val leidos = (encontrados + codigosDelEncuadre)
                                        .distinctBy { codigo -> codigo.valor }

                                    codigosDetectados = leidos
                                    codigosPendientes = leidos
                                    ultimosCodigosCapturados = leidos
                                        .map { codigo -> claveCodigo(codigo.valor) }
                                        .toSet()
                                    fotoPendiente = archivo
                                    resultado = null
                                    capturando = false
                                    mensajeConteo = if (leidos.isEmpty()) {
                                        "No se detectaron códigos en la captura. Escanea de nuevo."
                                    } else {
                                        "${leidos.size} código(s) verificados en la captura."
                                    }

                                    escanerFoto.close()
                                    variantes.forEach { variante ->
                                        if (variante !== foto) variante.recycle()
                                    }
                                    foto.recycle()
                                }

                                fun procesarSiguienteVariante() {
                                    if (indiceVariante >= variantes.size) {
                                        finalizarAnalisisConTexto()
                                        return
                                    }

                                    val actual = variantes[indiceVariante]
                                    indiceVariante += 1
                                    escanerFoto.process(InputImage.fromBitmap(actual, 0))
                                        .addOnSuccessListener { codigos ->
                                            codigos.forEach { codigo ->
                                                val valor = codigo.rawValue ?: codigo.displayValue
                                                if (!valor.isNullOrBlank()) {
                                                    val centro = centroBarcode(
                                                        codigo,
                                                        actual.width,
                                                        actual.height,
                                                    )
                                                    encontrados += CodigoLeido(
                                                        formato = nombreFormatoBarcode(codigo.format),
                                                        valor = valor.trim(),
                                                        centroX = centro?.first,
                                                        centroY = centro?.second,
                                                    )
                                                }
                                            }
                                        }
                                        .addOnCompleteListener {
                                            procesarSiguienteVariante()
                                        }
                                }

                                procesarSiguienteVariante()
                            }
                        } catch (_: Exception) {
                            escanerFoto.close()
                            capturando = false
                            analisisActivo = true
                            ultimaFoto = null
                            ultimosCodigosCapturados = emptySet()
                            error = "No se pudo procesar la foto. Inténtalo otra vez."
                        }
                    }

                    override fun onError(exception: ImageCaptureException) {
                        capturando = false
                        analisisActivo = true
                        ultimosCodigosCapturados = emptySet()
                        error = "No se pudo guardar la foto. Inténtalo otra vez."
                    }
                },
            )
        } catch (_: Exception) {
            capturando = false
            analisisActivo = true
            ultimosCodigosCapturados = emptySet()
            error = "No se pudo tomar la foto. Inténtalo otra vez."
        }
    }

    LaunchedEffect(camaraLista, codigosDetectados, fotoPendiente, capturando) {
        if (!camaraLista || capturando || fotoPendiente != null) return@LaunchedEffect

        val actuales = codigosDetectados
        if (actuales.isEmpty()) return@LaunchedEffect

        // Un producto puede tener 1 código o una caja hasta 8. No se
        // bloquea por cantidad: se espera a que el encuadre se estabilice.
        val firma = actuales.map { codigo -> codigo.valor }.toSet()
        if (firma == ultimosCodigosCapturados) return@LaunchedEffect

        // Espera a que el encuadre se estabilice y toma la foto solo.
        // Entre 1 y 2 segundos permite acumular varias barras sin tanta espera.
        delay(1600)

        if (
            camaraLista &&
            !capturando &&
            fotoPendiente == null &&
            codigosDetectados.map { codigo -> codigo.valor }.toSet() == firma
        ) {
            resultado = null
            capturar()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = when (categoriaEfectiva) {
                    Seccion.CELULARES -> "Escanea la caja"
                    Seccion.OTROS -> "Escanea el producto"
                    else -> "Escanea el producto"
                },
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )

            OutlinedButton(
                onClick = { abrirResumen() },
                shape = RoundedCornerShape(50),
                contentPadding = PaddingValues(horizontal = 10.dp),
            ) {
                Text("Resumen")
            }

            Spacer(modifier = Modifier.width(6.dp))

            OutlinedButton(
                onClick = { verHistorial = true },
                shape = RoundedCornerShape(50),
                contentPadding = PaddingValues(horizontal = 10.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.PhotoLibrary,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
            }
        }

        if (ciudad.isNotBlank()) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Ciudad / tienda: $ciudad",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Text(
            text = when (categoriaEfectiva) {
                Seccion.CELULARES ->
                    "Enfoca una sola caja. La foto se toma sola y se guardan todos los códigos visibles."
                Seccion.OTROS ->
                    "Enfoca el código de barras o etiqueta del producto. Se acepta cualquier producto."
                else ->
                    "Enfoca el código de barras o etiqueta del artículo. Se tomará un solo código."
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(20.dp))
                .background(GrafitoProfundo),
        ) {
            val archivoFotoMostrada = fotoPendiente ?: ultimaFoto?.let { File(it) }
            val fotoMostrada = remember(archivoFotoMostrada) {
                archivoFotoMostrada?.let { archivo ->
                    val opciones = BitmapFactory.Options().apply { inSampleSize = 2 }
                    BitmapFactory.decodeFile(archivo.absolutePath, opciones)?.asImageBitmap()
                }
            }

            AndroidView(
                factory = { previewView },
                modifier = Modifier.fillMaxSize(),
            )

            fotoMostrada?.let { foto ->
                Image(
                    bitmap = foto,
                    contentDescription = "Foto capturada",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black),
                )
            }

            Surface(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp),
                shape = RoundedCornerShape(50),
                color = Color.Black.copy(alpha = 0.55f),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .background(Plata, CircleShape),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = when {
                            fotoPendiente != null || ultimaFoto != null -> "Captura lista"
                            codigosDetectados.size > 1 -> "${codigosDetectados.size} códigos detectados"
                            codigosDetectados.size == 1 -> "Código detectado"
                            else -> "Buscando código..."
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                    )
                }
            }

            Surface(
                onClick = {
                    descartarFotoPendiente()
                    ultimaClave = null
                    ultimoCodigo = null
                },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp),
                shape = RoundedCornerShape(50),
                color = Color.Black.copy(alpha = 0.55f),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.QrCodeScanner,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = Color.White,
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "Escanear",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                    )
                }
            }

            if (archivoFotoMostrada == null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(220.dp)
                        .border(
                            width = 2.dp,
                            color = Color.White.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(18.dp),
                        ),
                )
            }

            if (!camaraLista && error == null) {
                Surface(
                    modifier = Modifier.align(Alignment.Center),
                    shape = RoundedCornerShape(50),
                    color = Color.Black.copy(alpha = 0.6f),
                ) {
                    Text(
                        text = "Preparando cámara...",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    )
                }
            }

            val mensaje = error ?: if (ultimaFoto != null && codigosDetectados.isEmpty()) {
                "Foto guardada"
            } else {
                null
            }
            if (mensaje != null) {
                val esError = error != null

                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(12.dp),
                    shape = RoundedCornerShape(50),
                    color = if (esError) {
                        MaterialTheme.colorScheme.errorContainer
                    } else {
                        MaterialTheme.colorScheme.primaryContainer
                    },
                ) {
                    Text(
                        text = mensaje,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (esError) {
                            MaterialTheme.colorScheme.onErrorContainer
                        } else {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        },
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        fotoPendiente?.let {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                        RoundedCornerShape(16.dp),
                    ),
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = when {
                            codigosPendientes.isEmpty() -> "Foto capturada"
                            categoriaEfectiva == Seccion.OTROS &&
                                codigosPendientes.any { codigo -> esIccidPeru(codigo.valor) } ->
                                "ICCID detectado"
                            categoriaEfectiva != Seccion.CELULARES -> "Código detectado"
                            else -> "${codigosPendientes.size} código(s) detectados"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    codigosPendientes.forEach { codigo ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = "Código detectado",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(15.dp),
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "${tipoCodigoLegible(codigo)} · ${codigo.valor}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                    }

                    if (codigosPendientes.isEmpty()) {
                        Text(
                            text = "No se detectaron códigos. Escanea de nuevo.",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    } else {
                        Text(
                            text = when (categoriaEfectiva) {
                                Seccion.CELULARES ->
                                    "Se detectaron ${codigosPendientes.size} código(s). Revisa que no falte ninguno si la caja trae más."
                                Seccion.OTROS ->
                                    if (codigosPendientes.any { codigo -> esIccidPeru(codigo.valor) }) {
                                        "ICCID validado. Solo se registrará este chip."
                                    } else {
                                        "Código validado. Se registrará este producto."
                                    }
                                else ->
                                    "Código validado. Solo se registrará este artículo."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedButton(
                            onClick = { descartarFotoPendiente() },
                            enabled = !subiendoProducto,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.QrCodeScanner,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("De nuevo")
                        }

                        Button(
                            onClick = { subirProductoPendiente() },
                            enabled = codigosPendientes.isNotEmpty() && !subiendoProducto,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp),
                        ) {
                            if (subiendoProducto) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Outlined.UploadFile,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text("Subir")
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
        }

        resultado?.let { actual ->
            TarjetaResultadoEscaneo(
                resultado = actual,
                esAdmin = esAdmin,
                onDeshacer = { deshacer() },
                onVincular = { abrirVincular() },
                onAjustar = { producto, cantidad ->
                    ajustePendiente = producto to cantidad
                },
                onResumen = { abrirResumen() },
            )
            Spacer(modifier = Modifier.height(10.dp))
        }

        val hayAlertaDuplicado = resultadosEscaneo.any { item ->
            item.duplicado || item.accion == "CONFLICTO"
        }

        if (hayAlertaDuplicado || erroresEscaneo.isNotEmpty()) {
            OutlinedButton(
                onClick = { mostrarAlertas = true },
                shape = RoundedCornerShape(50),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(
                    imageVector = Icons.Outlined.QrCodeScanner,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    "Ver alertas (${resultadosEscaneo.size + erroresEscaneo.size})",
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        errorComparacion?.let { mensaje ->
            Text(
                text = mensaje,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(6.dp))
        }

        mensajeConteo?.let { mensaje ->
            Text(
                text = mensaje,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(6.dp))
        }

        if (!capturando && fotoPendiente == null && ultimaFoto == null) {
            Button(
                onClick = { capturar() },
                enabled = camaraLista && !capturando,
                shape = RoundedCornerShape(50),
                border = BorderStroke(
                    1.dp,
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.55f),
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.PhotoCamera,
                    contentDescription = null,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (capturando) "Enfocando..." else "Capturar ahora",
                    maxLines = 1,
                )
            }
        }

        qrError?.let { texto ->
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = texto,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
    }

    if (mostrarAlertas) {
        DialogoApp(
            onDismissRequest = { mostrarAlertas = false },
            title = {
                Text(
                    if (resultadosEscaneo.any { item ->
                            item.duplicado || item.accion == "CONFLICTO"
                        }
                    ) {
                        "Código duplicado o inválido"
                    } else {
                        "No se pudo registrar"
                    },
                )
            },
            text = {
                Column {
                    Text(
                        text = if (resultadosEscaneo.isEmpty()) {
                            "No se pudo registrar ningún código."
                        } else {
                            "Se procesaron ${resultadosEscaneo.size} código(s)."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    if (resultadosEscaneo.any { item ->
                            item.duplicado || item.accion == "CONFLICTO"
                        }
                    ) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(10.dp),
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.Top,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(7.dp))
                                Text(
                                    text = "Uno o más códigos ya están registrados o no son válidos. No se subió la caja para evitar duplicados.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    LazyColumn(modifier = Modifier.heightIn(max = 380.dp)) {
                        itemsLista(resultadosEscaneo) { item ->
                            val esError = accionConError(item.accion)
                            val esAdvertencia = accionConAdvertencia(item.accion)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 5.dp),
                                verticalAlignment = Alignment.Top,
                            ) {
                                Icon(
                                    imageVector = when {
                                        esError -> Icons.Filled.Close
                                        esAdvertencia -> Icons.Outlined.Warning
                                        else -> Icons.Filled.Check
                                    },
                                    contentDescription = null,
                                    tint = when {
                                        esError -> MaterialTheme.colorScheme.error
                                        esAdvertencia -> Color(0xFFB26A00)
                                        else -> MaterialTheme.colorScheme.primary
                                    },
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(7.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.codigo,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    Text(
                                        text = mensajeAlertaEscaneo(item),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = when {
                                            esError -> MaterialTheme.colorScheme.error
                                            esAdvertencia -> Color(0xFF8A5D00)
                                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                    )
                                }
                            }
                        }

                        itemsLista(erroresEscaneo) { error ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 5.dp),
                                verticalAlignment = Alignment.Top,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(7.dp))
                                Text(
                                    text = error,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { mostrarAlertas = false }) {
                    Text("Entendido")
                }
            },
        )
    }

    if (mostrarResumen) {
        resumen?.let { actual ->
            DialogoApp(
                onDismissRequest = { mostrarResumen = false },
                title = { Text("Resumen del conteo") },
                text = {
                    Column {
                        Text(
                            text = "Escaneados: ${actual.totalEscaneado} de ${actual.totalEsperado}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = "Grupos con faltantes: ${actual.faltantes} · con excedentes: ${actual.sobrantes}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        if (actual.grupos.isEmpty()) {
                            Text(
                                text = "Todavía no hay productos para comparar.",
                                style = MaterialTheme.typography.bodySmall,
                            )
                        } else {
                            LazyColumn(modifier = Modifier.heightIn(max = 360.dp)) {
                                itemsLista(actual.grupos) { grupo ->
                                    FilaResumenConteo(grupo)
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { mostrarResumen = false }) {
                        Text("Cerrar")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            mostrarResumen = false
                            nuevoConteo()
                        },
                    ) {
                        Text("Nuevo conteo")
                    }
                },
            )
        }
    }

    if (mostrarVincular) {
        resultado?.let { actual ->
            val sugerencias = actual.sugerencias
            val termino = busquedaProducto.trim().lowercase()
            val opciones = (sugerencias + productosCategoria)
                .distinctBy { producto -> producto.id }
                .filter { producto ->
                    termino.isBlank() ||
                        producto.producto.lowercase().contains(termino) ||
                        producto.codigo.lowercase().contains(termino)
                }
                .take(80)

            DialogoApp(
                onDismissRequest = { mostrarVincular = false },
                title = { Text("Vincular código") },
                text = {
                    Column {
                        Text(
                            text = "Código: ${actual.codigo}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = "Elige a qué producto pertenece. Si es un IMEI nuevo, usa “Agregar nuevo” en el modelo que corresponda.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = busquedaProducto,
                            onValueChange = { busquedaProducto = it },
                            label = { Text("Buscar producto") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        if (cargandoProductos) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp))
                        } else if (opciones.isEmpty()) {
                            Text(
                                text = "No hay coincidencias. Revisa el nombre o crea el producto desde Cargar productos.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        } else {
                            LazyColumn(modifier = Modifier.heightIn(max = 340.dp)) {
                                itemsLista(opciones, key = { producto -> producto.id }) { producto ->
                                    FilaProductoVinculo(
                                        producto = producto,
                                        permiteAgregar = esAdmin && producto.categoria == "Celulares",
                                        onVincular = { vincularCon(producto) },
                                        onAgregar = { agregarCon(producto) },
                                    )
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { mostrarVincular = false }) {
                        Text("Cancelar")
                    }
                },
            )
        }
    }

    ajustePendiente?.let { (producto, cantidad) ->
        DialogoApp(
            onDismissRequest = { ajustePendiente = null },
            title = { Text("Ajustar stock") },
            text = {
                Text(
                    text = "¿Cambiar el stock actual de \"${producto.producto}\" de ${producto.stockActual} a $cantidad?",
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            confirmButton = {
                TextButton(onClick = { ajustarStock(producto, cantidad) }) {
                    Text("Sí, ajustar")
                }
            },
            dismissButton = {
                TextButton(onClick = { ajustePendiente = null }) {
                    Text("Cancelar")
                }
            },
        )
    }
}

private fun claveCodigo(valor: String): String {
    return valor
        .uppercase()
        .replace(Regex("[^A-Z0-9]"), "")
}

private fun centroBarcode(codigo: Barcode, ancho: Int, alto: Int): Pair<Float, Float>? {
    val caja = codigo.boundingBox ?: return null
    if (ancho <= 0 || alto <= 0) return null
    return ((caja.left + caja.right) / 2f / ancho).coerceIn(0f, 1f) to
        ((caja.top + caja.bottom) / 2f / alto).coerceIn(0f, 1f)
}

private fun distanciaCentro(codigo: CodigoLeido): Float {
    val x = codigo.centroX ?: return 10f
    val y = codigo.centroY ?: return 10f
    return (x - 0.5f) * (x - 0.5f) + (y - 0.5f) * (y - 0.5f)
}

private fun esIccidPeru(valor: String): Boolean {
    return Regex("^8951\\d{15}$").matches(claveCodigo(valor))
}

private fun operadorIccidPeru(valor: String): String? {
    val limpio = claveCodigo(valor)
    if (!Regex("^8951\\d{15}$").matches(limpio)) return null
    return when {
        limpio.startsWith("895115") -> "BITEL"
        limpio.startsWith("895110") -> "CLARO"
        limpio.startsWith("895106") -> "MOVISTAR"
        limpio.startsWith("895117") -> "ENTEL"
        else -> "SIM"
    }
}

private fun categoriaSegunCodigos(
    categoriaBase: Seccion,
    codigos: List<CodigoLeido>,
): Seccion {
    if (codigos.any { codigo -> esIccidPeru(codigo.valor) }) {
        return Seccion.OTROS
    }

    if (codigos.any { codigo ->
            val limpio = claveCodigo(codigo.valor)
            Regex("^\\d{15}$").matches(limpio) && luhnValido(limpio)
        }
    ) {
        return Seccion.CELULARES
    }

    return categoriaBase
}

private fun codigosSegunCategoria(
    categoria: Seccion,
    codigos: List<CodigoLeido>,
): List<CodigoLeido> {
    if (categoria == Seccion.CELULARES) return codigos

    // El escáner no debe quedar encerrado en la sección desde la que se abrió.
    // Desde "Otros" también se pueden leer celulares, accesorios o cualquier
    // código válido; la categoría real se deduce al analizar los códigos.
    val validos = codigos.filter { codigo -> codigoValido(codigo) }

    if (validos.isEmpty()) return emptyList()
    return listOf(validos.minByOrNull { codigo -> distanciaCentro(codigo) } ?: validos.first())
}

private fun gtinValido(valor: String): Boolean {
    if (!Regex("^\\d{8}$|^\\d{12}$|^\\d{13}$").matches(valor)) return false

    var suma = 0
    var peso = 3
    for (indice in valor.lastIndex - 1 downTo 0) {
        suma += (valor[indice] - '0') * peso
        peso = if (peso == 3) 1 else 3
    }

    val verificador = (10 - suma % 10) % 10
    return verificador == (valor.last() - '0')
}

private fun luhnValido(valor: String): Boolean {
    if (!Regex("^\\d{15}$").matches(valor)) return false

    var suma = 0
    for (indice in valor.indices.reversed()) {
        var digito = valor[indice] - '0'
        if ((valor.lastIndex - indice) % 2 == 1) {
            digito *= 2
            if (digito > 9) digito -= 9
        }
        suma += digito
    }

    return suma % 10 == 0
}

private fun esEan13(valor: String): Boolean {
    return Regex("^\\d{13}$").matches(valor)
}

private fun codigoValido(codigo: CodigoLeido): Boolean {
    val limpio = claveCodigo(codigo.valor)
    return when {
        esEan13(limpio) -> gtinValido(limpio)
        // Los IMEI de 15 dígitos se dejan pasar para que el servidor
        // devuelva el error de checksum y no se pierda la alerta.
        Regex("^\\d{15}$").matches(limpio) -> true
        Regex("^\\d{12}$").matches(limpio) -> gtinValido(limpio)
        Regex("^\\d{8}$").matches(limpio) -> gtinValido(limpio)
        else -> limpio.isNotBlank()
    }
}

private fun unirCodigos(codigos: List<CodigoLeido>): List<CodigoLeido> {
    val validos = codigos.filter { codigo -> codigoValido(codigo) }
    val conteo = validos.groupingBy { codigo -> claveCodigo(codigo.valor) }.eachCount()

    val unicos = validos.fold(mutableListOf<CodigoLeido>()) { acumulados, codigo ->
        val clave = claveCodigo(codigo.valor)
        if (clave.isNotBlank() &&
            acumulados.none { existente -> claveCodigo(existente.valor) == clave }
        ) {
            acumulados += codigo
        }
        acumulados
    }

    // Regla de caja de celular: un solo EAN-13 válido por lectura.
    val eanElegido = unicos
        .filter { codigo -> esEan13(claveCodigo(codigo.valor)) }
        .maxWithOrNull(
            compareBy<CodigoLeido> { codigo ->
                conteo[claveCodigo(codigo.valor)] ?: 0
            }.thenBy { codigo ->
                // Si hay empate, preferimos una lectura real de barras
                // sobre una lectura OCR.
                if (codigo.formato.contains("OCR", ignoreCase = true)) 0 else 1
            },
        )
        ?.let { codigo -> claveCodigo(codigo.valor) }

    return unicos.filter { codigo ->
        val clave = claveCodigo(codigo.valor)
        !esEan13(clave) || clave == eanElegido
    }
}

private fun extraerCodigosDeTexto(texto: String): List<CodigoLeido> {
    val limpio = texto
        .replace('\n', ' ')
        .replace('\r', ' ')
        .replace(Regex("\\s+"), " ")
    val encontrados = mutableListOf<CodigoLeido>()

    fun agregar(valor: String, formato: String) {
        val normalizado = valor.trim().uppercase()
        val clave = claveCodigo(normalizado)
        if (clave.isNotBlank() &&
            encontrados.none { codigo -> claveCodigo(codigo.valor) == clave }
        ) {
            encontrados += CodigoLeido(formato = formato, valor = normalizado)
        }
    }

    val patronIccid = Regex("""\b(8951\d{15})\b""")
    val patronImei = Regex("""(?i)\bIMEI\s*[12]?\s*[:#-]?\s*(\d{15})\b""")
    val patronSerie = Regex("""(?i)\bS(?:ERIE|/N|N)\s*[:#-]?\s*([A-Z0-9][A-Z0-9-]{5,24})\b""")
    val patronQuince = Regex("""\b\d{15}\b""")

    patronIccid.findAll(limpio).forEach { coincidencia ->
        agregar(coincidencia.groupValues[1], "OCR ICCID")
    }
    patronImei.findAll(limpio).forEach { coincidencia ->
        agregar(coincidencia.groupValues[1], "OCR IMEI")
    }
    patronSerie.findAll(limpio).forEach { coincidencia ->
        agregar(coincidencia.groupValues[1], "OCR S/N")
    }
    patronQuince.findAll(limpio).forEach { coincidencia ->
        agregar(coincidencia.value, "OCR")
    }

    return encontrados
}

private fun esImeiCodigo(codigo: CodigoLeido): Boolean {
    val limpio = codigo.valor.replace(Regex("[\\s-]"), "")
    return Regex("^\\d{15}$").matches(limpio)
}

private fun tipoCodigoLegible(codigo: CodigoLeido): String {
    val limpio = claveCodigo(codigo.valor)
    return when {
        esIccidPeru(limpio) -> {
            val operador = operadorIccidPeru(limpio)
            if (operador == null) "ICCID" else "ICCID · $operador"
        }
        Regex("^\\d{15}$").matches(limpio) -> "IMEI"
        Regex("^\\d{13}$").matches(limpio) -> "EAN-13"
        Regex("^\\d{8}$").matches(limpio) -> "EAN-8"
        Regex("^\\d{12}$").matches(limpio) -> "UPC-A"
        codigo.formato.contains("QR", ignoreCase = true) -> "QR"
        else -> "S/N"
    }
}

private fun advertenciaCodigosCelular(codigos: List<CodigoLeido>): String? {
    if (codigos.isEmpty()) return null

    if (codigos.size < 2) {
        val tipo = tipoCodigoLegible(codigos.first())
        return "Faltan códigos: solo 1 detectado ($tipo). Acerca o enfoca mejor los IMEI."
    }

    if (codigos.none { codigo -> esImeiCodigo(codigo) }) {
        return "No se detectó IMEI. Revisa que los IMEI estén enfocados y vuelve a capturar."
    }

    return null
}

private fun accionConError(accion: String): Boolean {
    return accion in setOf(
        "DUPLICADO",
        "NO_REGISTRADO",
        "OTRO_MODELO",
        "OTRA_CATEGORIA",
        "CONFLICTO",
        "PARCIAL",
        "IMEI_INVALIDO",
        "LIMITE_CODIGOS",
    )
}

private fun accionConAdvertencia(accion: String): Boolean {
    return accion in setOf(
        "NUEVO",
        "EXCEDE",
        "DIFERENCIA",
    )
}

private fun mensajeAlertaEscaneo(resultado: EscaneoResultado): String {
    if (!resultado.mensaje.isNullOrBlank()) return resultado.mensaje

    return when (resultado.accion) {
        "DUPLICADO" -> {
            val producto = resultado.producto?.producto
            if (producto.isNullOrBlank()) {
                "IMEI/código ya registrado o escaneado. No se sumó otra unidad."
            } else {
                "IMEI/código ya registrado en \"$producto\". No se sumó otra unidad."
            }
        }
        "NO_REGISTRADO" -> "Código no registrado en el inventario."
        "OTRO_MODELO" -> "IMEI de otro modelo. No corresponde a este conteo."
        "OTRA_CATEGORIA" -> "Producto de otra categoría."
        "EXCEDE" -> "Se escaneó más de lo que decía el Excel. Se registró igual; el admin verá lo que excede."
        "DIFERENCIA" -> "El producto no tenía stock en el Excel. Se registró igual como diferencia."
        "EN_STOCK" -> "Correcto: coincide con el stock."
        "EN_PROGRESO" -> "Registrado. Faltan ${resultado.restantes}."
        "NUEVO" -> "No estaba en el Excel. Se creó un solo producto nuevo con todos los IMEI de la caja."
        "CONFLICTO" -> "Los IMEI de esta caja ya pertenecen a productos distintos. No se asociaron."
        "PARCIAL" -> "Un código parece incompleto. Escanea el código completo."
        "IMEI_INVALIDO" -> "El IMEI no es válido. Revisa que tenga 15 dígitos."
        "LIMITE_CODIGOS" -> "El producto alcanzó el máximo de 8 códigos."
        "SERVICIO" -> "Servicio: no suma stock físico."
        else -> "Registrado."
    }
}

@Composable
private fun TarjetaResultadoEscaneo(
    resultado: EscaneoResultado,
    esAdmin: Boolean,
    onDeshacer: () -> Unit,
    onVincular: () -> Unit,
    onAjustar: (Producto, Int) -> Unit,
    onResumen: () -> Unit,
) {
    val producto = resultado.producto
    val forma = RoundedCornerShape(16.dp)
    val color = when (resultado.accion) {
        "DUPLICADO", "PARCIAL", "IMEI_INVALIDO", "LIMITE_CODIGOS" ->
            MaterialTheme.colorScheme.errorContainer
        "NO_REGISTRADO", "OTRO_MODELO", "OTRA_CATEGORIA", "CONFLICTO" ->
            MaterialTheme.colorScheme.errorContainer
        else -> MaterialTheme.colorScheme.primaryContainer
    }

    Surface(
        shape = forma,
        color = color,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, forma),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = producto?.producto ?: "Código no registrado",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = when (resultado.accion) {
                        "EN_STOCK" -> "Completo"
                        "EN_PROGRESO" -> "En conteo"
                        "EXCEDE" -> "Más que Excel"
                        "DIFERENCIA" -> "Sin stock Excel"
                        "DUPLICADO" -> "Ya escaneado"
                        "PARCIAL" -> "Código incompleto"
                        "IMEI_INVALIDO" -> "IMEI inválido"
                        "LIMITE_CODIGOS" -> "Límite 8"
                        "SERVICIO" -> "Servicio"
                        "OTRO_MODELO" -> "Otro modelo"
                        "OTRA_CATEGORIA" -> "Otra categoría"
                        "NUEVO" -> "Nuevo / raro"
                        "CONFLICTO" -> "IMEI en conflicto"
                        else -> "Vincular"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }

            Spacer(modifier = Modifier.height(3.dp))

            Text(
                text = "${resultado.codigo} · ${resultado.tipoCodigo.uppercase()}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (resultado.codigosProducto > 0) {
                Text(
                    text = "${resultado.codigosProducto}/${resultado.maxCodigos} códigos",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            resultado.mensaje?.takeIf { it.isNotBlank() }?.let { mensaje ->
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = mensaje,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.SemiBold,
                )
            }

            if (
                producto != null &&
                producto.tipo != "servicio" &&
                resultado.accion != "NUEVO"
            ) {
                Spacer(modifier = Modifier.height(5.dp))
                Text(
                    text = "Escaneados: ${resultado.escaneados} / Stock: ${resultado.esperado}",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = when {
                        resultado.duplicado -> "Ya lo escaneaste; no suma otra unidad."
                        resultado.restantes > 0 -> "Faltan ${resultado.restantes} por escanear."
                        resultado.restantes < 0 -> "Hay más escaneados que en el Excel. Se registró igual para que el admin vea la diferencia."
                        else -> "Coincide con el stock."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else if (resultado.accion == "NUEVO") {
                Text(
                    text = "No estaba en el Excel. Se creó un solo producto nuevo con todos los IMEI de la caja.",
                    style = MaterialTheme.typography.bodySmall,
                )
            } else if (resultado.accion == "CONFLICTO") {
                Text(
                    text = "Los IMEI de esta caja ya pertenecen a productos distintos. No se asociaron.",
                    style = MaterialTheme.typography.bodySmall,
                )
            } else if (resultado.accion == "NO_REGISTRADO") {
                Text(
                    text = "Este código no está vinculado. Elige el producto para empezar a contarlo.",
                    style = MaterialTheme.typography.bodySmall,
                )
            } else if (resultado.accion == "OTRO_MODELO") {
                Text(
                    text = "Ojo: este código figura en otro modelo. Revisa antes de contarlo.",
                    style = MaterialTheme.typography.bodySmall,
                )
            } else if (resultado.accion == "OTRA_CATEGORIA") {
                Text(
                    text = "Este producto pertenece a otra sección. Cambia de sección para contarlo.",
                    style = MaterialTheme.typography.bodySmall,
                )
            }

            Row {
                if (resultado.id != null) {
                    TextButton(onClick = onDeshacer) {
                        Text("Deshacer")
                    }
                }
                if (producto == null || resultado.accion == "OTRO_MODELO") {
                    TextButton(onClick = onVincular) {
                        Text("Vincular")
                    }
                }
                if (esAdmin &&
                    producto != null &&
                    producto.tipo != "servicio" &&
                    resultado.modo == "repetido" &&
                    resultado.restantes != 0
                ) {
                    TextButton(onClick = { onAjustar(producto, resultado.escaneados) }) {
                        Text("Ajustar stock")
                    }
                }
                TextButton(onClick = onResumen) {
                    Text("Resumen")
                }
            }
        }
    }
}

@Composable
private fun FilaResumenConteo(grupo: GrupoConteo) {
    Column(modifier = Modifier.padding(vertical = 5.dp)) {
        Text(
            text = grupo.nombre,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            text = when {
                grupo.diferencia < 0 -> "Escaneados ${grupo.escaneados} / Stock ${grupo.esperado} · faltan ${-grupo.diferencia}"
                grupo.diferencia > 0 -> "Escaneados ${grupo.escaneados} / Stock ${grupo.esperado} · exceden ${grupo.diferencia}"
                else -> "Escaneados ${grupo.escaneados} / Stock ${grupo.esperado} · coincide"
            },
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun FilaProductoVinculo(
    producto: Producto,
    permiteAgregar: Boolean,
    onVincular: () -> Unit,
    onAgregar: () -> Unit,
) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(
            text = producto.producto,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            text = "${producto.codigo} · ${producto.categoria} · inicial ${producto.cantidad} · actual ${producto.stockActual}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row {
            TextButton(onClick = onVincular) {
                Text("Vincular")
            }
            if (permiteAgregar) {
                TextButton(onClick = onAgregar) {
                    Text("Agregar nuevo")
                }
            }
        }
    }
}

@Composable
private fun HistorialFotos(onCerrar: () -> Unit) {
    val contexto = LocalContext.current
    var fotos by remember { mutableStateOf<List<File>>(emptyList()) }
    var cargando by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        fotos = withContext(Dispatchers.IO) {
            File(contexto.filesDir, "fotos")
                .listFiles()
                ?.filter { archivo ->
                    archivo.isFile && archivo.extension.lowercase() in setOf("jpg", "jpeg", "png")
                }
                ?.sortedByDescending { archivo -> archivo.lastModified() }
                ?: emptyList()
        }
        cargando = false
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Fotos tomadas",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.weight(1f),
            )

            TextButton(onClick = onCerrar) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Volver")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        when {
            cargando -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
            }

            fotos.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Outlined.PhotoLibrary,
                            contentDescription = null,
                            modifier = Modifier.size(48.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Aún no has tomado fotos.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            else -> {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(fotos, key = { archivo -> archivo.absolutePath }) { foto ->
                        Column {
                            MiniaturaFoto(
                                archivo = foto,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(14.dp)),
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = SimpleDateFormat(
                                    "dd/MM/yyyy HH:mm",
                                    Locale.getDefault(),
                                ).format(Date(foto.lastModified())),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniaturaFoto(
    archivo: File,
    modifier: Modifier = Modifier,
) {
    val bitmap by produceState<Bitmap?>(initialValue = null, archivo) {
        value = withContext(Dispatchers.IO) {
            val opciones = BitmapFactory.Options().apply {
                inSampleSize = 8
            }
            BitmapFactory.decodeFile(archivo.absolutePath, opciones)
        }
    }

    val imagen = bitmap
    if (imagen != null) {
        Image(
            bitmap = imagen.asImageBitmap(),
            contentDescription = archivo.name,
            modifier = modifier,
            contentScale = ContentScale.Crop,
        )
    } else {
        Box(
            modifier = modifier.background(MaterialTheme.colorScheme.surfaceVariant),
        )
    }
}

@Composable
private fun PantallaCarga(
    paso: Int,
    metodo: String,
    ciudad: String,
    ciudadFija: String?,
    esAdmin: Boolean,
    onMetodo: (String) -> Unit,
    onCiudad: (String) -> Unit,
    onAtras: () -> Unit,
    onSiguiente: () -> Unit,
) {
    var ciudadAbierta by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 20.dp),
    ) {
        if (paso == 1) {
            if (esAdmin) {
                OpcionCarga(
                    icono = Icons.Outlined.UploadFile,
                    titulo = "Subir Excel",
                    onClick = { onMetodo("excel") },
                )

                Spacer(modifier = Modifier.height(12.dp))

                OpcionCarga(
                    icono = Icons.Outlined.Edit,
                    titulo = "Llenar formulario",
                    onClick = { onMetodo("form") },
                )

                Spacer(modifier = Modifier.height(12.dp))
            }

            OpcionCarga(
                icono = Icons.Outlined.PhotoCamera,
                titulo = if (esAdmin) "Vía foto" else "Actualizar foto / IMEI",
                onClick = { onMetodo("foto") },
            )
        } else {
            Text(
                text = "Ciudad / tienda",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )

            Spacer(modifier = Modifier.height(10.dp))

            if (ciudadFija != null) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.LocationOn,
                            contentDescription = null,
                            modifier = Modifier.size(19.dp),
                            tint = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = ciudadFija,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
            } else {
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { ciudadAbierta = true },
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.LocationOn,
                            contentDescription = null,
                            modifier = Modifier.size(19.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = ciudad.ifBlank { "Seleccionar ciudad o tienda" },
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Start,
                        )
                        Icon(
                            imageVector = Icons.Filled.ArrowDropDown,
                            contentDescription = null,
                        )
                    }

                    DropdownMenu(
                        expanded = ciudadAbierta,
                        onDismissRequest = { ciudadAbierta = false },
                    ) {
                        TIENDAS.forEach { tienda ->
                            DropdownMenuItem(
                                text = { Text(tienda) },
                                onClick = {
                                    onCiudad(tienda)
                                    ciudadAbierta = false
                                },
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = onAtras,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                ) {
                    Text("Atrás")
                }

                Button(
                    onClick = onSiguiente,
                    enabled = ciudad.isNotBlank(),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.55f),
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                ) {
                    Text("Siguiente")
                }
            }
        }
    }
}

@Composable
private fun OpcionCarga(
    icono: ImageVector,
    titulo: String,
    detalle: String? = null,
    onClick: () -> Unit,
) {
    val forma = RoundedCornerShape(18.dp)

    Surface(
        onClick = onClick,
        shape = forma,
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, forma),
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icono,
                    contentDescription = null,
                    modifier = Modifier.size(26.dp),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = titulo,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                detalle?.takeIf { it.isNotBlank() }?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                modifier = Modifier.size(22.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/**
 * Formulario para cargar un producto manualmente, sin Excel. Los datos se
 * mantienen en memoria durante la sesión; la persistencia llegará con la base de datos.
 */
@Composable
private fun BotonAccion(
    texto: String,
    icono: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
) {
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, color.copy(alpha = 0.55f)),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = color),
        contentPadding = PaddingValues(horizontal = 6.dp),
        modifier = modifier.height(38.dp),
    ) {
        Icon(
            imageVector = icono,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = texto,
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1,
        )
    }
}

@Composable
private fun SelectFiltro(
    etiqueta: String,
    valor: String,
    opciones: List<Pair<String, String>>,
    icono: ImageVector,
    color: Color,
    onSeleccion: (String) -> Unit,
) {
    var abierto by remember { mutableStateOf(false) }
    val interaccion = remember { MutableInteractionSource() }
    val hoverado by interaccion.collectIsHoveredAsState()
    val textoValor = opciones.firstOrNull { (clave, _) -> clave == valor }?.second
        ?: opciones.firstOrNull()?.second
        ?: "Seleccionar"

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = etiqueta,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = color,
        )

        Spacer(modifier = Modifier.height(5.dp))

        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = { abierto = true },
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(
                    if (hoverado) 2.dp else 1.dp,
                    color.copy(alpha = if (hoverado) 0.9f else 0.55f),
                ),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = color.copy(alpha = if (hoverado) 0.22f else 0.12f),
                    contentColor = MaterialTheme.colorScheme.onSurface,
                ),
                contentPadding = PaddingValues(horizontal = 12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .hoverable(interaccion),
            ) {
                Icon(
                    imageVector = icono,
                    contentDescription = null,
                    modifier = Modifier.size(19.dp),
                    tint = color,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = textoValor,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Start,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontWeight = FontWeight.Medium,
                )
                Icon(
                    imageVector = Icons.Filled.ArrowDropDown,
                    contentDescription = null,
                    tint = color,
                )
            }

            DropdownMenu(
                expanded = abierto,
                onDismissRequest = { abierto = false },
            ) {
                opciones.forEach { (clave, texto) ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = texto,
                                fontWeight = if (clave == valor) {
                                    FontWeight.SemiBold
                                } else {
                                    FontWeight.Normal
                                },
                                color = if (clave == valor) {
                                    color
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                            )
                        },
                        leadingIcon = if (clave == valor) {
                            {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = null,
                                    tint = color,
                                )
                            }
                        } else {
                            null
                        },
                        onClick = {
                            onSeleccion(clave)
                            abierto = false
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun ProductoFotoMini(
    productoId: String,
    modifier: Modifier = Modifier,
) {
    var foto by remember(productoId) { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(productoId) {
        foto = try {
            val primera = ApiCliente.fotosProducto(productoId).firstOrNull()
            if (primera == null) {
                null
            } else {
                withContext(Dispatchers.IO) {
                    runCatching {
                        URL(ApiCliente.urlFoto(primera.url)).openStream().use { entrada ->
                            BitmapFactory.decodeStream(entrada)
                        }
                    }.getOrNull()
                }
            }
        } catch (_: Exception) {
            null
        }
    }

    Box(
        modifier = modifier.background(
            MaterialTheme.colorScheme.surfaceVariant,
            RoundedCornerShape(14.dp),
        ),
        contentAlignment = Alignment.Center,
    ) {
        if (foto != null) {
            Image(
                bitmap = foto!!.asImageBitmap(),
                contentDescription = "Foto del producto",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Outlined.PhotoCamera,
                    contentDescription = "Foto pendiente",
                    modifier = Modifier.size(20.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "Sin foto",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun TarjetaCarpeta(
    clave: String,
    productos: List<Producto>,
    onClick: () -> Unit,
) {
    val stockInicial = productos.sumOf { producto -> producto.cantidad }
    val stockActual = productos.sumOf { producto -> producto.stockActual }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp)),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ProductoFotoMini(
                productoId = productos.first().id,
                modifier = Modifier.size(60.dp),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = productos.first().producto,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "${productos.size} equipos · ${productos.first().ciudad.orEmpty()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "Actual $stockActual · Inicial $stockInicial",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Icon(
                imageVector = Icons.Outlined.Inventory2,
                contentDescription = "Abrir carpeta",
                tint = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
private fun BotonAccionCarpeta(
    texto: String,
    icono: ImageVector,
    fondo: Color,
    contenido: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(11.dp),
        color = fondo,
        modifier = modifier
            .height(38.dp)
            .clip(RoundedCornerShape(11.dp))
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icono,
                contentDescription = null,
                tint = contenido,
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = texto,
                color = contenido,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun FilaAccionesCarpeta(
    modifier: Modifier = Modifier,
    onVer: () -> Unit,
    onEditar: () -> Unit,
    onEliminar: () -> Unit,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        BotonAccionCarpeta(
            texto = "Ver",
            icono = Icons.Outlined.Visibility,
            fondo = MaterialTheme.colorScheme.primary,
            contenido = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.weight(1f),
            onClick = onVer,
        )
        BotonAccionCarpeta(
            texto = "Editar",
            icono = Icons.Outlined.Edit,
            fondo = MaterialTheme.colorScheme.secondaryContainer,
            contenido = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.weight(1f),
            onClick = onEditar,
        )
        BotonAccionCarpeta(
            texto = "Eliminar",
            icono = Icons.Outlined.Delete,
            fondo = MaterialTheme.colorScheme.errorContainer,
            contenido = MaterialTheme.colorScheme.onErrorContainer,
            modifier = Modifier.weight(1f),
            onClick = onEliminar,
        )
    }
}

@Composable
private fun FotoUrlMini(
    url: String,
    modifier: Modifier = Modifier,
) {
    var foto by remember(url) { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(url) {
        foto = if (url.isBlank()) {
            null
        } else {
            withContext(Dispatchers.IO) {
                runCatching {
                    URL(ApiCliente.urlFoto(url)).openStream().use { entrada ->
                        BitmapFactory.decodeStream(entrada)
                    }
                }.getOrNull()
            }
        }
    }

    Box(
        modifier = modifier.background(
            MaterialTheme.colorScheme.surfaceVariant,
            RoundedCornerShape(12.dp),
        ),
        contentAlignment = Alignment.Center,
    ) {
        if (foto != null) {
            Image(
                bitmap = foto!!.asImageBitmap(),
                contentDescription = "Foto de la unidad",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Icon(
                imageVector = Icons.Outlined.PhotoCamera,
                contentDescription = "Sin foto",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun PantallaCarpetaUnidades(
    productoId: String,
    esAdmin: Boolean,
    onVolver: () -> Unit,
    onVerProducto: (String) -> Unit,
    onBloqueoAdmin: () -> Unit,
) {
    val alcance = rememberCoroutineScope()
    var producto by remember(productoId) { mutableStateOf<Producto?>(null) }
    var fotos by remember(productoId) { mutableStateOf<List<FotoProducto>>(emptyList()) }
    var cargando by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var codigoEditando by remember { mutableStateOf<String?>(null) }
    var codigoNuevo by remember { mutableStateOf("") }
    var codigoEliminando by remember { mutableStateOf<String?>(null) }
    var guardando by remember { mutableStateOf(false) }
    var errorCodigo by remember { mutableStateOf<String?>(null) }

    fun recargar() {
        alcance.lanzarSiActivo {
            try {
                producto = ApiCliente.producto(productoId)
                fotos = ApiCliente.fotosProducto(productoId)
            } catch (fallo: Exception) {
                error = fallo.message ?: "No se pudo cargar la carpeta."
            }
        }
    }

    LaunchedEffect(productoId) {
        cargando = true
        error = null
        try {
            producto = ApiCliente.producto(productoId)
            fotos = ApiCliente.fotosProducto(productoId)
        } catch (fallo: Exception) {
            error = fallo.message ?: "No se pudo cargar la carpeta."
        } finally {
            cargando = false
        }
    }

    BackHandler(enabled = true) {
        onVolver()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onVolver) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Volver",
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = producto?.producto ?: "Cargando...",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                )
                producto?.let { item ->
                    Text(
                        text = "Actual ${item.stockActual} · Inicial ${item.cantidad}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        when {
            cargando -> Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }

            error != null -> Text(
                text = error ?: "",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
            )

            producto != null -> {
                val codigos = (
                    listOf(producto!!.codigo) + producto!!.codigos.map { item -> item.codigo }
                    )
                    .filter { codigo -> codigo.isNotBlank() }
                    .distinct()
                    .sorted()

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    itemsLista(codigos, key = { codigo -> codigo }) { codigo ->
                        val tipo = producto!!.codigos
                            .firstOrNull { item -> item.codigo == codigo }
                            ?.tipo
                            ?.uppercase()
                            ?: "CÓDIGO"
                        val foto = fotos.firstOrNull { item -> item.codigo == codigo }

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    1.dp,
                                    MaterialTheme.colorScheme.outlineVariant,
                                    RoundedCornerShape(16.dp),
                                ),
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    FotoUrlMini(
                                        url = foto?.url.orEmpty(),
                                        modifier = Modifier.size(58.dp),
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = MaterialTheme.colorScheme.primaryContainer,
                                            ) {
                                                Text(
                                                    text = tipo,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                    fontWeight = FontWeight.SemiBold,
                                                    modifier = Modifier.padding(
                                                        horizontal = 7.dp,
                                                        vertical = 2.dp,
                                                    ),
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = if (foto == null) "Sin foto" else "Con foto",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = codigo,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                FilaAccionesCarpeta(
                                    onVer = { onVerProducto(producto!!.id) },
                                    onEditar = {
                                        if (esAdmin) {
                                            codigoEditando = codigo
                                            codigoNuevo = codigo
                                            errorCodigo = null
                                        } else {
                                            onBloqueoAdmin()
                                        }
                                    },
                                    onEliminar = {
                                        if (esAdmin) {
                                            codigoEliminando = codigo
                                            errorCodigo = null
                                        } else {
                                            onBloqueoAdmin()
                                        }
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (codigoEditando != null) {
        DialogoApp(
            onDismissRequest = { if (!guardando) codigoEditando = null },
            title = { Text("Editar código") },
            text = {
                Column {
                    OutlinedTextField(
                        value = codigoNuevo,
                        onValueChange = { codigoNuevo = it },
                        label = { Text("Nuevo código / ICCID / IMEI") },
                        singleLine = true,
                        enabled = !guardando,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    errorCodigo?.let { mensaje ->
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = mensaje,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !guardando,
                    onClick = {
                        val anterior = codigoEditando ?: return@TextButton
                        val nuevo = codigoNuevo.trim()
                        if (nuevo.isBlank()) {
                            errorCodigo = "Escribe el nuevo código."
                            return@TextButton
                        }
                        guardando = true
                        errorCodigo = null
                        alcance.lanzarSiActivo {
                            try {
                                producto = ApiCliente.actualizarCodigoDeProducto(
                                    productoId,
                                    anterior,
                                    nuevo,
                                )
                                fotos = ApiCliente.fotosProducto(productoId)
                                codigoEditando = null
                                codigoNuevo = ""
                            } catch (fallo: Exception) {
                                errorCodigo = fallo.message
                                    ?: "No se pudo actualizar el código."
                            } finally {
                                guardando = false
                            }
                        }
                    },
                ) {
                    Text("Guardar")
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !guardando,
                    onClick = { codigoEditando = null },
                ) {
                    Text("Cancelar")
                }
            },
        )
    }

    if (codigoEliminando != null) {
        DialogoApp(
            onDismissRequest = { if (!guardando) codigoEliminando = null },
            title = { Text("Eliminar código") },
            text = {
                Text(
                    text = "¿Eliminar $codigoEliminando de esta carpeta?",
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            confirmButton = {
                TextButton(
                    enabled = !guardando,
                    onClick = {
                        val codigo = codigoEliminando ?: return@TextButton
                        guardando = true
                        errorCodigo = null
                        alcance.lanzarSiActivo {
                            try {
                                ApiCliente.eliminarCodigoDeProducto(productoId, codigo)
                                codigoEliminando = null
                                recargar()
                            } catch (fallo: Exception) {
                                errorCodigo = fallo.message
                                    ?: "No se pudo eliminar el código."
                            } finally {
                                guardando = false
                            }
                        }
                    },
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !guardando,
                    onClick = { codigoEliminando = null },
                ) {
                    Text("Cancelar")
                }
            },
        )
    }
}

@Composable
private fun TarjetaCarpetaUnidades(
    producto: Producto,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp)),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ProductoFotoMini(
                productoId = producto.id,
                modifier = Modifier.size(60.dp),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = producto.producto,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "${producto.stockActual} unidades · ${producto.ciudad.orEmpty()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "Actual ${producto.stockActual} · Inicial ${producto.cantidad}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Icon(
                imageVector = Icons.Outlined.Inventory2,
                contentDescription = "Abrir unidades",
                tint = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
private fun FilaProductoCarpeta(
    producto: Producto,
    onVer: () -> Unit,
    onEditar: () -> Unit,
    onEliminar: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                MaterialTheme.colorScheme.outlineVariant,
                RoundedCornerShape(16.dp),
            ),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ProductoFotoMini(
                    productoId = producto.id,
                    modifier = Modifier.size(58.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = producto.producto,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "Código: ${producto.codigo}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "Actual ${producto.stockActual} · Inicial ${producto.cantidad}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            FilaAccionesCarpeta(
                onVer = onVer,
                onEditar = onEditar,
                onEliminar = onEliminar,
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PantallaProductos(
    categoria: Seccion,
    esAdmin: Boolean,
    productosIniciales: List<Producto>? = null,
    ciudadFija: String? = null,
    importacionId: String? = null,
    soloNuevos: Boolean = false,
    onVer: (String) -> Unit,
    onEditar: (String) -> Unit,
    onFoto: (String) -> Unit,
    onEliminado: () -> Unit = {},
    recargaExterna: Int = 0,
) {
    val alcance = rememberCoroutineScope()
    var productos by remember { mutableStateOf<List<Producto>>(emptyList()) }
    var usarInicial by remember { mutableStateOf(productosIniciales != null) }
    var cargando by remember { mutableStateOf(true) }
    var cargandoMas by remember { mutableStateOf(false) }
    var hayMas by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var recarga by remember { mutableStateOf(0) }
    var eliminar by remember { mutableStateOf<Producto?>(null) }
    var eliminando by remember { mutableStateOf(false) }
    var mostrarBloqueoAdmin by remember { mutableStateOf(false) }
    var busqueda by rememberSaveable { mutableStateOf("") }
    var mostrarFiltros by remember { mutableStateOf(false) }
    var orden by rememberSaveable { mutableStateOf("recientes") }
    var filtroStock by rememberSaveable { mutableStateOf("todos") }
    var filtroCiudad by rememberSaveable(ciudadFija) {
        mutableStateOf(ciudadFija.orEmpty())
    }
    var generacion by remember { mutableStateOf(0) }
    var carpetaClave by remember { mutableStateOf<String?>(null) }
    var carpetaProductoId by remember { mutableStateOf<String?>(null) }
    val tamanoPagina = 50
    val ciudades = if (esAdmin) {
        (TIENDAS + productos.mapNotNull { producto ->
            producto.ciudad?.takeIf { it.isNotBlank() }
        }).distinct().sorted()
    } else {
        emptyList()
    }
    val grupos = agruparPorFecha(productos)
    val gruposPorTipo = remember(productos) {
        productos.groupBy { producto -> claveTipoProducto(producto) }
    }
    val gruposMultiples = gruposPorTipo.filterValues { items -> items.size > 1 }
    val idsMultiples = gruposMultiples.values
        .flatten()
        .map { producto -> producto.id }
        .toSet()
    val productosMultiUnidad = productos.filter { producto ->
        producto.stockActual > 1 && producto.id !in idsMultiples
    }
    val idsMultiUnidad = productosMultiUnidad.map { producto -> producto.id }.toSet()

    val hijosCarpeta = carpetaClave
        ?.let { clave -> gruposMultiples[clave] }
        .orEmpty()
        .sortedWith(compareBy({ producto -> producto.codigo }, { producto -> producto.creadoEn.orEmpty() }))

    BackHandler(enabled = carpetaClave != null || carpetaProductoId != null) {
        if (carpetaProductoId != null) {
            carpetaProductoId = null
        } else {
            carpetaClave = null
        }
    }

    LaunchedEffect(categoria, ciudadFija, importacionId, soloNuevos) {
        busqueda = ""
        filtroCiudad = ciudadFija.orEmpty()
        filtroStock = "todos"
        orden = "recientes"
        carpetaClave = null
        carpetaProductoId = null
    }

    LaunchedEffect(categoria, ciudadFija, importacionId, soloNuevos, recarga, recargaExterna, busqueda, orden, filtroStock, filtroCiudad) {
        carpetaClave = null
        carpetaProductoId = null
        if (
            usarInicial &&
            categoria == Seccion.CELULARES &&
            ciudadFija.isNullOrBlank() &&
            importacionId.isNullOrBlank() &&
            !soloNuevos &&
            busqueda.isBlank() &&
            filtroCiudad.isBlank() &&
            filtroStock == "todos" &&
            recarga == 0 &&
            recargaExterna == 0
        ) {
            productos = productosIniciales.orEmpty()
            hayMas = productos.size == tamanoPagina
            cargando = false
            usarInicial = false
            return@LaunchedEffect
        }

        if (busqueda.isNotBlank()) delay(300)
        generacion += 1
        val actual = generacion
        cargando = true
        cargandoMas = false
        error = null

        try {
            val nuevos = ApiCliente.productos(
                categoria = categoria.titulo,
                buscar = busqueda.takeIf { it.isNotBlank() },
                ciudad = (ciudadFija?.takeIf { it.isNotBlank() } ?: filtroCiudad.takeIf { it.isNotBlank() }),
                importacionId = importacionId,
                soloNuevos = soloNuevos,
                stock = filtroStock.takeIf { it != "todos" },
                orden = orden,
                limite = tamanoPagina,
                offset = 0,
            )

            if (actual == generacion) {
                productos = nuevos
                hayMas = nuevos.size == tamanoPagina
            }
        } catch (fallo: Exception) {
            if (actual == generacion) {
                error = fallo.message ?: "No se pudieron cargar los productos."
                productos = emptyList()
                hayMas = false
            }
        } finally {
            if (actual == generacion) cargando = false
        }
    }

    fun cargarMas() {
        if (cargando || cargandoMas || !hayMas) return

        val actual = generacion
        cargandoMas = true
        alcance.lanzarSiActivo {
            try {
                val nuevos = ApiCliente.productos(
                    categoria = categoria.titulo,
                    buscar = busqueda.takeIf { it.isNotBlank() },
                    ciudad = (ciudadFija?.takeIf { it.isNotBlank() } ?: filtroCiudad.takeIf { it.isNotBlank() }),
                    importacionId = importacionId,
                    soloNuevos = soloNuevos,
                    stock = filtroStock.takeIf { it != "todos" },
                    orden = orden,
                    limite = tamanoPagina,
                    offset = productos.size,
                )

                if (actual == generacion) {
                    productos = productos + nuevos
                    hayMas = nuevos.size == tamanoPagina
                }
            } catch (fallo: Exception) {
                if (actual == generacion) {
                    error = fallo.message ?: "No se pudieron cargar más productos."
                }
            } finally {
                if (actual == generacion) cargandoMas = false
            }
        }
    }

    if (carpetaProductoId != null) {
        PantallaCarpetaUnidades(
            productoId = carpetaProductoId!!,
            esAdmin = esAdmin,
            onVolver = { carpetaProductoId = null },
            onVerProducto = onVer,
            onBloqueoAdmin = {
                carpetaProductoId = null
                mostrarBloqueoAdmin = true
            },
        )
        return
    }

    if (carpetaClave != null && hijosCarpeta.isNotEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = { carpetaClave = null }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Volver a productos",
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = hijosCarpeta.first().producto,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = "${hijosCarpeta.size} equipos en esta carpeta",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                itemsLista(hijosCarpeta, key = { producto -> producto.id }) { producto ->
                    FilaProductoCarpeta(
                        producto = producto,
                        onVer = {
                            carpetaClave = null
                            onVer(producto.id)
                        },
                        onEditar = {
                            if (esAdmin) {
                                carpetaClave = null
                                onEditar(producto.id)
                            } else {
                                carpetaClave = null
                                mostrarBloqueoAdmin = true
                            }
                        },
                        onEliminar = {
                            if (esAdmin) {
                                carpetaClave = null
                                eliminar = producto
                            } else {
                                carpetaClave = null
                                mostrarBloqueoAdmin = true
                            }
                        },
                    )
                }

                if (hayMas) {
                    item {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center,
                        ) {
                            OutlinedButton(
                                onClick = { cargarMas() },
                                enabled = !cargandoMas,
                                shape = RoundedCornerShape(50),
                            ) {
                                if (cargandoMas) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp,
                                    )
                                } else {
                                    Text("Cargar más")
                                }
                            }
                        }
                    }
                }
            }
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = busqueda,
                onValueChange = { busqueda = it },
                singleLine = true,
                shape = RoundedCornerShape(50),
                placeholder = {
                    Text(
                        text = "Buscar...",
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = null,
                    )
                },
                trailingIcon = {
                    if (busqueda.isNotBlank()) {
                        IconButton(onClick = { busqueda = "" }) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Limpiar búsqueda",
                            )
                        }
                    }
                },
                modifier = Modifier.weight(1f),
            )

            OutlinedButton(
                onClick = { mostrarFiltros = true },
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(
                    1.dp,
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                ),
                contentPadding = PaddingValues(0.dp),
                modifier = Modifier.size(52.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.FilterList,
                    contentDescription = "Filtrar productos",
                    modifier = Modifier.size(21.dp),
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        when {
            cargando -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
            }

            error != null -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = error ?: "",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        TextButton(onClick = { recarga += 1 }) {
                            Text("Reintentar")
                        }
                    }
                }
            }

            productos.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = if (
                            busqueda.isNotBlank() ||
                            filtroStock != "todos" ||
                            filtroCiudad.isNotBlank()
                        ) {
                            "No hay productos con esos filtros."
                        } else {
                            if (esAdmin) {
                                "No hay productos en ${categoria.titulo}. Sube un Excel o usa el formulario."
                            } else {
                                "No hay productos en ${categoria.titulo}. Pide al administrador que cargue el inventario."
                            }
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    itemsLista(
                        gruposMultiples.entries.toList(),
                        key = { entrada -> "carpeta-${entrada.key}" },
                    ) { entrada ->
                        TarjetaCarpeta(
                            clave = entrada.key,
                            productos = entrada.value,
                            onClick = { carpetaClave = entrada.key },
                        )
                    }

                    itemsLista(
                        productosMultiUnidad,
                        key = { producto -> "unidades-${producto.id}" },
                    ) { producto ->
                        TarjetaCarpetaUnidades(
                            producto = producto,
                            onClick = { carpetaProductoId = producto.id },
                        )
                    }

                    grupos.forEach { (fecha, todos) ->
                        val items = todos.filter { producto ->
                            producto.id !in idsMultiples && producto.id !in idsMultiUnidad
                        }
                        if (items.isEmpty()) {
                            return@forEach
                        }

                        stickyHeader(key = "fecha-$fecha-${items.firstOrNull()?.id ?: "sin"}") {
                            Surface(
                                color = MaterialTheme.colorScheme.background,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = fecha.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(top = 6.dp, bottom = 4.dp),
                                )
                            }
                        }

                        itemsLista(items, key = { producto -> producto.id }) { producto ->
                            val forma = RoundedCornerShape(16.dp)
                            Surface(
                                shape = forma,
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, forma),
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.Top,
                                    ) {
                                        ProductoFotoMini(
                                            productoId = producto.id,
                                            modifier = Modifier
                                                .size(60.dp)
                                                .clickable { onFoto(producto.id) },
                                        )

                                        Spacer(modifier = Modifier.width(10.dp))

                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = producto.producto,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.SemiBold,
                                            )

                                            Text(
                                                text = if (producto.codigo.isBlank()) {
                                                    "Sin identificador · pendiente"
                                                } else {
                                                    "Código: ${producto.codigo}"
                                                },
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )

                                            val resumen = listOfNotNull(
                                                (producto.marca ?: producto.atributos["marca"])?.takeIf { it.isNotBlank() },
                                                producto.categoriaExcel?.takeIf { it.isNotBlank() },
                                                producto.ciudad?.takeIf { it.isNotBlank() },
                                            )
                                            if (resumen.isNotEmpty()) {
                                                Text(
                                                    text = resumen.joinToString(" · "),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                            }
                                        }

                                        Text(
                                            text = if (producto.tipo == "servicio") {
                                                "Servicio"
                                            } else {
                                                "Actual ${producto.stockActual} · Inicial ${producto.cantidad}"
                                            },
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        BotonAccion(
                                            texto = "Ver",
                                            icono = Icons.Outlined.Visibility,
                                            onClick = { onVer(producto.id) },
                                            modifier = Modifier.weight(1f),
                                        )
                                        BotonAccion(
                                            texto = "Editar",
                                            icono = Icons.Outlined.Edit,
                                            onClick = {
                                                if (esAdmin) {
                                                    onEditar(producto.id)
                                                } else {
                                                    mostrarBloqueoAdmin = true
                                                }
                                            },
                                            modifier = Modifier.weight(1f),
                                        )
                                        BotonAccion(
                                            texto = "Eliminar",
                                            icono = Icons.Outlined.Delete,
                                            onClick = {
                                                if (esAdmin) {
                                                    eliminar = producto
                                                } else {
                                                    mostrarBloqueoAdmin = true
                                                }
                                            },
                                            modifier = Modifier.weight(1f),
                                            color = MaterialTheme.colorScheme.error,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (hayMas) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp,
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Cargando más...",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }

                            LaunchedEffect(Unit) {
                                cargarMas()
                            }
                        }
                    }
                }
            }
        }
    }

    if (mostrarFiltros) {
        val opcionesCiudad = buildList {
            add("" to "Todas")
            ciudades.forEach { ciudad -> add(ciudad to ciudad) }
            if (productos.any { producto -> producto.ciudad.isNullOrBlank() }) {
                add("Sin ciudad" to "Sin ciudad")
            }
        }

        DialogoApp(
            onDismissRequest = { mostrarFiltros = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .background(
                                ColorOrdenFiltro.copy(alpha = 0.15f),
                                CircleShape,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.FilterList,
                            contentDescription = null,
                            tint = ColorOrdenFiltro,
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Filtros",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    SelectFiltro(
                        etiqueta = "Orden",
                        valor = orden,
                        opciones = listOf(
                            "recientes" to "Recientes",
                            "antiguos" to "Antiguos",
                            "nombre" to "Nombre",
                            "stock" to "Stock",
                        ),
                        icono = Icons.Outlined.Sort,
                        color = ColorOrdenFiltro,
                        onSeleccion = { orden = it },
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    SelectFiltro(
                        etiqueta = "Stock",
                        valor = filtroStock,
                        opciones = listOf(
                            "todos" to "Todos",
                            "con" to "Con stock",
                            "sin" to "Sin stock",
                        ),
                        icono = Icons.Outlined.Inventory2,
                        color = ColorStockFiltro,
                        onSeleccion = { filtroStock = it },
                    )

                    if (esAdmin && ciudadFija.isNullOrBlank() && opcionesCiudad.size > 1) {
                        Spacer(modifier = Modifier.height(12.dp))

                        SelectFiltro(
                            etiqueta = "Ciudad / tienda",
                            valor = filtroCiudad,
                            opciones = opcionesCiudad,
                            icono = Icons.Outlined.LocationOn,
                            color = ColorCiudadFiltro,
                            onSeleccion = { filtroCiudad = it },
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { mostrarFiltros = false },
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.55f),
                    ),
                ) {
                    Text("Aplicar")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        orden = "recientes"
                        filtroStock = "todos"
                        filtroCiudad = ""
                        mostrarFiltros = false
                    },
                ) {
                    Text("Limpiar")
                }
            },
        )
    }

    if (mostrarBloqueoAdmin) {
        DialogoApp(
            onDismissRequest = { mostrarBloqueoAdmin = false },
            title = { Text("Solo administrador") },
            text = {
                Text(
                    "Solo el administrador puede editar o eliminar este producto. " +
                        "Contáctate con él para hacer el cambio o pídele la cuenta de admin.",
                )
            },
            confirmButton = {
                TextButton(onClick = { mostrarBloqueoAdmin = false }) {
                    Text("Entendido")
                }
            },
        )
    }

    eliminar?.let { producto ->
        DialogoApp(
            onDismissRequest = { if (!eliminando) eliminar = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.Delete,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Eliminar producto")
                }
            },
            text = { Text("¿Eliminar ${producto.producto}? Esta acción no se puede deshacer.") },
            confirmButton = {
                OutlinedButton(
                    onClick = {
                        eliminando = true
                        alcance.lanzarSiActivo {
                            try {
                                ApiCliente.eliminarProducto(producto.id)
                                productos = productos.filterNot { item -> item.id == producto.id }
                                eliminar = null
                                onEliminado()
                            } catch (fallo: Exception) {
                                error = fallo.message ?: "No se pudo eliminar el producto."
                                eliminar = null
                            } finally {
                                eliminando = false
                            }
                        }
                    },
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.error.copy(alpha = 0.55f),
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error,
                    ),
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { if (!eliminando) eliminar = null },
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.outlineVariant,
                    ),
                ) {
                    Text("Cancelar")
                }
            },
        )
    }
}

private fun claveTipoProducto(producto: Producto): String {
    return listOf(
        producto.ciudad.orEmpty().trim().lowercase(),
        producto.producto.trim().lowercase(),
        producto.categoria.trim().lowercase(),
    ).joinToString("|")
}

private fun legible(clave: String): String {
    return clave
        .replace('_', ' ')
        .replaceFirstChar { caracter -> caracter.uppercase() }
}

private fun fechaProducto(creadoEn: String?): String {
    if (creadoEn.isNullOrBlank()) return "Sin fecha"

    val fecha = try {
        SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(creadoEn.take(10))
    } catch (_: Exception) {
        null
    } ?: return "Sin fecha"

    val hoy = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    val dia = Calendar.getInstance().apply {
        time = fecha
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    val dias = ((hoy.timeInMillis - dia.timeInMillis) / 86_400_000L).toInt()

    return when {
        dias <= 0 -> "Hoy"
        dias == 1 -> "Ayer"
        dias in 2..6 -> "Hace $dias días"
        else -> SimpleDateFormat("dd/MM/yyyy", Locale("es", "PE")).format(fecha)
    }
}

private fun agruparPorFecha(
    productos: List<Producto>,
): List<Pair<String, List<Producto>>> {
    val grupos = mutableListOf<Pair<String, MutableList<Producto>>>()

    productos.forEach { producto ->
        val fecha = fechaProducto(producto.creadoEn)
        val ultimo = grupos.lastOrNull()

        if (ultimo != null && ultimo.first == fecha) {
            ultimo.second.add(producto)
        } else {
            grupos.add(fecha to mutableListOf(producto))
        }
    }

    return grupos.map { (fecha, items) -> fecha to items.toList() }
}

@Composable
private fun PantallaUsuarios(
    usuarioActual: UsuarioSesion,
    ciudadFiltro: String? = null,
) {
    val alcance = rememberCoroutineScope()
    var usuarios by remember { mutableStateOf<List<UsuarioSesion>>(emptyList()) }
    var cargando by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var recarga by remember { mutableStateOf(0) }
    var email by remember { mutableStateOf("") }
    var nombre by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var verPassword by remember { mutableStateOf(false) }
    var rol by remember { mutableStateOf("tienda") }
    var ciudad by remember { mutableStateOf(ciudadFiltro ?: TIENDAS.firstOrNull().orEmpty()) }
    var creando by remember { mutableStateOf(false) }
    var mensaje by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(recarga) {
        cargando = true
        error = null
        try {
            usuarios = ApiCliente.usuarios()
        } catch (fallo: Exception) {
            error = fallo.message ?: "No se pudieron cargar los usuarios."
        } finally {
            cargando = false
        }
    }

    val usuariosVisibles = remember(usuarios, ciudadFiltro) {
        if (ciudadFiltro.isNullOrBlank()) {
            usuarios
        } else {
            usuarios.filter { usuario ->
                normalizarCiudadAdmin(usuario.ciudad) == normalizarCiudadAdmin(ciudadFiltro)
            }
        }
    }

    fun crear() {
        val correo = email.trim()
        val errorFormulario = when {
            correo.isBlank() || !correo.contains("@") -> "Escribe un correo válido."
            password.length < 6 -> "La contraseña debe tener al menos 6 caracteres."
            rol == "tienda" && ciudad.isBlank() -> "Elige la tienda del usuario."
            else -> null
        }

        error = errorFormulario
        if (errorFormulario != null) return

        creando = true
        mensaje = null

        alcance.lanzarSiActivo {
            try {
                ApiCliente.crearUsuario(
                    email = correo,
                    nombre = nombre.trim().ifBlank { correo },
                    password = password,
                    rol = rol,
                    ciudad = if (rol == "admin") "" else ciudad,
                )
                email = ""
                nombre = ""
                password = ""
                mensaje = "Usuario creado."
                recarga += 1
            } catch (fallo: Exception) {
                error = fallo.message ?: "No se pudo crear el usuario."
            } finally {
                creando = false
            }
        }
    }

    fun cambiarEstado(usuario: UsuarioSesion) {
        alcance.lanzarSiActivo {
            try {
                ApiCliente.actualizarUsuario(
                    id = usuario.id,
                    nombre = usuario.nombre,
                    rol = usuario.rol,
                    ciudad = usuario.ciudad.orEmpty(),
                    activo = !usuario.activo,
                )
                recarga += 1
            } catch (fallo: Exception) {
                error = fallo.message ?: "No se pudo actualizar el usuario."
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp),
    ) {
        Text(
            text = "Usuarios",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            text = "Administra el acceso de cada tienda.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(16.dp))

        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    1.dp,
                    MaterialTheme.colorScheme.outlineVariant,
                    RoundedCornerShape(24.dp),
                ),
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(
                                MaterialTheme.colorScheme.primaryContainer,
                                CircleShape,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ManageAccounts,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(25.dp),
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Crear usuario",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "Cuenta para una tienda o un administrador",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = {
                        email = it
                        error = null
                    },
                    label = { Text("Correo electrónico") },
                    placeholder = { Text("ejemplo@pastrana.pe") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth(),
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = nombre,
                    onValueChange = {
                        nombre = it
                        error = null
                    },
                    label = { Text("Nombre") },
                    placeholder = { Text("Nombre del usuario") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        error = null
                    },
                    label = { Text("Contraseña") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    visualTransformation = if (verPassword) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    trailingIcon = {
                        IconButton(onClick = { verPassword = !verPassword }) {
                            Icon(
                                imageVector = Icons.Outlined.Visibility,
                                contentDescription = if (verPassword) {
                                    "Ocultar contraseña"
                                } else {
                                    "Mostrar contraseña"
                                },
                            )
                        }
                    },
                    supportingText = {
                        Text("Mínimo 6 caracteres")
                    },
                    modifier = Modifier.fillMaxWidth(),
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Tipo de usuario",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OpcionRol(
                        titulo = "Tienda",
                        detalle = "Solo su inventario",
                        icono = Icons.Outlined.Inventory2,
                        seleccionado = rol == "tienda",
                        onClick = {
                            rol = "tienda"
                            error = null
                        },
                        modifier = Modifier.weight(1f),
                    )
                    OpcionRol(
                        titulo = "Administrador",
                        detalle = "Todas las tiendas",
                        icono = Icons.Outlined.ManageAccounts,
                        seleccionado = rol == "admin",
                        onClick = {
                            rol = "admin"
                            error = null
                        },
                        modifier = Modifier.weight(1f),
                    )
                }

                if (rol == "tienda") {
                    Spacer(modifier = Modifier.height(16.dp))
                    SelectFiltro(
                        etiqueta = "Tienda asignada",
                        valor = ciudad,
                        opciones = TIENDAS.map { tienda -> tienda to tienda },
                        icono = Icons.Outlined.LocationOn,
                        color = ColorCiudadFiltro,
                        onSeleccion = { ciudad = it },
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Este usuario solo verá los productos de esta tienda.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                mensaje?.let {
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                    ) {
                        Text(
                            text = it,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        )
                    }
                }

                error?.let {
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                    ) {
                        Text(
                            text = it,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { crear() },
                    enabled = !creando,
                    shape = RoundedCornerShape(50),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 1.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                ) {
                    if (creando) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(19.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Outlined.AddCircle,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Crear usuario")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Usuarios registrados",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f),
            )

            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surfaceVariant,
            ) {
                Text(
                    text = usuariosVisibles.size.toString(),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        when {
            cargando -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
            }

            usuariosVisibles.isEmpty() -> {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "No hay usuarios registrados.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(22.dp),
                    )
                }
            }

            else -> {
                usuariosVisibles.forEach { usuario ->
                    val forma = RoundedCornerShape(18.dp)
                    val inicial = usuario.nombre
                        .trim()
                        .firstOrNull()
                        ?.uppercase()
                        ?: "?"

                    Surface(
                        shape = forma,
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 9.dp)
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, forma),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .background(
                                        MaterialTheme.colorScheme.primaryContainer,
                                        CircleShape,
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = inicial,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                )
                            }

                            Spacer(modifier = Modifier.width(11.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = usuario.nombre.ifBlank { usuario.email },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = usuario.email,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )

                                Spacer(modifier = Modifier.height(5.dp))

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = MaterialTheme.colorScheme.secondaryContainer,
                                    ) {
                                        Text(
                                            text = if (usuario.rol == "admin") {
                                                "Administrador"
                                            } else {
                                                "Tienda"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.padding(
                                                horizontal = 8.dp,
                                                vertical = 3.dp,
                                            ),
                                        )
                                    }

                                    if (usuario.rol != "admin") {
                                        Text(
                                            text = usuario.ciudad ?: "Sin asignar",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = if (usuario.activo) "Activo" else "Inactivo",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (usuario.activo) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.error
                                    },
                                )
                                Spacer(modifier = Modifier.height(5.dp))
                                OutlinedButton(
                                    onClick = { cambiarEstado(usuario) },
                                    enabled = usuario.id != usuarioActual.id,
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(
                                        1.dp,
                                        if (usuario.activo) {
                                            MaterialTheme.colorScheme.outlineVariant
                                        } else {
                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
                                        },
                                    ),
                                    contentPadding = PaddingValues(horizontal = 9.dp),
                                    modifier = Modifier.height(34.dp),
                                ) {
                                    Text(
                                        text = if (usuario.activo) "Desactivar" else "Activar",
                                        style = MaterialTheme.typography.labelSmall,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OpcionRol(
    titulo: String,
    detalle: String,
    icono: ImageVector,
    seleccionado: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorBorde = if (seleccionado) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.outlineVariant
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (seleccionado) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surface
        },
        border = BorderStroke(if (seleccionado) 2.dp else 1.dp, colorBorde),
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Icon(
                imageVector = icono,
                contentDescription = null,
                tint = if (seleccionado) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                modifier = Modifier.size(23.dp),
            )
            Spacer(modifier = Modifier.height(7.dp))
            Text(
                text = titulo,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = if (seleccionado) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
            )
            Text(
                text = detalle,
                style = MaterialTheme.typography.labelSmall,
                color = if (seleccionado) {
                    MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f)
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
        }
    }
}

@Composable
private fun PantallaDetalleProducto(
    productoId: String?,
    esAdmin: Boolean,
    onEditar: (String) -> Unit,
    onTomarFoto: (String) -> Unit,
    onEliminado: () -> Unit,
    recargaExterna: Int = 0,
) {
    val alcance = rememberCoroutineScope()
    var idActual by remember(productoId) { mutableStateOf(productoId) }
    var producto by remember { mutableStateOf<Producto?>(null) }
    var cargando by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var recarga by remember { mutableStateOf(0) }
    var mostrarEliminar by remember { mutableStateOf(false) }
    var mostrandoBloqueoAdmin by remember { mutableStateOf(false) }
    var eliminando by remember { mutableStateOf(false) }
    var mensajeAccion by remember { mutableStateOf<String?>(null) }
    val contexto = LocalContext.current
    var fotoProducto by remember { mutableStateOf<FotoProducto?>(null) }
    var fotos by remember { mutableStateOf<List<FotoProducto>>(emptyList()) }
    var indiceFoto by remember { mutableStateOf(0) }
    var fotoPrestada by remember { mutableStateOf(false) }
    var fotoBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var recargarFoto by remember { mutableStateOf(0) }
    var familia by remember { mutableStateOf<List<Producto>>(emptyList()) }
    var indiceFamilia by remember { mutableStateOf(0) }
    var subiendoFoto by remember { mutableStateOf(false) }
    var mensajeFoto by remember { mutableStateOf<String?>(null) }
    var codigoEditando by remember { mutableStateOf<String?>(null) }
    var codigoNuevo by remember { mutableStateOf("") }
    var codigoEliminando by remember { mutableStateOf<String?>(null) }
    var guardandoCodigo by remember { mutableStateOf(false) }
    var errorCodigo by remember { mutableStateOf<String?>(null) }

    fun subirFotoSeleccionada(uri: Uri) {
        val actual = producto ?: return
        alcance.lanzarSiActivo {
            subiendoFoto = true
            mensajeFoto = null
            try {
                val archivo = File(contexto.cacheDir, "producto_${System.currentTimeMillis()}.jpg")
                contexto.contentResolver.openInputStream(uri)?.use { entrada ->
                    archivo.outputStream().use { salida -> entrada.copyTo(salida) }
                } ?: error("No se pudo leer la imagen.")

                ApiCliente.subirFoto(
                    archivo = archivo,
                    codigo = actual.codigo,
                    categoria = actual.categoria,
                    ciudad = actual.ciudad,
                    productoId = actual.id,
                )
                recargarFoto += 1

                val escaner = BarcodeScanning.getClient()
                val imagen = InputImage.fromFilePath(contexto, uri)
                escaner.process(imagen)
                    .addOnSuccessListener { codigos ->
                        val valores = codigos.mapNotNull { codigo ->
                            (codigo.rawValue ?: codigo.displayValue)?.trim()?.takeIf { it.isNotBlank() }
                        }
                        val detectado = valores.firstOrNull { valor ->
                            valor.filter(Char::isDigit).length == 15
                        } ?: valores.firstOrNull()

                        if (detectado != null && detectado != actual.codigo) {
                            alcance.lanzarSiActivo {
                                try {
                                    if (actual.codigos.size > 1) {
                                        // Este celular ya tiene varios IMEI: el
                                        // código nuevo se asocia, no se reemplaza.
                                        ApiCliente.vincularCodigo(detectado, actual.id)
                                        producto = ApiCliente.producto(actual.id)
                                        mensajeFoto = "Foto actualizada. Código asociado: $detectado"
                                    } else {
                                        producto = ApiCliente.actualizarCodigoProducto(
                                            actual.id,
                                            detectado,
                                        )
                                        mensajeFoto = "Foto actualizada. IMEI/código: $detectado"
                                    }
                                } catch (fallo: Exception) {
                                    mensajeFoto = fallo.message
                                        ?: "Foto guardada; no se pudo asociar el código."
                                }
                            }
                        } else {
                            mensajeFoto = "Foto actualizada."
                        }
                    }
                    .addOnFailureListener {
                        mensajeFoto = "Foto actualizada; no se pudo leer el código."
                    }
                    .addOnCompleteListener {
                        escaner.close()
                    }
            } catch (fallo: Exception) {
                mensajeFoto = fallo.message ?: "No se pudo cambiar la foto."
            } finally {
                subiendoFoto = false
            }
        }
    }

    fun guardarCodigoEditado() {
        val actual = producto ?: return
        val anterior = codigoEditando ?: return
        val nuevo = codigoNuevo.trim()
        if (nuevo.isBlank()) {
            errorCodigo = "Escribe el nuevo código."
            return
        }

        guardandoCodigo = true
        errorCodigo = null
        alcance.lanzarSiActivo {
            try {
                producto = ApiCliente.actualizarCodigoDeProducto(
                    productoId = actual.id,
                    codigoActual = anterior,
                    codigoNuevo = nuevo,
                )
                codigoEditando = null
                codigoNuevo = ""
                recargarFoto += 1
            } catch (fallo: Exception) {
                errorCodigo = fallo.message ?: "No se pudo actualizar el código."
            } finally {
                guardandoCodigo = false
            }
        }
    }

    fun eliminarCodigo() {
        val actual = producto ?: return
        val codigo = codigoEliminando ?: return

        guardandoCodigo = true
        errorCodigo = null
        alcance.lanzarSiActivo {
            try {
                ApiCliente.eliminarCodigoDeProducto(actual.id, codigo)
                producto = ApiCliente.producto(actual.id)
                codigoEliminando = null
                recargarFoto += 1
            } catch (fallo: Exception) {
                errorCodigo = fallo.message ?: "No se pudo eliminar el código."
            } finally {
                guardandoCodigo = false
            }
        }
    }

    val selectorFoto = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
    ) { uri ->
        if (uri != null) subirFotoSeleccionada(uri)
    }

    LaunchedEffect(idActual, recargarFoto) {
        if (idActual == null) return@LaunchedEffect
        fotos = try {
            ApiCliente.fotosProducto(idActual!!)
        } catch (_: Exception) {
            emptyList()
        }
        fotoPrestada = false
        indiceFoto = indiceFoto.coerceIn(0, (fotos.size - 1).coerceAtLeast(0))
        fotoProducto = fotos.getOrNull(indiceFoto)
    }

    LaunchedEffect(familia, idActual, fotos.size) {
        if (fotos.isNotEmpty() || familia.size <= 1) return@LaunchedEffect

        val otro = familia.firstOrNull { item -> item.id != idActual } ?: return@LaunchedEffect
        val prestadas = runCatching { ApiCliente.fotosProducto(otro.id) }
            .getOrDefault(emptyList())

        if (prestadas.isNotEmpty()) {
            fotos = prestadas
            fotoPrestada = true
            indiceFoto = 0
        }
    }

    LaunchedEffect(fotos, indiceFoto) {
        fotoProducto = fotos.getOrNull(indiceFoto)
        fotoBitmap = fotoProducto?.let { foto ->
            withContext(Dispatchers.IO) {
                runCatching {
                    URL(ApiCliente.urlFoto(foto.url)).openStream().use { entrada ->
                        BitmapFactory.decodeStream(entrada)
                    }
                }.getOrNull()
            }
        }
    }

    LaunchedEffect(idActual, recarga, recargaExterna) {
        cargando = true
        error = null

        if (idActual == null) {
            error = "No se eligió ningún producto."
            cargando = false
            return@LaunchedEffect
        }

        try {
            val actual = ApiCliente.producto(idActual!!)
            producto = actual
            val nombre = actual.producto.trim().lowercase()
            val relacionados = runCatching {
                ApiCliente.productos(
                    categoria = actual.categoria,
                    buscar = actual.producto,
                    ciudad = actual.ciudad,
                    limite = 200,
                )
            }.getOrDefault(emptyList())
            val mismaCiudad = actual.ciudad?.trim()?.lowercase().orEmpty()
            val familiaActual = (relacionados + actual)
                .distinctBy { item -> item.id }
                .filter { item ->
                    item.producto.trim().lowercase() == nombre &&
                        item.ciudad?.trim()?.lowercase().orEmpty() == mismaCiudad
                }
            familia = familiaActual
            indiceFamilia = familiaActual
                .indexOfFirst { item -> item.id == actual.id }
                .coerceAtLeast(0)
        } catch (fallo: Exception) {
            error = fallo.message ?: "No se pudo cargar el producto."
        } finally {
            cargando = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp),
    ) {
        when {
            cargando -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
            }

            error != null -> {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = error ?: "",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    TextButton(onClick = { recarga += 1 }) {
                        Text("Reintentar")
                    }
                }
            }

            producto != null -> {
                val actual = producto!!
                val forma = RoundedCornerShape(20.dp)

                Surface(
                    shape = forma,
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, forma),
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(
                                        MaterialTheme.colorScheme.primaryContainer,
                                        CircleShape,
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Visibility,
                                    contentDescription = "Ver producto",
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = actual.producto,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = actual.categoria,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = if (actual.tipo == "servicio") {
                                "Servicio · no maneja stock"
                            } else {
                                "Actual: ${actual.stockActual} · Inicial Excel: ${actual.cantidad}"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }

                if (familia.size > 1) {
                    val anterior = indiceFamilia > 0
                    val siguiente = indiceFamilia < familia.size - 1

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            TextButton(
                                enabled = anterior,
                                onClick = {
                                    val nuevo = indiceFamilia - 1
                                    idActual = familia[nuevo].id
                                    indiceFamilia = nuevo
                                    indiceFoto = 0
                                },
                            ) {
                                Text("Anterior")
                            }
                            Text(
                                text = "Equipo ${indiceFamilia + 1} de ${familia.size}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.Center,
                            )
                            TextButton(
                                enabled = siguiente,
                                onClick = {
                                    val nuevo = indiceFamilia + 1
                                    idActual = familia[nuevo].id
                                    indiceFamilia = nuevo
                                    indiceFoto = 0
                                },
                            ) {
                                Text("Siguiente")
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }

                Spacer(modifier = Modifier.height(4.dp))

                val imagenProducto = fotoBitmap
                Surface(
                    shape = forma,
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (imagenProducto != null) {
                            Image(
                                bitmap = imagenProducto.asImageBitmap(),
                                contentDescription = "Foto de ${actual.producto}",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop,
                            )
                        } else {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Outlined.PhotoCamera,
                                    contentDescription = "Foto pendiente",
                                    modifier = Modifier.size(34.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Foto pendiente",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = "Sin foto; se puede agregar después.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }

                        if (subiendoFoto) {
                            Surface(
                                color = Color.Black.copy(alpha = 0.55f),
                                shape = RoundedCornerShape(50),
                            ) {
                                Text(
                                    text = "Subiendo foto...",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }
                }

                if (fotoPrestada) {
                    Text(
                        text = "Preview de otro equipo del mismo modelo. Este equipo aún no tiene foto propia.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                if (fotos.size > 1) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TextButton(
                            enabled = indiceFoto > 0,
                            onClick = { indiceFoto -= 1 },
                        ) {
                            Text("Foto anterior")
                        }
                        Text(
                            text = "Foto ${indiceFoto + 1} de ${fotos.size}",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                        )
                        TextButton(
                            enabled = indiceFoto < fotos.size - 1,
                            onClick = { indiceFoto += 1 },
                        ) {
                            Text("Foto siguiente")
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = { onTomarFoto(actual.id) },
                        enabled = !subiendoFoto,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.PhotoCamera,
                            contentDescription = null,
                            modifier = Modifier.size(19.dp),
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("Tomar foto")
                    }

                    OutlinedButton(
                        onClick = { selectorFoto.launch("image/*") },
                        enabled = !subiendoFoto,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.PhotoLibrary,
                            contentDescription = null,
                            modifier = Modifier.size(19.dp),
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("Elegir foto")
                    }
                }

                mensajeFoto?.let { mensaje ->
                    Text(
                        text = mensaje,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Surface(
                    shape = forma,
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, forma),
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.QrCodeScanner,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Código de barras",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        val codigosVinculados = (
                            listOf(actual.codigo) + actual.codigos.map { item -> item.codigo }
                            )
                            .filter { codigo -> codigo.isNotBlank() }
                            .distinct()
                            .let { lista ->
                                if (actual.categoria == "Otros") lista.sorted() else lista
                            }

                        if (codigosVinculados.isNotEmpty()) {
                            Text(
                                text = if (actual.categoria == "Otros") {
                                    "${codigosVinculados.size}/8 ICCID/chip(s) en este grupo:"
                                } else {
                                    "${codigosVinculados.size}/8 IMEI/código(s) asociados a este producto:"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(modifier = Modifier.height(5.dp))
                            codigosVinculados.forEach { codigo ->
                                val tipo = actual.codigos
                                    .firstOrNull { item -> item.codigo == codigo }
                                    ?.tipo
                                    ?.uppercase()
                                    ?: "CÓDIGO"
                                val indice = fotos.indexOfFirst { foto ->
                                    foto.codigo == codigo
                                }

                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = MaterialTheme.colorScheme.primaryContainer,
                                            ) {
                                                Text(
                                                    text = tipo,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                    fontWeight = FontWeight.SemiBold,
                                                    modifier = Modifier.padding(
                                                        horizontal = 7.dp,
                                                        vertical = 2.dp,
                                                    ),
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = if (indice >= 0) "Con foto" else "Sin foto",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = codigo,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        FilaAccionesCarpeta(
                                            onVer = {
                                                if (indice >= 0) {
                                                    indiceFoto = indice
                                                }
                                            },
                                            onEditar = {
                                                if (esAdmin) {
                                                    codigoEditando = codigo
                                                    codigoNuevo = codigo
                                                    errorCodigo = null
                                                } else {
                                                    mostrandoBloqueoAdmin = true
                                                }
                                            },
                                            onEliminar = {
                                                if (esAdmin) {
                                                    codigoEliminando = codigo
                                                    errorCodigo = null
                                                } else {
                                                    mostrandoBloqueoAdmin = true
                                                }
                                            },
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            BarrasCodigo(actual.codigo)
                        } else {
                            Text(
                                text = "Sin identificador · pendiente por llenar.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Surface(
                    shape = forma,
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, forma),
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "Datos del producto",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        DatoDetalle(
                            "Código / IMEI",
                            actual.codigo.ifBlank { "Sin identificador · pendiente" },
                        )
                        DatoDetalle("Categoría", actual.categoria)
                        actual.categoriaExcel?.takeIf { it.isNotBlank() }?.let {
                            DatoDetalle("Categoría del Excel", it)
                        }
                        actual.estado.takeIf { it.isNotBlank() }?.let {
                            DatoDetalle("Estado", it)
                        }
                        actual.almacen?.takeIf { it.isNotBlank() }?.let {
                            DatoDetalle("Almacén", it)
                        }
                        DatoDetalle(
                            "Ciudad",
                            actual.ciudad?.takeIf { it.isNotBlank() }
                                ?: "Sin ciudad · pendiente",
                        )
                        DatoDetalle("Registrado", fechaProducto(actual.creadoEn))
                        actual.precioCompra?.takeIf { it.isNotBlank() }?.let {
                            DatoDetalle("Precio compra", "S/ $it")
                        }
                        actual.precioVenta?.takeIf { it.isNotBlank() }?.let {
                            DatoDetalle("Precio venta", "S/ $it")
                        }
                    }
                }

                if (actual.atributos.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(14.dp))

                    Surface(
                        shape = forma,
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, forma),
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Text(
                                text = "Características",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            actual.atributos.forEach { (clave, valor) ->
                                if (valor.isNotBlank()) {
                                    DatoDetalle(legible(clave), valor)
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = {
                            if (esAdmin) {
                                onEditar(actual.id)
                            } else {
                                mostrandoBloqueoAdmin = true
                            }
                        },
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.55f),
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = null,
                            modifier = Modifier.size(19.dp),
                        )
                        Spacer(modifier = Modifier.width(7.dp))
                        Text("Editar")
                    }

                    OutlinedButton(
                        onClick = {
                            if (esAdmin) {
                                mostrarEliminar = true
                            } else {
                                mostrandoBloqueoAdmin = true
                            }
                        },
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.error.copy(alpha = 0.55f),
                        ),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Delete,
                            contentDescription = null,
                            modifier = Modifier.size(19.dp),
                        )
                        Spacer(modifier = Modifier.width(7.dp))
                        Text("Eliminar")
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                mensajeAccion?.let { mensaje ->
                    Text(
                        text = mensaje,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        }
    }

    if (codigoEditando != null) {
        DialogoApp(
            onDismissRequest = { if (!guardandoCodigo) codigoEditando = null },
            title = { Text("Editar código") },
            text = {
                Column {
                    Text(
                        text = "Código actual: $codigoEditando",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = codigoNuevo,
                        onValueChange = { codigoNuevo = it },
                        label = { Text("Nuevo código / ICCID / IMEI") },
                        singleLine = true,
                        enabled = !guardandoCodigo,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    errorCodigo?.let { mensaje ->
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = mensaje,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { guardarCodigoEditado() },
                    enabled = !guardandoCodigo,
                ) {
                    if (guardandoCodigo) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                        )
                    } else {
                        Text("Guardar")
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { if (!guardandoCodigo) codigoEditando = null },
                ) {
                    Text("Cancelar")
                }
            },
        )
    }

    if (codigoEliminando != null) {
        DialogoApp(
            onDismissRequest = { if (!guardandoCodigo) codigoEliminando = null },
            title = { Text("Eliminar código") },
            text = {
                Column {
                    Text(
                        text = "¿Eliminar el código $codigoEliminando de este producto?",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    errorCodigo?.let { mensaje ->
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = mensaje,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { eliminarCodigo() },
                    enabled = !guardandoCodigo,
                ) {
                    if (guardandoCodigo) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                        )
                    } else {
                        Text("Eliminar")
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { if (!guardandoCodigo) codigoEliminando = null },
                ) {
                    Text("Cancelar")
                }
            },
        )
    }

    if (mostrandoBloqueoAdmin) {
        DialogoApp(
            onDismissRequest = { mostrandoBloqueoAdmin = false },
            title = { Text("Solo administrador") },
            text = {
                Text(
                    "Solo el administrador puede editar o eliminar este producto. " +
                        "Contáctate con él para hacer el cambio o pídele la cuenta de admin.",
                )
            },
            confirmButton = {
                TextButton(onClick = { mostrandoBloqueoAdmin = false }) {
                    Text("Entendido")
                }
            },
        )
    }

    if (mostrarEliminar && producto != null) {
        val actual = producto!!
        DialogoApp(
            onDismissRequest = { if (!eliminando) mostrarEliminar = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.Delete,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Eliminar producto")
                }
            },
            text = {
                Text("¿Eliminar \"${actual.producto}\"? Esta acción no se puede deshacer.")
            },
            confirmButton = {
                OutlinedButton(
                    onClick = {
                        eliminando = true
                        alcance.lanzarSiActivo {
                            try {
                                ApiCliente.eliminarProducto(actual.id)
                                mostrarEliminar = false
                                onEliminado()
                            } catch (fallo: Exception) {
                                mensajeAccion = fallo.message ?: "No se pudo eliminar el producto."
                                mostrarEliminar = false
                            } finally {
                                eliminando = false
                            }
                        }
                    },
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.error.copy(alpha = 0.55f),
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error,
                    ),
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { if (!eliminando) mostrarEliminar = false },
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.outlineVariant,
                    ),
                ) {
                    Text("Cancelar")
                }
            },
        )
    }
}

@Composable
private fun DialogoApp(
    onDismissRequest: () -> Unit,
    title: (@Composable () -> Unit)? = null,
    text: (@Composable () -> Unit)? = null,
    confirmButton: @Composable () -> Unit,
    dismissButton: (@Composable () -> Unit)? = null,
) {
    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = title,
        text = text,
        confirmButton = confirmButton,
        dismissButton = dismissButton,
        shape = RoundedCornerShape(22.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        textContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        tonalElevation = 8.dp,
    )
}

@Composable
private fun DatoDetalle(etiqueta: String, valor: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
    ) {
        Text(
            text = etiqueta,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = valor,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1.2f),
        )
    }
}

@Composable
private fun BarrasCodigo(codigo: String) {
    val limpio = codigo.filterNot { caracter -> caracter.isWhitespace() }
    val barras = remember(limpio) {
        if (limpio.isBlank()) {
            emptyList()
        } else {
            (0 until 44).map { indice ->
                ((limpio[indice % limpio.length].code + indice * 7) % 3) + 1
            }
        }
    }

    if (barras.isNotEmpty()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(38.dp),
            horizontalArrangement = Arrangement.spacedBy(1.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            barras.forEach { grosor ->
                Box(
                    modifier = Modifier
                        .width(grosor.dp)
                        .fillMaxHeight()
                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.82f)),
                )
            }
        }
    }
}

@Composable
private fun PantallaFormulario(
    categoriaInicial: Seccion,
    productoId: String?,
    ciudadInicial: String? = null,
) {
    val alcance = rememberCoroutineScope()
    var categoriaGuardada by rememberSaveable { mutableStateOf(categoriaInicial.name) }
    val categoria = seccionPorNombre(categoriaGuardada, categoriaInicial)
    var producto by rememberSaveable { mutableStateOf("") }
    var codigo by rememberSaveable { mutableStateOf("") }
    var cantidad by rememberSaveable { mutableStateOf("") }
    var estado by rememberSaveable { mutableStateOf("") }
    var ciudad by rememberSaveable { mutableStateOf(ciudadInicial.orEmpty()) }
    var campos by remember { mutableStateOf<List<CampoFormulario>>(emptyList()) }
    val atributos = remember { mutableStateMapOf<String, String>() }
    var cargandoCampos by remember { mutableStateOf(true) }
    var cargandoProducto by remember { mutableStateOf(productoId != null) }
    var guardando by remember { mutableStateOf(false) }
    var mensajeError by remember { mutableStateOf<String?>(null) }
    var mensajeExito by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(categoria) {
        cargandoCampos = true
        try {
            campos = ApiCliente.campos(categoria.titulo)
        } catch (error: Exception) {
            mensajeError = error.message ?: "No se pudieron cargar las características."
            campos = emptyList()
        } finally {
            cargandoCampos = false
        }
    }

    LaunchedEffect(productoId) {
        if (productoId == null) {
            cargandoProducto = false
        } else {
            cargandoProducto = true
            try {
                val guardado = ApiCliente.producto(productoId)
                producto = guardado.producto
                codigo = guardado.codigo
                cantidad = guardado.cantidad.toString()
                estado = guardado.estado
                ciudad = guardado.ciudad ?: ciudad
                categoriaGuardada = Seccion.entries
                    .firstOrNull { it.titulo == guardado.categoria }
                    ?.name
                    ?: categoriaInicial.name
                atributos.clear()
                atributos.putAll(guardado.atributos)
            } catch (error: Exception) {
                mensajeError = error.message ?: "No se pudo cargar el producto."
            } finally {
                cargandoProducto = false
            }
        }
    }

    fun guardarProducto() {
        val cantidadNumero = cantidad.toIntOrNull()
        val error = when {
            producto.isBlank() -> "Escribe el nombre del producto."
            codigo.isBlank() -> "Escribe el código, IMEI o código de barras."
            cantidadNumero == null || cantidadNumero < 0 -> "Escribe una cantidad válida."
            else -> null
        }

        mensajeError = error
        if (error != null) return

        guardando = true
        mensajeExito = null

        val datos = DatosProducto(
            producto = producto.trim(),
            codigo = codigo.trim(),
            cantidad = cantidadNumero ?: 0,
            estado = estado.trim(),
            categoria = categoria.titulo,
            ciudad = ciudad.trim(),
            atributos = atributos.toMap(),
        )

        alcance.lanzarSiActivo {
            try {
                val guardado = if (productoId == null) {
                    ApiCliente.crearProducto(datos)
                } else {
                    ApiCliente.actualizarProducto(productoId, datos)
                }

                mensajeExito = if (productoId == null) {
                    "Producto guardado: ${guardado.producto}"
                } else {
                    "Producto actualizado: ${guardado.producto}"
                }

                if (productoId == null) {
                    producto = ""
                    codigo = ""
                    cantidad = ""
                    estado = ""
                    atributos.clear()
                }
            } catch (error: Exception) {
                mensajeError = error.message ?: "No se pudo guardar el producto."
            } finally {
                guardando = false
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 20.dp),
    ) {
        Text(
            text = if (productoId == null) "Cargar producto" else "Editar producto",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = if (productoId == null) {
                "Completa los datos principales y las características que llegaron desde el Excel."
            } else {
                "Corrige los datos del producto. Las características se cargan desde la base de datos."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "1. Categoría",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Seccion.entries.forEach { seccion ->
                FilterChip(
                    selected = seccion == categoria,
                    onClick = {
                        categoriaGuardada = seccion.name
                        atributos.clear()
                        mensajeError = null
                        mensajeExito = null
                    },
                    label = { Text(seccion.titulo) },
                    leadingIcon = if (seccion == categoria) {
                        {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    } else {
                        null
                    },
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Ciudad / tienda: ${ciudad.ifBlank { "Sin ciudad" }}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "2. Datos principales",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = producto,
            onValueChange = {
                producto = it
                mensajeError = null
            },
            label = { Text("Producto") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = codigo,
            onValueChange = {
                codigo = it
                mensajeError = null
            },
            label = { Text("Código / IMEI / código de barras") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = cantidad,
                onValueChange = { texto ->
                    cantidad = texto.filter { caracter -> caracter.isDigit() }
                    mensajeError = null
                },
                label = { Text("Cantidad") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f),
            )

            OutlinedTextField(
                value = estado,
                onValueChange = { estado = it },
                label = { Text("Estado") },
                singleLine = true,
                modifier = Modifier.weight(1f),
            )
        }

        if (cargandoCampos || cargandoProducto) {
            Spacer(modifier = Modifier.height(18.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Cargando características...",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        if (campos.isNotEmpty()) {
            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "3. Características del producto",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Estas características salen de los Excel importados. Selecciona o completa cada una.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(10.dp))

            campos.forEach { campo ->
                CampoDinamico(
                    campo = campo,
                    valor = atributos[campo.id].orEmpty(),
                    onCambio = { valor ->
                        atributos[campo.id] = valor
                        mensajeError = null
                    },
                )
                Spacer(modifier = Modifier.height(10.dp))
            }
        } else if (!cargandoCampos) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Todavía no hay características para esta categoría. Se agregan al importar un Excel.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        mensajeError?.let { texto ->
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = texto,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        mensajeExito?.let { texto ->
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp),
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = texto,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Button(
            onClick = { guardarProducto() },
            enabled = !guardando && !cargandoProducto && !cargandoCampos,
            shape = RoundedCornerShape(50),
            border = BorderStroke(
                1.dp,
                MaterialTheme.colorScheme.primary.copy(alpha = 0.55f),
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
        ) {
            if (guardando) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Guardando...")
            } else {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (productoId == null) "Guardar producto" else "Guardar cambios")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun CampoDinamico(
    campo: CampoFormulario,
    valor: String,
    onCambio: (String) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = campo.nombre,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(4.dp))

        if (campo.opciones.isNotEmpty()) {
            var abierto by remember { mutableStateOf(false) }
            val valorVisible = campo.opciones.firstOrNull { opcion ->
                opcion.equals(valor, ignoreCase = true)
            } ?: valor

            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = { abierto = true },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                ) {
                    Text(
                        text = valorVisible.ifBlank { "Seleccionar" },
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Start,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Icon(
                        imageVector = Icons.Filled.ArrowDropDown,
                        contentDescription = null,
                    )
                }

                DropdownMenu(
                    expanded = abierto,
                    onDismissRequest = { abierto = false },
                ) {
                    campo.opciones.forEach { opcion ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = opcion,
                                    fontWeight = if (opcion.equals(valor, ignoreCase = true)) {
                                        FontWeight.SemiBold
                                    } else {
                                        FontWeight.Normal
                                    },
                                )
                            },
                            onClick = {
                                onCambio(opcion)
                                abierto = false
                            },
                        )
                    }
                }
            }
        } else {
            OutlinedTextField(
                value = valor,
                onValueChange = onCambio,
                singleLine = true,
                keyboardOptions = if (campo.tipo == "numero") {
                    KeyboardOptions(keyboardType = KeyboardType.Number)
                } else {
                    KeyboardOptions.Default
                },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

/**
 * Tipos MIME que acepta el selector del sistema para archivos de Excel o CSV.
 * No se necesita permiso de almacenamiento: se usa el selector seguro de Android.
 */
private val TIPOS_EXCEL = arrayOf(
    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
    "application/vnd.ms-excel",
    "text/csv",
    "text/comma-separated-values",
)

private val TIENDAS = listOf(
    "BITEL ASCENSIÓN",
    "BITEL LIRCAY",
    "BITEL MANCHEGO",
    "BITEL VIRREY",
    "CLARO LIRCAY",
    "CLARO MANCHEGO",
    "CLARO PAUCARÁ",
    "CLARO VIRREY TOLEDO",
)

private val ColorOrdenFiltro = Color(0xFF2F6FED)
private val ColorStockFiltro = Color(0xFF1E8E5A)
private val ColorCiudadFiltro = Color(0xFFB26A00)

/**
 * Pantalla para subir un Excel por categoría. Por ahora selecciona y valida el
 * archivo; la lectura y comparación con el inventario se conectarán después.
 */
@Composable
private fun TablaProductosExcel(muestra: List<ProductoPrevisualizacion>) {
    val scrollHorizontal = rememberScrollState()
    val anchoTabla = 720.dp

    Column {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    1.dp,
                    MaterialTheme.colorScheme.outlineVariant,
                    RoundedCornerShape(12.dp),
                ),
        ) {
            Column(
                modifier = Modifier
                    .horizontalScroll(scrollHorizontal)
                    .width(anchoTabla),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(GrafitoSuave)
                        .padding(horizontal = 8.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Producto",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1.7f),
                    )
                    Text(
                        text = "Código",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1.1f),
                    )
                    Text(
                        text = "Categoría",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(0.9f),
                    )
                    Text(
                        text = "Cant.",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.End,
                        modifier = Modifier.width(46.dp),
                    )
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp),
                ) {
                    itemsLista(muestra) { item ->
                        HorizontalDivider(
                            thickness = 1.dp,
                            color = MaterialTheme.colorScheme.outlineVariant,
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = item.producto,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1.7f),
                            )
                            Text(
                                text = item.codigo,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1.1f),
                            )
                            Text(
                                text = item.categoria,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(0.9f),
                            )
                            Text(
                                text = item.cantidad.toString(),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.End,
                                modifier = Modifier.width(46.dp),
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Desliza la tabla hacia los lados y hacia abajo para ver todos los productos.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun PantallaImportar(
    ciudad: String,
) {
    val contexto = LocalContext.current
    val alcance = rememberCoroutineScope()
    var archivoUri by rememberSaveable { mutableStateOf<String?>(null) }
    var archivoNombre by rememberSaveable { mutableStateOf<String?>(null) }
    var archivoTamano by rememberSaveable { mutableStateOf<Long?>(null) }
    var previsualizando by remember { mutableStateOf(false) }
    var previsualizacion by remember { mutableStateOf<PrevisualizacionImportacion?>(null) }
    var subiendo by remember { mutableStateOf(false) }
    var errorSubida by remember { mutableStateOf<String?>(null) }
    var resultadoImportacion by remember { mutableStateOf<ResultadoImportacion?>(null) }

    fun limpiar() {
        archivoUri = null
        archivoNombre = null
        archivoTamano = null
        previsualizacion = null
        previsualizando = false
        errorSubida = null
    }

    LaunchedEffect(archivoUri, ciudad) {
        val uri = archivoUri ?: return@LaunchedEffect

        if (ciudad.isBlank()) {
            errorSubida = "No tienes una tienda asignada."
            return@LaunchedEffect
        }

        previsualizando = true
        previsualizacion = null
        errorSubida = null

        try {
            previsualizacion = ApiCliente.previsualizarExcel(
                contexto = contexto,
                uri = Uri.parse(uri),
                ciudad = ciudad,
            )
        } catch (error: Exception) {
            errorSubida = error.message ?: "No se pudo leer el Excel."
        } finally {
            previsualizando = false
        }
    }

    val selector = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            archivoUri = uri.toString()
            val (nombre, tamano) = consultarArchivo(contexto, uri)
            archivoNombre = nombre
            archivoTamano = tamano
            try {
                contexto.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            } catch (_: SecurityException) {
                // Algunos proveedores no permiten conservar el permiso.
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 20.dp),
    ) {
        Text(
            text = "Subir Excel",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Ciudad / tienda: $ciudad",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Archivo Excel",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
        )

        Spacer(modifier = Modifier.height(8.dp))

        SelectorArchivo(
            nombre = archivoNombre,
            tamano = archivoTamano,
            onElegir = {
                if (ciudad.isBlank()) {
                    errorSubida = "Primero elige la ciudad del Excel."
                } else {
                    selector.launch(TIPOS_EXCEL)
                }
            },
            onQuitar = {
                limpiar()
            },
        )

        Spacer(modifier = Modifier.height(20.dp))

        if (previsualizando) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Leyendo Excel...",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        previsualizacion?.let { vista ->
            val forma = RoundedCornerShape(18.dp)

            Surface(
                shape = forma,
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, forma),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Vista previa del Excel",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = "${vista.productos} productos · ${vista.campos} campos",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = "Stock físico: ${vista.stockFisico} · Servicios: ${vista.servicios}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    vista.grupos.forEach { grupo ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp),
                        ) {
                            Text(
                                text = grupo.categoria,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text = "${grupo.productos} · stock ${grupo.stock}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    if (vista.muestra.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Productos que se subirán",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        TablaProductosExcel(vista.muestra)
                        if (vista.productos > vista.muestra.size) {
                            Spacer(modifier = Modifier.height(5.dp))
                            Text(
                                text = "Mostrando ${vista.muestra.size} de ${vista.productos}. Se importarán todos.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    if (vista.errores.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Observaciones:",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        vista.errores.take(8).forEach { error ->
                            Text(
                                text = "• $error",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                            )
                        }
                    }

                    if (vista.duplicado) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Este Excel ya se subió hoy" +
                                (vista.importacionDuplicada?.ciudad?.let { " para $it" } ?: "") +
                                ". Limpia y elige otro archivo.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = {
                        val uri = archivoUri
                        if (uri == null || vista.duplicado) return@Button

                        subiendo = true
                        errorSubida = null
                        alcance.lanzarSiActivo {
                            try {
                                resultadoImportacion = ApiCliente.importarExcel(
                                    contexto = contexto,
                                    uri = Uri.parse(uri),
                                    categoria = "Otros",
                                    ciudad = ciudad,
                                )
                                limpiar()
                            } catch (error: Exception) {
                                errorSubida = error.message ?: "No se pudo subir el Excel."
                            } finally {
                                subiendo = false
                            }
                        }
                    },
                    enabled = !subiendo && !vista.duplicado && vista.productos > 0,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.55f),
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                ) {
                    if (subiendo) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(19.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Outlined.UploadFile,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(7.dp))
                        Text("Subir Excel")
                    }
                }

                OutlinedButton(
                    onClick = { limpiar() },
                    enabled = !subiendo,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.outlineVariant,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                ) {
                    Text("Limpiar")
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }

    resultadoImportacion?.let { resultado ->
        DialogoApp(
            onDismissRequest = { resultadoImportacion = null },
            title = { Text("Excel importado") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text("Archivo: ${resultado.archivo}", style = MaterialTheme.typography.bodySmall)
                    Text(
                        text = "Ciudad: ${resultado.ciudad ?: ciudad}",
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Text("Filas leídas: ${resultado.totalFilas}", style = MaterialTheme.typography.bodySmall)
                    Text("Productos nuevos: ${resultado.creados}", style = MaterialTheme.typography.bodySmall)
                    Text("Productos actualizados: ${resultado.actualizados}", style = MaterialTheme.typography.bodySmall)
                    Text("Campos nuevos: ${resultado.camposNuevos}", style = MaterialTheme.typography.bodySmall)

                    if (resultado.categorias.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Categorías: ${resultado.categorias.joinToString(", ")}",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }

                    if (resultado.errores.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Observaciones:",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        resultado.errores.take(10).forEach { error ->
                            Text(
                                text = "• $error",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { resultadoImportacion = null }) {
                    Text("Cerrar")
                }
            },
        )
    }

    if (errorSubida != null) {
        DialogoApp(
            onDismissRequest = { errorSubida = null },
            title = { Text("No se pudo subir el Excel") },
            text = {
                Text(
                    text = errorSubida ?: "",
                    style = MaterialTheme.typography.bodySmall,
                )
            },
            confirmButton = {
                TextButton(onClick = { errorSubida = null }) {
                    Text("Cerrar")
                }
            },
        )
    }
}

@Composable
private fun SelectorArchivo(
    nombre: String?,
    tamano: Long?,
    onElegir: () -> Unit,
    onQuitar: () -> Unit,
) {
    val forma = RoundedCornerShape(20.dp)

    Surface(
        shape = forma,
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, forma),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.UploadFile,
                    contentDescription = null,
                    modifier = Modifier.size(26.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (nombre == null) {
                Text(
                    text = "Elige tu archivo Excel",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "Formatos .xlsx, .xls o .csv",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Spacer(modifier = Modifier.height(12.dp))

                Button(onClick = onElegir) {
                    Icon(
                        imageVector = Icons.Outlined.UploadFile,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Elegir archivo Excel")
                }
            } else {
                Text(
                    text = nombre,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = formatearTamano(tamano),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedButton(onClick = onElegir) {
                        Text("Cambiar")
                    }
                    TextButton(onClick = onQuitar) {
                        Text("Quitar")
                    }
                }
            }
        }
    }
}

@Composable
private fun TarjetaFormatoExcel() {
    val forma = RoundedCornerShape(20.dp)

    Surface(
        shape = forma,
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, forma),
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = "¿Qué debe incluir el Excel?",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Producto  ·  Código / IMEI  ·  Stock  ·  Estado",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Así el sistema podrá comparar cada producto con el inventario y avisarte si está en stock o si debe subirse.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private fun consultarArchivo(contexto: Context, uri: Uri): Pair<String, Long?> {
    var nombre = uri.lastPathSegment ?: "Archivo Excel"
    var tamano: Long? = null

    try {
        contexto.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val columnaNombre = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                val columnaTamano = cursor.getColumnIndex(OpenableColumns.SIZE)

                if (columnaNombre >= 0) {
                    nombre = cursor.getString(columnaNombre)
                        ?.takeIf { it.isNotBlank() }
                        ?: nombre
                }
                if (columnaTamano >= 0 && !cursor.isNull(columnaTamano)) {
                    tamano = cursor.getLong(columnaTamano)
                }
            }
        }
    } catch (_: Exception) {
        // Si el proveedor no expone metadatos, se conserva el nombre de la URI.
    }

    if (tamano == null || tamano <= 0) {
        try {
            contexto.contentResolver.openAssetFileDescriptor(uri, "r")?.use { descriptor ->
                if (descriptor.length > 0) tamano = descriptor.length
            }
        } catch (_: Exception) {
            // El peso se termina de validar al subir el archivo.
        }
    }

    val extension = extensionArchivoVisible(contexto, uri, nombre)
    val base = nombre
        .replace(Regex("""[\\/:*?"<>|]"""), "_")
        .trim()
        .ifBlank { "excel" }
    val extensionActual = base.substringAfterLast('.', "").lowercase()

    if (extensionActual !in setOf("xlsx", "xls", "csv")) {
        nombre = "$base$extension"
    } else {
        nombre = base
    }

    return nombre to tamano
}

private fun tipoArchivoVisible(contexto: Context, uri: Uri): String {
    return try {
        contexto.contentResolver.getType(uri)
            ?.takeIf { it.isNotBlank() }
            ?: "application/octet-stream"
    } catch (_: Exception) {
        "application/octet-stream"
    }
}

private fun extensionArchivoVisible(
    contexto: Context,
    uri: Uri,
    nombre: String,
): String {
    val actual = nombre.substringAfterLast('.', "").lowercase()
    if (actual in setOf("xlsx", "xls", "csv")) return ".$actual"

    val tipo = tipoArchivoVisible(contexto, uri).lowercase()
    return when {
        "spreadsheetml" in tipo -> ".xlsx"
        "ms-excel" in tipo -> ".xls"
        "csv" in tipo -> ".csv"
        else -> ".xlsx"
    }
}

private fun formatearTamano(bytes: Long?): String {
    if (bytes == null || bytes <= 0) return "Se verificará al subir"

    val kb = bytes / 1024.0
    return if (kb < 1024) {
        "${kb.toInt()} KB"
    } else {
        "%.1f MB".format(kb / 1024.0)
    }
}

// ============================================================
// PANEL DE ADMINISTRACIÓN
// ============================================================

private fun normalizarCiudadAdmin(valor: String?): String {
    return java.text.Normalizer
        .normalize(valor.orEmpty(), java.text.Normalizer.Form.NFD)
        .replace(Regex("\\p{M}+"), "")
        .trim()
        .uppercase()
}

private fun tiendaAdminVacia(ciudad: String): TiendaAdmin {
    return TiendaAdmin(
        ciudad = ciudad,
        productos = 0,
        stockInicial = 0,
        stockActual = 0,
        faltantes = 0,
        sobrantes = 0,
        nuevos = 0,
        escaneadosHoy = 0,
        importaciones = 0,
        ultimaImportacion = null,
        ultimoArchivo = null,
        usuarios = 0,
        categorias = emptyList(),
    )
}

private fun tiendasAdmin(resumen: ResumenAdmin?): List<TiendaAdmin> {
    val lista = resumen?.tiendas.orEmpty()
    val mapa = lista.associateBy { normalizarCiudadAdmin(it.ciudad) }
    val base = TIENDAS.map { nombre ->
        mapa[normalizarCiudadAdmin(nombre)] ?: tiendaAdminVacia(nombre)
    }
    val extras = lista.filter { tienda ->
        TIENDAS.none { nombre ->
            normalizarCiudadAdmin(nombre) == normalizarCiudadAdmin(tienda.ciudad)
        }
    }
    return base + extras
}

private fun categoriaAdminDe(tienda: TiendaAdmin, categoria: String): CategoriaAdmin {
    return tienda.categorias.firstOrNull {
        normalizarCiudadAdmin(it.categoria) == normalizarCiudadAdmin(categoria)
    } ?: CategoriaAdmin(
        categoria = categoria,
        productos = 0,
        stockInicial = 0,
        stockActual = 0,
        faltantes = 0,
        sobrantes = 0,
        nuevos = 0,
    )
}

private fun estadoReporteAdmin(fila: ReporteAdminFila): String {
    if (fila.estado.contains("NUEVO", ignoreCase = true)) return "NUEVO"
    return when {
        fila.actual > fila.inicial -> "EXCEDE"
        fila.actual == 0 && fila.inicial > 0 -> "FALTANTE"
        fila.actual < fila.inicial -> "PARCIAL"
        else -> "ENCONTRADO"
    }
}

@Composable
private fun AdminShell(
    usuario: UsuarioSesion,
    onSalir: () -> Unit,
) {
    val alcance = rememberCoroutineScope()
    val contexto = LocalContext.current
    val estadoCajon = rememberDrawerState(DrawerValue.Closed)
    var resumen by remember { mutableStateOf<ResumenAdmin?>(null) }
    var importaciones by remember { mutableStateOf<List<ImportacionAdmin>>(emptyList()) }
    var cargando by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var recarga by remember { mutableStateOf(0) }
    var recargaUsuarios by remember { mutableStateOf(0) }
    var ultimoRefresco by remember { mutableStateOf(0L) }

    var pantalla by rememberSaveable { mutableStateOf("inicio") }
    var tiendaAbierta by rememberSaveable { mutableStateOf<String?>(null) }
    var categoriaAbierta by rememberSaveable { mutableStateOf<String?>(null) }
    var productosOrigen by rememberSaveable { mutableStateOf("tienda") }
    var excelImportacionId by rememberSaveable { mutableStateOf<String?>(null) }
    var excelTitulo by rememberSaveable { mutableStateOf("Excel") }
    var excelSoloNuevos by rememberSaveable { mutableStateOf(false) }
    var excelOriginalId by rememberSaveable { mutableStateOf<String?>(null) }
    var mesAbierto by rememberSaveable { mutableStateOf<String?>(null) }
    var importacionAbierta by rememberSaveable { mutableStateOf<String?>(null) }
    var productoDetalle by rememberSaveable { mutableStateOf<String?>(null) }
    var productoEditando by rememberSaveable { mutableStateOf<String?>(null) }
    var productoFotoId by rememberSaveable { mutableStateOf<String?>(null) }
    var detalleOrigen by rememberSaveable { mutableStateOf("productos") }
    var ciudadImportar by rememberSaveable { mutableStateOf("") }
    var usuariosAmbito by rememberSaveable { mutableStateOf<String?>(null) }
    var usuariosOrigen by rememberSaveable { mutableStateOf("inicio") }
    var reporteCiudad by rememberSaveable { mutableStateOf<String?>(null) }
    var reporteMesClave by rememberSaveable { mutableStateOf<String?>(null) }
    var reporteImportacionId by rememberSaveable { mutableStateOf<String?>(null) }
    var origenSubirExcel by rememberSaveable { mutableStateOf("inicio") }
    var ciudadSubirExcel by rememberSaveable { mutableStateOf("") }

    var permisoCamara by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                contexto,
                Manifest.permission.CAMERA,
            ) == PackageManager.PERMISSION_GRANTED,
        )
    }
    val lanzadorPermisoCamara = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { concedido -> permisoCamara = concedido }

    LaunchedEffect(Unit) {
        if (!permisoCamara) {
            lanzadorPermisoCamara.launch(Manifest.permission.CAMERA)
        }
    }

    LaunchedEffect(recarga) {
        cargando = true
        error = null
        try {
            resumen = ApiCliente.resumenAdmin()
            importaciones = ApiCliente.importacionesAdmin()
        } catch (fallo: Exception) {
            error = fallo.message ?: "No se pudo cargar el panel de administración."
        } finally {
            cargando = false
        }
    }

    val tiendas = remember(resumen) { tiendasAdmin(resumen) }

    fun abrirTienda(ciudad: String) {
        tiendaAbierta = ciudad
        categoriaAbierta = null
        pantalla = "tienda"
    }

    fun abrirCategoria(categoria: Seccion) {
        productosOrigen = if (pantalla == "excelProductos") "excelProductos" else "tienda"
        categoriaAbierta = categoria.name
        pantalla = "productos"
    }

    fun abrirExcelProductos(
        titulo: String,
        importacionId: String?,
        soloNuevos: Boolean = false,
    ) {
        excelTitulo = titulo
        excelImportacionId = importacionId
        excelSoloNuevos = soloNuevos
        pantalla = "excelProductos"
    }

    fun abrirExcelOriginal(id: String, titulo: String) {
        excelOriginalId = id
        excelTitulo = titulo
        pantalla = "excelOriginal"
    }

    fun abrirMes(clave: String) {
        mesAbierto = clave
        pantalla = "mesExcel"
    }

    fun abrirDetalle(id: String, origen: String = "productos") {
        productoDetalle = id
        detalleOrigen = origen
        pantalla = "detalle"
    }

    fun abrirEditar(id: String) {
        productoEditando = id
        productoDetalle = id
        pantalla = "formulario"
    }

    fun abrirFoto(id: String) {
        productoFotoId = id
        productoDetalle = id
        pantalla = "foto"
    }

    fun abrirImportar(ciudad: String) {
        ciudadImportar = ciudad
        pantalla = "importar"
    }

    fun abrirImportacion(id: String) {
        importacionAbierta = id
        pantalla = "importacion"
    }

    fun abrirSubirExcel(origen: String, ciudad: String = "") {
        origenSubirExcel = origen
        ciudadSubirExcel = ciudad
        pantalla = "subirExcel"
    }

    fun abrirSubirExcelDesdePantalla() {
        when (pantalla) {
            "excel", "importacion" -> abrirSubirExcel("excel")
            "tienda", "productos", "excelProductos" -> abrirSubirExcel("tienda", tiendaAbierta.orEmpty())
            else -> abrirSubirExcel("inicio")
        }
    }

    fun abrirUsuarios(ciudad: String? = null) {
        usuariosAmbito = ciudad
        usuariosOrigen = if (ciudad.isNullOrBlank()) "inicio" else "tienda"
        pantalla = "usuarios"
    }

    fun abrirReportes(ciudad: String? = null) {
        reporteCiudad = ciudad
        reporteMesClave = null
        reporteImportacionId = null
        pantalla = "reportes"
    }

    fun volver() {
        when (pantalla) {
            "foto" -> {
                pantalla = "detalle"
                productoFotoId = null
                recarga += 1
            }

            "formulario" -> {
                pantalla = "detalle"
                productoEditando = null
                recarga += 1
            }

            "detalle" -> {
                pantalla = if (detalleOrigen == "reportes") "reportes" else "productos"
                productoDetalle = null
            }

            "productos" -> {
                pantalla = if (productosOrigen == "excelProductos") "excelProductos" else "tienda"
                categoriaAbierta = null
            }

            "excelProductos" -> {
                pantalla = if (mesAbierto != null) "mesExcel" else "tienda"
                excelImportacionId = null
            }

            "excelOriginal" -> {
                pantalla = if (mesAbierto != null) "mesExcel" else "tienda"
                excelOriginalId = null
            }

            "mesExcel" -> {
                pantalla = "tienda"
                mesAbierto = null
            }

            "subirExcel" -> {
                pantalla = when (origenSubirExcel) {
                    "excel" -> "excel"
                    "tienda" -> "tienda"
                    else -> "inicio"
                }
            }

            "importar" -> {
                pantalla = "excel"
                recarga += 1
            }

            "importacion" -> {
                pantalla = "excel"
                importacionAbierta = null
            }

            "tienda" -> {
                pantalla = "tiendas"
                tiendaAbierta = null
            }

            "usuarios" -> {
                if (usuariosAmbito != null) {
                    usuariosAmbito = null
                    if (usuariosOrigen == "tienda") {
                        pantalla = "tienda"
                    }
                } else {
                    usuariosOrigen = "inicio"
                    pantalla = "inicio"
                }
            }

            "reportes" -> {
                pantalla = "inicio"
                reporteCiudad = null
            }

            "reportesMes" -> {
                pantalla = "reportes"
                reporteMesClave = null
                reporteImportacionId = null
            }

            "reporteComparativo" -> {
                pantalla = "reportesMes"
                reporteImportacionId = null
            }

            "excel", "tiendas" -> pantalla = "inicio"
        }
    }

    BackHandler(enabled = pantalla !in listOf("inicio", "tiendas", "excel", "reportes")) {
        volver()
    }

    val puedeVolver = pantalla !in listOf("inicio", "tiendas", "excel", "reportes") ||
        (pantalla == "usuarios" && usuariosAmbito != null)

    val mostrarBarra = pantalla !in listOf(
        "formulario",
        "foto",
        "importar",
        "subirExcel",
    )

    ModalNavigationDrawer(
        drawerState = estadoCajon,
        gesturesEnabled = true,
        drawerContent = {
            AdminDrawer(
                usuario = usuario,
                pantalla = pantalla,
                onInicio = {
                    pantalla = "inicio"
                    alcance.lanzarSiActivo { estadoCajon.close() }
                },
                onTiendas = {
                    pantalla = "tiendas"
                    alcance.lanzarSiActivo { estadoCajon.close() }
                },
                onExcel = {
                    pantalla = "excel"
                    alcance.lanzarSiActivo { estadoCajon.close() }
                },
                onUsuarios = {
                    usuariosAmbito = null
                    usuariosOrigen = "inicio"
                    pantalla = "usuarios"
                    alcance.lanzarSiActivo { estadoCajon.close() }
                },
                onReportes = {
                    reporteCiudad = null
                    reporteMesClave = null
                    reporteImportacionId = null
                    pantalla = "reportes"
                    alcance.lanzarSiActivo { estadoCajon.close() }
                },
                onImportar = {
                    alcance.lanzarSiActivo { estadoCajon.close() }
                    abrirSubirExcel("inicio")
                },
                onSalir = {
                    alcance.lanzarSiActivo { estadoCajon.close() }
                    onSalir()
                },
                onCerrar = { alcance.lanzarSiActivo { estadoCajon.close() } },
            )
        },
    ) {
        Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column {
                CabeceraAdmin(
                    onVolver = if (puedeVolver) ({ volver() }) else null,
                    onAbrirCajon = { alcance.lanzarSiActivo { estadoCajon.open() } },
                    onRefrescar = {
                        val ahora = System.currentTimeMillis()
                        // Evita relanzar todas las pantallas por toques repetidos.
                        if (ahora - ultimoRefresco >= 800) {
                            ultimoRefresco = ahora
                            recarga += 1
                            recargaUsuarios += 1
                        }
                    },
                    onSalir = onSalir,
                )
                if (pantalla !in listOf("subirExcel", "importar")) {
                    BarraSubirExcelAdmin(
                        onClick = { abrirSubirExcelDesdePantalla() },
                    )
                }
            }
        },
        bottomBar = {
            if (mostrarBarra) {
                BarraAdmin(
                    pantalla = pantalla,
                    onInicio = { pantalla = "inicio" },
                    onTiendas = { pantalla = "tiendas" },
                    onUsuarios = { abrirUsuarios() },
                    onReportes = { abrirReportes() },
                )
            }
        },
    ) { relleno ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(relleno),
        ) {
            when (pantalla) {
                "inicio" -> AdminInicio(
                    resumen = resumen,
                    cargando = cargando,
                    error = error,
                    onTienda = { abrirTienda(it) },
                    onTiendas = { pantalla = "tiendas" },
                    onUsuarios = { abrirUsuarios() },
                    onReportes = { abrirReportes() },
                )

                "tiendas" -> AdminTiendas(
                    tiendas = tiendas,
                    cargando = cargando,
                    onTienda = { abrirTienda(it) },
                )

                "tienda" -> {
                    val tienda = tiendas.firstOrNull {
                        normalizarCiudadAdmin(it.ciudad) == normalizarCiudadAdmin(tiendaAbierta)
                    }

                    if (tienda == null) {
                        AdminVacio("No se encontró la tienda.")
                    } else {
                        AdminTiendaDetalle(
                            importaciones = importaciones,
                            ciudad = tienda.ciudad,
                            onMes = { abrirMes(it) },
                        )
                    }
                }

                "mesExcel" -> {
                    val mes = mesesAdmin(importaciones).firstOrNull {
                        it.clave == mesAbierto
                    }
                    if (mes == null) {
                        val tienda = tiendas.firstOrNull {
                            normalizarCiudadAdmin(it.ciudad) == normalizarCiudadAdmin(tiendaAbierta)
                        }
                        if (tienda != null) {
                            AdminTiendaDetalle(
                                importaciones = importaciones,
                                ciudad = tienda.ciudad,
                                onMes = { abrirMes(it) },
                            )
                        } else {
                            AdminVacio("No se encontró el mes.")
                        }
                    } else {
                        AdminMesExcel(
                            ciudad = tiendaAbierta.orEmpty(),
                            mes = mes,
                            onExcelSubido = { importacion ->
                                abrirExcelOriginal(
                                    importacion.id,
                                    "Excel subido · ${mes.etiqueta}",
                                )
                            },
                            onExcelNuevo = {
                                abrirExcelProductos(
                                    "Excel nuevo · ${mes.etiqueta}",
                                    null,
                                    soloNuevos = true,
                                )
                            },
                            onRecargar = { recarga += 1 },
                            recargaExterna = recarga,
                        )
                    }
                }

                "excelOriginal" -> AdminExcelOriginal(
                    importacionId = excelOriginalId,
                    titulo = excelTitulo,
                    recargaExterna = recarga,
                )

                "excelProductos" -> AdminExcelProductos(
                    ciudad = tiendaAbierta.orEmpty(),
                    importacionId = excelImportacionId,
                    soloNuevos = excelSoloNuevos,
                    titulo = excelTitulo,
                    onCategoria = { abrirCategoria(it) },
                    recargaExterna = recarga,
                )

                "productos" -> {
                    val seccion = Seccion.entries.firstOrNull { it.name == categoriaAbierta }
                        ?: Seccion.CELULARES

                    PantallaProductos(
                        categoria = seccion,
                        esAdmin = true,
                        ciudadFija = tiendaAbierta,
                        importacionId = excelImportacionId.takeIf { productosOrigen == "excelProductos" },
                        soloNuevos = productosOrigen == "excelProductos" && excelSoloNuevos,
                        onVer = { abrirDetalle(it) },
                        onEditar = { abrirEditar(it) },
                        onFoto = { abrirFoto(it) },
                        onEliminado = { recarga += 1 },
                        recargaExterna = recarga,
                    )
                }

                "detalle" -> PantallaDetalleProducto(
                    productoId = productoDetalle,
                    esAdmin = true,
                    onEditar = { abrirEditar(it) },
                    onTomarFoto = { abrirFoto(it) },
                    onEliminado = {
                        pantalla = if (detalleOrigen == "reportes") "reportes" else "productos"
                        productoDetalle = null
                        recarga += 1
                    },
                    recargaExterna = recarga,
                )

                "formulario" -> PantallaFormulario(
                    categoriaInicial = Seccion.entries
                        .firstOrNull { it.name == categoriaAbierta }
                        ?: Seccion.CELULARES,
                    productoId = productoEditando,
                    ciudadInicial = tiendaAbierta.orEmpty(),
                )

                "foto" -> PantallaFotoProducto(
                    productoId = productoFotoId,
                    permisoCamara = permisoCamara,
                    onPedirPermiso = {
                        lanzadorPermisoCamara.launch(Manifest.permission.CAMERA)
                    },
                    onAbrirAjustes = {
                        try {
                            contexto.startActivity(
                                Intent(
                                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                    Uri.parse("package:${contexto.packageName}"),
                                ),
                            )
                        } catch (_: Exception) {
                            // Sin pantalla de ajustes disponible.
                        }
                    },
                )

                "subirExcel" -> AdminSubirExcel(
                    ciudadInicial = ciudadSubirExcel,
                    onContinuar = { ciudad ->
                        ciudadImportar = ciudad
                        pantalla = "importar"
                    },
                )

                "importar" -> PantallaImportar(ciudad = ciudadImportar)

                "excel" -> AdminExcel(
                    tiendas = tiendas,
                    importaciones = importaciones,
                    onImportacion = { abrirImportacion(it) },
                )

                "importacion" -> {
                    val importacion = importaciones.firstOrNull { it.id == importacionAbierta }
                    if (importacion == null) {
                        AdminVacio("No se encontró la carga.")
                    } else {
                        AdminImportacionDetalle(
                            importacion = importacion,
                            onVerTienda = { ciudad -> abrirTienda(ciudad) },
                            onImportar = {
                                abrirSubirExcel("excel", importacion.ciudad.orEmpty())
                            },
                            onEliminada = {
                                pantalla = "excel"
                                importacionAbierta = null
                                recarga += 1
                            },
                        )
                    }
                }

                "usuarios" -> AdminUsuarios(
                    usuarioActual = usuario,
                    ambito = usuariosAmbito,
                    recargaExterna = recargaUsuarios,
                    onCambiarAmbito = { ambito ->
                        usuariosAmbito = ambito
                        usuariosOrigen = "inicio"
                    },
                    onDatosCambiados = { recarga += 1 },
                )

                "reportes" -> AdminReportesTiendas(
                    tiendas = tiendas,
                    importaciones = importaciones,
                    onTienda = { ciudad ->
                        reporteCiudad = ciudad
                        reporteMesClave = null
                        reporteImportacionId = null
                        pantalla = "reportesMes"
                    },
                )

                "reportesMes" -> AdminReportesMeses(
                    ciudad = reporteCiudad.orEmpty(),
                    importaciones = importaciones,
                    onMes = { mes ->
                        reporteMesClave = mes.clave
                        reporteImportacionId = mes.importaciones.firstOrNull()?.id
                        pantalla = "reporteComparativo"
                    },
                )

                "reporteComparativo" -> AdminReporteComparativo(
                    ciudad = reporteCiudad.orEmpty(),
                    importacionId = reporteImportacionId,
                    importaciones = importaciones,
                    recargaExterna = recarga,
                )
            }
        }
    }
    }
}

@Composable
private fun AdminDrawer(
    usuario: UsuarioSesion,
    pantalla: String,
    onInicio: () -> Unit,
    onTiendas: () -> Unit,
    onExcel: () -> Unit,
    onUsuarios: () -> Unit,
    onReportes: () -> Unit,
    onImportar: () -> Unit,
    onSalir: () -> Unit,
    onCerrar: () -> Unit,
) {
    ModalDrawerSheet(
        modifier = Modifier.width(300.dp),
        drawerContainerColor = MaterialTheme.colorScheme.surface,
        drawerContentColor = MaterialTheme.colorScheme.onSurface,
        windowInsets = WindowInsets(0, 0, 0, 0),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(start = 20.dp, top = 16.dp, end = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Image(
                    painter = painterResource(R.drawable.logo_pastrana),
                    contentDescription = "Pastrana",
                    modifier = Modifier.height(42.dp),
                    contentScale = ContentScale.Fit,
                )
                Spacer(modifier = Modifier.weight(1f))
                IconButton(onClick = onCerrar) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Cerrar menú",
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = usuario.nombre.ifBlank { usuario.email },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = "Administrador",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            AdminDrawerItem(
                titulo = "Inicio",
                icono = Icons.Outlined.Home,
                seleccionado = pantalla == "inicio",
                onClick = onInicio,
            )
            AdminDrawerItem(
                titulo = "Tiendas",
                icono = Icons.Outlined.Storefront,
                seleccionado = pantalla in listOf(
                    "tiendas",
                    "tienda",
                    "productos",
                    "mesExcel",
                    "excelProductos",
                    "excelOriginal",
                    "detalle",
                ),
                onClick = onTiendas,
            )
            AdminDrawerItem(
                titulo = "Excel",
                icono = Icons.Outlined.UploadFile,
                seleccionado = pantalla in listOf("excel", "importar", "importacion"),
                onClick = onExcel,
            )
            AdminDrawerItem(
                titulo = "Usuarios",
                icono = Icons.Outlined.ManageAccounts,
                seleccionado = pantalla == "usuarios",
                onClick = onUsuarios,
            )
            AdminDrawerItem(
                titulo = "Reportes",
                icono = Icons.Outlined.Assessment,
                seleccionado = pantalla in listOf(
                    "reportes",
                    "reportesMes",
                    "reporteComparativo",
                ),
                onClick = onReportes,
            )

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = onImportar,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
                    .height(48.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.CloudUpload,
                    contentDescription = null,
                    modifier = Modifier.size(19.dp),
                )
                Spacer(modifier = Modifier.width(7.dp))
                Text("Subir Excel")
            }

            Spacer(modifier = Modifier.weight(1f))

            OutlinedButton(
                onClick = onSalir,
                shape = RoundedCornerShape(50),
                border = BorderStroke(
                    1.dp,
                    MaterialTheme.colorScheme.error.copy(alpha = 0.55f),
                ),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp)
                    .height(46.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Logout,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Cerrar sesión", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun AdminDrawerItem(
    titulo: String,
    icono: ImageVector,
    seleccionado: Boolean,
    onClick: () -> Unit,
) {
    NavigationDrawerItem(
        label = {
            Text(
                text = titulo,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = if (seleccionado) FontWeight.SemiBold else FontWeight.Normal,
            )
        },
        icon = {
            Icon(
                imageVector = icono,
                contentDescription = null,
            )
        },
        selected = seleccionado,
        onClick = onClick,
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp),
        shape = RoundedCornerShape(12.dp),
        colors = NavigationDrawerItemDefaults.colors(
            selectedContainerColor = MaterialTheme.colorScheme.primary,
            selectedTextColor = MaterialTheme.colorScheme.onPrimary,
            selectedIconColor = MaterialTheme.colorScheme.onPrimary,
            unselectedContainerColor = Color.Transparent,
            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
        ),
    )
}

@Composable
private fun CabeceraAdmin(
    onVolver: (() -> Unit)?,
    onAbrirCajon: () -> Unit,
    onRefrescar: () -> Unit,
    onSalir: () -> Unit,
) {
    Surface(
        color = GrafitoProfundo,
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onAbrirCajon) {
                    Icon(
                        imageVector = Icons.Filled.Menu,
                        contentDescription = "Abrir menú",
                    )
                }

                if (onVolver != null) {
                    IconButton(onClick = onVolver) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                IconButton(onClick = onRefrescar) {
                    Icon(Icons.Outlined.Refresh, contentDescription = "Actualizar")
                }
                IconButton(onClick = onSalir) {
                    Icon(Icons.Outlined.Logout, contentDescription = "Salir")
                }
            }

            HorizontalDivider(
                thickness = 1.dp,
                color = Plata.copy(alpha = 0.32f),
            )
        }
    }
}

@Composable
private fun BarraSubirExcelAdmin(onClick: () -> Unit) {
    Surface(color = GrafitoProfundo) {
        Column {
            Button(
                onClick = onClick,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Grafito,
                    contentColor = PlataClara,
                ),
                border = BorderStroke(
                    1.dp,
                    Plata.copy(alpha = 0.35f),
                ),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 9.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .heightIn(min = 54.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .background(
                            MaterialTheme.colorScheme.primaryContainer,
                            CircleShape,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CloudUpload,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(19.dp),
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Subir Excel",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = "Toca para elegir tienda y archivo",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp),
                )
            }
            HorizontalDivider(
                thickness = 1.dp,
                color = Plata.copy(alpha = 0.20f),
            )
        }
    }
}

@Composable
private fun BarraAdmin(
    pantalla: String,
    onInicio: () -> Unit,
    onTiendas: () -> Unit,
    onUsuarios: () -> Unit,
    onReportes: () -> Unit,
) {
    Surface(color = GrafitoProfundo) {
        Column {
            HorizontalDivider(
                thickness = 1.dp,
                color = Plata.copy(alpha = 0.32f),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(vertical = 5.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
            ItemBarraAdmin(
                titulo = "Inicio",
                icono = Icons.Outlined.Home,
                seleccionado = pantalla == "inicio",
                modifier = Modifier.weight(1f),
                onClick = onInicio,
            )
            ItemBarraAdmin(
                titulo = "Tiendas",
                icono = Icons.Outlined.Storefront,
                seleccionado = pantalla in listOf(
                    "tiendas",
                    "tienda",
                    "productos",
                    "mesExcel",
                    "excelProductos",
                    "excelOriginal",
                    "detalle",
                ),
                modifier = Modifier.weight(1f),
                onClick = onTiendas,
            )
            ItemBarraAdmin(
                titulo = "Usuarios",
                icono = Icons.Outlined.ManageAccounts,
                seleccionado = pantalla == "usuarios",
                modifier = Modifier.weight(1f),
                onClick = onUsuarios,
            )
            ItemBarraAdmin(
                titulo = "Reportes",
                icono = Icons.Outlined.Assessment,
                seleccionado = pantalla in listOf(
                    "reportes",
                    "reportesMes",
                    "reporteComparativo",
                ),
                modifier = Modifier.weight(1f),
                onClick = onReportes,
            )
        }
    }
    }
}

@Composable
private fun ItemBarraAdmin(
    titulo: String,
    icono: ImageVector,
    seleccionado: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val color by animateColorAsState(
        targetValue = if (seleccionado) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        label = "colorNavAdmin",
    )
    val fondo by animateColorAsState(
        targetValue = if (seleccionado) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
        } else {
            Color.Transparent
        },
        label = "fondoNavAdmin",
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .padding(horizontal = 3.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(fondo)
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 5.dp),
    ) {
        Box(
            modifier = Modifier
                .width(22.dp)
                .height(3.dp)
                .background(
                    if (seleccionado) MaterialTheme.colorScheme.primary else Color.Transparent,
                    RoundedCornerShape(50),
                ),
        )
        Spacer(modifier = Modifier.height(4.dp))
        Icon(
            imageVector = icono,
            contentDescription = titulo,
            tint = color,
            modifier = Modifier.size(22.dp),
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = titulo,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = if (seleccionado) FontWeight.Bold else FontWeight.Normal,
            maxLines = 1,
        )
    }
}

@Composable
private fun AdminInicio(
    resumen: ResumenAdmin?,
    cargando: Boolean,
    error: String?,
    onTienda: (String) -> Unit,
    onTiendas: () -> Unit,
    onUsuarios: () -> Unit,
    onReportes: () -> Unit,
) {
    val tiendas = remember(resumen) { tiendasAdmin(resumen) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (cargando && resumen == null) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
            }
        }

        error?.let { mensaje ->
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                ) {
                    Text(
                        text = mensaje,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }
        }

        resumen?.let { datos ->
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TarjetaImportanteAdmin(
                        titulo = "Productos",
                        valor = datos.totales.productos.toString(),
                        detalle = "${datos.totales.tiendas} tiendas",
                        icono = Icons.Outlined.Inventory2,
                        modifier = Modifier.weight(1f),
                    )
                    TarjetaImportanteAdmin(
                        titulo = "Usuarios",
                        valor = (datos.totales.usuarios + datos.totales.admins).toString(),
                        detalle = "${datos.totales.admins} admin · ${datos.totales.tiendas} tiendas",
                        icono = Icons.Outlined.People,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            item {
                TarjetaInventarioAdmin(totales = datos.totales)
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BotonAccion(
                        texto = "Tiendas",
                        icono = Icons.Outlined.Storefront,
                        onClick = onTiendas,
                        modifier = Modifier.weight(1f),
                    )
                    BotonAccion(
                        texto = "Usuarios",
                        icono = Icons.Outlined.ManageAccounts,
                        onClick = onUsuarios,
                        modifier = Modifier.weight(1f),
                    )
                    BotonAccion(
                        texto = "Reportes",
                        icono = Icons.Outlined.Assessment,
                        onClick = onReportes,
                        color = Color(0xFFF0A020),
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        item {
            Text(
                text = "Todas las tiendas",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(top = 6.dp),
            )
        }

        itemsLista(tiendas, key = { tienda -> tienda.ciudad }) { tienda ->
            TarjetaTiendaAdmin(tienda = tienda, onClick = { onTienda(tienda.ciudad) })
        }
    }
}

@Composable
private fun TarjetaImportanteAdmin(
    titulo: String,
    valor: String,
    detalle: String,
    icono: ImageVector,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Grafito,
        modifier = modifier.border(
            1.dp,
            Plata.copy(alpha = 0.20f),
            RoundedCornerShape(18.dp),
        ),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icono,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(19.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = titulo,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = valor,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = color,
            )
            Text(
                text = detalle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun TarjetaInventarioAdmin(totales: TotalesAdmin) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Grafito,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                Plata.copy(alpha = 0.20f),
                RoundedCornerShape(18.dp),
            ),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.Inventory2,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(19.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Inventario",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "${totales.importaciones} Excel · ${totales.escaneadosHoy} hoy",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                DatoInventarioAdmin(
                    titulo = "Inicial",
                    valor = totales.stockInicial,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                DatoInventarioAdmin(
                    titulo = "Actual",
                    valor = totales.stockActual,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f),
                )
                DatoInventarioAdmin(
                    titulo = "Faltan",
                    valor = totales.faltantes,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.weight(1f),
                )
                DatoInventarioAdmin(
                    titulo = "Exceden",
                    valor = totales.sobrantes,
                    color = Color(0xFFF0A020),
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun DatoInventarioAdmin(
    titulo: String,
    valor: Int,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(
            text = titulo,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
        Text(
            text = valor.toString(),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = color,
            maxLines = 1,
        )
    }
}

@Composable
private fun TarjetaMetricaAdmin(
    titulo: String,
    valor: String,
    icono: ImageVector,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier.border(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant,
            RoundedCornerShape(16.dp),
        ),
    ) {
        Column(modifier = Modifier.padding(13.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icono,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(19.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = titulo,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = valor,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = color,
            )
        }
    }
}

@Composable
private fun TarjetaTiendaAdmin(
    tienda: TiendaAdmin,
    onClick: () -> Unit,
) {
    val alerta = tienda.faltantes > 0
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .border(
                1.dp,
                if (alerta) {
                    MaterialTheme.colorScheme.error.copy(alpha = 0.45f)
                } else {
                    MaterialTheme.colorScheme.outlineVariant
                },
                RoundedCornerShape(16.dp),
            ),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .background(
                        MaterialTheme.colorScheme.primaryContainer,
                        RoundedCornerShape(13.dp),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Storefront,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(24.dp),
                )
            }

            Spacer(modifier = Modifier.width(11.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = tienda.ciudad,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${tienda.productos} productos · ${tienda.usuarios} usuarios",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "Actual ${tienda.stockActual} · Inicial ${tienda.stockInicial}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                if (alerta) {
                    Text(
                        text = "${tienda.faltantes} faltan",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
                if (tienda.sobrantes > 0 || tienda.nuevos > 0) {
                    Text(
                        text = "${tienda.sobrantes} excedentes",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFFF0A020),
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}

@Composable
private fun AdminTiendas(
    tiendas: List<TiendaAdmin>,
    cargando: Boolean,
    onTienda: (String) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Text(
                text = "Tiendas",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 2.dp),
            )
        }

        if (cargando && tiendas.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
            }
        }

        itemsLista(tiendas, key = { tienda -> tienda.ciudad }) { tienda ->
            TarjetaTiendaAdmin(tienda = tienda, onClick = { onTienda(tienda.ciudad) })
        }
    }
}

private data class MesExcelAdmin(
    val clave: String,
    val etiqueta: String,
    val importaciones: List<ImportacionAdmin>,
)

private fun mesesAdmin(importaciones: List<ImportacionAdmin>): List<MesExcelAdmin> {
    return importaciones
        .groupBy { importacion -> importacion.creadoEn.orEmpty().take(7) }
        .map { (clave, lista) ->
            MesExcelAdmin(
                clave = clave,
                etiqueta = mesAdmin(lista.first().creadoEn)
                    .replaceFirstChar { letra -> letra.uppercase() },
                importaciones = lista.sortedByDescending { it.creadoEn.orEmpty() },
            )
        }
        .sortedByDescending { mes -> mes.clave }
}

@Composable
private fun AdminTiendaDetalle(
    importaciones: List<ImportacionAdmin>,
    ciudad: String,
    onMes: (String) -> Unit,
) {
    val meses = mesesAdmin(
        importaciones.filter {
            normalizarCiudadAdmin(it.ciudad) == normalizarCiudadAdmin(ciudad)
        },
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (meses.isEmpty()) {
            item {
                AdminVacio("Esta tienda todavía no tiene Excel subidos.")
            }
        } else {
            itemsLista(meses, key = { mes -> mes.clave }) { mes ->
                TarjetaMesExcel(
                    mes = mes,
                    onClick = { onMes(mes.clave) },
                )
            }
        }
    }
}

@Composable
private fun TarjetaMesExcel(
    mes: MesExcelAdmin,
    etiqueta: String? = null,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Grafito,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .border(
                1.dp,
                Plata.copy(alpha = 0.20f),
                RoundedCornerShape(16.dp),
            ),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(
                        MaterialTheme.colorScheme.secondaryContainer,
                        RoundedCornerShape(12.dp),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Folder,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.size(23.dp),
                )
            }
            Spacer(modifier = Modifier.width(11.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = mes.etiqueta,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = etiqueta ?: "${mes.importaciones.size} Excel subido(s)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun AdminMesExcel(
    ciudad: String,
    mes: MesExcelAdmin,
    onExcelSubido: (ImportacionAdmin) -> Unit,
    onExcelNuevo: () -> Unit,
    onRecargar: () -> Unit,
    recargaExterna: Int = 0,
) {
    val alcance = rememberCoroutineScope()
    var productosNuevos by remember { mutableStateOf<List<Producto>>(emptyList()) }
    var cargandoNuevos by remember { mutableStateOf(true) }
    var recargaNuevos by remember { mutableStateOf(0) }
    var eliminarSubido by remember { mutableStateOf<ImportacionAdmin?>(null) }
    var eliminarNuevo by remember { mutableStateOf(false) }
    var eliminando by remember { mutableStateOf(false) }
    var errorEliminar by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(ciudad, mes.clave, recargaNuevos, recargaExterna) {
        cargandoNuevos = true
        productosNuevos = runCatching {
            ApiCliente.productos(ciudad = ciudad, soloNuevos = true)
        }.getOrDefault(emptyList())
        cargandoNuevos = false
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        errorEliminar?.let { mensaje ->
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                ) {
                    Text(
                        text = mensaje,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }
        }

        item {
            Text(
                text = mes.etiqueta,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
            )
        }

        itemsLista(mes.importaciones, key = { importacion -> "subido-${importacion.id}" }) { importacion ->
            TarjetaExcelAdmin(
                titulo = "Excel subido",
                subtitulo = "${importacion.archivo} · ${fechaProducto(importacion.creadoEn)}",
                productos = importacion.productos,
                inicial = null,
                actual = null,
                tipoDescarga = "esperado",
                importacionIdDescarga = importacion.id,
                ciudad = ciudad,
                puedeVer = true,
                onVer = { onExcelSubido(importacion) },
                onEliminar = { eliminarSubido = importacion },
            )
        }

        item {
            TarjetaExcelAdmin(
                titulo = "Excel nuevo",
                subtitulo = if (cargandoNuevos) {
                    "Cargando cambios de la tienda..."
                } else {
                    "Cambios hechos por la tienda con fotos e IMEI"
                },
                productos = productosNuevos.size,
                inicial = productosNuevos.sumOf { it.cantidad },
                actual = productosNuevos.sumOf { it.stockActual },
                tipoDescarga = "nuevo",
                importacionIdDescarga = null,
                ciudad = ciudad,
                puedeVer = true,
                onVer = onExcelNuevo,
                onEliminar = { eliminarNuevo = true },
            )
        }
    }

    eliminarSubido?.let { importacion ->
        DialogoApp(
            onDismissRequest = { if (!eliminando) eliminarSubido = null },
            title = { Text("Eliminar Excel subido") },
            text = {
                Text(
                    text = "Se eliminarán el Excel, sus productos, escaneos e imágenes. Esta acción no se puede deshacer.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            confirmButton = {
                TextButton(
                    enabled = !eliminando,
                    onClick = {
                        eliminando = true
                        errorEliminar = null
                        alcance.lanzarSiActivo {
                            try {
                                ApiCliente.eliminarImportacion(importacion.id)
                                eliminarSubido = null
                                recargaNuevos += 1
                                onRecargar()
                            } catch (fallo: Exception) {
                                errorEliminar = fallo.message ?: "No se pudo eliminar el Excel."
                            } finally {
                                eliminando = false
                            }
                        }
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error,
                    ),
                ) {
                    Text("Eliminar todo")
                }
            },
            dismissButton = {
                TextButton(onClick = { eliminarSubido = null }, enabled = !eliminando) {
                    Text("Cancelar")
                }
            },
        )
    }

    if (eliminarNuevo) {
        DialogoApp(
            onDismissRequest = { if (!eliminando) eliminarNuevo = false },
            title = { Text("Eliminar Excel nuevo") },
            text = {
                Text(
                    text = "Se eliminarán los cambios de la tienda: productos nuevos, IMEI agregados, escaneos, stock actual e imágenes. El Excel subido original se conserva.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            confirmButton = {
                TextButton(
                    enabled = !eliminando,
                    onClick = {
                        eliminando = true
                        errorEliminar = null
                        alcance.lanzarSiActivo {
                            try {
                                ApiCliente.eliminarNuevoTienda(ciudad)
                                eliminarNuevo = false
                                recargaNuevos += 1
                                onRecargar()
                            } catch (fallo: Exception) {
                                errorEliminar = fallo.message
                                    ?: "No se pudo eliminar el Excel nuevo."
                            } finally {
                                eliminando = false
                            }
                        }
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error,
                    ),
                ) {
                    Text("Eliminar cambios")
                }
            },
            dismissButton = {
                TextButton(onClick = { eliminarNuevo = false }, enabled = !eliminando) {
                    Text("Cancelar")
                }
            },
        )
    }
}

@Composable
private fun TarjetaExcelAdmin(
    titulo: String,
    subtitulo: String,
    productos: Int,
    inicial: Int?,
    actual: Int?,
    tipoDescarga: String,
    importacionIdDescarga: String? = null,
    ciudad: String,
    puedeVer: Boolean,
    onVer: () -> Unit,
    onEliminar: (() -> Unit)? = null,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Grafito,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                Plata.copy(alpha = 0.20f),
                RoundedCornerShape(18.dp),
            ),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .background(
                            MaterialTheme.colorScheme.primaryContainer,
                            RoundedCornerShape(12.dp),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Description,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = titulo,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = subtitulo,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DatoInventarioAdmin(
                    titulo = "Productos",
                    valor = productos,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                if (inicial != null) {
                    DatoInventarioAdmin(
                        titulo = "Inicial",
                        valor = inicial,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                }
                if (actual != null) {
                    DatoInventarioAdmin(
                        titulo = "Actual",
                        valor = actual,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onVer,
                    enabled = puedeVer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp),
                ) {
                    Text("Ver productos")
                }
                BotonDescargarExcel(
                    tipo = tipoDescarga,
                    ciudad = ciudad,
                    importacionId = importacionIdDescarga,
                    habilitado = puedeVer,
                    modifier = Modifier.weight(1f),
                )
                if (onEliminar != null) {
                    OutlinedButton(
                        onClick = onEliminar,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.error.copy(alpha = 0.55f),
                        ),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error,
                        ),
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier
                            .width(44.dp)
                            .height(42.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Delete,
                            contentDescription = "Eliminar Excel",
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TarjetaHistorialExcel(
    importacion: ImportacionAdmin,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Grafito,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .border(
                1.dp,
                Plata.copy(alpha = 0.20f),
                RoundedCornerShape(14.dp),
            ),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        MaterialTheme.colorScheme.secondaryContainer,
                        RoundedCornerShape(11.dp),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Description,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.size(21.dp),
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Excel ${mesAdmin(importacion.creadoEn)}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "${importacion.archivo} · ${fechaProducto(importacion.creadoEn)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${importacion.productos} productos · ${importacion.totalFilas} filas",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun BotonDescargarExcel(
    tipo: String,
    ciudad: String,
    importacionId: String? = null,
    usarComparativo: Boolean = false,
    habilitado: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val contexto = LocalContext.current
    val alcance = rememberCoroutineScope()
    var bytes by remember { mutableStateOf<ByteArray?>(null) }
    var nombreArchivo by remember { mutableStateOf("") }
    var estado by remember { mutableStateOf("inactivo") }
    var mensaje by remember { mutableStateOf("") }
    var dialogo by remember { mutableStateOf(false) }
    var uriGuardada by remember { mutableStateOf<Uri?>(null) }

    val trabajando = estado == "descargando" || estado == "guardando"

    val selector = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument(
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
        ),
    ) { uri ->
        if (uri == null) {
            estado = "cancelado"
            mensaje = "No se guardó el archivo."
            dialogo = true
        } else {
            val contenido = bytes
            if (contenido == null) {
                estado = "error"
                mensaje = "No se pudo preparar el archivo."
                dialogo = true
            } else {
                estado = "guardando"
                mensaje = "Guardando el Excel en el dispositivo..."
                dialogo = true
                runCatching {
                    contexto.contentResolver.openOutputStream(uri)?.use { salida ->
                        salida.write(contenido)
                    } ?: error("No se pudo abrir el archivo para guardar.")
                }.onSuccess {
                    uriGuardada = uri
                    estado = "listo"
                    mensaje = "Excel descargado correctamente."
                }.onFailure { fallo ->
                    estado = "error"
                    mensaje = fallo.message ?: "No se pudo guardar el Excel."
                }
            }
        }
        bytes = null
    }

    Column(modifier = modifier) {
        OutlinedButton(
            onClick = {
                dialogo = true
                estado = "descargando"
                mensaje = "Generando el Excel..."
                uriGuardada = null

                alcance.lanzarSiActivo {
                    try {
                        val contenido = when {
                            usarComparativo -> ApiCliente.descargarReporteComparativo(
                                ciudad = ciudad,
                                importacionId = importacionId.orEmpty(),
                            )
                            !importacionId.isNullOrBlank() -> ApiCliente.descargarExcelImportacion(importacionId)
                            else -> ApiCliente.descargarReporteExcel(tipo, ciudad)
                        }
                        bytes = contenido
                        val fecha = java.text.SimpleDateFormat(
                            "yyyy-MM-dd",
                            java.util.Locale.US,
                        ).format(java.util.Date())
                        val tienda = ciudad
                            .replace(' ', '_')
                            .replace('/', '_')
                        nombreArchivo = "inventario-$tipo-$tienda-$fecha.xlsx"
                        estado = "guardando"
                        mensaje = "Elige la carpeta donde guardar el Excel..."
                        selector.launch(nombreArchivo)
                    } catch (fallo: Exception) {
                        estado = "error"
                        mensaje = fallo.message ?: "No se pudo descargar el Excel."
                    }
                }
            },
            enabled = habilitado && !trabajando,
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(horizontal = 8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(42.dp),
        ) {
            if (trabajando) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Descargando...", style = MaterialTheme.typography.labelMedium)
            } else {
                Icon(
                    imageVector = Icons.Outlined.Download,
                    contentDescription = null,
                    modifier = Modifier.size(17.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Descargar", style = MaterialTheme.typography.labelMedium)
            }
        }
    }

    if (dialogo) {
        DialogoApp(
            onDismissRequest = {
                if (!trabajando) dialogo = false
            },
            title = {
                Text(
                    when (estado) {
                        "descargando" -> "Generando Excel"
                        "guardando" -> "Guardando Excel"
                        "listo" -> "Excel descargado"
                        "cancelado" -> "Descarga cancelada"
                        else -> "No se pudo descargar"
                    },
                )
            },
            text = {
                Column {
                    if (trabajando) {
                        LinearProgressIndicator(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    when (estado) {
                        "listo" -> {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = Color(0xFF1E8E5A),
                                    modifier = Modifier.size(26.dp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = mensaje,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    if (nombreArchivo.isNotBlank()) {
                                        Text(
                                            text = nombreArchivo,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Puedes abrir la carpeta donde se guardó con el botón de abajo.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }

                        else -> Text(
                            text = mensaje,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (estado == "error") {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        )
                    }
                }
            },
            confirmButton = {
                when {
                    estado == "listo" -> {
                        TextButton(
                            onClick = {
                                uriGuardada?.let { abrirCarpetaDescarga(contexto, it) }
                                dialogo = false
                            },
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Folder,
                                contentDescription = null,
                                modifier = Modifier.size(17.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Abrir carpeta")
                        }
                    }

                    trabajando -> {
                        TextButton(onClick = {}, enabled = false) {
                            Text("Descargando...")
                        }
                    }

                    else -> {
                        TextButton(onClick = { dialogo = false }) {
                            Text("Cerrar")
                        }
                    }
                }
            },
            dismissButton = if (estado == "listo") {
                {
                    TextButton(onClick = { dialogo = false }) {
                        Text("Cerrar")
                    }
                }
            } else {
                null
            },
        )
    }
}

private fun abrirCarpetaDescarga(contexto: Context, uri: Uri) {
    val mime = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
    val abierto = runCatching {
        val autoridad = uri.authority ?: return@runCatching false
        val documento = DocumentsContract.getDocumentId(uri)
        val padre = documento.substringBeforeLast('/', "")
        if (padre.isBlank()) return@runCatching false
        val uriPadre = DocumentsContract.buildDocumentUri(autoridad, padre)
        contexto.startActivity(
            Intent(Intent.ACTION_VIEW)
                .setDataAndType(uriPadre, "vnd.android.document/directory")
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION),
        )
        true
    }.getOrDefault(false)

    if (!abierto) {
        runCatching {
            contexto.startActivity(
                Intent(Intent.ACTION_VIEW)
                    .setDataAndType(uri, mime)
                    .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION),
            )
        }.onFailure {
            android.widget.Toast.makeText(
                contexto,
                "No se pudo abrir la carpeta. Busca el archivo en Descargas.",
                android.widget.Toast.LENGTH_LONG,
            ).show()
        }
    }
}

private fun mesAdmin(creadoEn: String?): String {
    val partes = creadoEn.orEmpty().take(10).split("-")
    if (partes.size != 3) return "sin fecha"
    val mes = when (partes[1]) {
        "01" -> "enero"
        "02" -> "febrero"
        "03" -> "marzo"
        "04" -> "abril"
        "05" -> "mayo"
        "06" -> "junio"
        "07" -> "julio"
        "08" -> "agosto"
        "09" -> "septiembre"
        "10" -> "octubre"
        "11" -> "noviembre"
        "12" -> "diciembre"
        else -> ""
    }
    return "$mes ${partes[0]}".trim()
}

@Composable
private fun AdminExcelOriginal(
    importacionId: String?,
    titulo: String,
    recargaExterna: Int = 0,
) {
    var productos by remember { mutableStateOf<List<ProductoImportado>>(emptyList()) }
    var cargando by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(importacionId, recargaExterna) {
        cargando = true
        error = null
        try {
            productos = importacionId?.let { ApiCliente.productosImportacion(it) }.orEmpty()
        } catch (fallo: Exception) {
            error = fallo.message ?: "No se pudo cargar el Excel original."
        } finally {
            cargando = false
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Text(
                text = titulo,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = "Productos originales tal como se subieron, sin cambios de stock.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        item {
            BotonDescargarExcel(
                tipo = "subido",
                ciudad = "original",
                importacionId = importacionId,
                habilitado = importacionId != null,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        when {
            cargando -> item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
            }

            error != null -> item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                ) {
                    Text(
                        text = error ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }

            productos.isEmpty() -> item {
                AdminVacio("No hay productos en este Excel original.")
            }

            else -> item {
                TablaExcelOriginal(productos)
            }
        }
    }
}

@Composable
private fun TablaExcelOriginal(productos: List<ProductoImportado>) {
    val scrollHorizontal = rememberScrollState()

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                MaterialTheme.colorScheme.outlineVariant,
                RoundedCornerShape(12.dp),
            ),
    ) {
        Column(
            modifier = Modifier
                .horizontalScroll(scrollHorizontal)
                .width(720.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(GrafitoSuave)
                    .padding(horizontal = 8.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Producto", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.7f))
                Text("Código / IMEI", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.2f))
                Text("Cant.", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, textAlign = TextAlign.End, modifier = Modifier.width(46.dp))
                Text("Categoría", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.9f))
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 520.dp),
            ) {
                itemsLista(productos, key = { item -> item.id }) { item ->
                    HorizontalDivider(
                        thickness = 1.dp,
                        color = MaterialTheme.colorScheme.outlineVariant,
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = item.producto,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1.7f),
                        )
                        Text(
                            text = item.codigo,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1.2f),
                        )
                        Text(
                            text = item.cantidad.toString(),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.End,
                            modifier = Modifier.width(46.dp),
                        )
                        Text(
                            text = item.categoria,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(0.9f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminExcelProductos(
    ciudad: String,
    importacionId: String?,
    soloNuevos: Boolean,
    titulo: String,
    onCategoria: (Seccion) -> Unit,
    recargaExterna: Int = 0,
) {
    var productos by remember { mutableStateOf<List<Producto>>(emptyList()) }
    var cargando by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(ciudad, importacionId, soloNuevos, recargaExterna) {
        cargando = true
        error = null
        try {
            productos = ApiCliente.productos(
                ciudad = ciudad,
                importacionId = importacionId,
                soloNuevos = soloNuevos,
            )
        } catch (fallo: Exception) {
            error = fallo.message ?: "No se pudieron cargar los productos del Excel."
        } finally {
            cargando = false
        }
    }

    val inicial = productos.sumOf { it.cantidad }
    val actual = productos.sumOf { it.stockActual }
    val tipoDescarga = if (soloNuevos) "nuevo" else "actual"

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Text(
                text = titulo,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
            )
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TarjetaMetricaAdmin(
                    titulo = "Productos",
                    valor = productos.size.toString(),
                    icono = Icons.Outlined.Inventory2,
                    modifier = Modifier.weight(1f),
                )
                TarjetaMetricaAdmin(
                    titulo = "Inicial",
                    valor = inicial.toString(),
                    icono = Icons.Outlined.Description,
                    modifier = Modifier.weight(1f),
                )
                TarjetaMetricaAdmin(
                    titulo = "Actual",
                    valor = actual.toString(),
                    icono = Icons.Outlined.TrendingUp,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        item {
            BotonDescargarExcel(
                tipo = tipoDescarga,
                ciudad = ciudad,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        item {
            Text(
                text = "Productos por categoría",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(top = 4.dp),
            )
        }

        if (cargando) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
            }
        }

        error?.let { mensaje ->
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                ) {
                    Text(
                        text = mensaje,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }
        }

        itemsLista(Seccion.entries, key = { seccion -> "excel-${seccion.name}" }) { seccion ->
            val delGrupo = productos.filter { producto ->
                normalizarCiudadAdmin(producto.categoria) == normalizarCiudadAdmin(seccion.titulo)
            }
            TarjetaCategoriaAdmin(
                seccion = seccion,
                categoria = CategoriaAdmin(
                    categoria = seccion.titulo,
                    productos = delGrupo.size,
                    stockInicial = delGrupo.sumOf { it.cantidad },
                    stockActual = delGrupo.sumOf { it.stockActual },
                    faltantes = delGrupo.sumOf { maxOf(it.cantidad - it.stockActual, 0) },
                    sobrantes = delGrupo.sumOf { maxOf(it.stockActual - it.cantidad, 0) },
                    nuevos = delGrupo.count { it.stockActual > it.cantidad && it.cantidad == 0 },
                ),
                onClick = { onCategoria(seccion) },
            )
        }
    }
}

@Composable
private fun TarjetaCategoriaAdmin(
    seccion: Seccion,
    categoria: CategoriaAdmin,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .border(
                1.dp,
                MaterialTheme.colorScheme.outlineVariant,
                RoundedCornerShape(14.dp),
            ),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(
                        MaterialTheme.colorScheme.secondaryContainer,
                        RoundedCornerShape(12.dp),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = seccion.icono,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(modifier = Modifier.width(11.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = seccion.titulo,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "${categoria.productos} productos · Actual ${categoria.stockActual} / Inicial ${categoria.stockInicial}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun AdminExcel(
    tiendas: List<TiendaAdmin>,
    importaciones: List<ImportacionAdmin>,
    onImportacion: (String) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Text(
                text = "Excel actual por tienda",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(top = 2.dp),
            )
        }

        itemsLista(tiendas, key = { tienda -> "tienda-${tienda.ciudad}" }) { tienda ->
            val actual = importaciones.firstOrNull {
                normalizarCiudadAdmin(it.ciudad) == normalizarCiudadAdmin(tienda.ciudad)
            }

            if (actual == null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Description,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.width(9.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tienda.ciudad,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = "Sin Excel cargado",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            } else {
                TarjetaImportacionAdmin(
                    importacion = actual,
                    onClick = { onImportacion(actual.id) },
                )
            }
        }

        item {
            Text(
                text = "Todas las cargas",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(top = 4.dp),
            )
        }

        if (importaciones.isEmpty()) {
            item {
                AdminVacio("Todavía no hay Excel subidos.")
            }
        }

        itemsLista(importaciones, key = { importacion -> "importacion-${importacion.id}" }) { importacion ->
            TarjetaImportacionAdmin(
                importacion = importacion,
                onClick = { onImportacion(importacion.id) },
            )
        }
    }
}

@Composable
private fun TarjetaImportacionAdmin(
    importacion: ImportacionAdmin,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .border(
                1.dp,
                MaterialTheme.colorScheme.outlineVariant,
                RoundedCornerShape(14.dp),
            ),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(
                        MaterialTheme.colorScheme.primaryContainer,
                        RoundedCornerShape(12.dp),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Description,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = importacion.archivo,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${importacion.ciudad.orEmpty().ifBlank { "Sin tienda" }} · ${fechaProducto(importacion.creadoEn)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "${importacion.productos} productos · ${importacion.totalFilas} filas · ${importacion.errores} errores",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun AdminImportacionDetalle(
    importacion: ImportacionAdmin,
    onVerTienda: (String) -> Unit,
    onImportar: () -> Unit,
    onEliminada: () -> Unit,
) {
    val alcance = rememberCoroutineScope()
    var eliminando by remember { mutableStateOf(false) }
    var confirmar by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.border(
                1.dp,
                MaterialTheme.colorScheme.outlineVariant,
                RoundedCornerShape(18.dp),
            ),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = importacion.archivo,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = importacion.ciudad.orEmpty().ifBlank { "Sin tienda" },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(modifier = Modifier.height(12.dp))
                DatoDetalle("Categoría", importacion.categoria.ifBlank { "General" })
                DatoDetalle("Registrado", fechaProducto(importacion.creadoEn))
                DatoDetalle("Filas del Excel", importacion.totalFilas.toString())
                DatoDetalle("Productos creados", importacion.creados.toString())
                DatoDetalle("Productos actualizados", importacion.actualizados.toString())
                DatoDetalle("Productos en esta carga", importacion.productos.toString())
                DatoDetalle("Errores", importacion.errores.toString())
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            BotonAccion(
                texto = "Ver tienda",
                icono = Icons.Outlined.Storefront,
                onClick = {
                    importacion.ciudad?.takeIf { it.isNotBlank() }?.let(onVerTienda)
                },
                modifier = Modifier.weight(1f),
            )
            BotonAccion(
                texto = "Subir nuevo",
                icono = Icons.Outlined.CloudUpload,
                onClick = onImportar,
                modifier = Modifier.weight(1f),
            )
        }

        BotonAccion(
            texto = "Eliminar carga",
            icono = Icons.Outlined.Delete,
            onClick = { confirmar = true },
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.fillMaxWidth(),
        )

        error?.let { mensaje ->
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.errorContainer,
            ) {
                Text(
                    text = mensaje,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(12.dp),
                )
            }
        }

        Text(
            text = "Eliminar la carga también elimina los productos que se crearon con ese Excel.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }

    if (confirmar) {
        DialogoApp(
            onDismissRequest = { if (!eliminando) confirmar = false },
            title = { Text("Eliminar carga") },
            text = {
                Text(
                    text = "¿Eliminar ${importacion.archivo} y sus productos de ${importacion.ciudad.orEmpty().ifBlank { "esta tienda" }}?",
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            confirmButton = {
                TextButton(
                    enabled = !eliminando,
                    onClick = {
                        eliminando = true
                        error = null
                        alcance.lanzarSiActivo {
                            try {
                                ApiCliente.eliminarImportacion(importacion.id)
                                confirmar = false
                                onEliminada()
                            } catch (fallo: Exception) {
                                error = fallo.message ?: "No se pudo eliminar la carga."
                            } finally {
                                eliminando = false
                            }
                        }
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error,
                    ),
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !eliminando,
                    onClick = { confirmar = false },
                ) {
                    Text("Cancelar")
                }
            },
        )
    }
}

@Composable
private fun AdminReportes(
    ciudadInicial: String,
    onVerProducto: (String) -> Unit,
) {
    var ciudad by rememberSaveable { mutableStateOf(ciudadInicial) }
    var comparacion by remember { mutableStateOf<ComparacionAdmin?>(null) }
    var cargando by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var recarga by remember { mutableStateOf(0) }
    var soloDiferencias by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(ciudad, recarga) {
        cargando = true
        error = null
        try {
            comparacion = ApiCliente.comparacionAdmin(ciudad.takeIf { it.isNotBlank() })
        } catch (fallo: Exception) {
            error = fallo.message ?: "No se pudo cargar el reporte."
            comparacion = null
        } finally {
            cargando = false
        }
    }

    val filas = remember(comparacion) {
        val base = comparacion?.esperado.orEmpty()
        val ids = base.map { fila -> fila.productoId }.toSet()
        val extras = comparacion?.encontrado.orEmpty().filter { fila ->
            fila.productoId !in ids
        }
        base + extras
    }

    val visibles = remember(filas, soloDiferencias) {
        if (soloDiferencias) {
            filas.filter { fila -> estadoReporteAdmin(fila) != "ENCONTRADO" }
        } else {
            filas
        }
    }

    val inicial = filas.sumOf { it.inicial }
    val actual = filas.sumOf { it.actual }
    val faltantes = filas.sumOf { maxOf(it.inicial - it.actual, 0) }
    val sobrantes = filas.sumOf { maxOf(it.actual - it.inicial, 0) }
    val nuevos = filas.count { it.estado.contains("NUEVO", ignoreCase = true) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            SelectFiltro(
                etiqueta = "Tienda",
                valor = ciudad,
                opciones = buildList {
                    add("" to "Todas las tiendas")
                    TIENDAS.forEach { tienda -> add(tienda to tienda) }
                },
                icono = Icons.Outlined.LocationOn,
                color = ColorCiudadFiltro,
                onSeleccion = { ciudad = it },
            )
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TarjetaMetricaAdmin(
                    titulo = "Inicial",
                    valor = inicial.toString(),
                    icono = Icons.Outlined.Description,
                    modifier = Modifier.weight(1f),
                )
                TarjetaMetricaAdmin(
                    titulo = "Actual",
                    valor = actual.toString(),
                    icono = Icons.Outlined.Inventory2,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TarjetaMetricaAdmin(
                    titulo = "Faltantes",
                    valor = faltantes.toString(),
                    icono = Icons.Outlined.TrendingDown,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.weight(1f),
                )
                TarjetaMetricaAdmin(
                    titulo = "Exceden",
                    valor = sobrantes.toString(),
                    icono = Icons.Outlined.TrendingUp,
                    color = Color(0xFFF0A020),
                    modifier = Modifier.weight(1f),
                )
            }
        }

        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                FilterChip(
                    selected = soloDiferencias,
                    onClick = { soloDiferencias = !soloDiferencias },
                    label = { Text("Solo diferencias") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Warning,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                    },
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "$nuevos nuevos",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        when {
            cargando -> item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
            }

            error != null -> item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                ) {
                    Text(
                        text = error ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }

            visibles.isEmpty() -> item {
                AdminVacio("No hay diferencias para esta tienda.")
            }

            else -> itemsLista(visibles, key = { fila -> "${fila.productoId}-${fila.codigo}" }) { fila ->
                FilaReporteAdmin(
                    fila = fila,
                    onClick = { onVerProducto(fila.productoId) },
                )
            }
        }
    }
}

@Composable
private fun AdminReportesTiendas(
    tiendas: List<TiendaAdmin>,
    importaciones: List<ImportacionAdmin>,
    onTienda: (String) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp),
    ) {
        item {
            Text(
                text = "Reportes",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 2.dp),
            )
        }

        itemsLista(tiendas, key = { tienda -> "reporte-${tienda.ciudad}" }) { tienda ->
            val meses = mesesAdmin(
                importaciones.filter {
                    normalizarCiudadAdmin(it.ciudad) == normalizarCiudadAdmin(tienda.ciudad)
                },
            )
            TarjetaReporteTienda(
                tienda = tienda,
                meses = meses.size,
                exceles = meses.sumOf { it.importaciones.size },
                onClick = { onTienda(tienda.ciudad) },
            )
        }
    }
}

@Composable
private fun TarjetaReporteTienda(
    tienda: TiendaAdmin,
    meses: Int,
    exceles: Int,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Grafito,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .border(
                1.dp,
                Plata.copy(alpha = 0.20f),
                RoundedCornerShape(16.dp),
            ),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(
                        MaterialTheme.colorScheme.primaryContainer,
                        RoundedCornerShape(12.dp),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Storefront,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(23.dp),
                )
            }
            Spacer(modifier = Modifier.width(11.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = tienda.ciudad,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "$meses mes(es) · $exceles Excel",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun AdminReportesMeses(
    ciudad: String,
    importaciones: List<ImportacionAdmin>,
    onMes: (MesExcelAdmin) -> Unit,
) {
    val meses = mesesAdmin(
        importaciones.filter {
            normalizarCiudadAdmin(it.ciudad) == normalizarCiudadAdmin(ciudad)
        },
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp),
    ) {
        item {
            Text(
                text = ciudad,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
            )
        }

        if (meses.isEmpty()) {
            item {
                AdminVacio("Esta tienda todavía no tiene Excel para comparar.")
            }
        } else {
            itemsLista(meses, key = { mes -> "reporte-mes-${mes.clave}" }) { mes ->
                TarjetaMesExcel(
                    mes = mes,
                    etiqueta = "${mes.importaciones.size} comparativo(s)",
                    onClick = { onMes(mes) },
                )
            }
        }
    }
}

@Composable
private fun AdminReporteComparativo(
    ciudad: String,
    importacionId: String?,
    importaciones: List<ImportacionAdmin>,
    recargaExterna: Int = 0,
) {
    var original by remember { mutableStateOf<List<ProductoImportado>>(emptyList()) }
    var nuevos by remember { mutableStateOf<List<Producto>>(emptyList()) }
    var cargando by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    val importacion = importaciones.firstOrNull { it.id == importacionId }

    LaunchedEffect(importacionId, ciudad, recargaExterna) {
        cargando = true
        error = null
        try {
            original = importacionId
                ?.let { ApiCliente.productosImportacion(it) }
                .orEmpty()
            nuevos = ApiCliente.productos(
                ciudad = ciudad,
                soloNuevos = true,
            )
        } catch (fallo: Exception) {
            error = fallo.message ?: "No se pudo cargar el comparativo."
        } finally {
            cargando = false
        }
    }

    val codigosOriginal = remember(original) {
        original.map { it.codigo.trim().uppercase() }.toSet()
    }
    val codigosNuevo = remember(nuevos) {
        nuevos.map { it.codigo.trim().uppercase() }.toSet()
    }
    val faltantes = remember(original, codigosNuevo) {
        original.filter { it.codigo.trim().uppercase() !in codigosNuevo }
    }
    val extras = remember(nuevos, codigosOriginal) {
        nuevos.filter { it.codigo.trim().uppercase() !in codigosOriginal }
    }
    val coinciden = original.size - faltantes.size

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Text(
                text = "Comparativo · ${mesAdmin(importacion?.creadoEn).replaceFirstChar { it.uppercase() }}",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = ciudad,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        item {
            BotonDescargarExcel(
                tipo = "comparativo",
                ciudad = ciudad,
                importacionId = importacionId,
                usarComparativo = true,
                habilitado = importacionId != null && !cargando,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        if (cargando) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
            }
        }

        error?.let { mensaje ->
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                ) {
                    Text(
                        text = mensaje,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }
        }

        if (!cargando && error == null) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TarjetaMetricaAdmin(
                        titulo = "Excel subido",
                        valor = original.size.toString(),
                        icono = Icons.Outlined.Description,
                        modifier = Modifier.weight(1f),
                    )
                    TarjetaMetricaAdmin(
                        titulo = "Excel nuevo",
                        valor = nuevos.size.toString(),
                        icono = Icons.Outlined.UploadFile,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TarjetaMetricaAdmin(
                        titulo = "Coinciden",
                        valor = coinciden.toString(),
                        icono = Icons.Filled.CheckCircle,
                        modifier = Modifier.weight(1f),
                    )
                    TarjetaMetricaAdmin(
                        titulo = "Faltan",
                        valor = faltantes.size.toString(),
                        icono = Icons.Outlined.TrendingDown,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.weight(1f),
                    )
                    TarjetaMetricaAdmin(
                        titulo = "Nuevos",
                        valor = extras.size.toString(),
                        icono = Icons.Outlined.Warning,
                        color = Color(0xFFF0A020),
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            item {
                GraficoComparativo(
                    valores = listOf(
                        "Subido" to original.size,
                        "Nuevo" to nuevos.size,
                        "Coinciden" to coinciden,
                        "Faltan" to faltantes.size,
                        "Nuevos" to extras.size,
                    ),
                )
            }

            item {
                Text(
                    text = "Faltan del Excel subido",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
            }

            if (faltantes.isEmpty()) {
                item { AdminVacio("No faltan productos del Excel subido.") }
            } else {
                itemsLista(faltantes, key = { item -> "falta-${item.id}" }) { item ->
                    FilaDiferenciaReporte(
                        etiqueta = "FALTA",
                        producto = item.producto,
                        codigo = item.codigo,
                        categoria = item.categoria,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }

            item {
                Text(
                    text = "Nuevos en la tienda",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
            }

            if (extras.isEmpty()) {
                item { AdminVacio("No hay productos nuevos en la tienda.") }
            } else {
                itemsLista(extras, key = { item -> "nuevo-${item.id}" }) { item ->
                    FilaDiferenciaReporte(
                        etiqueta = "NUEVO",
                        producto = item.producto,
                        codigo = item.codigo,
                        categoria = item.categoria,
                        color = Color(0xFFF0A020),
                    )
                }
            }
        }
    }
}

@Composable
private fun GraficoComparativo(valores: List<Pair<String, Int>>) {
    val maximo = (valores.maxOfOrNull { it.second } ?: 0).coerceAtLeast(1)
    val colores = listOf(
        MaterialTheme.colorScheme.primary,
        MaterialTheme.colorScheme.secondary,
        Color(0xFF1E8E5A),
        MaterialTheme.colorScheme.error,
        Color(0xFFF0A020),
    )

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Grafito,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                Plata.copy(alpha = 0.20f),
                RoundedCornerShape(16.dp),
            ),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = "Resumen visual",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(10.dp))

            valores.forEachIndexed { indice, (etiqueta, valor) ->
                val fraccion = (valor.toFloat() / maximo).coerceIn(
                    if (valor > 0) 0.04f else 0f,
                    1f,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = etiqueta,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.width(82.dp),
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(10.dp)
                            .background(
                                MaterialTheme.colorScheme.surfaceVariant,
                                RoundedCornerShape(50),
                            ),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(fraccion)
                                .height(10.dp)
                                .background(
                                    colores[indice % colores.size],
                                    RoundedCornerShape(50),
                                ),
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = valor.toString(),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.width(34.dp),
                        textAlign = TextAlign.End,
                    )
                }
                Spacer(modifier = Modifier.height(7.dp))
            }
        }
    }
}

@Composable
private fun FilaDiferenciaReporte(
    etiqueta: String,
    producto: String,
    codigo: String,
    categoria: String,
    color: Color,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                MaterialTheme.colorScheme.outlineVariant,
                RoundedCornerShape(12.dp),
            ),
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = color.copy(alpha = 0.16f),
            ) {
                Text(
                    text = etiqueta,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = color,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                )
            }
            Spacer(modifier = Modifier.width(9.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = producto,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "$codigo · $categoria",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun FilaReporteAdmin(
    fila: ReporteAdminFila,
    onClick: () -> Unit,
) {
    val estado = estadoReporteAdmin(fila)
    val color = when (estado) {
        "FALTANTE" -> MaterialTheme.colorScheme.error
        "EXCEDE", "PARCIAL", "NUEVO" -> Color(0xFFF0A020)
        else -> MaterialTheme.colorScheme.primary
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp)),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = fila.producto.ifBlank { "Producto sin nombre" },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${fila.ciudad.orEmpty().ifBlank { "Sin tienda" }} · ${fila.categoria.orEmpty().ifBlank { "Otros" }}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = color.copy(alpha = 0.16f),
                ) {
                    Text(
                        text = estado,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = color,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(7.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Inicial ${fila.inicial}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "Actual ${fila.actual}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "Código ${fila.codigo}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AdminSubirExcel(
    ciudadInicial: String,
    onContinuar: (String) -> Unit,
) {
    var ciudad by rememberSaveable(ciudadInicial) {
        mutableStateOf(
            ciudadInicial.takeIf { it.isNotBlank() }
                ?: TIENDAS.firstOrNull().orEmpty(),
        )
    }
    var expandido by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            text = "Paso 1 de 2",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.SemiBold,
        )

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Grafito,
            modifier = Modifier.border(
                1.dp,
                Plata.copy(alpha = 0.20f),
                RoundedCornerShape(16.dp),
            ),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Elige la tienda",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "El Excel se cargará al inventario de esta tienda.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(16.dp))

                ExposedDropdownMenuBox(
                    expanded = expandido,
                    onExpandedChange = { expandido = !expandido },
                ) {
                    OutlinedTextField(
                        value = ciudad,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Tienda") },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandido)
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth(),
                    )

                    ExposedDropdownMenu(
                        expanded = expandido,
                        onDismissRequest = { expandido = false },
                    ) {
                        TIENDAS.forEach { tienda ->
                            DropdownMenuItem(
                                text = { Text(tienda) },
                                onClick = {
                                    ciudad = tienda
                                    expandido = false
                                },
                            )
                        }
                    }
                }
            }
        }

        Button(
            onClick = {
                if (ciudad.isNotBlank()) onContinuar(ciudad)
            },
            enabled = ciudad.isNotBlank(),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
        ) {
            Text("Siguiente")
            Spacer(modifier = Modifier.width(7.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                modifier = Modifier.size(19.dp),
            )
        }

        Text(
            text = "En el siguiente paso eliges el archivo y revisas la tabla de productos antes de subirlo.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun AdminUsuarios(
    usuarioActual: UsuarioSesion,
    ambito: String?,
    recargaExterna: Int = 0,
    onCambiarAmbito: (String?) -> Unit,
    onDatosCambiados: () -> Unit = {},
) {
    val alcance = rememberCoroutineScope()
    var usuarios by remember { mutableStateOf<List<UsuarioSesion>>(emptyList()) }
    var cargando by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var recarga by remember { mutableStateOf(0) }

    var usuarioDetalle by remember { mutableStateOf<UsuarioSesion?>(null) }
    var usuarioEditando by remember { mutableStateOf<UsuarioSesion?>(null) }
    var usuarioEliminando by remember { mutableStateOf<UsuarioSesion?>(null) }
    var formularioAbierto by remember { mutableStateOf(false) }
    var nombre by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var activo by remember { mutableStateOf(true) }
    var verPassword by remember { mutableStateOf(false) }
    var guardando by remember { mutableStateOf(false) }
    var eliminando by remember { mutableStateOf(false) }
    var errorFormulario by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(recarga, recargaExterna) {
        cargando = true
        error = null
        try {
            usuarios = ApiCliente.usuarios()
        } catch (fallo: Exception) {
            error = fallo.message ?: "No se pudieron cargar los usuarios."
        } finally {
            cargando = false
        }
    }

    val esAmbitoAdmins = ambito == "admins"
    val usuariosVisibles = remember(usuarios, ambito) {
        when {
            ambito == null -> emptyList()
            ambito == "admins" -> usuarios.filter { it.rol == "admin" }
            else -> usuarios.filter {
                it.rol == "tienda" &&
                    normalizarCiudadAdmin(it.ciudad) == normalizarCiudadAdmin(ambito)
            }
        }
    }

    fun abrirNuevo() {
        usuarioEditando = null
        nombre = ""
        email = ""
        password = ""
        activo = true
        verPassword = false
        errorFormulario = null
        formularioAbierto = true
    }

    fun abrirEditar(usuario: UsuarioSesion) {
        usuarioEditando = usuario
        nombre = usuario.nombre
        email = usuario.email
        password = ""
        activo = usuario.activo
        verPassword = false
        errorFormulario = null
        formularioAbierto = true
    }

    fun guardar() {
        val correo = email.trim()
        val clave = password
        val rol = if (esAmbitoAdmins) "admin" else "tienda"
        val ciudad = if (esAmbitoAdmins) "" else ambito.orEmpty()

        val validacion = when {
            usuarioEditando == null && (correo.isBlank() || !correo.contains("@")) ->
                "Escribe un correo válido."
            usuarioEditando == null && clave.length < 6 ->
                "La contraseña debe tener al menos 6 caracteres."
            usuarioEditando != null && clave.isNotBlank() && clave.length < 6 ->
                "La nueva contraseña debe tener al menos 6 caracteres."
            nombre.isBlank() -> "Escribe el nombre del usuario."
            !esAmbitoAdmins && ciudad.isBlank() -> "La tienda no es válida."
            else -> null
        }

        if (validacion != null) {
            errorFormulario = validacion
            return
        }

        guardando = true
        errorFormulario = null

        alcance.lanzarSiActivo {
            try {
                val actual = usuarioEditando
                if (actual == null) {
                    ApiCliente.crearUsuario(
                        email = correo,
                        nombre = nombre.trim(),
                        password = clave,
                        rol = rol,
                        ciudad = ciudad,
                    )
                } else {
                    ApiCliente.actualizarUsuario(
                        id = actual.id,
                        nombre = nombre.trim(),
                        rol = rol,
                        ciudad = ciudad,
                        activo = activo,
                        password = clave,
                    )
                }

                formularioAbierto = false
                usuarioEditando = null
                recarga += 1
                onDatosCambiados()
            } catch (fallo: Exception) {
                errorFormulario = fallo.message ?: "No se pudo guardar el usuario."
            } finally {
                guardando = false
            }
        }
    }

    when {
        ambito == null -> {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp),
            ) {
                item {
                    ResumenUsuariosAdmin(
                        total = usuarios.size,
                        activos = usuarios.count { it.activo },
                        admins = usuarios.count { it.rol == "admin" },
                        tiendas = usuarios.count { it.rol == "tienda" },
                    )
                }

                error?.let { mensaje ->
                    item {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                        ) {
                            Text(
                                text = mensaje,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(12.dp),
                            )
                        }
                    }
                }

                item {
                    Text(
                        text = "Administradores",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }

                item {
                    TarjetaCarpetaUsuarios(
                        titulo = "Admins",
                        subtitulo = "${usuarios.count { it.rol == "admin" }} usuarios",
                        icono = Icons.Outlined.ManageAccounts,
                        acento = Color(0xFFF5C542),
                        onClick = { onCambiarAmbito("admins") },
                    )
                }

                item {
                    Text(
                        text = "Tiendas",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }

                itemsLista(TIENDAS, key = { tienda -> "usuarios-$tienda" }) { tienda ->
                    val total = usuarios.count {
                        it.rol == "tienda" &&
                            normalizarCiudadAdmin(it.ciudad) == normalizarCiudadAdmin(tienda)
                    }

                    TarjetaCarpetaUsuarios(
                        titulo = tienda,
                        subtitulo = "$total usuarios",
                        icono = Icons.Outlined.Storefront,
                        onClick = { onCambiarAmbito(tienda) },
                    )
                }
            }
        }

        else -> {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp),
            ) {
                item {
                    ResumenUsuariosAdmin(
                        total = usuariosVisibles.size,
                        activos = usuariosVisibles.count { it.activo },
                        admins = usuariosVisibles.count { it.rol == "admin" },
                        tiendas = usuariosVisibles.count { it.rol == "tienda" },
                    )
                }

                item {
                    Button(
                        onClick = { abrirNuevo() },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AddCircle,
                            contentDescription = null,
                            modifier = Modifier.size(19.dp),
                        )
                        Spacer(modifier = Modifier.width(7.dp))
                        Text(if (esAmbitoAdmins) "Agregar admin" else "Agregar usuario")
                    }
                }

                error?.let { mensaje ->
                    item {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                        ) {
                            Text(
                                text = mensaje,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(12.dp),
                            )
                        }
                    }
                }

                when {
                    cargando -> item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator()
                        }
                    }

                    usuariosVisibles.isEmpty() -> item {
                        AdminVacio(
                            if (esAmbitoAdmins) {
                                "No hay administradores registrados."
                            } else {
                                "No hay usuarios en esta tienda."
                            },
                        )
                    }

                    else -> itemsLista(
                        usuariosVisibles,
                        key = { usuario -> usuario.id },
                    ) { usuario ->
                        val inicial = usuario.nombre.trim().firstOrNull()?.uppercase() ?: "?"
                        val esActual = usuario.id == usuarioActual.id

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    1.dp,
                                    MaterialTheme.colorScheme.outlineVariant,
                                    RoundedCornerShape(16.dp),
                                ),
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .background(
                                                MaterialTheme.colorScheme.primaryContainer,
                                                CircleShape,
                                            ),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = inicial,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(10.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = usuario.nombre.ifBlank { usuario.email },
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = usuario.email,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = if (usuario.rol == "admin") {
                                                "Administrador"
                                            } else {
                                                usuario.ciudad.orEmpty().ifBlank { "Sin tienda" }
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                    }

                                    Text(
                                        text = if (usuario.activo) "Activo" else "Inactivo",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (usuario.activo) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.error
                                        },
                                    )
                                }

                                Spacer(modifier = Modifier.height(9.dp))

                                FilaAccionesCarpeta(
                                    onVer = { usuarioDetalle = usuario },
                                    onEditar = { abrirEditar(usuario) },
                                    onEliminar = {
                                        if (esActual) {
                                            error = "No puedes eliminar tu propio usuario."
                                        } else {
                                            usuarioEliminando = usuario
                                        }
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    usuarioDetalle?.let { usuario ->
        DialogoApp(
            onDismissRequest = { usuarioDetalle = null },
            title = { Text(usuario.nombre.ifBlank { "Usuario" }) },
            text = {
                Column {
                    DatoDetalle("Correo", usuario.email)
                    DatoDetalle(
                        "Rol",
                        if (usuario.rol == "admin") "Administrador" else "Tienda",
                    )
                    DatoDetalle(
                        "Tienda",
                        usuario.ciudad.orEmpty().ifBlank { "Sin tienda" },
                    )
                    DatoDetalle("Estado", if (usuario.activo) "Activo" else "Inactivo")
                }
            },
            confirmButton = {
                TextButton(onClick = { usuarioDetalle = null }) {
                    Text("Cerrar")
                }
            },
        )
    }

    if (formularioAbierto) {
        DialogoApp(
            onDismissRequest = { if (!guardando) formularioAbierto = false },
            title = {
                Text(if (usuarioEditando == null) "Nuevo usuario" else "Editar usuario")
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                ) {
                    if (usuarioEditando == null) {
                        OutlinedTextField(
                            value = email,
                            onValueChange = {
                                email = it
                                errorFormulario = null
                            },
                            label = { Text("Correo") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    OutlinedTextField(
                        value = nombre,
                        onValueChange = {
                            nombre = it
                            errorFormulario = null
                        },
                        label = { Text("Nombre") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = password,
                        onValueChange = {
                            password = it
                            errorFormulario = null
                        },
                        label = {
                            Text(
                                if (usuarioEditando == null) {
                                    "Contraseña"
                                } else {
                                    "Nueva contraseña (opcional)"
                                },
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        visualTransformation = if (verPassword) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        trailingIcon = {
                            IconButton(onClick = { verPassword = !verPassword }) {
                                Icon(
                                    imageVector = Icons.Outlined.Visibility,
                                    contentDescription = if (verPassword) {
                                        "Ocultar contraseña"
                                    } else {
                                        "Mostrar contraseña"
                                    },
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Usuario activo",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f),
                        )
                        Switch(
                            checked = activo,
                            onCheckedChange = { activo = it },
                            enabled = usuarioEditando?.id != usuarioActual.id,
                        )
                    }

                    errorFormulario?.let { mensaje ->
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = mensaje,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !guardando,
                    onClick = { guardar() },
                ) {
                    Text(if (guardando) "Guardando..." else "Guardar")
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !guardando,
                    onClick = { formularioAbierto = false },
                ) {
                    Text("Cancelar")
                }
            },
        )
    }

    usuarioEliminando?.let { usuario ->
        DialogoApp(
            onDismissRequest = { if (!eliminando) usuarioEliminando = null },
            title = { Text("Eliminar usuario") },
            text = {
                Text(
                    text = "¿Eliminar a ${usuario.nombre.ifBlank { usuario.email }}?",
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            confirmButton = {
                TextButton(
                    enabled = !eliminando,
                    onClick = {
                        eliminando = true
                        error = null
                        alcance.lanzarSiActivo {
                            try {
                                ApiCliente.eliminarUsuario(usuario.id)
                                usuarioEliminando = null
                                recarga += 1
                                onDatosCambiados()
                            } catch (fallo: Exception) {
                                error = fallo.message ?: "No se pudo eliminar el usuario."
                            } finally {
                                eliminando = false
                            }
                        }
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error,
                    ),
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !eliminando,
                    onClick = { usuarioEliminando = null },
                ) {
                    Text("Cancelar")
                }
            },
        )
    }
}

@Composable
private fun ResumenUsuariosAdmin(
    total: Int,
    activos: Int,
    admins: Int,
    tiendas: Int,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.secondaryContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.10f),
                        CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.People,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.size(26.dp),
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Usuarios",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
                Text(
                    text = "$total registrados · $activos activos",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f),
                )
                Spacer(modifier = Modifier.height(5.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.10f),
                    ) {
                        Text(
                            text = "$admins admins",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.10f),
                    ) {
                        Text(
                            text = "$tiendas tiendas",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TarjetaCarpetaUsuarios(
    titulo: String,
    subtitulo: String,
    icono: ImageVector,
    acento: Color = MaterialTheme.colorScheme.primary,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Grafito,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .border(
                1.dp,
                acento.copy(alpha = 0.30f),
                RoundedCornerShape(16.dp),
            ),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(42.dp)
                    .background(acento, RoundedCornerShape(50)),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(
                        acento.copy(alpha = 0.16f),
                        RoundedCornerShape(13.dp),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icono,
                    contentDescription = null,
                    tint = acento,
                    modifier = Modifier.size(23.dp),
                )
            }
            Spacer(modifier = Modifier.width(11.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = titulo,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitulo,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f),
            ) {
                Text(
                    text = "Abrir",
                    style = MaterialTheme.typography.labelSmall,
                    color = acento,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                )
            }
            Spacer(modifier = Modifier.width(3.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun AdminVacio(mensaje: String) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = mensaje,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(22.dp),
        )
    }
}
