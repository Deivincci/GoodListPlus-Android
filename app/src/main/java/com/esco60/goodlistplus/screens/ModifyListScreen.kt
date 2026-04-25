package com.esco60.goodlistplus.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.navigation.NavHostController
import com.esco60.goodlistplus.LocalStorage
import com.esco60.goodlistplus.R
import com.esco60.goodlistplus.ShoppingList
import com.esco60.goodlistplus.components.MiniCircleButton
import com.esco60.goodlistplus.components.TopBarActionButton
import com.esco60.goodlistplus.ui.theme.GLP_Gold
import com.esco60.goodlistplus.util.ListNameValidator
import com.esco60.goodlistplus.util.formatPrice

@Composable
fun ModifyListScreen(navController: NavHostController, listId: String?) {
    val context = LocalContext.current
    val selectedList = remember { mutableStateOf<ShoppingList?>(null) }
    val allLists = remember { mutableStateOf<List<ShoppingList>>(emptyList()) }
    val newName = remember { mutableStateOf("") }
    val newItems = remember { mutableStateOf(mapOf<String, Pair<Int, Double>>()) }
    val newProduct = remember { mutableStateOf("") }
    val newQuantity = remember { mutableStateOf("1") }
    val newPrice = remember { mutableStateOf("0") }

    LaunchedEffect(listId) {
        val all = LocalStorage.loadLists(context)
        allLists.value = all
        selectedList.value = all.find { it.id.toString() == listId }
        selectedList.value?.let {
            newName.value = it.name
            newItems.value = it.items
        }
    }

    // Validación del nombre. Excluye la lista actual al comprobar duplicados
    // (el nombre propio no es "duplicado de sí mismo").
    val currentId = selectedList.value?.id
    val validation = ListNameValidator.validate(newName.value, allLists.value, currentId)
    val isValid = validation == ListNameValidator.ValidationResult.VALID
    val showError = !isValid && newName.value.isNotEmpty()

    val snackbarHostState = remember { SnackbarHostState() }
    val duplicateMsg = stringResource(R.string.list_name_duplicate)
    LaunchedEffect(validation) {
        if (validation == ListNameValidator.ValidationResult.DUPLICATE) {
            snackbarHostState.showSnackbar(
                message = duplicateMsg,
                duration = SnackbarDuration.Short
            )
        }
    }

    // Previene race condition por double-click: el guardado es síncrono pero el handler
    // del botón puede dispararse varias veces antes de que la pantalla se cierre. Sin
    // este flag, varios toques rápidos podrían disparar varios writes seguidos.
    val isSaving = remember { mutableStateOf(false) }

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
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Barra superior canónica: back + acción principal
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TopBarActionButton(
                    text = stringResource(R.string.back),
                    fontSize = 16.sp,
                    onClick = { navController.popBackStack() }
                )

                // Botón "Guardar cambios" — deshabilitado si el nombre no es válido o
                // si ya hay un guardado en curso (anti-doble-click). Cambia el texto a
                // "Guardando..." durante el guardado para feedback visual al usuario.
                val saveBtnText = if (isSaving.value) {
                    stringResource(R.string.saving_changes)
                } else {
                    stringResource(R.string.save_changes)
                }
                Box(
                    modifier = Modifier.alpha(if (isValid && !isSaving.value) 1f else 0.5f)
                ) {
                    TopBarActionButton(
                        text = saveBtnText,
                        onClick = {
                            if (!isValid || isSaving.value) return@TopBarActionButton
                            isSaving.value = true
                            selectedList.value?.let { original ->
                                val updatedList = original.copy(
                                    name = newName.value.trim(),
                                    items = newItems.value.toMutableMap()
                                )
                                val persisted = LocalStorage.loadLists(context).toMutableList()
                                // Buscar por id, no por equals() de la data class: equals incluye el
                                // timestamp y el map de items, que ya han cambiado → indexOf devolvía -1.
                                val index = persisted.indexOfFirst { it.id == updatedList.id }
                                if (index != -1) {
                                    persisted[index] = updatedList
                                    LocalStorage.saveLists(context, persisted)
                                }
                            }
                            navController.popBackStack()
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Bloque editor completo: icono flotante 'lista' como cabecera + contenedor dorado
            // con TODO el editor dentro (inputs + "Add product" + lista de items).
            // Antes los inputs estaban fuera del dorado y el icono caía sobre el botón "Añadir".
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.TopCenter
            ) {
                // Icono flotante 'lista' sobre el top del contenedor.
                Image(
                    painter = painterResource(id = R.drawable.lista),
                    contentDescription = "Icono Lista",
                    modifier = Modifier
                        .size(128.dp)
                        .offset(y = (-52).dp)
                        .zIndex(2f)
                        .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                )

                // Contenedor dorado — agrupa todo el editor bajo la cabecera flotante.
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 50.dp, bottom = 2.dp)
                        .border(2.dp, GLP_Gold, RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
                        .padding(12.dp)
                        .zIndex(1f)
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Nombre de la lista — borde rojo si el nombre no pasa validación.
                        val nameBorderColor = if (showError) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.outline
                        }
                        TextField(
                            value = newName.value,
                            onValueChange = { newName.value = it },
                            label = { Text(stringResource(R.string.new_list_name)) },
                            isError = showError,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    width = if (showError) 2.dp else 1.dp,
                                    color = nameBorderColor,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surface),
                            maxLines = 1,
                            singleLine = true,
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surface,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface
                            )
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Fila producto / cantidad / precio
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val inputModifier = Modifier
                                .weight(1f)
                                .height(56.dp)
                                .border(1.dp, MaterialTheme.colorScheme.outline)
                                .background(MaterialTheme.colorScheme.surface)

                            TextField(
                                value = newProduct.value,
                                onValueChange = { newProduct.value = it },
                                label = { Text(stringResource(R.string.product)) },
                                modifier = inputModifier,
                                maxLines = 1,
                                singleLine = true,
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                                )
                            )

                            TextField(
                                value = newQuantity.value,
                                // Filtro defensivo además del teclado numérico: algunos
                                // teclados custom permiten letras aunque el tipo sea Number.
                                onValueChange = { input ->
                                    if (input.all { it.isDigit() }) newQuantity.value = input
                                },
                                label = { Text(stringResource(R.string.quantity)) },
                                keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Number),
                                modifier = inputModifier,
                                maxLines = 1,
                                singleLine = true,
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                                )
                            )

                            TextField(
                                value = newPrice.value,
                                // Filtro defensivo: dígitos + un único separador decimal.
                                // Aceptamos `,` (formato europeo) y normalizamos a `.`.
                                onValueChange = { input ->
                                    val filtered = input.filter { it.isDigit() || it == '.' || it == ',' }
                                    val normalized = filtered.replace(',', '.')
                                    if (normalized.count { it == '.' } <= 1) newPrice.value = normalized
                                },
                                label = { Text(stringResource(R.string.price)) },
                                keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Decimal),
                                modifier = inputModifier,
                                maxLines = 1,
                                singleLine = true,
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                                )
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Botón añadir producto
                        Button(
                            onClick = {
                                val trimmedProduct = newProduct.value.trim()
                                if (trimmedProduct.isNotEmpty()) {
                                    val priceValue = newPrice.value.replace(",", ".").toDoubleOrNull() ?: 0.0
                                    val quantityValue = newQuantity.value.toIntOrNull() ?: 1
                                    newItems.value = newItems.value + (trimmedProduct to (quantityValue to priceValue))
                                    newProduct.value = ""
                                    newQuantity.value = "1"
                                    newPrice.value = "0"
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.add_product),
                                color = MaterialTheme.colorScheme.onPrimary,
                                fontSize = 16.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = stringResource(R.string.products),
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )

                        // Cards canónicas para cada producto existente
                        LazyColumn(modifier = Modifier.fillMaxSize()) {
                            items(newItems.value.entries.toList()) { entry ->
                                val item = entry.key
                                val (count, price) = entry.value
                                val priceText = remember(newItems.value) { mutableStateOf(price.formatPrice()) }

                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp)
                                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
                                        .border(2.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                                        .padding(12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = item,
                                            modifier = Modifier
                                                .weight(1f)
                                                .padding(end = 8.dp),
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )

                                        IconButton(
                                            onClick = {
                                                newItems.value = newItems.value.toMutableMap().apply {
                                                    remove(item)
                                                }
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

                                    Spacer(modifier = Modifier.height(8.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        // Stepper cantidad
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            MiniCircleButton("-") {
                                                if (count > 1) {
                                                    newItems.value = newItems.value.toMutableMap().apply {
                                                        put(item, count - 1 to price)
                                                    }
                                                }
                                            }

                                            Box(
                                                modifier = Modifier
                                                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(4.dp))
                                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = "$count",
                                                    fontSize = 16.sp,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            }

                                            MiniCircleButton("+") {
                                                newItems.value = newItems.value.toMutableMap().apply {
                                                    put(item, count + 1 to price)
                                                }
                                            }
                                        }

                                        // Stepper precio
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            MiniCircleButton("-") {
                                                if (price > 0.01) {
                                                    val newPriceVal = (price - 0.01).coerceAtLeast(0.0)
                                                    newItems.value = newItems.value.toMutableMap().apply {
                                                        put(item, count to newPriceVal)
                                                    }
                                                    priceText.value = newPriceVal.formatPrice()
                                                }
                                            }

                                            BasicTextField(
                                                value = priceText.value,
                                                // Filtro defensivo: dígitos + un único separador
                                                // decimal. Acepta `,` (formato europeo) y normaliza
                                                // a `.` antes de mostrar y parsear.
                                                onValueChange = { newValue ->
                                                    val filtered = newValue.filter { it.isDigit() || it == '.' || it == ',' }
                                                    val normalized = filtered.replace(',', '.')
                                                    if (normalized.count { it == '.' } <= 1) {
                                                        priceText.value = normalized
                                                        val parsed = normalized.toDoubleOrNull()
                                                        if (parsed != null) {
                                                            newItems.value = newItems.value.toMutableMap().apply {
                                                                put(item, count to parsed)
                                                            }
                                                        }
                                                    }
                                                },
                                                keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Decimal),
                                                singleLine = true,
                                                modifier = Modifier
                                                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(4.dp))
                                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                                                    .weight(1f)
                                            )

                                            MiniCircleButton("+") {
                                                val newPriceVal = price + 0.01
                                                newItems.value = newItems.value.toMutableMap().apply {
                                                    put(item, count to newPriceVal)
                                                }
                                                priceText.value = newPriceVal.formatPrice()
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Snackbar para feedback de validación (nombre duplicado).
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        )
    }
}
