package com.esco60.goodlistplus

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import androidx.core.content.edit


object LocalStorage {

    private const val TAG = "LocalStorage"
    private const val PREFS_NAME = "shoplist_prefs"
    private const val KEY_LISTS = "shopping_lists"
    private const val KEY_HISTORY = "shopping_history"

    // Función de utilidad para obtener SharedPreferences
    private fun getSharedPreferences(context: Context): SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    // Guardar listas en SharedPreferences
    fun saveLists(context: Context, lists: List<ShoppingList>) {
        val prefs = getSharedPreferences(context)
        val json = Gson().toJson(lists)
        prefs.edit {
            putString(KEY_LISTS, json)
        }
    }

    // Cargar listas desde SharedPreferences
    fun loadLists(context: Context): List<ShoppingList> {
        val prefs = getSharedPreferences(context)
        val json = prefs.getString(KEY_LISTS, null) ?: return emptyList()
        return try {
            val type = object : TypeToken<List<ShoppingList>>() {}.type
            Gson().fromJson<List<ShoppingList>>(json, type)
                .filterNotNull() // Gson puede meter nulls aunque la firma Kotlin sea no-null (datos legacy v1.x)
                .distinctBy { it.id } // asegura que no haya duplicados por ID
        } catch (e: Exception) {
            Log.e(TAG, "Error al cargar listas", e)
            emptyList()
        }
    }


    // Guardar historial en SharedPreferences
    fun saveHistory(context: Context, history: List<HistoryEntry>) {
        val prefs = getSharedPreferences(context)
        val json = Gson().toJson(history)
        prefs.edit {
            putString(KEY_HISTORY, json)
        }
    }

    // Cargar historial desde SharedPreferences
    fun loadHistory(context: Context): List<HistoryEntry> {
        val prefs = getSharedPreferences(context)
        val json = prefs.getString(KEY_HISTORY, null) ?: return emptyList()
        return try {
            val type = object : TypeToken<List<HistoryEntry>>() {}.type
            Gson().fromJson<List<HistoryEntry?>>(json, type)
                .filterNotNull()
                .filter { (it.list as Any?) != null } // Gson puede dejar list=null por reflection saltándose el contrato Kotlin (datos legacy v1.x)
        } catch (e: Exception) {
            Log.e(TAG, "Error al cargar historial", e)
            emptyList()
        }
    }

    /**
     * Genera un id nuevo único basado en timestamp en ms truncado a Int.
     *
     * Por qué así y no `maxOf { it.id } + 1`: si el usuario borra la lista #5 y crea otra
     * nueva, el enfoque de max reasigna el id 5 y choca con la referencia del historial
     * (HistoryEntry.list.id == 5 sigue apuntando a la lista "antigua" ya borrada).
     * Con timestamp avanzando monotónicamente, un id nunca se reutiliza.
     *
     * El truncamiento se hace con `and 0x7FFF_FFFF`, NO con `.toInt()`.
     *
     * Motivo: `.toInt()` conserva los 32 bits bajos INCLUIDO el bit de signo, así que
     * durante ~24,86 días de cada 49,71 el resultado es negativo (p.ej. -1.283.271.036
     * el 30/07/2026). Con un valor negativo, el bucle de guarda de abajo tenía que
     * contar de uno en uno hasta 1 — más de mil millones de iteraciones en el hilo
     * principal, lo que congelaba la app y provocaba un ANR al crear o importar una
     * lista. Enmascarar el bit 31 deja el valor siempre en [0, 2^31-1].
     *
     * El bucle se mantiene solo para su propósito original: resolver una colisión
     * puntual con un id ya existente, que ahora sí son unas pocas iteraciones.
     *
     * TODO Fase 3: migrar id a String (UUID) para eliminar este riesgo por diseño.
     */
    fun generateNewId(context: Context): Int {
        val existingIds = loadLists(context).map { it.id }.toSet() +
                loadHistory(context).map { it.list.id }.toSet()
        var candidate = (System.currentTimeMillis() and 0x7FFF_FFFFL).toInt()
        if (candidate <= 0) candidate = 1
        while (existingIds.contains(candidate)) {
            candidate++
            if (candidate <= 0) candidate = 1 // desbordamiento: vuelve a empezar
        }
        return candidate
    }

    /**
     * Crea y persiste una lista nueva a partir de sus campos. El id y el timestamp los
     * gestiona LocalStorage — el caller no tiene por qué conocerlos.
     * Devuelve la lista ya creada (con id asignado) por si el caller la necesita.
     */
    fun addNewList(
        context: Context,
        name: String,
        items: Map<String, Pair<Int, Double>>,
        source: String? = null
    ): ShoppingList {
        val newList = ShoppingList(
            id = generateNewId(context),
            name = name,
            items = items.toMutableMap(),
            source = source,
            timestamp = System.currentTimeMillis()
        )
        val lists = loadLists(context).toMutableList()
        lists.add(newList)
        saveLists(context, lists)
        return newList
    }


    fun removeHistoryEntry(context: Context, entry: HistoryEntry) {
        val currentHistory = loadHistory(context).toMutableList()
        currentHistory.removeAll { it.date == entry.date && it.list.id == entry.list.id }
        // Comparo por fecha y id para identificar la entrada (ajusta si tienes mejor criterio)
        saveHistory(context, currentHistory)
    }



    // Guardar una lista específica
    fun saveList(context: Context, shoppingList: ShoppingList) {
        val lists = loadLists(context).toMutableList()

        // Si la lista existe, la reemplazamos, si no la agregamos
        val existingListIndex = lists.indexOfFirst { it.id == shoppingList.id }
        if (existingListIndex != -1) {
            lists[existingListIndex] = shoppingList
        } else {
            lists.add(shoppingList)
        }

        saveLists(context, lists)
    }

    // Agrega funciones nuevas en LocalStorage.kt

    fun addImportedListId(context: Context, id: Int) {
        val sharedPref = context.getSharedPreferences("shoplist", Context.MODE_PRIVATE)
        val ids = sharedPref.getStringSet("imported_list_ids", mutableSetOf())?.toMutableSet() ?: mutableSetOf()
        if (!ids.contains(id.toString())) {
            ids.add(id.toString())
            sharedPref.edit { putStringSet("imported_list_ids", ids) }
        }
    }


    fun getImportedListIds(context: Context): Set<Int> {
        val sharedPref = context.getSharedPreferences("shoplist", Context.MODE_PRIVATE)
        return sharedPref.getStringSet("imported_list_ids", emptySet())!!.mapNotNull { it.toIntOrNull() }.toSet()
    }

    fun deleteList(context: Context, id: Int) {
        val lists = loadLists(context).toMutableList()
        lists.removeAll { it.id == id }
        saveLists(context, lists)
    }


}
