package com.example.walletpet.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        MetaEntity::class,
        AhorroEntity::class,
        MovimientoEntity::class,
        MascotaEntity::class,
        CompraEntity::class,
        UsuarioEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun metaDao(): MetaDao
    abstract fun ahorroDao(): AhorroDao
    abstract fun movimientoDao(): MovimientoDao
    abstract fun mascotaDao(): MascotaDao
    abstract fun usuarioDao(): UsuarioDao

    companion object {
        /** Versión 2: los gastos ahora tienen nombre. Se agrega la columna sin borrar lo guardado. */
        private val MIGRACION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE movimientos ADD COLUMN nombre TEXT NOT NULL DEFAULT ''")
            }
        }

        /** Versión 3: tabla de usuarios para el login. */
        private val MIGRACION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `usuarios` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`usuario` TEXT NOT NULL, " +
                        "`hash` TEXT NOT NULL, " +
                        "`sal` TEXT NOT NULL, " +
                        "`creadoMillis` INTEGER NOT NULL)"
                )
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_usuarios_usuario` ON `usuarios` (`usuario`)")
            }
        }

        fun crear(context: Context): AppDatabase =
            Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "walletpet.db")
                .addMigrations(MIGRACION_1_2, MIGRACION_2_3)
                .build()
    }
}
