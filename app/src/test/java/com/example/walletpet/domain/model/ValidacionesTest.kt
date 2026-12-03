package com.example.walletpet.domain.model

import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidacionesTest {

    @Test
    fun `validarMonto acepta enteros decimales con punto o coma y espacios`() {
        assertEquals(Validacion.Ok(150.0), validarMonto("150"))
        assertEquals(Validacion.Ok(150.5), validarMonto("150.5"))
        assertEquals(Validacion.Ok(150.5), validarMonto("150,5"))
        assertEquals(Validacion.Ok(250.0), validarMonto("  250  "))
        assertEquals(Validacion.Ok(1_000_000.0), validarMonto("1000000"))
    }

    @Test
    fun `validarMonto rechaza vacio texto no numerico cero negativos y montos mayores al limite`() {
        val invalidos = listOf("", "   ", "abc", "NaN", "0", "-10", "1000001")
        for (entrada in invalidos) {
            val resultado = validarMonto(entrada)
            assertTrue(
                "Se esperaba Validacion.Error para '$entrada', pero fue $resultado",
                resultado is Validacion.Error
            )
        }
    }

    @Test
    fun `pesos formatea con simbolo de pesos sin decimales`() {
        conLocaleUS {
            assertEquals("$0", 0.0.pesos())
            assertEquals("$150", 150.0.pesos())
            assertEquals("$1,250", 1250.4.pesos())
            assertEquals("$1,251", 1250.6.pesos())
        }
    }

    @Test
    fun `pesosConCentavos formatea con simbolo de pesos y dos decimales`() {
        conLocaleUS {
            assertEquals("$0.00", 0.0.pesosConCentavos())
            assertEquals("$150.50", 150.5.pesosConCentavos())
            assertEquals("$1,250.75", 1250.75.pesosConCentavos())
        }
    }

    private fun conLocaleUS(bloque: () -> Unit) {
        val anterior = Locale.getDefault()
        try {
            Locale.setDefault(Locale.US)
            bloque()
        } finally {
            Locale.setDefault(anterior)
        }
    }
}
