package com.example.walletpet.presentation.tienda.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.walletpet.core.ui.components.EstadoBarra
import com.example.walletpet.di.AppContainer
import com.example.walletpet.domain.model.Catalogo
import com.example.walletpet.domain.model.Producto
import com.example.walletpet.domain.model.ResultadoCompra
import com.example.walletpet.domain.repository.MascotaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ProductoUi(
    val producto: Producto,
    val bloqueado: Boolean,   // falta nivel
    val loTiene: Boolean      // ya se compró (no aplica a las croquetas)
)

data class TiendaUiState(
    val barra: EstadoBarra = EstadoBarra(),
    val productos: List<ProductoUi> = emptyList(),
    val croquetas: Int = 0,
    val resultado: ResultadoCompra? = null
)
