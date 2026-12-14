package com.uaeaa.rashedalemadsimplewallet.core.format

import com.uaeaa.rashedalemadsimplewallet.core.model.Money
import java.text.DecimalFormat
import java.text.NumberFormat
import java.util.Currency
import java.util.Locale

/**
 * Formats [Money] with the locale's grouping, decimals and symbol placement.
 *
 * Currency symbols for supported currencies are fixed, because the platform symbol depends
 * on both the locale and the runtime (JVM and Android ship different locale data), e.g.
 * SGD is shown as "SGD" or "$" instead of "S$".
 */
class MoneyFormatter(private val locale: Locale) {

    fun format(money: Money): String = currencyFormat(money.currency).format(money.amount)

    fun formatSigned(money: Money, isCredit: Boolean): String {
        val sign = if (isCredit) "+" else "-"
        return sign + format(money.copy(amount = money.amount.abs()))
    }

    private fun currencyFormat(currency: Currency): NumberFormat {
        val format = NumberFormat.getCurrencyInstance(locale) as DecimalFormat
        format.currency = currency
        format.decimalFormatSymbols = format.decimalFormatSymbols.apply {
            currencySymbol = symbolOf(currency)
        }
        return format
    }

    private fun symbolOf(currency: Currency): String =
        SYMBOLS[currency.currencyCode] ?: currency.getSymbol(locale)

    private companion object {
        val SYMBOLS = mapOf(
            "USD" to "$",
            "EUR" to "€",
            "SGD" to "S$",
        )
    }
}
