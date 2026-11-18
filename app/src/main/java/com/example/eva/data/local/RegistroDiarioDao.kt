package com.example.eva.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.eva.data.Entity.RegistroDiarioEntidad
import kotlinx.coroutines.flow.Flow

@Dao
interface RegistroDiarioDao {

    @Query(
        "SELECT * FROM registros_diarios " +
                "WHERE correoUsuario = :correo " +
                "ORDER BY fecha DESC"
    )
    fun obtenerRegistrosDeUsuario(
        correo: String
    ): Flow<List<RegistroDiarioEntidad>>

    @Query(
        "SELECT * FROM registros_diarios " +
                "WHERE correoUsuario = :correo " +
                "AND fecha = :fechaConsulta LIMIT 1"
    )
    suspend fun obtenerRegistroPorFecha(
        correo: String,
        fechaConsulta: String
    ): RegistroDiarioEntidad?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarOActualizarRegistro(
        registro: RegistroDiarioEntidad
    )

    @Query(
        "DELETE FROM registros_diarios " +
                "WHERE correoUsuario = :correo " +
                "AND fecha = :fechaConsulta"
    )
    suspend fun eliminarRegistro(
        correo: String,
        fechaConsulta: String
    )

    @Query(
        "UPDATE registros_diarios " +
                "SET correoUsuario = :correo " +
                "WHERE correoUsuario = 'local'"
    )
    suspend fun asignarRegistrosAntiguos(
        correo: String
    )

    @Query(
        "DELETE FROM registros_diarios " +
                "WHERE correoUsuario = :correo"
    )
    suspend fun eliminarTodosLosRegistrosDeUsuario(
        correo: String
    )
}