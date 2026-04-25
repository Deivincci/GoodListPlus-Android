package com.esco60.goodlistplus.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Entrada de una instrucción: icono opcional + texto.
 *
 * El color del texto es parametrizable porque este componente se usa dentro de
 * `InstructionsDialog`, que tiene una imagen de fondo clara (`marclis.webp`).
 * Si se dejara el color en `onSurface`, en dark mode el texto pasaría a blanco
 * y quedaría ilegible sobre la imagen clara. El caller pasa `Color.Black` fijo.
 */
@Composable
fun InstructionItem(
    iconRes: Int? = null,
    text: String,
    color: Color = MaterialTheme.colorScheme.onSurface
) {
    Row(
        verticalAlignment = Alignment.Top,
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center
    ) {
        if (iconRes != null) {
            Image(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                modifier = Modifier
                    .size(64.dp)
                    .padding(end = 8.dp)
            )
        }
        Text(
            text = text,
            color = color,
            fontSize = 16.sp,
            modifier = Modifier.fillMaxWidth(0.8f)
        )
    }
}
