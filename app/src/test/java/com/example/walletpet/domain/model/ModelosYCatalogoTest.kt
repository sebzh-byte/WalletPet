package com.example.walletpet.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ModelosYCatalogoTest {

    @Test
    fun `meta calcula progreso correctamente en cero parcial completada excedida y objetivo no positivo`() {
        val sinAhorro = Meta(id = 1, nombre = "A", objetivo = 1000.0, ahorrado = 0.0, ultimoAhorroMillis = null)
        val parcial = Meta(id = 2, nombre = "B", objetivo = 1000.0, ahorrado = 250.0, ultimoAhorroMillis = null)
        val exacta = Meta(id = 3, nombre = "C", objetivo = 1000.0, ahorrado = 1000.0, ultimoAhorroMillis = null)
        val excedida = Meta(id = 4, nombre = "D", objetivo = 1000.0, ahorrado = 1500.0, ultimoAhorroMillis = null)
        val objetivoCero = Meta(id = 5, nombre = "E", objetivo = 0.0, ahorrado = 50.0, ultimoAhorroMillis = null)
        val objetivoNegativo = Meta(id = 6, nombre = "F", objetivo = -100.0, ahorrado = 50.0, ultimoAhorroMillis = null)

        assertEquals(0f, sinAhorro.progreso, 0.0001f)
        assertEquals(0.25f, parcial.progreso, 0.0001f)
        assertEquals(1f, exacta.progreso, 0.0001f)
        assertEquals(1f, excedida.progreso, 0.0001f)
        assertEquals(0f, objetivoCero.progreso, 0.0001f)
        assertEquals(0f, objetivoNegativo.progreso, 0.0001f)
    }

    @Test
    fun `meta calcula faltante sin negativos y estado completada`() {
        val pendiente = Meta(id = 1, nombre = "Laptop", objetivo = 1000.0, ahorrado = 400.0, ultimoAhorroMillis = null)
        val exacta = Meta(id = 2, nombre = "Viaje", objetivo = 1000.0, ahorrado = 1000.0, ultimoAhorroMillis = null)
        val excedida = Meta(id = 3, nombre = "Fondo", objetivo = 1000.0, ahorrado = 1250.0, ultimoAhorroMillis = null)

        assertEquals(600.0, pendiente.faltante, 0.0001)
        assertFalse(pendiente.completada)

        assertEquals(0.0, exacta.faltante, 0.0001)
        assertTrue(exacta.completada)

        assertEquals(0.0, excedida.faltante, 0.0001)
        assertTrue(excedida.completada)
    }

    @Test
    fun `catalogo de productos es consistente sin duplicados y con croquetas como unico consumible`() {
        val productos = Catalogo.productos
        assertTrue("El catálogo de productos no debe estar vacío", productos.isNotEmpty())

        val nombres = productos.map { it.nombre }
        assertEquals("No debe haber productos con nombres duplicados", nombres.size, nombres.toSet().size)

        assertTrue("Todos los productos deben tener precio > 0", productos.all { it.precio > 0 })
        assertTrue("Todos los productos deben tener nivelRequerido >= 1", productos.all { it.nivelRequerido >= 1 })

        val croquetas = productos.find { it.nombre == Catalogo.CROQUETAS }
        assertNotNull("Debe existir Catalogo.CROQUETAS en productos", croquetas)
        assertTrue("Croquetas debe ser consumible = true", croquetas!!.consumible)

        val otrosProductos = productos.filter { it.nombre != Catalogo.CROQUETAS }
        assertTrue("Los demás productos deben ser consumible = false", otrosProductos.all { !it.consumible })
    }

    @Test
    fun `catalogo de categoriasGasto contiene OTROS`() {
        assertTrue(Catalogo.categoriasGasto.contains(Catalogo.OTROS))
    }
}
