package com.esco60.goodlistplus.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import com.esco60.goodlistplus.LocalStorage
import com.esco60.goodlistplus.R
import com.esco60.goodlistplus.ShoppingList
import com.esco60.goodlistplus.components.TopBarActionButton
import com.esco60.goodlistplus.ui.theme.GLP_Gold
import com.esco60.goodlistplus.util.formatPrice
import java.util.Currency
import java.util.Locale

@Composable
fun DetallesListaScreen(navController: NavHostController, backStackEntry: NavBackStackEntry) {
    val context = LocalContext.current
    val listId = backStackEntry.arguments?.getInt("id")
    val shoppingList = remember { mutableStateOf<ShoppingList?>(null) }

    LaunchedEffect(listId) {
        listId?.let {
            val allLists = LocalStorage.loadLists(context)
            shoppingList.value = allLists.find { it.id == listId }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.fondo_principal),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        if (shoppingList.value == null) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.list_not_found),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.error
                )
            }
            return@Box
        }

        val list = shoppingList.value!!
        // Vía util/CurrencyFormat: Currency.getInstance lanza excepción con locales sin país.
        val currencySymbol = com.esco60.goodlistplus.util.currencySymbol()
        val total = list.items.entries.sumOf { it.value.first * it.value.second }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Barra superior canónica: solo back (es pantalla de consulta)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TopBarActionButton(
                    text = stringResource(R.string.back),
                    fontSize = 16.sp,
                    onClick = { navController.popBackStack() }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Bloque "detalle de lista": icono flotante lista + contenedor dorado
            // (misma identidad visual que ViewList/Modify — Detalles es hermana del flujo).
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.TopCenter
            ) {
                Image(
                    painter = painterResource(id = R.drawable.lista),
                    contentDescription = "Icono Lista",
                    modifier = Modifier
                        .size(128.dp)
                        .offset(y = (-52).dp)
                        .zIndex(2f)
                        .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 50.dp, bottom = 2.dp)
                        .border(2.dp, GLP_Gold, RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
                        .padding(12.dp)
                        .zIndex(1f)
                ) {
                    // Título de la lista
                    Text(
                        text = list.name,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp),
                        textAlign = TextAlign.Center
                    )

                    // Lista de productos en cards canónicas
                    LazyColumn(modifier = Modifier.weight(1f)) {
                        items(list.items.entries.toList()) { entry ->
                            val product = entry.key
                            val (quantity, price) = entry.value
                            val lineTotal = quantity * price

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
                                        text = product,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "$quantity × ${price.formatPrice()}",
                                        fontSize = 16.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "%.2f".format(lineTotal) + currencySymbol,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = GLP_Gold
                                )
                            }
                        }
                    }

                    // Total global
                    Text(
                        text = stringResource(R.string.total, total, currencySymbol),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp, end = 8.dp),
                        textAlign = TextAlign.End
                    )
                }
            }
        }
    }
}
