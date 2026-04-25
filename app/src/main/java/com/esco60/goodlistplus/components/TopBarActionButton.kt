package com.esco60.goodlistplus.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.esco60.goodlistplus.R

/**
 * Botón de acción canónico para la barra superior.
 *
 * Estructura: fondo `botoncio.png` (recipiente visual estándar) + texto
 * superpuesto centrado. Este patrón se eligió deliberadamente:
 *
 *   - **i18n**: la app soporta 16 idiomas. El botoncio es un asset único;
 *     solo cambia el texto según idioma. Sin necesidad de un icono semántico
 *     por cada acción × cada idioma.
 *   - **Consistencia**: los 11 botones de acción de las barras superiores
 *     (back, crear, guardar, compartir, volver…) se ven idénticos excepto
 *     por el texto.
 *   - **Legibilidad mayor**: texto Bold negro sobre botoncio claro, tamaño
 *     14–16sp según longitud del string.
 *
 * Uso:
 *   TopBarActionButton(text = stringResource(R.string.back), onClick = {...})
 *   TopBarActionButton(text = stringResource(R.string.save_changes), onClick = {...})
 *
 * @param fontSize Tamaño del texto. 14sp por defecto (textos largos); pasa
 *   16sp para textos cortos tipo "Retroceder", "Volver", "Compartir".
 */
@Composable
fun TopBarActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 14.sp
) {
    Box(
        modifier = modifier
            .size(112.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.botoncio),
            contentDescription = text,
            modifier = Modifier.fillMaxSize()
        )
        Text(
            text = text,
            // Negro fijo: el `botoncio.png` tiene colores claros en su interior
            // (rojo + blanco). Un color del theme (onSurface) cambiaría a blanco
            // en dark mode y desaparecería sobre el interior blanco del botoncio.
            color = Color.Black,
            fontSize = fontSize,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            maxLines = 2,
            style = TextStyle(lineHeight = fontSize),
            modifier = Modifier.padding(horizontal = 8.dp)
        )
    }
}
