package com.example.walletpet.presentation.login.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.walletpet.di.AppContainer
import com.example.walletpet.domain.repository.AuthRepository
import com.example.walletpet.domain.repository.ResultadoAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val modoRegistro: Boolean = false,   // false = Iniciar sesión, true = Crear cuenta
    val cargando: Boolean = false,
    val error: String? = null
)
