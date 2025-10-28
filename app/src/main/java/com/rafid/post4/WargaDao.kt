package com.rafid.post4

import androidx.room.*

@Dao
interface WargaDao {

    @Insert
    suspend fun insertWarga(warga: Warga)

    @Query("SELECT * FROM warga")
    suspend fun getAllWarga(): List<Warga>

    @Query("DELETE FROM warga")
    suspend fun deleteAll()
}
