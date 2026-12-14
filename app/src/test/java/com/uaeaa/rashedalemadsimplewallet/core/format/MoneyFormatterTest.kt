package com.uaeaa.rashedalemadsimplewallet.core.format

import com.uaeaa.rashedalemadsimplewallet.core.model.Money
import org.junit.Assert.assertEquals
import org.junit.Test
import java.math.BigDecimal
import java.util.Currency
import java.util.Locale

class MoneyFormatterTest {

    private val formatter = MoneyFormatter(Locale.US)

    @Test
    fun `formats USD with dollar sign`() {
        assertEquals("$12,450.00", formatter.format(money("12450", "USD")))
    }

    @Test
    fun `formats EUR with euro sign`() {
        assertEquals("€4,820.00", formatter.format(money("4820.00", "EUR")))
    }

    @Test
    fun `formats SGD with S dollar sign`() {
        assertEquals("S$8,250.00", formatter.format(money("8250.00", "SGD")))
    }

    @Test
    fun `formatSigned prefixes credits with plus and debits with minus`() {
        assertEquals("+$500.00", formatter.formatSigned(money("500.00", "USD"), isCredit = true))
        assertEquals("-$120.00", formatter.formatSigned(money("120.00", "USD"), isCredit = false))
    }

    private fun money(amount: String, currencyCode: String) =
        Money(BigDecimal(amount), Currency.getInstance(currencyCode))
}
