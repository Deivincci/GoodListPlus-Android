plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

// ---------------------------------------------------------------------------
// Signing config — lee credenciales de:
//   1) Variables de entorno (MY_KEYSTORE_PATH, MY_KEYSTORE_PASSWORD, MY_KEY_ALIAS, MY_KEY_PASSWORD)
//   2) gradle.properties global del usuario: ~/.gradle/gradle.properties
//      (Windows: %USERPROFILE%\.gradle\gradle.properties)
// Si faltan credenciales, la build NO crashea: el release queda sin firmar
// y se emite un warning. Útil para CI o máquinas recién clonadas.
// Ver gradle.properties.template para las claves esperadas.
// ---------------------------------------------------------------------------
val keystorePath: String? = System.getenv("MY_KEYSTORE_PATH")
    ?: findProperty("MY_KEYSTORE_PATH") as String?
val keystorePassword: String? = System.getenv("MY_KEYSTORE_PASSWORD")
    ?: findProperty("MY_KEYSTORE_PASSWORD") as String?
val keyAliasProp: String? = System.getenv("MY_KEY_ALIAS")
    ?: findProperty("MY_KEY_ALIAS") as String?
val keyPasswordProp: String? = System.getenv("MY_KEY_PASSWORD")
    ?: findProperty("MY_KEY_PASSWORD") as String?

val hasReleaseSigning: Boolean = !keystorePath.isNullOrBlank() &&
        !keystorePassword.isNullOrBlank() &&
        !keyAliasProp.isNullOrBlank() &&
        !keyPasswordProp.isNullOrBlank() &&
        file(keystorePath!!).exists()

android {
    namespace = "com.esco60.goodlistplus"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.esco60.goodlistplus"
        minSdk = 26
        // Android 16. Google Play exige API 36 para publicar actualizaciones
        // a partir del 31-08-2026 (prórroga solicitable hasta el 01-11-2026).
        targetSdk = 36
        // versionCode 9  = v2.0.0 (publicado en Play Store).
        // versionCode 10 = v2.0.1 (publicado en Play Store).
        // versionCode 11 = v2.0.2 — subida a targetSdk 36.
        // Play Console requiere que cada upload tenga un versionCode
        // estrictamente mayor al anterior.
        // Si la próxima iteración añade features significativas (no solo bug
        // fixes), cambiar versionName a "2.1.0" antes de publicar.
        versionCode = 11
        versionName = "2.0.2"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        if (hasReleaseSigning) {
            create("release") {
                storeFile = file(keystorePath!!)
                storePassword = keystorePassword
                keyAlias = keyAliasProp
                keyPassword = keyPasswordProp
            }
        }
    }

    buildTypes {
        // IDs de AdMob separados por buildType:
        //   - debug  → IDs de PRUEBA (sample) de Google. Seguros para desarrollo.
        //     Pulsarlos accidentalmente durante testing NO banea la cuenta AdMob.
        //   - release → IDs REALES de la cuenta de producción.
        // APPLICATION_ID se inyecta al manifest vía manifestPlaceholders["admobAppId"].
        // BANNER_ID se accede en código vía BuildConfig.ADMOB_BANNER_ID.
        getByName("debug") {
            isDebuggable = true
            buildConfigField(
                "String",
                "ADMOB_BANNER_ID",
                "\"ca-app-pub-3940256099942544/6300978111\""
            )
            manifestPlaceholders["admobAppId"] =
                "ca-app-pub-3940256099942544~3347511713"
        }
        getByName("release") {
            if (hasReleaseSigning) {
                signingConfig = signingConfigs.getByName("release")
            } else {
                logger.warn(
                    "[GoodListPlus] Credenciales de firma no encontradas. " +
                    "El release se compilará SIN firmar. " +
                    "Configura MY_KEYSTORE_PATH, MY_KEYSTORE_PASSWORD, MY_KEY_ALIAS y MY_KEY_PASSWORD " +
                    "en ~/.gradle/gradle.properties (ver gradle.properties.template)."
                )
            }
            isDebuggable = false
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            buildConfigField(
                "String",
                "ADMOB_BANNER_ID",
                "\"ca-app-pub-1038156626079572/4589202413\""
            )
            manifestPlaceholders["admobAppId"] =
                "ca-app-pub-1038156626079572~6358705382"

            // Símbolos de depuración para librerías nativas (.so de AdMob,
            // Play Services, UMP…). Sin esto, los crash reports en Play
            // Console muestran sólo direcciones de memoria; con FULL, Play
            // los simboliza y aparecen los nombres de funciones nativas.
            // No afecta al tamaño que descarga el usuario (los símbolos van
            // en el AAB pero Play los separa).
            ndk {
                debugSymbolLevel = "FULL"
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    kotlinOptions {
        jvmTarget = "11"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    composeOptions {
        kotlinCompilerExtensionVersion = libs.versions.composeCompiler.get()
    }
}

dependencies {
    // Compose BOM - debe ir primero para controlar versiones
    implementation(platform(libs.androidx.compose.bom))

    // AndroidX y Core
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)

    // Compose UI
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)

    // Material 3
    implementation(libs.androidx.material3)

    // Navegación Compose
    implementation(libs.androidx.navigation.compose)

    // Foundation
    implementation(libs.androidx.foundation)

    // Google Mobile Ads + User Messaging Platform (consent GDPR / state privacy).
    // UMP se añadió en v2.0 para cumplir con la política de AdMob post-2024.
    implementation(libs.google.ads)
    implementation(libs.user.messaging.platform)

    // Gson
    implementation(libs.gson)

    // Testing
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)

    // Debug
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}
