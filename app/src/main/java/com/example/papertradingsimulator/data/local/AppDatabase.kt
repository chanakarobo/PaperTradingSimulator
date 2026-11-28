package com.example.papertradingsimulator.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.papertradingsimulator.data.local.dao.PortfolioDao
import com.example.papertradingsimulator.data.local.dao.TransactionDao
import com.example.papertradingsimulator.data.local.dao.UserDao
import com.example.papertradingsimulator.data.local.entity.PortfolioEntity
import com.example.papertradingsimulator.data.local.entity.TransactionEntity
import com.example.papertradingsimulator.data.local.entity.UserEntity

@Database(
    entities = [UserEntity::class, TransactionEntity::class, PortfolioEntity::class],
    version = 2,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun transactionDao(): TransactionDao
    abstract fun portfolioDao(): PortfolioDao

    companion object {
        fun create(context: Context): AppDatabase =
            Room.databaseBuilder(context, AppDatabase::class.java, "paper_trading.db")
                .addMigrations(MIGRATION_1_2)
                .build()
    }
}
