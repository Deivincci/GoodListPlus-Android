package com.esco60.goodlistplus.util

import com.esco60.goodlistplus.ShoppingList

/**
 * Validación del nombre de una lista de la compra.
 *
 * Reglas:
 *  - El nombre no puede ser vacío ni solo espacios en blanco.
 *  - No puede coincidir (case-insensitive + trim) con el nombre de otra
 *    lista ya existente. Al renombrar desde ModifyListScreen, la lista
 *    actual se EXCLUYE de la comprobación de duplicados (no se considera
 *    duplicada de sí misma).
 *
 * TODO Fase 3: cuando el id migre a UUID (String), cambiar `currentListId`
 * a `String?` — la lógica del helper no cambia.
 */
object ListNameValidator {

    enum class ValidationResult {
        VALID,
        EMPTY,
        DUPLICATE
    }

    fun validate(
        name: String,
        existingLists: List<ShoppingList>,
        currentListId: Int? = null
    ): ValidationResult {
        val trimmed = name.trim()

        if (trimmed.isEmpty()) return ValidationResult.EMPTY

        val normalizedName = trimmed.lowercase()
        val isDuplicate = existingLists.any { list ->
            list.id != currentListId &&
                    list.name.trim().lowercase() == normalizedName
        }

        return if (isDuplicate) ValidationResult.DUPLICATE else ValidationResult.VALID
    }
}
