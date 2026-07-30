package com.esco60.goodlistplus.screens

import com.esco60.goodlistplus.R
import com.esco60.goodlistplus.*
import com.esco60.goodlistplus.components.BaseModalContainer
import com.esco60.goodlistplus.components.MiniCircleButton
import com.esco60.goodlistplus.components.TopBarActionButton
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.navigation.NavHostController
import java.math.BigDecimal
import java.math.RoundingMode
import java.util.Currency
import java.util.Locale

@Composable
fun BuyScreen(navController: NavHostController) {
    val context = LocalContext.current
    val importedIds = LocalStorage.getImportedListIds(context)
    // `shoppingLists` se recarga si el efecto se recompone por cambio de estado.
    // Como el precio ahora persiste inmediato al tocar stepper, al volver a abrir
    // un modal o recargar, se ve ya el precio aprendido.
    var allListsState by remember {
        mutableStateOf(LocalStorage.loadLists(context).filterNot { importedIds.contains(it.id) })
    }
    val shoppingLists = allListsState

    var selectedList by remember { mutableStateOf<ShoppingList?>(null) }
    // Vía util/CurrencyFormat: Currency.getInstance lanza excepción con locales sin país.
    val currencySymbol = com.esco60.goodlistplus.util.currencySymbol()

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
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.Start
            ) {
                TopBarActionButton(
                    text = stringResource(id = R.string.back),
                    fontSize = 16.sp,
                    onClick = { navController.popBackStack() }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Box(
                modifier = Modifier.fillMaxWidth().weight(1f),
                contentAlignment = Alignment.TopCenter
            ) {
                Image(
                    painter = painterResource(id = R.drawable.carro),
                    contentDescription = "Carrito",
                    modifier = Modifier.size(128.dp).offset(y = (-52).dp).zIndex(2f)
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 50.dp, bottom = 2.dp)
                        .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
                        .border(2.dp, MaterialTheme.colorScheme.error, RoundedCornerShape(12.dp))
                        .padding(12.dp)
                        .zIndex(1f)
                ) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(vertical = 4.dp)
                    ) {
                        itemsIndexed(shoppingLists) { _, shoppingList ->
                            var isPressed by remember { mutableStateOf(false) }
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp)
                                    .background(
                                        if (isPressed) MaterialTheme.colorScheme.primaryContainer
                                        else MaterialTheme.colorScheme.surfaceVariant,
                                        RoundedCornerShape(12.dp)
                                    )
                                    .border(2.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null
                                    ) { selectedList = shoppingList }
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = shoppingList.name,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }
        }

        // Modal de compra — lógica detallada:
        //
        // · Stepper CANTIDAD: solo modifica estado local del modal (`updatedItems`).
        //   No persiste hasta confirmar compra. Al confirmar, los marcados con check
        //   van a cantidad 0 en la lista original y se anotan en historial.
        //
        // · Stepper PRECIO: persiste INMEDIATAMENTE al pulsar +/-. La lista original
        //   en LocalStorage queda con el nuevo precio aunque el usuario cierre el
        //   modal sin confirmar. Razón: la app "aprende" precios reales del súper
        //   del usuario — si el pan subió 3 céntimos y lo veo al estar comprando,
        //   quiero que quede corregido para futuras listas, aunque hoy no compre.
        selectedList?.let { list ->
            var updatedItems by remember(list) { mutableStateOf(list.items.toMap()) }
            val checkedStates = remember { mutableStateMapOf<String, Boolean>() }

            fun updateQuantity(product: String, newQty: Int) {
                val current = updatedItems[product] ?: Pair(0, 0.0)
                updatedItems = updatedItems.toMutableMap().apply {
                    put(product, Pair(newQty, current.second))
                }
            }

            fun updatePrice(product: String, newPrice: Double) {
                val current = updatedItems[product] ?: Pair(0, 0.0)
                updatedItems = updatedItems.toMutableMap().apply {
                    put(product, Pair(current.first, newPrice))
                }
                // Persistencia inmediata del precio en LocalStorage.
                // Se preserva la cantidad PERSISTIDA (no la del modal), porque la
                // cantidad solo se consolida al confirmar la compra.
                val persistedLists = LocalStorage.loadLists(context).toMutableList()
                val idx = persistedLists.indexOfFirst { it.id == list.id }
                if (idx != -1) {
                    val persistedItems = persistedLists[idx].items.toMutableMap()
                    val currentPersisted = persistedItems[product] ?: Pair(0, 0.0)
                    persistedItems[product] = Pair(currentPersisted.first, newPrice)
                    persistedLists[idx] = persistedLists[idx].copy(items = persistedItems)
                    LocalStorage.saveLists(context, persistedLists)
                    // Refresca el estado de la pantalla para que al volver de este modal,
                    // la lista en la LazyColumn principal ya refleje el precio nuevo.
                    allListsState = persistedLists.filterNot { importedIds.contains(it.id) }
                }
            }

            BaseModalContainer(
                onDismissRequest = { selectedList = null },
                title = list.name,
                content = {
                    Column(modifier = Modifier.fillMaxSize()) {
                        LazyColumn(
                            modifier = Modifier
                                .weight(1f)
                                .padding(8.dp)
                        ) {
                            items(updatedItems.entries.toList()) { entry ->
                                val product = entry.key
                                val (quantity, price) = entry.value
                                val isChecked = checkedStates.getOrDefault(product, false)
                                val lineTotal = BigDecimal(quantity)
                                    .multiply(BigDecimal(price))
                                    .setScale(2, RoundingMode.HALF_UP)
                                    .toDouble()

                                val textAlpha = if (isChecked) 0.5f else 1f
                                // Color de la línea de tachado — resuelto aquí fuera del Canvas
                                // porque MaterialTheme no es accesible desde el DrawScope.
                                val strikeColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)

                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 6.dp)
                                        .background(
                                            MaterialTheme.colorScheme.surfaceVariant,
                                            RoundedCornerShape(12.dp)
                                        )
                                        .border(
                                            2.dp,
                                            MaterialTheme.colorScheme.error,
                                            RoundedCornerShape(12.dp)
                                        )
                                        .padding(horizontal = 12.dp, vertical = 8.dp)
                                ) {
                                    // Fila 1: checkbox + nombre + total del producto.
                                    // Envolvemos en Box para poder pintar una línea de tachado
                                    // ÚNICA Y CONTINUA sobre el nombre + total (en lugar de
                                    // `TextDecoration.LineThrough` por Text separado, que
                                    // producía dos trazos cortos con un hueco en medio).
                                    Box(modifier = Modifier.fillMaxWidth()) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Checkbox(
                                                checked = isChecked,
                                                onCheckedChange = { checked ->
                                                    checkedStates[product] = checked
                                                },
                                                colors = CheckboxDefaults.colors(
                                                    checkedColor = MaterialTheme.colorScheme.tertiary,
                                                    checkmarkColor = MaterialTheme.colorScheme.onTertiary,
                                                    uncheckedColor = MaterialTheme.colorScheme.outline
                                                )
                                            )

                                            Spacer(modifier = Modifier.width(8.dp))

                                            Text(
                                                text = product,
                                                fontSize = 20.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .alpha(textAlpha)
                                            )

                                            Spacer(modifier = Modifier.width(8.dp))

                                            Text(
                                                text = "%.2f".format(lineTotal) + currencySymbol,
                                                fontSize = 20.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.tertiary,
                                                modifier = Modifier.alpha(textAlpha)
                                            )
                                        }

                                        // Línea única de tachado: atraviesa desde el final del
                                        // checkbox hasta el final del total. El padding start
                                        // (56dp) deja el checkbox sin tachar (sigue siendo
                                        // interactivo y legible).
                                        if (isChecked) {
                                            Canvas(
                                                modifier = Modifier
                                                    .matchParentSize()
                                                    .padding(start = 56.dp)
                                            ) {
                                                drawLine(
                                                    color = strikeColor,
                                                    start = Offset(0f, size.height / 2f),
                                                    end = Offset(size.width, size.height / 2f),
                                                    strokeWidth = 2.dp.toPx()
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    // Anchos fijos: label 90dp, número 70dp. Así los "+/-"
                                    // de cantidad y precio caen en la misma columna X.
                                    // Los steppers NO pierden alpha al marcar checkbox, para
                                    // que se puedan seguir ajustando tras el tachado.

                                    // Fila 2: stepper cantidad
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = stringResource(R.string.quantity) + ":",
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.width(90.dp)
                                        )
                                        MiniCircleButton("-") {
                                            if (quantity > 0) updateQuantity(product, quantity - 1)
                                        }
                                        Text(
                                            text = "$quantity",
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.width(70.dp)
                                        )
                                        MiniCircleButton("+") {
                                            updateQuantity(product, quantity + 1)
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))

                                    // Fila 3: stepper precio (mismo layout → +/- alineados)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = stringResource(R.string.price) + ":",
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.width(90.dp)
                                        )
                                        MiniCircleButton("-") {
                                            if (price > 0.01) {
                                                val newPrice = (price - 0.01).coerceAtLeast(0.0)
                                                updatePrice(product, newPrice)
                                            }
                                        }
                                        Text(
                                            text = "%.2f".format(price) + currencySymbol,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.width(70.dp)
                                        )
                                        MiniCircleButton("+") {
                                            updatePrice(product, price + 0.01)
                                        }
                                    }
                                }
                            }
                        }

                        val totalSeleccionado = updatedItems.entries.sumOf { (producto, data) ->
                            val (cantidad, precio) = data
                            if (checkedStates.getOrDefault(producto, false)) {
                                BigDecimal(cantidad).multiply(BigDecimal(precio))
                                    .setScale(2, RoundingMode.HALF_UP)
                                    .toDouble()
                            } else 0.0
                        }

                        Text(
                            text = stringResource(R.string.total, totalSeleccionado, currencySymbol),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .align(Alignment.End)
                                .padding(top = 8.dp, end = 8.dp)
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            // Al confirmar: cantidades marcadas se consumen (→0), precios ya
                            // están persistidos (updatePrice los guardó en vivo).
                            val finalItems = updatedItems.mapValues { (product, data) ->
                                val (quantity, price) = data
                                if (checkedStates.getOrDefault(product, false) && quantity > 0) {
                                    Pair(0, price)
                                } else {
                                    Pair(quantity, price)
                                }
                            }.toMutableMap()

                            val historyItems = updatedItems.filter { (product, data) ->
                                checkedStates.getOrDefault(product, false) && data.first > 0
                            }

                            val updatedList = list.copy(items = finalItems)
                            val persistedLists = LocalStorage.loadLists(context).toMutableList()
                            val index = persistedLists.indexOfFirst { it.id == list.id }
                            if (index != -1) {
                                persistedLists[index] = updatedList
                                LocalStorage.saveLists(context, persistedLists)
                                allListsState = persistedLists.filterNot { importedIds.contains(it.id) }
                            }

                            if (historyItems.isNotEmpty()) {
                                val historyEntry = HistoryEntry(
                                    list.copy(items = historyItems.toMutableMap()),
                                    System.currentTimeMillis()
                                )
                                val history = LocalStorage.loadHistory(context).toMutableList()
                                history.add(historyEntry)
                                LocalStorage.saveHistory(context, history)
                            }

                            selectedList = null
                        },
                        modifier = Modifier.fillMaxWidth(0.8f).padding(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Text(text = stringResource(id = R.string.confirm_purchase))
                    }
                }
            )
        }
    }
}
