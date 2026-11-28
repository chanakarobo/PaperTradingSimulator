package com.example.papertradingsimulator.data.repository

import com.example.papertradingsimulator.data.local.dao.PortfolioDao
import com.example.papertradingsimulator.data.local.entity.PortfolioEntity
import kotlinx.coroutines.flow.Flow
import java.math.BigDecimal

class PortfolioRepository(
    private val portfolioDao: PortfolioDao,
    private val clock: () -> Long = System::currentTimeMillis
) {
    fun observePortfolio(userId: String): Flow<PortfolioEntity?> = portfolioDao.observe(userId)

    suspend fun savePortfolio(userId: String, totalValue: BigDecimal, btcPrice: BigDecimal) {
        portfolioDao.upsert(PortfolioEntity(userId, totalValue, btcPrice, clock()))
    }
}
