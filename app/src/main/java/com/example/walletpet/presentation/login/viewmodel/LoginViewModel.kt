package com.example.walletpet.presentation.login.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.walletpet.di.AppContainer
import com.example.walletpet.domain.repository.AuthRepository
import com.example.walletpet.domain.repository.ResultadoAuth
import com.example.walletpet.integration.respaldo.RespaldoData
import com.example.walletpet.integration.respaldo.RespaldoManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LoginViewModel(
    private val repository: AuthRepository,
    private val respaldoManager: RespaldoManager
) : ViewModel() {

    private val _state = MutableStateFlow(LoginUiState())
    val state: StateFlow<LoginUiState> = _state.asStateFlow()

    fun cambiarModo(registro: Boolean) {
        _state.value = LoginUiState(modoRegistro = registro)
    }

    fun limpiarError() {
        _state.update { it.copy(error = null) }
    }

    /** Valida y entra. Si sale bien, el repositorio guarda la sesión y la app cambia sola de pantalla. */
    fun enviar(usuario: String, password: String, confirmar: String) {
        val registro = _state.value.modoRegistro
        val nombre = usuario.trim()
        val error = when {
            nombre.isEmpty() -> "Escribe tu usuario"
            registro && nombre.length < 3 -> "El usuario debe tener al menos 3 letras"
            registro && nombre.length > 20 -> "El usuario debe tener máximo 20 letras"
            registro && nombre.contains(" ") -> "El usuario no puede tener espacios"
            password.isEmpty() -> "Escribe tu contraseña"
            registro && password.length < 6 -> "La contraseña debe tener al menos 6 caracteres"
            registro && password != confirmar -> "Las contraseñas no coinciden"
            else -> null
        }
        if (error != null) {
            _state.update { it.copy(error = error) }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(cargando = true, error = null) }
            val resultado = if (registro) repository.registrar(nombre, password)
            else repository.iniciarSesion(nombre, password)
            _state.update {
                when (resultado) {
                    is ResultadoAuth.Ok -> it.copy(cargando = false)
                    is ResultadoAuth.Error -> it.copy(cargando = false, error = resultado.mensaje)
                }
            }
        }
    }

    fun prevalidarRespaldo(uri: Uri) {
        viewModelScope.launch {
            _state.update { it.copy(cargando = true, error = null) }
            respaldoManager.leerYValidar(uri).fold(
                onSuccess = { datos ->
                    _state.update {
                        it.copy(
                            cargando = false,
                            dialogoRespaldo = DialogoRespaldoLogin.ConfirmarImportar(datos)
                        )
                    }
                },
                onFailure = { error ->
                    _state.update {
                        it.copy(
                            cargando = false,
                            dialogoRespaldo = DialogoRespaldoLogin.Aviso(
                                titulo = "Respaldo inválido",
                                texto = error.message ?: "No se pudo validar el archivo seleccionado."
                            )
                        )
                    }
                }
            )
        }
    }

    fun confirmarImportarRespaldo(datos: RespaldoData) {
        viewModelScope.launch {
            _state.update { it.copy(cargando = true, dialogoRespaldo = null) }
            respaldoManager.restaurar(datos).fold(
                onSuccess = {
                    _state.update {
                        it.copy(
                            modoRegistro = false,
                            cargando = false,
                            error = null,
                            dialogoRespaldo = DialogoRespaldoLogin.Aviso(
                                titulo = "Respaldo restaurado",
                                texto = "Tu respaldo se restauró correctamente. Ya puedes iniciar sesión con tu usuario y contraseña."
                            )
                        )
                    }
                },
                onFailure = { error ->
                    _state.update {
                        it.copy(
                            cargando = false,
                            dialogoRespaldo = DialogoRespaldoLogin.Aviso(
                                titulo = "No se pudo importar",
                                texto = error.message ?: "Ocurrió un error al restaurar el respaldo."
                            )
                        )
                    }
                }
            )
        }
    }

    fun cerrarDialogoRespaldo() {
        _state.update { it.copy(dialogoRespaldo = null) }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { LoginViewModel(AppContainer.authRepository, AppContainer.respaldoManager) }
        }
    }
}

/** Le dice a toda la app quién tiene la sesión abierta y permite cerrarla. */
class SesionViewModel(private val repository: AuthRepository) : ViewModel() {
    val usuarioActual: StateFlow<String?> = repository.usuarioActual

    fun cerrarSesion() = repository.cerrarSesion()

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { SesionViewModel(AppContainer.authRepository) }
        }
    }
}
