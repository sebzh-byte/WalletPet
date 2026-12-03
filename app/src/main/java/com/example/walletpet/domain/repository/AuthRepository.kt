package com.example.walletpet.domain.repository

import kotlinx.coroutines.flow.StateFlow

/** Contrato del login. La implementación (Room + sesión guardada) está en data/repository. */
interface AuthRepository {
    /** Usuario con sesión iniciada, o null si nadie ha entrado. */
    val usuarioActual: StateFlow<String?>

    suspend fun registrar(usuario: String, password: String): ResultadoAuth
    suspend fun iniciarSesion(usuario: String, password: String): ResultadoAuth
    fun cerrarSesion()
}

sealed interface ResultadoAuth {
    data class Ok(val usuario: String) : ResultadoAuth
    data class Error(val mensaje: String) : ResultadoAuth
}
