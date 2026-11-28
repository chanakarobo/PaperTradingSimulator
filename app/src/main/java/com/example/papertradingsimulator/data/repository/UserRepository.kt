package com.example.papertradingsimulator.data.repository

import com.example.papertradingsimulator.data.local.dao.UserDao
import com.example.papertradingsimulator.data.local.entity.UserEntity
import com.example.papertradingsimulator.domain.HashedPassword
import com.example.papertradingsimulator.domain.PasswordHasher
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.util.UUID

class UserRepository(
    private val userDao: UserDao,
    // Hashing is deliberately slow, so it runs off the main thread.
    private val hashingDispatcher: CoroutineDispatcher = Dispatchers.Default
) {

    fun observeUser(): Flow<UserEntity?> = userDao.observeUser()

    // False for a new install, and for an old account that has no password yet.
    suspend fun isRegistered(): Boolean = !userDao.getUser()?.passwordHash.isNullOrEmpty()

    suspend fun register(username: String, password: String) {
        val existing = userDao.getUser()
        if (existing != null && existing.passwordHash.isNotEmpty()) return

        val hashed = withContext(hashingDispatcher) { PasswordHasher.hash(password) }
        val user = UserEntity(
            // An old account keeps its ID, and with it its trades.
            id = existing?.id ?: UUID.randomUUID().toString(),
            username = username.trim(),
            passwordHash = hashed.hash,
            passwordSalt = hashed.salt
        )
        if (existing == null) userDao.insert(user) else userDao.update(user)
    }

    suspend fun login(username: String, password: String): Boolean {
        val user = userDao.getUser() ?: return false
        if (user.passwordHash.isEmpty() ||
            !user.username.equals(username.trim(), ignoreCase = true)
        ) {
            return false
        }
        return withContext(hashingDispatcher) {
            PasswordHasher.verify(password, HashedPassword(user.passwordHash, user.passwordSalt))
        }
    }
}
