package com.example.eva.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.eva.data.Entity.RegistroDiarioEntidad
import com.example.eva.data.Entity.UsuarioEntidad

@Database(entities = [RegistroDiarioEntidad::class, UsuarioEntidad::class], version = 1, exportSchema = false)
abstract class BaseDeDatosEva : RoomDatabase() {

    abstract fun registroDiarioDao(): RegistroDiarioDao
    abstract fun usuarioDao(): UsuarioDao

    companion object {
        @Volatile
        private var INSTANCIA: BaseDeDatosEva? = null

        fun obtenerBaseDeDatos(contexto: Context): BaseDeDatosEva {
            return INSTANCIA ?: synchronized(this) {
                val instancia = Room.databaseBuilder(
                    contexto.applicationContext,
                    BaseDeDatosEva::class.java,
                    "eva_base_datos"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCIA = instancia
                instancia
            }
        }
    }
}