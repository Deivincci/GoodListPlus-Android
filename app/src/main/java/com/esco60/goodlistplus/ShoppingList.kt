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
