package com.c2c

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.c2c.ui.navigation.AppNavHost
import com.c2c.ui.theme.C2CTheme
import com.c2c.model.User
import com.c2c.util.AudioPlayer

@Composable
fun C2CApp(
    currentUser: User?,
    audioPlayer: AudioPlayer,
    onLoginSuccess: (User) -> Unit,
    onLogout: () -> Unit
) {
    C2CTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            AppNavHost(
                currentUser = currentUser,
                audioPlayer = audioPlayer,
                onLoginSuccess = onLoginSuccess,
                onLogout = onLogout
            )
        }
    }
}