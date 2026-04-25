package com.esco60.goodlistplus.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// -----------------------------------------------------------------------------
// Paleta base de GoodListPlus.
// La marca visual de la app es azul (acción) con acentos rojo (peligro),
// verde (historial) y dorado (listas). Los colores GLP_Purple existían en v1
// pero en la práctica nunca aparecían en la UI porque todo estaba hardcodeado.
// -----------------------------------------------------------------------------

// Azul primario (tonos claro / oscuro para light vs dark)
val GLP_Blue40 = Color(0xFF1565C0)
val GLP_Blue80 = Color(0xFF90CAF9)

// Púrpura-gris secundario (heredado del tema original)
val GLP_PurpleGrey40 = Color(0xFF625B71)
val GLP_PurpleGrey80 = Color(0xFFCCC2DC)

// Verde terciario — se usa como acento de "historial" en la UI
val GLP_Green40 = Color(0xFF2E7D32)
val GLP_Green80 = Color(0xFF81C784)

// Rojo de error / borrado
val GLP_Red40 = Color(0xFFB3261E)
val GLP_Red80 = Color(0xFFF2B8B5)

// Dorado de marca — color identitario del flujo "listas" (Ver + Editar).
// Se mantiene fijo en ambos temas porque es parte de la marca visual;
// no queremos que Material You o el dark scheme lo tiñan. Se usa como borde
// del contenedor de ViewListScreen y ModifyListScreen — misma identidad
// porque son el mismo flujo (leer vs escribir).
val GLP_Gold = Color(0xFFFFD700)

// -----------------------------------------------------------------------------
// Esquemas de color completos.
// Roles adicionales (background, surface, outline, etc.) se definen explícitos
// para que las pantallas puedan usar `MaterialTheme.colorScheme.XXX` sin
// sorpresas en modo oscuro.
// -----------------------------------------------------------------------------

val LightColorScheme = lightColorScheme(
    primary = GLP_Blue40,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD3E4FD),
    onPrimaryContainer = Color(0xFF001D36),

    secondary = GLP_PurpleGrey40,
    onSecondary = Color.White,

    tertiary = GLP_Green40,
    onTertiary = Color.White,

    error = GLP_Red40,
    onError = Color.White,
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF410E0B),

    background = Color.White,
    onBackground = Color(0xFF1C1B1F),

    surface = Color.White,
    onSurface = Color(0xFF1C1B1F),

    surfaceVariant = Color(0xFFF5F5F5),
    onSurfaceVariant = Color(0xFF49454F),

    outline = Color(0xFF79747E),
    outlineVariant = Color(0xFFCAC4D0),

    inverseSurface = Color(0xFF1C1C1C),
    inverseOnSurface = Color.White
)

val DarkColorScheme = darkColorScheme(
    primary = GLP_Blue80,
    onPrimary = Color(0xFF0D47A1),
    primaryContainer = Color(0xFF1565C0),
    onPrimaryContainer = Color(0xFFD3E4FD),

    secondary = GLP_PurpleGrey80,
    onSecondary = Color(0xFF332D41),

    tertiary = GLP_Green80,
    onTertiary = Color(0xFF003914),

    error = GLP_Red80,
    onError = Color(0xFF601410),
    errorContainer = Color(0xFF8C1D18),
    onErrorContainer = Color(0xFFF9DEDC),

    background = Color(0xFF1C1B1F),
    onBackground = Color(0xFFE6E1E5),

    surface = Color(0xFF1C1B1F),
    onSurface = Color(0xFFE6E1E5),

    surfaceVariant = Color(0xFF49454F),
    onSurfaceVariant = Color(0xFFCAC4D0),

    outline = Color(0xFF938F99),
    outlineVariant = Color(0xFF49454F),

    inverseSurface = Color(0xFFE6E1E5),
    inverseOnSurface = Color(0xFF1C1B1F)
)
