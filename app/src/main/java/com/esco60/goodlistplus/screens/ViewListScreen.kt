package com.esco60.goodlistplus.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.navigation.NavHostController
import com.esco60.goodlistplus.LocalStorage
import com.esco60.goodlistplus.R
import com.esco60.goodlistplus.ShoppingList
import com.esco60.goodlistplus.components.BaseModalContainer
import com.esco60.goodlistplus.components.TopBarActionButton
import com.esco60.goodlistplus.ui.theme.GLP_Gold
import com.esco60.goodlistplus.util.formatPrice
import java.util.Currency
import java.util.Locale

@Composable
fun ViewListScreen(navController: NavHostController) {
    val context = LocalContext.current
    val importedIds = LocalStorage.getImportedListIds(context)
    val lists = remember { mutableStateOf<List<ShoppingList>>(emptyList()) }
    val selectedList = remember { mutableStateOf<ShoppingList?>(null) }

    LaunchedEffect(Unit) {
        val all = LocalStorage.loadLists(context)
        lists.value = all.filterNot { importedIds.contains(it.id) }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Fondo principal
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
            // Barra superior canónica: back (izq) + acción principal (der)
            // Los dos botones usan el mismo patrón: botoncio + texto Bold encima.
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

                TopBarActionButton(
                    text = stringResource(id = R.string.create_new_list),
                    onClick = { navController.navigate("create") }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Cuerpo con lista
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.TopCenter
            ) {
                // Icono flotante del flujo (lista) — 128dp, offset -52dp uniforme
                Image(
                    painter = painterResource(id = R.drawable.lista),
                    contentDescription = "Icono Lista",
                    modifier = Modifier
                        .size(128.dp)
                        .offset(y = (-52).dp)
                        .zIndex(2f)
                        .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                )

                // Contenedor principal canónico: border 2dp GLP_Gold, radius 12dp
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 50.dp, bottom = 2.dp)
                        .border(2.dp, GLP_Gold, RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
                        .padding(12.dp)
                        .zIndex(1f)
                ) {
                    if (lists.value.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(id = R.string.no_lists_created_yet),
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        LazyColumn(modifier = Modifier.fillMaxSize()) {
                            items(lists.value) { list ->
                                // Card canónica: surfaceVariant + border 2dp outline + radius 12dp
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp)
                                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
                                        .border(2.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                                        .clickable { selectedList.value = list }
                                        .padding(12.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        // Editar: IconButton 48dp con Icon 24dp (accesibilidad)
                                        IconButton(
                                            onClick = { navController.navigate("modify/${list.id}") },
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Icon(
                                                painter = painterResource(id = R.drawable.editar),
                                                contentDescription = stringResource(id = R.string.edit),
                                                modifier = Modifier.size(24.dp),
                                                tint = Color.Unspecified
                                            )
                                        }

                                        // Nombre canónico: 20sp Medium onSurface (accesibilidad)
                                        Text(
                                            text = list.name,
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier
                                                .weight(1f)
                                                .padding(horizontal = 8.dp)
                                        )

                                        // Borrar: IconButton 48dp con Icon 24dp
                                        IconButton(
                                            onClick = {
                                                // Se borra por id con deleteList, que lee el
                                                // conjunto completo. Antes se reescribía
                                                // `lists.value`, que viene filtrado sin las
                                                // listas importadas (ver línea 51): cada
                                                // borrado se llevaba por delante todas las
                                                // listas recibidas de otras personas.
                                                LocalStorage.deleteList(context, list.id)
                                                lists.value = lists.value.filterNot { it.id == list.id }
                                            },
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

            Spacer(modifier = Modifier.height(16.dp))
        }

        // Modal detalle lista
        selectedList.value?.let { list ->
            BaseModalContainer(
                onDismissRequest = { selectedList.value = null },
                title = list.name,
                content = {
                    Column(modifier = Modifier.padding(16.dp)) {
                        var total = 0.0
                        Text(stringResource(id = R.string.products))

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState())
                        ) {
                            list.items.entries.forEach { entry ->
                                val product = entry.key
                                val (quantity, price) = entry.value
                                val lineTotal = quantity * price
                                total += lineTotal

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
                                            text = product,
                                            fontSize = 16.sp,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = "${quantity}x",
                                            fontSize = 16.sp,
                                            modifier = Modifier.weight(0.5f)
                                        )
                                        Text(
                                            text = price.formatPrice(),
                                            fontSize = 16.sp,
                                            modifier = Modifier.weight(0.5f),
                                            textAlign = TextAlign.End
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Vía util/CurrencyFormat: Currency.getInstance lanza excepción
                        // con locales sin país.
                        val currencySymbol = com.esco60.goodlistplus.util.currencySymbol()
                        Text(
                            text = stringResource(id = R.string.total, total, currencySymbol),
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.End
                        )
                    }
                }
            )
        }
    }
}
