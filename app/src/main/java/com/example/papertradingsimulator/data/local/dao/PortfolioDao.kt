package com.example.papertradingsimulator.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.papertradingsimulator.data.local.entity.PortfolioEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PortfolioDao {
    @Upsert
    suspend fun upsert(portfolio: PortfolioEntity)

    @Query("SELECT * FROM portfolio WHERE userId = :userId")
    fun observe(userId: String): Flow<PortfolioEntity?>
}
