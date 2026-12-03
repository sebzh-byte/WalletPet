package com.example.walletpet.data.repository

import android.content.Context
import com.example.walletpet.data.local.UsuarioDao
import com.example.walletpet.data.local.UsuarioEntity
import com.example.walletpet.domain.repository.AuthRepository
import com.example.walletpet.domain.repository.ResultadoAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.security.MessageDigest
import java.security.SecureRandom

/**
 * Login local:
 * - Las cuentas se guardan en Room (tabla usuarios) con la contraseña cifrada (hash + sal).
 * - La sesión (quién entró) se guarda en SharedPreferences, así no hay que entrar cada vez.
 */
class AuthRepositoryImpl(
    context: Context,
    private val dao: UsuarioDao
) : AuthRepository {

    private val prefs = context.getSharedPreferences("sesion", Context.MODE_PRIVATE)
    private val _usuarioActual = MutableStateFlow(prefs.getString(CLAVE_USUARIO, null))
    override val usuarioActual: StateFlow<String?> = _usuarioActual.asStateFlow()

    override suspend fun registrar(usuario: String, password: String): ResultadoAuth {
        val nombre = usuario.trim().lowercase()
        if (dao.buscar(nombre) != null) return ResultadoAuth.Error("Ese usuario ya existe, elige otro")
        val sal = nuevaSal()
        dao.insertar(UsuarioEntity(usuario = nombre, hash = hashear(password, sal), sal = sal))
        guardarSesion(nombre)
        return ResultadoAuth.Ok(nombre)
    }

    override suspend fun iniciarSesion(usuario: String, password: String): ResultadoAuth {
        val nombre = usuario.trim().lowercase()
        val cuenta = dao.buscar(nombre)
        if (cuenta == null || cuenta.hash != hashear(password, cuenta.sal)) {
            return ResultadoAuth.Error("Usuario o contraseña incorrectos")
        }
        guardarSesion(nombre)
        return ResultadoAuth.Ok(nombre)
    }

    override fun cerrarSesion() {
        prefs.edit().remove(CLAVE_USUARIO).apply()
        _usuarioActual.value = null
    }

    private fun guardarSesion(nombre: String) {
        prefs.edit().putString(CLAVE_USUARIO, nombre).apply()
        _usuarioActual.value = nombre
    }

    private fun nuevaSal(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return bytes.joinToString("") { "%02x".format(it) }
    }

    private fun hashear(password: String, sal: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest((sal + password).toByteArray())
            .joinToString("") { "%02x".format(it) }

    private companion object {
        const val CLAVE_USUARIO = "usuario_actual"
    }
}
