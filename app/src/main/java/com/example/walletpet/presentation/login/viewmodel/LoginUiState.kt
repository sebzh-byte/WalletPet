package com.example.walletpet.presentation.login.viewmodel

import com.example.walletpet.integration.respaldo.RespaldoData

data class LoginUiState(
    val modoRegistro: Boolean = false,   // false = Iniciar sesión, true = Crear cuenta
    val cargando: Boolean = false,
    val error: String? = null,
    val dialogoRespaldo: DialogoRespaldoLogin? = null
)

sealed interface DialogoRespaldoLogin {
    data class ConfirmarImportar(val datos: RespaldoData) : DialogoRespaldoLogin
    data class Aviso(val titulo: String, val texto: String) : DialogoRespaldoLogin
}
