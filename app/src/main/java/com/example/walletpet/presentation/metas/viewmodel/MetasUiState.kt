package com.example.walletpet.presentation.metas.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.walletpet.core.common.UiState
import com.example.walletpet.core.ui.components.EstadoBarra
import com.example.walletpet.di.AppContainer
import com.example.walletpet.domain.model.Meta
import com.example.walletpet.domain.model.TipoCambio
import com.example.walletpet.domain.model.Validacion
import com.example.walletpet.domain.model.validarMonto
import com.example.walletpet.domain.repository.MascotaRepository
import com.example.walletpet.domain.repository.MetaRepository
import com.example.walletpet.domain.repository.SinDatosException
import com.example.walletpet.domain.repository.TipoCambioRepository
import com.example.walletpet.domain.usecase.RegistrarAhorroUseCase
import com.example.walletpet.integration.audio.SonidoManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

data class MetasUiState(
    val cargando: Boolean = true,
    val barra: EstadoBarra = EstadoBarra(),
    val metas: List<Meta> = emptyList(),
    val tipoCambio: UiState<TipoCambio> = UiState.Loading,
    val monedaDestino: String = "USD",
    val mensaje: MensajeMetas? = null
) {
    val totalAhorrado: Double get() = metas.sumOf { it.ahorrado }
    val tasa: Double?
        get() = when (val t = tipoCambio) {
            is UiState.Success -> t.data.tasa
            else -> null
        }
}

sealed interface MensajeMetas {
    data object MetaCreada : MensajeMetas
    data class AhorroGuardado(val monedas: Int, val subioNivel: Boolean, val nivel: Int) : MensajeMetas
    data class MetaEliminada(val nombre: String) : MensajeMetas
}
