package com.esco60.goodlistplus.screens

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.draw.clip
import androidx.core.net.toUri
import com.esco60.goodlistplus.R
import com.esco60.goodlistplus.components.*

@Composable
fun InstructionsDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    val noEmailAppsMessage = stringResource(R.string.no_email_apps)
    val chooseEmailAppMessage = stringResource(R.string.choose_email_app)
    val sendFeedbackDesc = stringResource(R.string.send_feedback_email_description)

    Box(
        modifier = Modifier
            .fillMaxSize()
            // Overlay semi-transparente — no es color del tema, es dimming puro.
            .background(Color.Black.copy(alpha = 0.5f))
            .clickable(onClick = onDismiss),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.85f)
                .clip(RoundedCornerShape(16.dp))
        ) {
            Image(
                painter = painterResource(id = R.drawable.marclis),
                contentDescription = stringResource(R.string.image_background_description),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 32.dp, start = 16.dp, end = 16.dp, bottom = 96.dp) // Más padding bottom para dejar espacio al icono
                    .verticalScroll(scrollState),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Todos los textos van sobre la imagen marclis (clara) — forzamos Color.Black
                // también en dark mode para que se lean. Ver comentario en InstructionItem.
                InstructionItem(iconRes = R.drawable.carro, text = stringResource(R.string.instruction_purchase), color = Color.Black)
                InstructionItem(iconRes = R.drawable.lista, text = stringResource(R.string.instruction_lists), color = Color.Black)
                InstructionItem(iconRes = R.drawable.reg, text = stringResource(R.string.instruction_registered_lists), color = Color.Black)
                InstructionItem(iconRes = R.drawable.red, text = stringResource(R.string.instruction_send_list), color = Color.Black)
                InstructionItem(text = stringResource(R.string.instruction_default_quantity), color = Color.Black)

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = stringResource(R.string.instruction_feedback),
                    color = Color.Black,
                    fontSize = 16.sp,
                    modifier = Modifier.fillMaxWidth(0.9f),
                    textAlign = TextAlign.Center
                )

                // Aquí el icono va **dentro** del scroll, justo después del texto
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Email,
                        contentDescription = sendFeedbackDesc,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .size(48.dp)
                            .clickable {
                                val intent = Intent(Intent.ACTION_SENDTO).apply {
                                    data = "mailto:david.system80@gmail.com".toUri()
                                }
                                try {
                                    context.startActivity(
                                        Intent.createChooser(intent, chooseEmailAppMessage)
                                    )
                                } catch (_: Exception) {
                                    Toast.makeText(
                                        context,
                                        noEmailAppsMessage,
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
