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
    version = 4,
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

        private val MIGRACION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS registros_diarios_v4 (
                        fecha TEXT NOT NULL,
                        patronCristalizacion TEXT NOT NULL,
                        dolorMenstrual INTEGER NOT NULL,
                        sensibilidad INTEGER NOT NULL,
                        dolorAbdominal INTEGER NOT NULL,
                        tipoFlujo TEXT NOT NULL,
                        emocion TEXT NOT NULL,
                        temperatura REAL NOT NULL,
                        nivelAnsiedad INTEGER NOT NULL,
                        notasLibres TEXT NOT NULL,
                        rutasFotos TEXT NOT NULL,
                        correoUsuario TEXT NOT NULL,
                        PRIMARY KEY(fecha, correoUsuario)
                    )
                """.trimIndent())
                db.execSQL("""
                    INSERT INTO registros_diarios_v4 (
                        fecha, patronCristalizacion, dolorMenstrual, sensibilidad,
                        dolorAbdominal, tipoFlujo, emocion, temperatura,
                        nivelAnsiedad, notasLibres, rutasFotos, correoUsuario
                    ) SELECT
                        fecha, patronCristalizacion, dolorMenstrual, sensibilidad,
                        dolorAbdominal, tipoFlujo, emocion, temperatura,
                        nivelAnsiedad, notasLibres, rutasFotos, correoUsuario
                    FROM registros_diarios
                """.trimIndent())
                db.execSQL("DROP TABLE registros_diarios")
                db.execSQL("ALTER TABLE registros_diarios_v4 RENAME TO registros_diarios")
                db.execSQL("ALTER TABLE articulos_educativos ADD COLUMN categoria TEXT NOT NULL DEFAULT 'General'")
                db.execSQL("ALTER TABLE articulos_educativos ADD COLUMN resumen TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE articulos_educativos ADD COLUMN imagenRuta TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE articulos_educativos ADD COLUMN publicado INTEGER NOT NULL DEFAULT 1")
                db.execSQL("""
                    UPDATE articulos_educativos
                    SET categoria = 'Patrones',
                        resumen = 'Reconoce las distintas formas de cristalización de la saliva.'
                    WHERE titulo = 'Patrones de cristalización'
                """.trimIndent())
                db.execSQL("""
                    UPDATE articulos_educativos
                    SET categoria = 'Ciclo menstrual',
                        resumen = 'Conoce los indicadores que se registran junto a las observaciones EVA.'
                    WHERE titulo = 'Método sintotérmico'
                """.trimIndent())
                db.execSQL("""
                    INSERT INTO articulos_educativos
                        (titulo, contenido, categoria, resumen, imagenRuta, publicado)
                    SELECT ?, ?, ?, ?, '', 1
                    WHERE NOT EXISTS (
                        SELECT 1 FROM articulos_educativos WHERE titulo = ?
                    )
                """.trimIndent(), arrayOf(
                    "Cómo utilizar el dispositivo EVA",
                    "1. Deposita una pequeña muestra de saliva desde una lengua limpia.\n\n" +
                        "2. Espera hasta que la muestra se seque completamente (aproximadamente una hora).\n\n" +
                        "3. Enciende el dispositivo y observa la muestra con el microscopio de 50x.\n\n" +
                        "4. Registra el patrón observado en la bitácora.\n\n" +
                        "EVA es una herramienta de autoconocimiento; no confirma por sí sola la ovulación.",
                    "Uso de EVA",
                    "Cuatro pasos para obtener y registrar una observación.",
                    "Cómo utilizar el dispositivo EVA"
                ))
            }
        }

        private fun insertarArticulosIniciales(db: SupportSQLiteDatabase, versionActual: Int = 3) {
            val nuevosCampos = versionActual >= 4
            fun insertar(titulo: String, contenido: String, categoria: String, resumen: String) {
                if (nuevosCampos) {
                    db.execSQL(
                        "INSERT INTO articulos_educativos (titulo, contenido, categoria, resumen, imagenRuta, publicado) VALUES (?, ?, ?, ?, '', 1)",
                        arrayOf(titulo, contenido, categoria, resumen)
                    )
                } else {
                    db.execSQL(
                        "INSERT INTO articulos_educativos (titulo, contenido) VALUES (?, ?)",
                        arrayOf(titulo, contenido)
                    )
                }
            }
            insertar(
                "Patrones de cristalización",
                "Sin helechos visibles: no se observan estructuras similares a helechos.\n\n" +
                    "Patrón de helechos: aparecen estructuras similares a helechos.\n\n" +
                    "Patrón de helechos marcados: se observan estructuras más definidas.\n\n" +
                    "EVA ayuda a reconocer cambios compatibles con la ventana fértil, " +
                    "pero no confirma por sí sola la ovulación y no es un método anticonceptivo.",
                "Patrones",
                "Aprende a distinguir los tres patrones observados en muestras de saliva."
            )
            insertar(
                "Método sintotérmico",
                "Puedes registrar tu temperatura basal y flujo cervical junto a tus observaciones " +
                    "del dispositivo EVA. Estos datos son complementarios y no sustituyen " +
                    "la evaluación profesional de salud.",
                "Ciclo menstrual",
                "Información sobre indicadores corporales registrados en la bitácora."
            )
            if (nuevosCampos) {
                insertar(
                    "Cómo utilizar el dispositivo EVA",
                    "1. Deposita una pequeña muestra de saliva desde una lengua limpia.\n\n" +
                        "2. Espera hasta que la muestra se seque completamente (aproximadamente una hora).\n\n" +
                        "3. Enciende el dispositivo y observa la muestra con el microscopio de 50x.\n\n" +
                        "4. Registra el patrón observado en la bitácora.\n\n" +
                        "EVA es una herramienta de autoconocimiento; no confirma por sí sola la ovulación.",
                    "Uso de EVA",
                    "Cuatro pasos para obtener y registrar una observación."
                )
                insertar(
                    "¿Qué significa observar helechos?",
                    "La aparición de estructuras parecidas a helechos puede acompañar cambios " +
                        "hormonales del ciclo menstrual. No permite determinar con exactitud " +
                        "el día de ovulación. La guía de EVA propone iniciar el seguimiento " +
                        "cuando aparece el primer patrón de helechos.\n\n" +
                        "EVA no es un método anticonceptivo ni reemplaza una evaluación clínica.",
                    "Preguntas frecuentes",
                    "Conoce las limitaciones de la observación de patrones de saliva."
                )
            }
        }

        fun obtenerBaseDeDatos(contexto: Context): BaseDeDatosEva {
            return INSTANCIA ?: synchronized(this) {
                val instancia = Room.databaseBuilder(
                    contexto.applicationContext,
                    BaseDeDatosEva::class.java,
                    "eva_base_datos"
                )
                    .addMigrations(MIGRACION_1_2, MIGRACION_2_3, MIGRACION_3_4)
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            insertarArticulosIniciales(db, versionActual = 4)
                        }
                    })
                    .build()
                INSTANCIA = instancia
                instancia
            }
        }
    }
}
