package com.example.eva.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.eva.data.Entity.ArticuloEducativoEntidad
import com.example.eva.data.Entity.RegistroDiarioEntidad
import com.example.eva.data.Entity.UsuarioEntidad

@Database(
    entities = [
        RegistroDiarioEntidad::class,
        UsuarioEntidad::class,
        ArticuloEducativoEntidad::class
    ],
    version = 3,
    exportSchema = false
)
abstract class BaseDeDatosEva : RoomDatabase() {

    abstract fun registroDiarioDao(): RegistroDiarioDao
    abstract fun usuarioDao(): UsuarioDao
    abstract fun articuloEducativoDao(): ArticuloEducativoDao

    companion object {
        @Volatile
        private var INSTANCIA: BaseDeDatosEva? = null

        private val MIGRACION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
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

        private val MIGRACION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Una persona distinta puede registrar la misma fecha sin pisar registros.
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS registros_diarios_nuevos (
                        fecha TEXT NOT NULL,
                        patronCristalizacion TEXT NOT NULL,
                        dolorMenstrual INTEGER NOT NULL,
                        sensibilidad INTEGER NOT NULL,
                        dolorAbdominal INTEGER NOT NULL,
                        tipoFlujo TEXT NOT NULL,
                        emocion TEXT NOT NULL,
                        temperatura REAL NOT NULL,
                        nivelAnsiedad INTEGER NOT NULL,
                        clima TEXT NOT NULL,
                        notasLibres TEXT NOT NULL,
                        rutasFotos TEXT NOT NULL,
                        correoUsuario TEXT NOT NULL,
                        PRIMARY KEY(fecha, correoUsuario)
                    )
                """.trimIndent())
                db.execSQL("""
                    INSERT INTO registros_diarios_nuevos (
                        fecha, patronCristalizacion, dolorMenstrual, sensibilidad,
                        dolorAbdominal, tipoFlujo, emocion, temperatura,
                        nivelAnsiedad, clima, notasLibres, rutasFotos, correoUsuario
                    ) SELECT
                        fecha, patronCristalizacion, dolorMenstrual, sensibilidad,
                        dolorAbdominal, tipoFlujo, emocion, temperatura,
                        nivelAnsiedad, clima, notasLibres, rutasFotos, correoUsuario
                    FROM registros_diarios
                """.trimIndent())
                db.execSQL("DROP TABLE registros_diarios")
                db.execSQL("ALTER TABLE registros_diarios_nuevos RENAME TO registros_diarios")

                // Convertir los registros ya guardados a los nombres nuevos.
                db.execSQL("UPDATE registros_diarios SET patronCristalizacion = 'Sin helechos visibles' WHERE patronCristalizacion = 'Puntos/No fértil'")
                db.execSQL("UPDATE registros_diarios SET patronCristalizacion = 'Patrón de helechos' WHERE patronCristalizacion = 'Transición'")
                db.execSQL("UPDATE registros_diarios SET patronCristalizacion = 'Patrón de helechos marcados' WHERE patronCristalizacion IN ('Helecho/Fértil', 'Patrón de helechos marcado')")

                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS articulos_educativos (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        titulo TEXT NOT NULL,
                        contenido TEXT NOT NULL
                    )
                """.trimIndent())
                insertarArticulosIniciales(db)
            }
        }

        private fun insertarArticulosIniciales(db: SupportSQLiteDatabase) {
            db.execSQL(
                "INSERT INTO articulos_educativos (titulo, contenido) VALUES (?, ?)",
                arrayOf(
                    "Patrones de cristalización",
                    "Sin helechos visibles: no se observan estructuras similares a helechos.\n\n" +
                            "Patrón de helechos: aparecen estructuras similares a helechos.\n\n" +
                            "Patrón de helechos marcados: se observan estructuras más definidas.\n\n" +
                            "EVA puede ayudar a reconocer el inicio de la ventana fértil, " +
                            "pero no confirma por sí sola la ovulación ni es un método anticonceptivo."
                )
            )
            db.execSQL(
                "INSERT INTO articulos_educativos (titulo, contenido) VALUES (?, ?)",
                arrayOf(
                    "Método sintotérmico",
                    "Puedes registrar tu temperatura basal y flujo cervical cuando no utilices " +
                            "el dispositivo EVA. Estos datos son complementarios y no sustituyen " +
                            "la evaluación profesional de salud."
                )
            )
        }

        fun obtenerBaseDeDatos(contexto: Context): BaseDeDatosEva {
            return INSTANCIA ?: synchronized(this) {
                val instancia = Room.databaseBuilder(
                    contexto.applicationContext,
                    BaseDeDatosEva::class.java,
                    "eva_base_datos"
                )
                    .addMigrations(MIGRACION_1_2, MIGRACION_2_3)
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            insertarArticulosIniciales(db)
                        }
                    })
                    .build()
                INSTANCIA = instancia
                instancia
            }
        }
    }
}
