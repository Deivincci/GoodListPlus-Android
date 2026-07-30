package com.esco60.goodlistplus

data class ShoppingList(
    val id: Int,
    val name: String,
    val items: MutableMap<String, Pair<Int, Double>> = mutableMapOf(),
    val source: String? = null, // Para saber de dónde proviene la lista (e.g., importada de WhatsApp, manual, etc.)
    val timestamp: Long = System.currentTimeMillis() // Establecer timestamp (fecha y hora) al momento de la creación o modificación
)


data class HistoryEntry(
    val list: ShoppingList,
    val date: Long // Cambiado a Long para almacenar el timestamp
)

/**
 * Comprueba que una lista deserializada por Gson es utilizable.
 *
 * Gson construye por reflexión y se salta tanto los valores por defecto de Kotlin como
 * las comprobaciones de nulabilidad: un JSON válido al que le falte `name` produce un
 * ShoppingList con `null` en una propiedad declarada como no nula. Eso no falla al
 * deserializar, sino más tarde y en otro sitio (al pintar el nombre en pantalla).
 *
 * Devuelve la lista saneada, o null si no hay nada aprovechable.
 */
@Suppress("SENSELESS_COMPARISON")
fun ShoppingList.sanitizedOrNull(): ShoppingList? {
    return try {
        if (name == null) return null
        val safeItems: MutableMap<String, Pair<Int, Double>> = if (items == null) {
            mutableMapOf()
        } else {
            items.entries.mapNotNull { entry ->
                runCatching {
                    val quantity = entry.value.first
                    val price = entry.value.second
                    if (entry.key == null) null else entry.key to (quantity to price)
                }.getOrNull()
            }.toMap().toMutableMap()
        }
        copy(items = safeItems)
    } catch (e: Exception) {
        null
    }
}
