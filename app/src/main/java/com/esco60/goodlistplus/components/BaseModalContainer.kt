package com.esco60.goodlistplus.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Contenedor base para modales de la app.
 *
 * Parámetros nuevos:
 * - [border]: si se pasa, pinta un borde de color identitario del flujo
 *   (ej. verde `tertiary` en el modal de History). Default: sin borde.
 * - [fillHeight]: si true (default, comportamiento histórico), el panel
 *   ocupa toda la altura disponible. Si false, el panel se ajusta al
 *   contenido (`wrapContentHeight`) — útil cuando el modal muestra poca
 *   información y no queremos un rectángulo medio vacío.
 */
@Composable
fun BaseModalContainer(
    onDismissRequest: () -> Unit,
    title: String,
    content: @Composable () -> Unit,
    confirmButton: @Composable (() -> Unit)? = null,
    margin: Dp = 16.dp,
    border: BorderStroke? = null,
    fillHeight: Boolean = true
) {
    val shape = RoundedCornerShape(16.dp)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.5f))
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) { onDismissRequest() }
    ) {
        val sizeMod = if (fillHeight) {
            Modifier.fillMaxSize()
        } else {
            Modifier
                .fillMaxWidth()
                .wrapContentHeight()
        }

        Box(
            modifier = Modifier
                .then(sizeMod)
                .padding(margin)
                .background(MaterialTheme.colorScheme.surface, shape)
                .then(if (border != null) Modifier.border(border, shape) else Modifier)
                .padding(16.dp)
                .align(Alignment.Center)
        ) {
            val columnMod = if (fillHeight) {
                Modifier.fillMaxSize()
            } else {
                Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
            }

            Column(modifier = columnMod) {
                Text(
                    text = title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    style = MaterialTheme.typography.bodyLarge.copy(textAlign = TextAlign.Center)
                )

                if (fillHeight) {
                    Box(modifier = Modifier.weight(1f)) {
                        content()
                    }
                } else {
                    content()
                }

                confirmButton?.let {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp),
                        horizontalArrangement = Arrangement.End
                    ) {
                        it()
                    }
                }
            }
        }
    }
}
