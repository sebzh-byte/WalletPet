package com.example.walletpet.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class ReglasMascotaTest {

    private val msHora = 3_600_000L
    private val msDia = 24L * msHora
    private val baseMillis = 1_700_000_000_000L

    private fun mascotaConComida(comida: Float, actualizadaMillis: Long = baseMillis) = Mascota(
        monedas = 0,
        nivel = 1,
        xp = 0f,
        comida = comida,
        comidaActualizadaMillis = actualizadaMillis,
        croquetas = 0,
        comprados = emptySet()
    )

    @Test
    fun `velocidad esta en modo produccion 1_0`() {
        assertEquals(1.0, ReglasMascota.VELOCIDAD, 0.0)
    }

    @Test
    fun `comidaActual decae proporcionalmente en 48 horas`() {
        val mascota = mascotaConComida(comida = 1f)

        assertEquals(0.75f, ReglasMascota.comidaActual(mascota, baseMillis + 12 * msHora), 0.0001f)
        assertEquals(0.5f, ReglasMascota.comidaActual(mascota, baseMillis + 24 * msHora), 0.0001f)
        assertEquals(0.25f, ReglasMascota.comidaActual(mascota, baseMillis + 36 * msHora), 0.0001f)
    }

    @Test
    fun `comidaActual respeta limites inferior 0f y superior 1f`() {
        val llena = mascotaConComida(comida = 1f)
        assertEquals(0f, ReglasMascota.comidaActual(llena, baseMillis + 48 * msHora), 0.0001f)
        assertEquals(0f, ReglasMascota.comidaActual(llena, baseMillis + 72 * msHora), 0.0001f)

        val excedida = mascotaConComida(comida = 1.5f)
        assertEquals(1f, ReglasMascota.comidaActual(excedida, baseMillis), 0.0001f)
    }

    @Test
    fun `comidaActual no aumenta ni falla si ahora es menor que comidaActualizadaMillis`() {
        val mascota = mascotaConComida(comida = 0.6f, actualizadaMillis = baseMillis)
        assertEquals(0.6f, ReglasMascota.comidaActual(mascota, baseMillis - 5 * msHora), 0.0001f)
    }

    @Test
    fun `cumplimientoMetas devuelve 0_2f con lista vacia`() {
        assertEquals(0.2f, ReglasMascota.cumplimientoMetas(emptyList(), baseMillis), 0.0001f)
    }

    @Test
    fun `cumplimientoMetas devuelve 1f cuando todas las metas estan completadas`() {
        val metas = listOf(
            Meta(id = 1, nombre = "A", objetivo = 100.0, ahorrado = 100.0, ultimoAhorroMillis = null),
            Meta(id = 2, nombre = "B", objetivo = 200.0, ahorrado = 250.0, ultimoAhorroMillis = baseMillis - 30 * msDia)
        )
        assertEquals(1f, ReglasMascota.cumplimientoMetas(metas, baseMillis), 0.0001f)
    }

    @Test
    fun `cumplimientoMetas devuelve 1f con ahorro dentro de un dia`() {
        val metaHoy = Meta(id = 1, nombre = "Laptop", objetivo = 1000.0, ahorrado = 100.0, ultimoAhorroMillis = baseMillis)
        assertEquals(1f, ReglasMascota.cumplimientoMetas(listOf(metaHoy), baseMillis + 12 * msHora), 0.0001f)
        assertEquals(1f, ReglasMascota.cumplimientoMetas(listOf(metaHoy), baseMillis + msDia), 0.0001f)
    }

    @Test
    fun `cumplimientoMetas decae linealmente entre 1 y 7 dias y llega a 0f desde 7 dias`() {
        val meta = Meta(id = 1, nombre = "Viaje", objetivo = 1000.0, ahorrado = 100.0, ultimoAhorroMillis = baseMillis)

        // 4 días transcurridos: punto medio entre 1 y 7 días -> 0.5f
        assertEquals(0.5f, ReglasMascota.cumplimientoMetas(listOf(meta), baseMillis + 4 * msDia), 0.0001f)
        // 2.5 días transcurridos: 1 - (1.5 / 6) = 0.75f
        assertEquals(0.75f, ReglasMascota.cumplimientoMetas(listOf(meta), baseMillis + 60 * msHora), 0.0001f)
        // 7 días y más -> 0f
        assertEquals(0f, ReglasMascota.cumplimientoMetas(listOf(meta), baseMillis + 7 * msDia), 0.0001f)
        assertEquals(0f, ReglasMascota.cumplimientoMetas(listOf(meta), baseMillis + 14 * msDia), 0.0001f)
    }

    @Test
    fun `animo calcula combinacion ponderada acotada entre 0f y 1f`() {
        assertEquals(0.5f, ReglasMascota.animo(comida = 0.5f, cumplimiento = 0.5f), 0.0001f)
        assertEquals(0.7f, ReglasMascota.animo(comida = 0.7f, cumplimiento = 0.7f), 0.0001f)
        assertEquals(0.6f, ReglasMascota.animo(comida = 0f, cumplimiento = 1f), 0.0001f)
        assertEquals(0.4f, ReglasMascota.animo(comida = 1f, cumplimiento = 0f), 0.0001f)
        assertEquals(0f, ReglasMascota.animo(comida = -1f, cumplimiento = -1f), 0.0001f)
        assertEquals(1f, ReglasMascota.animo(comida = 2f, cumplimiento = 2f), 0.0001f)
    }

    @Test
    fun `humor respeta las 4 ramas de prioridad de PetMood`() {
        // 1. HAMBRE tiene máxima prioridad cuando comida < 0.25f (incluso si cumplimiento < 0.3f o == 1f)
        assertEquals(PetMood.HAMBRE, ReglasMascota.humor(comida = 0.24f, cumplimiento = 1f))
        assertEquals(PetMood.HAMBRE, ReglasMascota.humor(comida = 0.1f, cumplimiento = 0.1f))

        // 2. TRISTE cuando comida >= 0.25f y cumplimiento < 0.3f
        assertEquals(PetMood.TRISTE, ReglasMascota.humor(comida = 0.25f, cumplimiento = 0.29f))
        assertEquals(PetMood.TRISTE, ReglasMascota.humor(comida = 1f, cumplimiento = 0f))

        // 3. FELIZ cuando comida >= 0.25f, cumplimiento >= 0.3f y animo >= 0.7f
        assertEquals(PetMood.FELIZ, ReglasMascota.humor(comida = 0.7f, cumplimiento = 0.7f))
        assertEquals(PetMood.FELIZ, ReglasMascota.humor(comida = 1f, cumplimiento = 1f))

        // 4. NORMAL en el resto de los casos
        assertEquals(PetMood.NORMAL, ReglasMascota.humor(comida = 0.5f, cumplimiento = 0.5f))
        assertEquals(PetMood.NORMAL, ReglasMascota.humor(comida = 0.25f, cumplimiento = 0.3f))
    }

    @Test
    fun `monedasPorAhorro otorga 1 moneda por cada 10 ahorrados`() {
        assertEquals(0, ReglasMascota.monedasPorAhorro(0.0))
        assertEquals(0, ReglasMascota.monedasPorAhorro(9.99))
        assertEquals(1, ReglasMascota.monedasPorAhorro(10.0))
        assertEquals(15, ReglasMascota.monedasPorAhorro(155.0))
    }
}
