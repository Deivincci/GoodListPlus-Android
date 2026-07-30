package com.esco60.goodlistplus.screens

import android.content.Intent
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.navigation.NavHostController
import com.esco60.goodlistplus.LocalStorage
import com.esco60.goodlistplus.R
import com.esco60.goodlistplus.ShoppingList
import com.esco60.goodlistplus.sanitizedOrNull
import com.esco60.goodlistplus.components.ShareListModal
import com.esco60.goodlistplus.components.TopBarActionButton
import com.google.gson.Gson
import java.io.File
import java.io.InputStreamReader
import androidx.core.content.FileProvider

@Composable
fun NetworkScreen(
    navController: NavHostController,
    importUri: Uri?,
    onImportCompleted: () -> Unit
) {
    val context = LocalContext.current
    val lists = remember { mutableStateOf<List<ShoppingList>>(emptyList()) }
    val importedLists = remember { mutableStateOf<List<ShoppingList>>(emptyList()) }
    val showShareModal = remember { mutableStateOf(false) }
    val selectedList = remember { mutableStateOf<ShoppingList?>(null) }

    fun refreshLists() {
        val allLists = LocalStorage.loadLists(context).distinctBy { it.id }
        lists.value = allLists

        val importedIds = LocalStorage.getImportedListIds(context)
        importedLists.value = allLists.filter { importedIds.contains(it.id) }.distinctBy { it.id }
    }

    LaunchedEffect(Unit) { refreshLists() }

    LaunchedEffect(importUri) {
        importUri?.let { uri ->
            try {
                context.contentResolver.openInputStream(uri)?.use { inputStream ->
                    val reader = InputStreamReader(inputStream)
                    // sanitizedOrNull filtra el caso en que el JSON es válido pero le
                    // faltan campos: Gson deja null dentro de propiedades no nulas y el
                    // fallo aparecía después, al pintar la lista en pantalla.
                    val list = Gson().fromJson(reader, ShoppingList::class.java)
                        ?.sanitizedOrNull()
                    if (list == null) {
                        Toast.makeText(
                            context,
                            context.getString(R.string.share_error),
                            Toast.LENGTH_SHORT
                        ).show()
                    } else {
                        val listWithId = list.copy(id = LocalStorage.generateNewId(context))
                        LocalStorage.saveList(context, listWithId)
                        LocalStorage.addImportedListId(context, listWithId.id)
                        refreshLists()
                    }
                }
            } catch (e: Exception) {
                Log.e("NetworkScreen", "Error importando lista", e)
            } finally {
                onImportCompleted()
            }
        }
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
            // Barra superior canónica: back + acción Compartir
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

                TopBarActionButton(
                    text = stringResource(R.string.share),
                    fontSize = 16.sp,
                    onClick = { showShareModal.value = true }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Cuerpo con icono flotante 'red' + contenedor púrpura (color de marca del flujo)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.TopCenter
            ) {
                // Icono flotante 'red' con offset canónico -52dp, 128dp
                Image(
                    painter = painterResource(id = R.drawable.red),
                    contentDescription = "Icono Red",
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
                        // Púrpura de marca de "Red" — color hardcoded fijo (identidad
                        // visual del flujo de red, no varía con el tema).
                        .border(2.dp, Color(0xFF800080), RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
                        .padding(12.dp)
                        .zIndex(1f)
                ) {
                    if (importedLists.value.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(R.string.no_lists_created_yet),
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        LazyColumn(modifier = Modifier.fillMaxSize()) {
                            items(importedLists.value) { list ->
                                // Card canónica para lista importada
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp)
                                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
                                        .border(2.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                                        .clickable {
                                            navController.navigate("detalles_lista/${list.id}")
                                        }
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = list.name,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )

                                    IconButton(
                                        onClick = {
                                            LocalStorage.deleteList(context, list.id)
                                            refreshLists()
                                        },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.borrar),
                                            contentDescription = stringResource(R.string.delete_list),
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

            Spacer(modifier = Modifier.height(8.dp))
        }

        if (showShareModal.value) {
            ShareListModal(
                lists = lists.value,
                onDismiss = { showShareModal.value = false },
                onShare = { selected ->
                    selected?.let {
                        // Try/catch envolvente: el flujo tiene tres puntos de fallo
                        // realistas (escritura del archivo, FileProvider sin path
                        // configurado, no hay app que acepte el Intent). Antes una
                        // excepción aquí crasheaba la app entera; ahora se loguea y
                        // se muestra un Toast amigable.
                        try {
                            val json = Gson().toJson(it)
                            // Sanitiza el nombre para evitar caracteres inválidos en nombre
                            // de archivo (p.ej. '/') y usa cacheDir, que Android limpia
                            // automáticamente cuando queda poco espacio. Antes se usaba
                            // filesDir con el nombre sin sanitizar — acumulaba archivos
                            // indefinidamente y podía fallar si el nombre llevaba '/'.
                            // IMPORTANTE: cacheDir requiere <cache-path> en res/xml/file_paths.xml.
                            val sanitized = it.name.replace("[^A-Za-z0-9_]".toRegex(), "_")
                            val jsonFile = File(context.cacheDir, "$sanitized.json")
                            jsonFile.writeText(json)

                            val fileUri = FileProvider.getUriForFile(
                                context,
                                "${context.packageName}.provider",
                                jsonFile
                            )
                            val sendIntent = Intent().apply {
                                action = Intent.ACTION_SEND
                                putExtra(Intent.EXTRA_STREAM, fileUri)
                                type = "application/json"
                                // FLAG_GRANT_READ_URI_PERMISSION es crítico: sin este flag
                                // la app receptora (WhatsApp, Telegram…) no puede leer la
                                // URI del FileProvider aunque esté declarada.
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            context.startActivity(
                                Intent.createChooser(
                                    sendIntent,
                                    context.getString(R.string.share_list_title)
                                )
                            )
                        } catch (e: Exception) {
                            Log.e("NetworkScreen", "Error al compartir lista '${it.name}'", e)
                            Toast.makeText(
                                context,
                                context.getString(R.string.share_error),
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                    showShareModal.value = false
                },
                selectedList = selectedList.value,
                onSelectList = { selectedList.value = it }
            )
        }
    }
}
