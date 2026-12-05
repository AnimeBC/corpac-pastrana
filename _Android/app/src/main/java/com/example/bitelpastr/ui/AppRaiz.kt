package com.example.bitelpastr.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.os.Handler
import android.os.Looper
import com.example.bitelpastr.R
import com.example.bitelpastr.datos.ApiCliente
import com.example.bitelpastr.datos.Producto
import com.example.bitelpastr.datos.SesionGuardada
import com.example.bitelpastr.datos.SesionLocal
import com.example.bitelpastr.ui.theme.Grafito
import com.example.bitelpastr.ui.theme.GrafitoProfundo
import com.example.bitelpastr.ui.theme.Plata
import com.example.bitelpastr.ui.theme.PlataClara
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class DatosInicio(
    val productos: List<Producto>,
)

@Composable
fun AppRaiz() {
    val contexto = LocalContext.current
    val alcance = rememberCoroutineScope()
    val guardada = remember {
        ApiCliente.configurarToken(null)
        SesionLocal.leer(contexto)
    }
    var sesion by remember { mutableStateOf<SesionGuardada?>(null) }
    var validando by remember { mutableStateOf(guardada != null) }
    var arrancando by remember { mutableStateOf(true) }
    var datosInicio by remember { mutableStateOf<DatosInicio?>(null) }
    var cargandoInicio by remember { mutableStateOf(false) }
    var progresoInicio by remember { mutableFloatStateOf(0f) }
    var pasoInicio by remember { mutableStateOf("Preparando la aplicación...") }
    val manejador = remember { Handler(Looper.getMainLooper()) }

    DisposableEffect(Unit) {
        ApiCliente.alExpirarSesion = {
            manejador.post {
                SesionLocal.cerrarSesion(contexto)
                ApiCliente.configurarToken(null)
                sesion = null
                validando = false
                arrancando = false
                datosInicio = null
                cargandoInicio = false
                progresoInicio = 0f
            }
        }

        onDispose {
            ApiCliente.alExpirarSesion = null
        }
    }

    suspend fun animarProgreso(destino: Float, duracion: Long) {
        val desde = progresoInicio.coerceIn(0f, 1f)
        if (destino <= desde) {
            progresoInicio = destino
            return
        }

        val pasos = 20
        repeat(pasos) { indice ->
            progresoInicio = desde + (destino - desde) * ((indice + 1f) / pasos)
            delay(duracion / pasos)
        }
        progresoInicio = destino
    }

    suspend fun completarProgreso() {
        animarProgreso(1f, 650)
        pasoInicio = "Listo"
        delay(220)
    }

    LaunchedEffect(Unit) {
        arrancando = true
        progresoInicio = 0f
        pasoInicio = "Iniciando aplicación..."
        animarProgreso(0.1f, 650)

        // Comprobación real del backend. No hay temporizador falso.
        runCatching { ApiCliente.salud() }
        animarProgreso(0.3f, 250)

        if (guardada == null) {
            pasoInicio = "Preparando inicio de sesión..."
            animarProgreso(0.9f, 300)
            completarProgreso()
            validando = false
            arrancando = false
            return@LaunchedEffect
        }

        ApiCliente.configurarToken(guardada.token)
        animarProgreso(0.4f, 200)
        pasoInicio = "Validando sesión..."

        try {
            val usuario = ApiCliente.yo()
            val renovada = guardada.copy(usuario = usuario)
            SesionLocal.actualizarSesion(contexto, renovada)
            sesion = renovada
        } catch (_: Exception) {
            SesionLocal.cerrarSesion(contexto)
            ApiCliente.configurarToken(null)
            sesion = null
            datosInicio = null
            completarProgreso()
            validando = false
            arrancando = false
            return@LaunchedEffect
        }

        try {
            animarProgreso(0.62f, 200)
            pasoInicio = "Cargando productos..."

            val productos = ApiCliente.productos(
                categoria = Seccion.CELULARES.titulo,
                limite = 50,
            )

            animarProgreso(0.92f, 200)
            pasoInicio = "Preparando la pantalla..."

            datosInicio = DatosInicio(productos = productos)
        } catch (_: Exception) {
            // La sesión sigue válida; si falla la precarga, AppShell
            // cargará los productos al entrar a la sección.
            datosInicio = null
        }

        completarProgreso()
        validando = false
        arrancando = false
    }

    LaunchedEffect(sesion) {
        val actual = sesion ?: return@LaunchedEffect
        if (arrancando || datosInicio != null) return@LaunchedEffect

        cargandoInicio = true
        progresoInicio = 0f
        pasoInicio = "Conectando con el inventario..."
        animarProgreso(0.1f, 400)

        try {
            animarProgreso(0.35f, 220)
            pasoInicio = "Cargando productos..."

            val productos = ApiCliente.productos(
                categoria = Seccion.CELULARES.titulo,
                limite = 50,
            )

            animarProgreso(0.85f, 220)
            pasoInicio = "Preparando la pantalla..."

            datosInicio = DatosInicio(productos = productos)
            progresoInicio = 1f
            pasoInicio = "Listo"
        } catch (_: Exception) {
            // Si falla la precarga, la app abre igual y carga sus datos
            // cuando el usuario entre a la sección. Si fue un 401,
            // alExpirarSesion() ya devolvió al login.
        }

        completarProgreso()
        cargandoInicio = false
    }

    when {
        arrancando -> PantallaCargandoInicio(
            progreso = progresoInicio,
            paso = pasoInicio,
        )
        validando -> PantallaValidandoSesion()
        sesion == null -> {
            PantallaLogin(
                emailInicial = SesionLocal.emailGuardado(contexto),
                contrasenaInicial = SesionLocal.contrasenaGuardada(contexto),
                recordarmeInicial = SesionLocal.recordarmeGuardado(contexto),
                onEntrar = { nueva, recordarme, contrasena ->
                    ApiCliente.configurarToken(nueva.token)
                    SesionLocal.guardar(contexto, nueva, recordarme, contrasena)
                    progresoInicio = 0.05f
                    pasoInicio = "Preparando la aplicación..."
                    cargandoInicio = true
                    sesion = nueva
                },
            )
        }
        cargandoInicio -> PantallaCargandoInicio(
            progreso = progresoInicio,
            paso = pasoInicio,
        )
        else -> {
            AppShell(
                usuario = sesion!!.usuario,
                productosIniciales = datosInicio?.productos,
                onSalir = {
                    alcance.launch {
                        try {
                            ApiCliente.cerrarSesion()
                        } catch (_: Exception) {
                            // La sesión local se cierra igual.
                        }
                        SesionLocal.cerrarSesion(contexto)
                        ApiCliente.configurarToken(null)
                        sesion = null
                        datosInicio = null
                        cargandoInicio = false
                        progresoInicio = 0f
                    }
                },
            )
        }
    }
}

