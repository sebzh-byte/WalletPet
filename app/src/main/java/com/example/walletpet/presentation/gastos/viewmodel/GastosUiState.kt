package com.example.walletpet.presentation.gastos.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.walletpet.core.ui.components.EstadoBarra
import com.example.walletpet.di.AppContainer
import com.example.walletpet.domain.model.Ahorro
import com.example.walletpet.domain.model.Catalogo
import com.example.walletpet.domain.model.Meta
import com.example.walletpet.domain.model.Movimiento
import com.example.walletpet.domain.model.ReporteMensual
import com.example.walletpet.domain.model.Validacion
import com.example.walletpet.domain.model.validarMonto
import com.example.walletpet.domain.repository.GastoRepository
import com.example.walletpet.domain.repository.MascotaRepository
import com.example.walletpet.domain.repository.MetaRepository
import com.example.walletpet.integration.pdf.PdfReporter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class GastosUiState(
    val cargando: Boolean = true,
    val barra: EstadoBarra = EstadoBarra(),
    val gastosDelMes: List<Pair<String, Double>> = emptyList(),
    val gastosTotales: List<Pair<String, Double>> = emptyList(),
    val listaGastos: List<Movimiento> = emptyList(),      // cada gasto con su nombre (pestaña "Todo")
    val reportes: List<ReporteMensual> = emptyList(),
    val metas: List<Meta> = emptyList()
)

/** Cosas que pasan una sola vez (no son estado): abrir el PDF o un aviso. */
sealed interface EventoGastos {
    data class PdfListo(val uri: Uri) : EventoGastos
    data class Mensaje(val texto: String) : EventoGastos
}
