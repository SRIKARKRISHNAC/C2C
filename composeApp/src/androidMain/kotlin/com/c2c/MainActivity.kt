package com.c2c

import android.os.Bundle
import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.c2c.ui.navigation.AppNavHost
import com.c2c.ui.theme.C2CTheme
import com.c2c.model.User
import com.c2c.util.AndroidAudioPlayer
import com.c2c.repository.SupabaseModule
import io.github.jan.supabase.gotrue.handleDeeplinks

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        // Handle deep link from launch intent
        SupabaseModule.client.handleDeeplinks(intent)
        
        val audioPlayer = AndroidAudioPlayer(this)
        setContent {
            C2CTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    var currentUser by remember { mutableStateOf<User?>(null) }
                    
                    AppNavHost(
                        currentUser = currentUser,
                        audioPlayer = audioPlayer,
                        onLoginSuccess = { user ->
                            currentUser = user
                        },
                        onLogout = {
                            currentUser = null
                        }
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        // Handle deep link when app is already running
        SupabaseModule.client.handleDeeplinks(intent)
    }
}