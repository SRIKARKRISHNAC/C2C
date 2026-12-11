package com.c2c.repository

import com.c2c.model.ChatParticipant
import com.c2c.model.User
import kotlinx.coroutines.flow.StateFlow

class FirebaseAuthRepository(
    private val delegate: SupabaseUserRepository = SupabaseUserRepository()
) : UserRepository {

    override val currentUser: StateFlow<User?> = delegate.currentUser

    override suspend fun register(user: User, password: String): Result<User> {
        return delegate.register(user, password)
    }

    override suspend fun login(email: String, password: String): Result<User> {
        return delegate.login(email, password)
    }

    override suspend fun logout() {
        delegate.logout()
    }

    override suspend fun updateProfile(user: User): Result<User> {
        return delegate.updateProfile(user)
    }

    override suspend fun followUser(targetUserId: String): Result<Unit> {
        return delegate.followUser(targetUserId)
    }

    override suspend fun unfollowUser(targetUserId: String): Result<Unit> {
        return delegate.unfollowUser(targetUserId)
    }

    override fun getUser(userId: String): Result<User> {
        return delegate.getUser(userId)
    }

    override fun searchUsers(query: String): Result<List<User>> {
        return delegate.searchUsers(query)
    }

    override suspend fun getChatParticipants(): Result<List<ChatParticipant>> {
        return delegate.getChatParticipants()
    }
}
