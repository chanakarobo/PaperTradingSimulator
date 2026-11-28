package com.example.papertradingsimulator.data.repository

import com.example.papertradingsimulator.data.local.dao.UserDao
import com.example.papertradingsimulator.data.local.entity.UserEntity
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class UserRepository(private val userDao: UserDao) {

    fun observeUser(): Flow<UserEntity?> = userDao.observeUser()

    suspend fun getUser(): UserEntity? = userDao.getUser()

    suspend fun createUser(firstName: String, lastName: String) {
        userDao.insert(
            UserEntity(
                id = UUID.randomUUID().toString(),
                firstName = firstName.trim(),
                lastName = lastName.trim()
            )
        )
    }
}
