package com.example.walletpet.integration.respaldo

import com.example.walletpet.data.local.AhorroEntity
import com.example.walletpet.data.local.CompraEntity
import com.example.walletpet.data.local.MascotaEntity
import com.example.walletpet.data.local.MetaEntity
import com.example.walletpet.data.local.MovimientoEntity
import com.example.walletpet.data.local.UsuarioEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RespaldoManagerTest {

    @Test
    fun `round trip conserva las 6 tablas y los ids originales`() {
        val original = RespaldoData(
            versionEsquema = 1,
            generadoMillis = 1_700_000_000_000L,
            metas = listOf(
                MetaEntity(id = 10L, nombre = "Laptop", objetivo = 15_000.0, creadaMillis = 1000L),
                MetaEntity(id = 42L, nombre = "Viaje", objetivo = 8_000.0, creadaMillis = 2000L)
            ),
            ahorros = listOf(
                AhorroEntity(id = 7L, metaId = 10L, monto = 500.0, fechaMillis = 3000L),
                AhorroEntity(id = 99L, metaId = 42L, monto = 1200.5, fechaMillis = 4000L)
            ),
            movimientos = listOf(
                MovimientoEntity(
                    id = 5L,
                    nombre = "Tacos",
                    categoria = "Comida",
                    monto = 120.0,
                    esIngreso = false,
                    fechaMillis = 5000L
                )
            ),
            mascota = MascotaEntity(
                id = 1,
                monedas = 350,
                nivel = 4,
                xp = 0.75f,
                comida = 0.8f,
                comidaActualizadaMillis = 6000L,
                croquetas = 3
            ),
            compras = listOf(
                CompraEntity(nombre = "Sombrero", fechaMillis = 7000L)
            ),
            usuarios = listOf(
                UsuarioEntity(
                    id = 3L,
                    usuario = "erick",
                    hash = "abc123hash",
                    sal = "sal123",
                    creadoMillis = 8000L
                )
            )
        )

        val json = RespaldoManager.serializar(original)
        val resultado = RespaldoManager.deserializarYValidar(json)

        assertTrue("Se esperaba éxito al deserializar el respaldo", resultado.isSuccess)
        val restaurado = resultado.getOrThrow()
        assertEquals(original, restaurado)
        assertEquals(listOf(10L, 42L), restaurado.metas.map { it.id })
        assertEquals(listOf(7L, 99L), restaurado.ahorros.map { it.id })
        assertEquals(listOf(10L, 42L), restaurado.ahorros.map { it.metaId })
    }

    @Test
    fun `rechaza json vacio o malformado`() {
        assertTrue(RespaldoManager.deserializarYValidar("").isFailure)
        assertTrue(RespaldoManager.deserializarYValidar("   \n\t ").isFailure)
        assertTrue(RespaldoManager.deserializarYValidar("{no es json válido").isFailure)
        assertTrue(RespaldoManager.deserializarYValidar("[]").isFailure)
    }

    @Test
    fun `rechaza version de esquema no soportada`() {
        val respaldo = RespaldoData(versionEsquema = 99)
        val json = RespaldoManager.serializar(respaldo)

        val resultado = RespaldoManager.deserializarYValidar(json)
        assertTrue(resultado.isFailure)
    }

    @Test
    fun `rechaza respaldo con listas obligatorias faltantes o nulas`() {
        val jsonSinMetas = """
            {
              "versionEsquema": 1,
              "generadoMillis": 1700000000000,
              "ahorros": [],
              "movimientos": [],
              "compras": [],
              "usuarios": []
            }
        """.trimIndent()

        val jsonConUsuariosNull = """
            {
              "versionEsquema": 1,
              "generadoMillis": 1700000000000,
              "metas": [],
              "ahorros": [],
              "movimientos": [],
              "compras": [],
              "usuarios": null
            }
        """.trimIndent()

        assertTrue(RespaldoManager.deserializarYValidar(jsonSinMetas).isFailure)
        assertTrue(RespaldoManager.deserializarYValidar(jsonConUsuariosNull).isFailure)
    }

    @Test
    fun `rechaza ahorro que apunta a una meta inexistente`() {
        val respaldo = RespaldoData(
            versionEsquema = 1,
            metas = listOf(MetaEntity(id = 1L, nombre = "Fondo", objetivo = 1000.0)),
            ahorros = listOf(AhorroEntity(id = 1L, metaId = 999L, monto = 50.0))
        )
        val json = RespaldoManager.serializar(respaldo)

        val resultado = RespaldoManager.deserializarYValidar(json)
        assertTrue(resultado.isFailure)
    }

    @Test
    fun `rechaza usuario con campos vacios`() {
        val sinUsuario = RespaldoData(
            usuarios = listOf(UsuarioEntity(id = 1L, usuario = "  ", hash = "h", sal = "s"))
        )
        val sinHash = RespaldoData(
            usuarios = listOf(UsuarioEntity(id = 1L, usuario = "ana", hash = "", sal = "s"))
        )
        val sinSal = RespaldoData(
            usuarios = listOf(UsuarioEntity(id = 1L, usuario = "ana", hash = "h", sal = "   "))
        )

        assertTrue(RespaldoManager.deserializarYValidar(RespaldoManager.serializar(sinUsuario)).isFailure)
        assertTrue(RespaldoManager.deserializarYValidar(RespaldoManager.serializar(sinHash)).isFailure)
        assertTrue(RespaldoManager.deserializarYValidar(RespaldoManager.serializar(sinSal)).isFailure)
    }

    @Test
    fun `rechaza usuarios duplicados ignorando mayusculas y espacios`() {
        val respaldo = RespaldoData(
            usuarios = listOf(
                UsuarioEntity(id = 1L, usuario = "Erick", hash = "h1", sal = "s1"),
                UsuarioEntity(id = 2L, usuario = " erick ", hash = "h2", sal = "s2")
            )
        )
        val json = RespaldoManager.serializar(respaldo)

        val resultado = RespaldoManager.deserializarYValidar(json)
        assertTrue(resultado.isFailure)
    }

    @Test
    fun `acepta respaldo valido con mascota null y listas vacias`() {
        val respaldoNuevo = RespaldoData(
            versionEsquema = RespaldoManager.VERSION_ESQUEMA_ACTUAL,
            generadoMillis = 1_700_000_000_000L,
            metas = emptyList(),
            ahorros = emptyList(),
            movimientos = emptyList(),
            mascota = null,
            compras = emptyList(),
            usuarios = emptyList()
        )

        val json = RespaldoManager.serializar(respaldoNuevo)
        val resultado = RespaldoManager.deserializarYValidar(json)

        assertTrue("Se esperaba éxito al deserializar respaldo de usuario nuevo", resultado.isSuccess)
        val restaurado = resultado.getOrThrow()
        assertEquals(respaldoNuevo, restaurado)
        assertEquals(null, restaurado.mascota)
        assertTrue(restaurado.metas.isEmpty())
        assertTrue(restaurado.ahorros.isEmpty())
        assertTrue(restaurado.movimientos.isEmpty())
        assertTrue(restaurado.compras.isEmpty())
        assertTrue(restaurado.usuarios.isEmpty())
    }
}
