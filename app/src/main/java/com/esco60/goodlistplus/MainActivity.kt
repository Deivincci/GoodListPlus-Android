package com.esco60.goodlistplus

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.esco60.goodlistplus.screens.*
import com.esco60.goodlistplus.ui.theme.GoodListPlusTheme
import com.esco60.goodlistplus.util.ConsentManager
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.MobileAds

class MainActivity : ComponentActivity() {

    // Flag observable desde Compose: pasa a true cuando el consent UMP está
    // resuelto y el usuario permite anuncios (o no aplica GDPR en su región).
    // Mientras esté false, NO se crean AdViews ni se llama a MobileAds.initialize.
    private val canShowAds: MutableState<Boolean> = mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        // enableEdgeToEdge() sustituye a WindowCompat.setDecorFitsSystemWindows(window, false)
        // (deprecado desde AndroidX Core 1.10). Aplica los contrastes de status/navigation bar
        // automáticamente según el tema claro/oscuro.
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val sharedUri: Uri? = if (intent?.action == Intent.ACTION_VIEW) {
            intent.data
        } else {
            null
        }

        setContent {
            GoodListPlusTheme {
                ShopListApp(
                    sharedUri = sharedUri,
                    canShowAds = canShowAds.value
                )
            }
        }

        // GDPR + state privacy compliance (requisito AdMob desde 2024).
        // El flujo es async y no bloquea el arranque de la UI: la app se
        // renderiza sin banner, y cuando el consent se resuelve, canShowAds
        // se actualiza → recomposición → el banner aparece (si corresponde).
        ConsentManager.requestConsent(this) { canRequest ->
            if (canRequest) {
                MobileAds.initialize(this) {}
                canShowAds.value = true
            }
        }
    }
}


@Composable
fun ShopListApp(sharedUri: Uri? = null, canShowAds: Boolean = false) {
    val navController = rememberNavController()
    var currentUri by remember { mutableStateOf<Uri?>(sharedUri) }

    // --- AdMob: banner único para toda la sesión ----------------------------
    // El AdView se crea UNA vez cuando canShowAds pasa a true (consent aprobado).
    // Antes vivía dentro de MainScreen; al navegar fuera y volver, AndroidView.factory
    // se reinvocaba y creaba una nueva AdView (con su WebView + proceso renderer
    // de Chromium) sin destruir la anterior. Tras varios ciclos rápidos el sistema
    // mataba el renderer por OOM. Ahora una única instancia sobrevive a toda la
    // sesión y se destruye en onDispose al morir la Activity.
    // Solo se monta en pantalla cuando la ruta actual es "home".
    val context = LocalContext.current
    val adSize = remember {
        AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(
            context,
            (context.resources.displayMetrics.widthPixels /
                    context.resources.displayMetrics.density).toInt()
        )
    }

    // Creación perezosa del AdView: solo cuando el consent lo permita.
    var adView by remember { mutableStateOf<AdView?>(null) }
    LaunchedEffect(canShowAds) {
        if (canShowAds && adView == null) {
            adView = AdView(context).apply {
                setAdSize(adSize)
                // BuildConfig inyecta el ID correcto según buildType: test en debug,
                // real en release. Ver app/build.gradle.kts.
                adUnitId = BuildConfig.ADMOB_BANNER_ID
                loadAd(AdRequest.Builder().build())
            }
        }
    }
    DisposableEffect(Unit) {
        onDispose { adView?.destroy() }
    }

    Scaffold { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues)) {
            NavHost(
                navController = navController,
                startDestination = "home"
            ) {
                composable("home") { MainScreen(navController) }
                composable("ver") { ViewListScreen(navController) }
                composable("create") { CreateListScreen(navController) }
                composable("historial") { HistoryScreen(navController) }
                composable("modify/{listId}") { backStackEntry ->
                    val listId = backStackEntry.arguments?.getString("listId")
                    ModifyListScreen(navController = navController, listId = listId)
                }
                composable("comprar") { BuyScreen(navController) }

                composable("red") {
                    NetworkScreen(
                        navController = navController,
                        importUri = currentUri,
                        onImportCompleted = { currentUri = null }
                    )
                }

                composable(
                    "detalles_lista/{id}",
                    arguments = listOf(navArgument("id") { type = NavType.IntType })
                ) { backStackEntry ->
                    DetallesListaScreen(navController, backStackEntry)
                }
            }

            // Banner solo si: (1) hay AdView creado (consent OK) y (2) ruta == "home".
            val backStackEntry by navController.currentBackStackEntryAsState()
            val adViewInstance = adView
            if (adViewInstance != null && backStackEntry?.destination?.route == "home") {
                AndroidView(
                    factory = { adViewInstance },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(60.dp)
                )
            }
        }
    }

    // Si había URI, navegamos tras inicialización
    LaunchedEffect(currentUri) {
        if (currentUri != null) {
            navController.navigate("red")
        }
    }
}


@Preview(showBackground = true)
@Composable
fun DefaultPreview() {
    ShopListApp()
}
