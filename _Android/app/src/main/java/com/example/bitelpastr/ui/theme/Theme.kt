package com.example.bitelpastr.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val EsquemaClaro = lightColorScheme(
    primary = Grafito,
    onPrimary = Blanco,
    primaryContainer = PlataClara,
    onPrimaryContainer = Grafito,
    secondary = GrisTexto,
    onSecondary = Blanco,
    secondaryContainer = Color(0xFFEDEDEB),
    onSecondaryContainer = Grafito,
    tertiary = GrafitoSuave,
    onTertiary = Blanco,
    tertiaryContainer = PlataClara,
    onTertiaryContainer = Grafito,
    background = BlancoHumo,
    onBackground = Grafito,
    surface = Blanco,
    onSurface = Grafito,
    surfaceVariant = Color(0xFFEFEFED),
    onSurfaceVariant = Color(0xFF5C5C61),
    outline = Color(0xFFD6D6D4),
    outlineVariant = GrisLinea,
    error = RojoError,
    onError = Blanco,
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF410E0B),
)

private val EsquemaOscuro = darkColorScheme(
    primary = PlataClara,
    onPrimary = Grafito,
    primaryContainer = GrafitoSuave,
    onPrimaryContainer = PlataClara,
    secondary = Plata,
    onSecondary = Grafito,
    secondaryContainer = Color(0xFF2C2C2E),
    onSecondaryContainer = PlataClara,
    tertiary = Color(0xFFD6D6DA),
    onTertiary = Grafito,
    tertiaryContainer = GrafitoSuave,
    onTertiaryContainer = PlataClara,
    background = GrafitoProfundo,
    onBackground = Color(0xFFEDEDEF),
    surface = Grafito,
    onSurface = Color(0xFFEDEDEF),
    surfaceVariant = GrafitoSuave,
    onSurfaceVariant = Color(0xFFC7C7CC),
    outline = Color(0xFF3A3A3C),
    outlineVariant = Color(0xFF2C2C2E),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
)

@Composable
fun PastranaTheme(
    // La app usa siempre el modo oscuro, sin importar el tema del celular.
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) EsquemaOscuro else EsquemaClaro,
        typography = Typography,
        content = content,
    )
}
