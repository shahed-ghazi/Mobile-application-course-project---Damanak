package com.damanak.app.data.repository

import com.damanak.app.data.local.dao.UserDao
import com.damanak.app.data.local.entity.User
import kotlinx.coroutines.flow.Flow

class UserRepository(private val userDao: UserDao) {
    suspend fun insert(user: User) {
        userDao.insert(user)
    }

    suspend fun update(user: User) {
        userDao.update(user)
    }

    fun getUser(userId: String): Flow<User?> {
        return userDao.getUser(userId)
    }

    suspend fun getByEmail(email: String): User? {
        return userDao.getByEmail(email)
    }
}
