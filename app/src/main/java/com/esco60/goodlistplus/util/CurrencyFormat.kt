package com.esco60.goodlistplus.util

import java.util.Currency
import java.util.Locale

/**
 * Formatea un precio con 2 decimales y añade el símbolo de la moneda del `Locale` actual.
 * Ejemplo: `1.5.formatPrice()` → `"1,50 €"` en es-ES.
 */
fun Double.formatPrice(): String {
    val locale = Locale.getDefault()
    val symbol = Currency.getInstance(locale).getSymbol(locale)
    val formatted = String.format(locale, "%.2f", this)
    return "$formatted $symbol"
}

/**
 * Formatea un Double con el número de decimales indicado, usando el Locale actual.
 * No añade símbolo de moneda — úsalo cuando el símbolo ya se aporta aparte.
 */
fun Double.formatToDecimals(decimals: Int): String {
    return "%.${decimals}f".format(this)
}
