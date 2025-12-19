package com.hydroplant.app.data.local

import androidx.room.*
import com.hydroplant.app.data.model.Cultivo

@Dao
interface CultivoDao {
    @Query("SELECT * FROM cultivos_table WHERE usuarioId = :userId")
    suspend fun getCultivosByUser(userId: Long): List<Cultivo>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(cultivo: Cultivo)

    // NUEVO: Método para actualizar en base de datos local
    @Update
    suspend fun update(cultivo: Cultivo)

    @Query("DELETE FROM cultivos_table WHERE localId = :localId")
    suspend fun deleteByLocalId(localId: Int)

    @Query("DELETE FROM cultivos_table")
    suspend fun clearAll()
}