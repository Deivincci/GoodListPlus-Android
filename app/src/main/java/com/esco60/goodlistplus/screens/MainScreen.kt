package com.esco60.goodlistplus.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.esco60.goodlistplus.R

@Composable
fun MainScreen(navController: NavHostController) {
    var showInstructions by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.fondo_principal),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(1.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            Spacer(modifier = Modifier.height(80.dp))

            Box(
                modifier = Modifier
                    .padding(4.dp)
                    .background(
                        MaterialTheme.colorScheme.inverseSurface,
                        shape = RoundedCornerShape(16.dp)
                    )
                    .border(
                        2.dp,
                        MaterialTheme.colorScheme.inverseOnSurface,
                        shape = RoundedCornerShape(16.dp)
                    )
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "GOODLIST+",
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.inverseOnSurface
                )
            }

            Spacer(modifier = Modifier.height(64.dp))

            val interaction = remember { MutableInteractionSource() }

            val buttonModifier = Modifier
                .size(112.dp)
                .clip(CircleShape)
                .clickable(
                    interactionSource = interaction,
                    indication = null, // 🔴 SIN SOMBRA
                    onClick = {}
                )

            Row(
                modifier = Modifier.align(Alignment.CenterHorizontally),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.carro),
                    contentDescription = stringResource(id = R.string.desc_buy),
                    modifier = buttonModifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        navController.navigate("comprar")
                    }
                )

                Image(
                    painter = painterResource(id = R.drawable.lista),
                    contentDescription = stringResource(id = R.string.desc_lists),
                    modifier = buttonModifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        navController.navigate("ver")
                    }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.align(Alignment.CenterHorizontally),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.info),
                    contentDescription = stringResource(id = R.string.desc_instructions),
                    modifier = buttonModifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        showInstructions = true
                    }
                )

                Image(
                    painter = painterResource(id = R.drawable.reg),
                    contentDescription = stringResource(id = R.string.desc_history),
                    modifier = buttonModifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        navController.navigate("historial")
                    }
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            Image(
                painter = painterResource(id = R.drawable.red),
                contentDescription = stringResource(id = R.string.desc_network),
                modifier = buttonModifier.clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    // launchSingleTop: si 'red' ya está en la cima del back stack, no apila una
                    // segunda copia. Sustituye al flag hasNavigatedToRed (que se quedaba a true
                    // para siempre y mataba el botón tras la primera pulsación).
                    navController.navigate("red") {
                        launchSingleTop = true
                    }
                }
            )

            // Spacer reserva el hueco de 60dp que ocupa el banner de AdMob.
            // El banner se monta en ShopListApp (MainActivity.kt), no aquí, para no
            // recrearse en cada navegación — ver comentario del AdView ahí.
            Spacer(modifier = Modifier.height(60.dp))
        }

        if (showInstructions) {
            InstructionsDialog(onDismiss = { showInstructions = false })
        }
    }
}
