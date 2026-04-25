# ============================================================================
# GoodListPlus — Reglas ProGuard / R8
# ============================================================================

# Conservar líneas en stack traces para poder desofuscar crashes con mapping.txt.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# ============================================================================
# Gson — modelos serializables
# ============================================================================
# R8 renombra campos por defecto. Gson serializa/deserializa por nombre de campo,
# así que si renombra el campo "items" a "a" el JSON que guardamos en v1
# deja de poder leerse tras actualizar. Esto rompería los datos de los usuarios
# que actualicen desde Play. Mantener intactos los modelos de datos.
-keep class com.esco60.goodlistplus.ShoppingList { *; }
-keep class com.esco60.goodlistplus.HistoryEntry { *; }

# Atributos que Gson necesita para tipos genéricos (List<ShoppingList>, etc.).
-keepattributes Signature
-keepattributes *Annotation*
-keepattributes EnclosingMethod
-keepattributes InnerClasses

# Gson usa TypeToken con anonymous inner classes; conservarlos.
-keep class com.google.gson.reflect.TypeToken { *; }
-keep class * extends com.google.gson.reflect.TypeToken

# Evitar que R8 elimine constructores sin argumentos que Gson usa por reflexión.
-keepclassmembers,allowobfuscation class * {
    @com.google.gson.annotations.SerializedName <fields>;
}

# ============================================================================
# Google Mobile Ads (AdMob) / Jetpack Compose / Kotlin
# ============================================================================
# Los AARs (play-services-ads, androidx.*) ya traen sus propias reglas de
# consumidor vía consumerProguardFiles — no añadimos nada nosotros.
# Si R8 avisa de warnings concretos al compilar release, los tratamos
# entonces de forma específica (no con -keep amplios que desactiven
# optimización).
