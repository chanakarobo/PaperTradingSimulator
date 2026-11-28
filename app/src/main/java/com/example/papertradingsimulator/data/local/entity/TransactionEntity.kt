package com.example.papertradingsimulator.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.math.BigDecimal

enum class TradeType { BUY, SELL }

@Entity(
    tableName = "transactions",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("userId")]
)
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String,
    val type: TradeType,
    val btcAmount: BigDecimal,
    val price: BigDecimal,
    val usdAmount: BigDecimal,
    val usdBalanceAfter: BigDecimal,
    val btcBalanceAfter: BigDecimal,
    val timestamp: Long
)
