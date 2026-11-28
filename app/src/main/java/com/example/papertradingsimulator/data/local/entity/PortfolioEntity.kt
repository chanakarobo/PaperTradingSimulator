package com.example.papertradingsimulator.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import java.math.BigDecimal

@Entity(
    tableName = "portfolio",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class PortfolioEntity(
    @PrimaryKey val userId: String,
    /** USD balance plus BTC balance at [btcPrice]. */
    val totalValue: BigDecimal,
    /** The live price used for [totalValue]. */
    val btcPrice: BigDecimal,
    /** Epoch milliseconds. */
    val updatedAt: Long
)
