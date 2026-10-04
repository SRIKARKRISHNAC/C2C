package com.c2c.repository

object RepositoryProvider {
    val userRepository: UserRepository = MockUserRepository()
    val postRepository: PostRepository = MockPostRepository()
    // Other repositories can be added here as they are implemented
}
