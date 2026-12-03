package com.example.walletpet.integration.respaldo

import android.content.Context
import android.net.Uri
import androidx.room.withTransaction
import com.example.walletpet.data.local.AhorroEntity
import com.example.walletpet.data.local.AppDatabase
import com.example.walletpet.data.local.CompraEntity
import com.example.walletpet.data.local.MascotaEntity
import com.example.walletpet.data.local.MetaEntity
import com.example.walletpet.data.local.MovimientoEntity
import com.example.walletpet.data.local.UsuarioEntity
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonParser
import com.google.gson.JsonSyntaxException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Snapshot completo de las 6 tablas locales de WalletPet para respaldo JSON.
 * Las cuentas conservan su hash y sal tal cual (nunca contraseñas en texto plano).
 */
data class RespaldoData(
    val versionEsquema: Int = RespaldoManager.VERSION_ESQUEMA_ACTUAL,
    val generadoMillis: Long = System.currentTimeMillis(),
    val metas: List<MetaEntity> = emptyList(),
    val ahorros: List<AhorroEntity> = emptyList(),
    val movimientos: List<MovimientoEntity> = emptyList(),
    val mascota: MascotaEntity? = null,
    val compras: List<CompraEntity> = emptyList(),
    val usuarios: List<UsuarioEntity> = emptyList()
)

/**
 * Exporta e importa un respaldo completo de la base de datos local (Room) en formato JSON
 * usando el Storage Access Framework (Uri de CreateDocument / OpenDocument).
 */
