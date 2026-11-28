package com.example.papertradingsimulator.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    // random ID generated when the user registers.
    @PrimaryKey val id: String,
    val username: String,
    // The password itself is never stored, only its salted hash.
    val passwordHash: String,
    val passwordSalt: String
)
