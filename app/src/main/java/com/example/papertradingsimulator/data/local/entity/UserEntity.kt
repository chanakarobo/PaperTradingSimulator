package com.example.papertradingsimulator.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    // random ID generated when the user registers.
    @PrimaryKey val id: String,
    val firstName: String,
    val lastName: String
)
