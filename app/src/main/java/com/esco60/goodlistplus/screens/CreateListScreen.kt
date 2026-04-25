package com.esco60.goodlistplus.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.esco60.goodlistplus.components.TopBarActionButton
import com.esco60.goodlistplus.ui.theme.GLP_Gold
import com.esco60.goodlistplus.util.ListNameValidator
import com.esco60.goodlistplus.util.formatPrice

@Composable
fun CreateListScreen(navController: NavHostController, initialList: ShoppingList? = null) {
    val context = LocalContext.current

    var product by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf("") }
    var title by remember { mutableStateOf(initialList?.name ?: "") }
    val products = remember {
        mutableStateMapOf<String, Pair<Int, Double>>().apply {
            initialList?.items?.forEach { (key, value) -> this[key] = value }
        }
    }

    // Validación del nombre. `existingLists` se carga al entrar y se mantiene
    // durante la sesión de creación (no hay concurrencia en esta app).
    val existingLists = remember { LocalStorage.loadLists(context) }
    val validation = ListNameValidator.validate(title, existingLists)
    val isValid = validation == ListNameValidator.ValidationResult.VALID
    // `isError` en el TextField solo se muestra cuando el usuario ha escrito algo
    // (sin sentido alarmar en el estado inicial vacío). `title.trim().isNotEmpty()`
    // garantiza que espacios-only también se marcan como error.
    val showError = !isValid && title.isNotEmpty()

    // Snackbar: se muestra cuando el nombre es duplicado. El borde rojo + el botón
    // deshabilitado son la señal principal; el snackbar es refuerzo discreto.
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
    // este flag, 5 toques rápidos crean 5 listas idénticas (la validación de duplicados
    // lee `existingLists` cacheado y no ve la lista recién creada).
    val isSaving = remember { mutableStateOf(false) }

    fun createList() {
        // Red de seguridad: si por alguna razón isValid quedase desfasado, re-validamos
        // justo antes de guardar.
        if (ListNameValidator.validate(title, existingLists) != ListNameValidator.ValidationResult.VALID) {
            isSaving.value = false
            return
        }
        LocalStorage.addNewList(
            context = context,
            name = title.trim(),
            items = products
        )
        navController.popBackStack()
    }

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
            // Barra superior canónica: back (izq) + acción "Crear lista" (der)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TopBarActionButton(
                    text = stringResource(id = R.string.back),
                    fontSize = 16.sp,
                    onClick = { navController.popBackStack() }
                )

                // Botón "Crear lista" — deshabilitado si el nombre no es válido o si
                // ya hay un guardado en curso (anti-doble-click). Cambia el texto a
                // "Creando..." durante el guardado para feedback visual al usuario
                // (la operación de SharedPreferences puede tardar ~1s en gama media).
                val createBtnText = if (isSaving.value) {
                    stringResource(R.string.creating_list)
                } else {
                    stringResource(R.string.create_list)
                }
                Box(
                    modifier = Modifier.alpha(if (isValid && !isSaving.value) 1f else 0.5f)
                ) {
                    TopBarActionButton(
                        text = createBtnText,
                        onClick = {
                            if (!isValid || isSaving.value) return@TopBarActionButton
                            isSaving.value = true
                            createList()
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Editor completo dentro del contenedor dorado (patrón Ver/Editar).
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.TopCenter
            ) {
                // Icono flotante 'lista' como cabecera.
                Image(
                    painter = painterResource(id = R.drawable.lista),
                    contentDescription = "Icono Lista",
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
                        .border(2.dp, GLP_Gold, RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
                        .padding(12.dp)
                        .zIndex(1f)
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Borde del nombre: rojo `error` si la validación falla y hay texto;
                        // outline normal en el resto de casos. El `isError` además hace que
                        // Material3 tiñe el label y el cursor en modo error.
                        val nameBorderColor = if (showError) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.outline
                        }
                        TextField(
                            value = title,
                            onValueChange = { title = it },
                            label = { Text(stringResource(id = R.string.list_name)) },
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
                                value = product,
                                onValueChange = { product = it },
                                label = { Text(stringResource(id = R.string.product)) },
                                modifier = inputModifier,
                                maxLines = 1,
                                singleLine = true,
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                                )
                            )

                            TextField(
                                value = quantity,
                                // Filtro defensivo además del teclado numérico: algunos
                                // teclados custom (SwiftKey, Gboard con sugerencias)
                                // permiten introducir letras aunque KeyboardType sea Number.
                                onValueChange = { input ->
                                    if (input.all { it.isDigit() }) quantity = input
                                },
                                label = { Text(stringResource(id = R.string.quantity)) },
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
                                value = price,
                                // Filtro defensivo: dígitos + un único separador decimal.
                                // Aceptamos `,` (formato europeo) y normalizamos a `.` para
                                // que `toDoubleOrNull()` siempre funcione.
                                onValueChange = { input ->
                                    val filtered = input.filter { it.isDigit() || it == '.' || it == ',' }
                                    val normalized = filtered.replace(',', '.')
                                    if (normalized.count { it == '.' } <= 1) price = normalized
                                },
                                label = { Text(stringResource(id = R.string.price)) },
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

                        Button(
                            onClick = {
                                val trimmedProduct = product.trim()
                                if (trimmedProduct.isNotEmpty()) {
                                    val priceValue = price.replace(",", ".").toDoubleOrNull() ?: 0.0
                                    val quantityValue = quantity.toIntOrNull() ?: 1
                                    products[trimmedProduct] = Pair(quantityValue, priceValue)
                                    product = ""
                                    price = ""
                                    quantity = ""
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
                                text = stringResource(id = R.string.add_product),
                                color = MaterialTheme.colorScheme.onPrimary,
                                fontSize = 16.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = stringResource(id = R.string.products),
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )

                        // Lista de productos añadidos: cards canónicas
                        LazyColumn(modifier = Modifier.fillMaxSize()) {
                            items(products.entries.toList()) { entry ->
                                val item = entry.key
                                val (cantidad, precio) = entry.value
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp)
                                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
                                        .border(2.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item,
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "$cantidad × ${precio.formatPrice()}",
                                            fontSize = 16.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(
                                        onClick = { products.remove(item) },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.borrar),
                                            contentDescription = stringResource(id = R.string.delete),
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
