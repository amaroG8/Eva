package com.example.eva.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.eva.data.Entity.RegistroDiarioEntidad
import kotlinx.coroutines.flow.Flow

@Dao
interface RegistroDiarioDao {
    @Query("SELECT * FROM registros_diarios ORDER BY fecha DESC")
    fun obtenertodoslosregistros(): Flow<List<RegistroDiarioEntidad>>

    @Query("SELECT * FROM registros_diarios WHERE fecha = :fechaConsulta")
    suspend fun obtenerRegistroPorFecha(fechaConsulta: String): RegistroDiarioEntidad?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarOActualizarRegistro(registro: RegistroDiarioEntidad)

    @Query("DELETE FROM registros_diarios WHERE fecha = :fechaConsulta")
    suspend fun eliminarRegistro(fechaConsulta: String)
}