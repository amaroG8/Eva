package com.example.eva.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.eva.data.Entity.ArticuloEducativoEntidad
import kotlinx.coroutines.flow.Flow

@Dao
interface ArticuloEducativoDao {
    @Query("SELECT * FROM articulos_educativos ORDER BY id ASC")
    fun observarArticulos(): Flow<List<ArticuloEducativoEntidad>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarArticulo(articulo: ArticuloEducativoEntidad)

    @Update
    suspend fun actualizarArticulo(articulo: ArticuloEducativoEntidad)

    @Delete
    suspend fun eliminarArticulo(articulo: ArticuloEducativoEntidad)
}
