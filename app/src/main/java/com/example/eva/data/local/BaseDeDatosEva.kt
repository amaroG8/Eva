package com.example.eva.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.eva.data.Entity.RegistroDiarioEntidad
import com.example.eva.data.Entity.UsuarioEntidad

@Database(
    entities = [
        RegistroDiarioEntidad::class,
        UsuarioEntidad::class
    ],
    version = 2,
    exportSchema = false
)
abstract class BaseDeDatosEva : RoomDatabase() {

    abstract fun registroDiarioDao(): RegistroDiarioDao

    abstract fun usuarioDao(): UsuarioDao

    companion object {

        @Volatile
        private var INSTANCIA: BaseDeDatosEva? = null

        private val MIGRACION_1_2 = object : Migration(1, 2) {

            override fun migrate(
                db: SupportSQLiteDatabase
            ) {
                db.execSQL(
                    "ALTER TABLE registros_diarios " +
                            "ADD COLUMN correoUsuario TEXT NOT NULL DEFAULT 'local'"
                )

                db.execSQL(
                    "ALTER TABLE usuarios " +
                            "ADD COLUMN rol TEXT NOT NULL DEFAULT 'USUARIO'"
                )

                db.execSQL(
                    "ALTER TABLE usuarios " +
                            "ADD COLUMN fechaInicioCiclo TEXT NOT NULL DEFAULT ''"
                )
            }
        }

        fun obtenerBaseDeDatos(
            contexto: Context
        ): BaseDeDatosEva {

            return INSTANCIA ?: synchronized(this) {

                val instancia = Room.databaseBuilder(
                    contexto.applicationContext,
                    BaseDeDatosEva::class.java,
                    "eva_base_datos"
                )
                    .addMigrations(MIGRACION_1_2)
                    .build()

                INSTANCIA = instancia

                instancia
            }
        }
    }
}