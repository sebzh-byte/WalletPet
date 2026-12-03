package com.example.walletpet.domain.usecase

import com.example.walletpet.domain.model.Ahorro
import com.example.walletpet.domain.model.Mascota
import com.example.walletpet.domain.model.Meta
import com.example.walletpet.domain.model.Producto
import com.example.walletpet.domain.model.Recompensa
import com.example.walletpet.domain.model.ResultadoAlimentar
import com.example.walletpet.domain.model.ResultadoCompra
import com.example.walletpet.domain.repository.MascotaRepository
import com.example.walletpet.domain.repository.MetaRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class RegistrarAhorroUseCaseTest {

    private class FakeMetaRepository : MetaRepository {
        override val metas: Flow<List<Meta>> = emptyFlow()
        override val ahorros: Flow<List<Ahorro>> = emptyFlow()

        val ahorrosRegistrados = mutableListOf<Pair<Long, Double>>()

        override suspend fun crearMeta(nombre: String, objetivo: Double) = Unit

        override suspend fun registrarAhorro(metaId: Long, monto: Double) {
            ahorrosRegistrados.add(metaId to monto)
        }

        override suspend fun eliminarMeta(metaId: Long) = Unit
    }

    private class FakeMascotaRepository(
        private val recompensaARetornar: Recompensa
    ) : MascotaRepository {
        override val mascota: Flow<Mascota> = emptyFlow()

        val montosRecompensados = mutableListOf<Double>()

        override suspend fun recompensarAhorro(monto: Double): Recompensa {
            montosRecompensados.add(monto)
            return recompensaARetornar
        }

        override suspend fun alimentar(): ResultadoAlimentar = ResultadoAlimentar.Lleno

        override suspend fun comprar(producto: Producto): ResultadoCompra = ResultadoCompra.SinMonedas
    }

    @Test
    fun `invoke registra ahorro en la meta exacta y retorna la recompensa de la mascota`() = runBlocking {
        val metaRepo = FakeMetaRepository()
        val recompensaEsperada = Recompensa(monedasGanadas = 25, subioNivel = true, nivel = 2)
        val mascotaRepo = FakeMascotaRepository(recompensaEsperada)
        val useCase = RegistrarAhorroUseCase(metas = metaRepo, mascota = mascotaRepo)

        val resultado = useCase(metaId = 42L, monto = 250.5)

        assertEquals(listOf(42L to 250.5), metaRepo.ahorrosRegistrados)
        assertEquals(listOf(250.5), mascotaRepo.montosRecompensados)
        assertEquals(recompensaEsperada, resultado)
    }
}