@Composable
private fun PantallaValidandoSesion() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                    listOf(GrafitoProfundo, Grafito),
                ),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = PlataClara,
                modifier = Modifier.size(80.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Image(
                        painter = painterResource(R.drawable.logo_pastrana),
                        contentDescription = "Pastrana",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            CircularProgressIndicator(
                color = Plata,
                modifier = Modifier.size(26.dp),
                strokeWidth = 2.dp,
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Comprobando sesión...",
                color = Plata,
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@Composable
private fun PantallaCargandoInicio(
    progreso: Float,
    paso: String,
) {
    val mensajes = remember {
        listOf(
            "Conectando con el servidor...",
            "Verificando tu cuenta...",
            "Cargando productos...",
            "Organizando el inventario...",
            "Preparando tu tienda...",
            "Casi listo...",
        )
    }
    var indiceMensaje by remember { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1400)
            indiceMensaje = (indiceMensaje + 1) % mensajes.size
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                    listOf(GrafitoProfundo, Grafito),
                ),
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 32.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 430.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = PlataClara,
                modifier = Modifier.size(92.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Image(
                        painter = painterResource(R.drawable.logo_pastrana),
                        contentDescription = "Pastrana",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = "Inventario MiBitel PSTR",
                color = Color.White,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = paso,
                color = Plata,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(20.dp))

            LinearProgressIndicator(
                progress = { progreso.coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50)),
                color = Plata,
                trackColor = Color.White.copy(alpha = 0.16f),
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "${(progreso.coerceIn(0f, 1f) * 100).toInt()}%",
                color = PlataClara,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = mensajes[indiceMensaje],
                color = Plata,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun PantallaLogin(
    emailInicial: String,
    contrasenaInicial: String,
    recordarmeInicial: Boolean,
    onEntrar: (SesionGuardada, Boolean, String) -> Unit,
) {
    val alcance = rememberCoroutineScope()
    var email by remember { mutableStateOf(emailInicial) }
    var password by remember { mutableStateOf(contrasenaInicial) }
    var verPassword by remember { mutableStateOf(false) }
    var recordarme by remember { mutableStateOf(recordarmeInicial) }
    var cargando by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    fun entrar() {
        val correo = email.trim()
        if (correo.isBlank() || password.isBlank()) {
            error = "Escribe tu correo y contraseña."
            return
        }

        cargando = true
        error = null

        alcance.launch {
            try {
                val sesion = ApiCliente.iniciarSesion(correo, password)
                onEntrar(
                    SesionGuardada(sesion.token, sesion.usuario),
                    recordarme,
                    password,
                )
            } catch (fallo: Exception) {
                error = fallo.message ?: "No se pudo iniciar sesión."
            } finally {
                cargando = false
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                    listOf(GrafitoProfundo, Grafito),
                ),
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 22.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 430.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = PlataClara,
                modifier = Modifier.size(88.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Image(
                        painter = painterResource(R.drawable.logo_pastrana),
                        contentDescription = "Pastrana",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Inventario MiBitel PSTR",
                color = Color.White,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
            )
            Text(
                text = "Acceso para tiendas y administración",
                color = Plata,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(24.dp))

            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.outlineVariant,
                        RoundedCornerShape(24.dp),
                    ),
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Iniciar sesión",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedTextField(
                        value = email,
                        onValueChange = {
                            email = it
                            error = null
                        },
                        label = { Text("Correo") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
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
                        visualTransformation = if (verPassword) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        trailingIcon = {
                            IconButton(onClick = { verPassword = !verPassword }) {
                                Icon(
                                    imageVector = if (verPassword) {
                                        Icons.Outlined.VisibilityOff
                                    } else {
                                        Icons.Outlined.Visibility
                                    },
                                    contentDescription = if (verPassword) {
                                        "Ocultar contraseña"
                                    } else {
                                        "Ver contraseña"
                                    },
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(
                            checked = recordarme,
                            onCheckedChange = { recordarme = it },
                        )
                        Text(
                            text = "Recordarme",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    error?.let { mensaje ->
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = mensaje,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = { entrar() },
                        enabled = !cargando,
                        shape = RoundedCornerShape(50),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.55f),
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                    ) {
                        if (cargando) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary,
                            )
                        } else {
                            Text("Entrar")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "Pastrana S.A.C. · Uso interno",
                color = Plata.copy(alpha = 0.75f),
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
            )
        }
    }
}