class RespaldoManager(
    private val context: Context,
    private val db: AppDatabase
) {
    /** Lee las 6 tablas de forma consistente y escribe el JSON en UTF-8 en el destino elegido. */
    suspend fun exportar(uri: Uri): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val datos = db.withTransaction {
                RespaldoData(
                    versionEsquema = VERSION_ESQUEMA_ACTUAL,
                    generadoMillis = System.currentTimeMillis(),
                    metas = db.metaDao().obtenerTodas(),
                    ahorros = db.ahorroDao().obtenerTodos(),
                    movimientos = db.movimientoDao().obtenerTodos(),
                    mascota = db.mascotaDao().obtener(),
                    compras = db.mascotaDao().obtenerTodasCompras(),
                    usuarios = db.usuarioDao().obtenerTodos()
                )
            }
            val json = serializar(datos)
            val stream = context.contentResolver.openOutputStream(uri)
                ?: return@withContext Result.failure(
                    IllegalStateException("No se pudo abrir el archivo para guardar el respaldo.")
                )
            stream.use { output ->
                output.write(json.toByteArray(Charsets.UTF_8))
                output.flush()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(
                IllegalStateException("No se pudo exportar el respaldo: ${e.message ?: "error desconocido"}", e)
            )
        }
    }

    /** Lee un archivo seleccionado por el usuario y valida su estructura antes de tocar la BD. */
    suspend fun leerYValidar(uri: Uri): Result<RespaldoData> = withContext(Dispatchers.IO) {
        try {
            val stream = context.contentResolver.openInputStream(uri)
                ?: return@withContext Result.failure(
                    IllegalStateException("No se pudo abrir el archivo seleccionado.")
                )
            val json = stream.use { input ->
                input.bufferedReader(Charsets.UTF_8).readText()
            }
            deserializarYValidar(json)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(
                IllegalStateException("No se pudo leer el archivo de respaldo: ${e.message ?: "error desconocido"}", e)
            )
        }
    }

    /**
     * Reemplaza el contenido de las 6 tablas en una sola transacción atómica.
     * Respeta el orden de llaves foráneas (ahorros.metaId -> metas.id).
     */
    suspend fun restaurar(datos: RespaldoData): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            db.withTransaction {
                db.ahorroDao().eliminarTodos()
                db.metaDao().eliminarTodas()
                db.movimientoDao().eliminarTodos()
                db.mascotaDao().eliminarTodasCompras()
                db.mascotaDao().eliminarMascota()
                db.usuarioDao().eliminarTodos()

                db.metaDao().insertarTodas(datos.metas)
                db.ahorroDao().insertarTodos(datos.ahorros)
                db.movimientoDao().insertarTodos(datos.movimientos)
                datos.mascota?.let { db.mascotaDao().guardar(it) }
                db.mascotaDao().insertarTodasCompras(datos.compras)
                db.usuarioDao().insertarTodos(datos.usuarios)
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(
                IllegalStateException("No se pudo restaurar el respaldo: ${e.message ?: "error desconocido"}", e)
            )
        }
    }

    companion object {
        const val VERSION_ESQUEMA_ACTUAL = 1

        private val gson: Gson = GsonBuilder()
            .setPrettyPrinting()
            .create()

        fun serializar(datos: RespaldoData): String = gson.toJson(datos)

        fun deserializarYValidar(json: String): Result<RespaldoData> {
            if (json.isBlank()) {
                return Result.failure(IllegalArgumentException("El archivo de respaldo está vacío."))
            }

            val objetoJson = try {
                val elemento = JsonParser.parseString(json)
                if (!elemento.isJsonObject) {
                    return Result.failure(
                        IllegalArgumentException("El archivo no es un respaldo válido de WalletPet.")
                    )
                }
                elemento.asJsonObject
            } catch (e: JsonSyntaxException) {
                return Result.failure(
                    IllegalArgumentException("El archivo no es un JSON válido de WalletPet.", e)
                )
            } catch (e: Exception) {
                return Result.failure(
                    IllegalArgumentException("No se pudo interpretar el archivo de respaldo.", e)
                )
            }

            val clavesObligatorias = listOf(
                "versionEsquema",
                "metas",
                "ahorros",
                "movimientos",
                "compras",
                "usuarios"
            )
            val faltaAlgunaClave = clavesObligatorias.any { clave ->
                !objetoJson.has(clave) || objetoJson.get(clave).isJsonNull
            }
            if (faltaAlgunaClave) {
                return Result.failure(
                    IllegalArgumentException("El archivo de respaldo está incompleto o le faltan secciones obligatorias.")
                )
            }

            val datos: RespaldoData = try {
                gson.fromJson(objetoJson, RespaldoData::class.java)
            } catch (e: JsonSyntaxException) {
                return Result.failure(
                    IllegalArgumentException("El archivo no es un JSON válido de WalletPet.", e)
                )
            } catch (e: Exception) {
                return Result.failure(
                    IllegalArgumentException("No se pudo interpretar el archivo de respaldo.", e)
                )
            } ?: return Result.failure(IllegalArgumentException("El archivo de respaldo no contiene datos válidos."))

            if (datos.versionEsquema != VERSION_ESQUEMA_ACTUAL) {
                return Result.failure(
                    IllegalArgumentException(
                        "Versión de respaldo no soportada (${datos.versionEsquema}). " +
                            "Se esperaba la versión $VERSION_ESQUEMA_ACTUAL."
                    )
                )
            }

            // Validación defensiva: Gson puede asignar null a propiedades Kotlin no-null si faltan en el JSON.
            if (esNulo(datos.metas) ||
                esNulo(datos.ahorros) ||
                esNulo(datos.movimientos) ||
                esNulo(datos.compras) ||
                esNulo(datos.usuarios)
            ) {
                return Result.failure(
                    IllegalArgumentException("El archivo de respaldo está incompleto o le faltan secciones obligatorias.")
                )
            }

            if (datos.metas.any { esNulo(it) } ||
                datos.ahorros.any { esNulo(it) } ||
                datos.movimientos.any { esNulo(it) } ||
                datos.compras.any { esNulo(it) } ||
                datos.usuarios.any { esNulo(it) }
            ) {
                return Result.failure(
                    IllegalArgumentException("El archivo de respaldo contiene registros inválidos o vacíos.")
                )
            }

            val metaIds = datos.metas.map { it.id }.toSet()
            if (datos.ahorros.any { it.metaId !in metaIds }) {
                return Result.failure(
                    IllegalArgumentException("El respaldo contiene ahorros asociados a metas que no existen.")
                )
            }

            val usuariosNormalizados = mutableSetOf<String>()
            for (cuenta in datos.usuarios) {
                if (esNulo(cuenta.usuario) || cuenta.usuario.isBlank() ||
                    esNulo(cuenta.hash) || cuenta.hash.isBlank() ||
                    esNulo(cuenta.sal) || cuenta.sal.isBlank()
                ) {
                    return Result.failure(
                        IllegalArgumentException("El respaldo contiene una cuenta de usuario incompleta.")
                    )
                }
                val clave = cuenta.usuario.trim().lowercase()
                if (!usuariosNormalizados.add(clave)) {
                    return Result.failure(
                        IllegalArgumentException("El respaldo contiene cuentas de usuario duplicadas.")
                    )
                }
            }

            return Result.success(datos)
        }

        private fun esNulo(valor: Any?): Boolean = valor == null
    }
}
