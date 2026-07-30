package com.esco60.goodlistplus.util

import java.util.Currency
import java.util.Locale

/**
 * Símbolo de moneda del dispositivo, o cadena vacía si no se puede determinar.
 *
 * `Currency.getInstance(Locale)` lanza IllegalArgumentException cuando el locale no
 * lleva país asociado (idioma "es" a secas, euskera, catalán en algunos dispositivos…).
 * Sin esta protección, abrir cualquier pantalla con precios cerraba la app en esos
 * casos.
 */
fun currencySymbol(): String = runCatching {
    val locale = Locale.getDefault()
    Currency.getInstance(locale).getSymbol(locale)
}.getOrDefault("")

/**
 * Formatea un precio con 2 decimales y añade el símbolo de la moneda del `Locale` actual.
 * Ejemplo: `1.5.formatPrice()` → `"1,50 €"` en es-ES.
 */
fun Double.formatPrice(): String {
    val formatted = String.format(Locale.getDefault(), "%.2f", this)
    return "$formatted ${currencySymbol()}".trimEnd()
}

/**
 * Formatea un Double con el número de decimales indicado, usando el Locale actual.
 * No añade símbolo de moneda — úsalo cuando el símbolo ya se aporta aparte.
 */
fun Double.formatToDecimals(decimals: Int): String {
    return "%.${decimals}f".format(this)
}
