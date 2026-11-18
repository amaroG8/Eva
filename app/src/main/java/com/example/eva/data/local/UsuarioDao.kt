package com.example.eva.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.eva.data.Entity.UsuarioEntidad
import kotlinx.coroutines.flow.Flow

@Dao
interface UsuarioDao {

    @Query(
        "SELECT * FROM usuarios " +
                "WHERE correo = :correo LIMIT 1"
    )
    suspend fun obtenerUsuarioPorCorreo(
        correo: String
    ): UsuarioEntidad?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertarUsuario(
        usuario: UsuarioEntidad
    )

    @Query(
        "UPDATE usuarios SET contrasena = :hash " +
                "WHERE correo = :correo"
    )
    suspend fun actualizarContrasena(
        correo: String,
        hash: String
    )

    @Query(
        "UPDATE usuarios SET fechaInicioCiclo = :fecha " +
                "WHERE correo = :correo"
    )
    suspend fun actualizarFechaInicioCiclo(
        correo: String,
        fecha: String
    )

    @Query(
        "SELECT * FROM usuarios " +
                "WHERE correo = :correo LIMIT 1"
    )
    fun observarUsuario(
        correo: String
    ): Flow<UsuarioEntidad?>
}