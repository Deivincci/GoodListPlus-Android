package com.esco60.goodlistplus.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.navigation.NavHostController
import com.esco60.goodlistplus.HistoryEntry
import com.esco60.goodlistplus.LocalStorage
import com.esco60.goodlistplus.R
import com.esco60.goodlistplus.components.BaseModalContainer
import com.esco60.goodlistplus.components.TopBarActionButton
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HistoryScreen(navController: NavHostController) {
    val context = LocalContext.current
    var history by remember { mutableStateOf(LocalStorage.loadHistory(context)) }
    var selectedEntry by remember { mutableStateOf<HistoryEntry?>(null) }
    // Vía util/CurrencyFormat: Currency.getInstance lanza excepción con locales sin país.
    val currencySymbol = com.esco60.goodlistplus.util.currencySymbol()

    fun formatDate(timestamp: Long): String {
        val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Fondo
        Image(
            painter = painterResource(id = R.drawable.fondo_principal),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            // Barra superior canónica (solo back)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.Start
            ) {
                TopBarActionButton(
                    text = stringResource(R.string.back),
                    fontSize = 16.sp,
                    onClick = { navController.popBackStack() }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Cuerpo con icono flotante + contenedor canónico (borde verde tertiary)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.TopCenter
            ) {
                Image(
                    painter = painterResource(id = R.drawable.reg),
                    contentDescription = "Icono Reg",
                    modifier = Modifier
                        .size(128.dp)
                        .offset(y = (-52).dp)
                        .zIndex(2f)
                        .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 50.dp, bottom = 2.dp)
                        .border(2.dp, MaterialTheme.colorScheme.tertiary, RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
                        .padding(12.dp)
                        .zIndex(1f)
                ) {
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        items(history) { entry ->
                            val totalPrice = entry.list.items.entries.sumOf { (_, data) ->
                                val (quantity, price) = data
                                quantity * price
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp)
                                    .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
                                    .border(2.dp, MaterialTheme.colorScheme.tertiary, RoundedCornerShape(12.dp))
                                    .clickable { selectedEntry = entry }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Círculo verde con check — "compra completada"
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.tertiary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onTertiary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = entry.list.name,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = stringResource(R.string.date, formatDate(entry.date)),
                                        fontSize = 16.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = stringResource(R.string.total, totalPrice, currencySymbol),
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.tertiary
                                    )
                                }

                                IconButton(
                                    onClick = {
                                        LocalStorage.removeHistoryEntry(context, entry)
                                        history = LocalStorage.loadHistory(context)
                                    },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.borrar),
                                        contentDescription = stringResource(R.string.delete),
                                        modifier = Modifier.size(24.dp),
                                        tint = Color.Unspecified
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Modal de detalles:
        //  - border 2dp tertiary para reforzar identidad del flujo historial.
        //  - fillHeight = false: se ajusta al contenido; una compra con 2 productos
        //    no llena la pantalla con espacios vacíos.
        //  - Header propio: fecha + total grande (el nombre ya va en el title del modal).
        //  - Productos como mini-cards con total por línea.
        selectedEntry?.let { entry ->
            val totalPrice = entry.list.items.entries.sumOf { (_, data) ->
                val (quantity, price) = data
                quantity * price
            }

            BaseModalContainer(
                onDismissRequest = { selectedEntry = null },
                title = entry.list.name,
                border = BorderStroke(2.dp, MaterialTheme.colorScheme.tertiary),
                fillHeight = false,
                confirmButton = null,
                content = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .wrapContentHeight(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Header: fecha + total destacado
                        Text(
                            text = stringResource(R.string.date, formatDate(entry.date)),
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.total, totalPrice, currencySymbol),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.tertiary
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Lista de productos: mini-cards. `heightIn` evita que el modal se
                        // coma toda la pantalla cuando hay muchos productos, pero sin
                        // fijar altura cuando hay pocos.
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 360.dp)
                                .verticalScroll(rememberScrollState())
                        ) {
                            entry.list.items.forEach { (product, data) ->
                                val (quantity, price) = data
                                if (quantity > 0) {
                                    val lineTotal = quantity * price
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp)
                                            .background(
                                                MaterialTheme.colorScheme.surfaceVariant,
                                                RoundedCornerShape(8.dp)
                                            )
                                            .border(
                                                1.dp,
                                                MaterialTheme.colorScheme.outline,
                                                RoundedCornerShape(8.dp)
                                            )
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = product,
                                                fontSize = 18.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "$quantity × ${"%.2f".format(price)}$currencySymbol",
                                                fontSize = 14.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "%.2f".format(lineTotal) + currencySymbol,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.tertiary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            )
        }
    }
}
