package com.c2c.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.c2c.model.User
import com.c2c.repository.UserRepository
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AuthViewModel(private val repository: UserRepository) : ViewModel() {
    val currentUser: StateFlow<User?> = repository.currentUser

    fun register(user: User, password: String, onSuccess: (User) -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            repository.register(user, password).onSuccess {
                onSuccess(it)
            }.onFailure {
                onError(it.message ?: "Registration failed")
            }
        }
    }

    fun login(email: String, password: String, onSuccess: (User) -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            repository.login(email, password).onSuccess {
                onSuccess(it)
            }.onFailure {
                onError(it.message ?: "Login failed")
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
        }
    }

    fun updateProfile(user: User, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            repository.updateProfile(user)
            onComplete()
        }
    }
}
