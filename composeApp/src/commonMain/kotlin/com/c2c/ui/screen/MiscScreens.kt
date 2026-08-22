package com.c2c.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.c2c.model.Post
import com.c2c.ui.component.C2CTopAppBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(onBackClick: () -> Unit) {
    Scaffold(
        containerColor = Color.Black,
        topBar = {
            C2CTopAppBar(
                title = "Search",
                showBackButton = true,
                onBackClick = onBackClick,
                onNotificationsClick = null,
                onProfileClick = null
            )
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding).background(Color.Black), contentAlignment = Alignment.Center) {
            Text("Search Screen - Coming Soon", color = Color.White)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatePostScreen(onBackClick: () -> Unit) {
    Scaffold(
        containerColor = Color.Black,
        topBar = {
            C2CTopAppBar(
                title = "Create Post",
                showBackButton = true,
                onBackClick = onBackClick,
                onNotificationsClick = null,
                onProfileClick = null
            )
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding).background(Color.Black), contentAlignment = Alignment.Center) {
            Text("Create Post Screen - Coming Soon", color = Color.White)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostDetailScreen(post: Post, onBackClick: () -> Unit) {
    Scaffold(
        containerColor = Color.Black,
        topBar = {
            C2CTopAppBar(
                title = "Post Detail",
                showBackButton = true,
                onBackClick = onBackClick,
                onNotificationsClick = null,
                onProfileClick = null
            )
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding).background(Color.Black), contentAlignment = Alignment.Center) {
            Text("Post Detail for ${post.id} - Coming Soon", color = Color.White)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(onBackClick: () -> Unit, onLogout: () -> Unit) {
    Scaffold(
        containerColor = Color.Black,
        topBar = {
            C2CTopAppBar(
                title = "Settings",
                showBackButton = true,
                onBackClick = onBackClick,
                onNotificationsClick = null,
                onProfileClick = null
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).background(Color.Black).padding(16.dp)) {
            Button(
                onClick = onLogout,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
            ) {
                Text("Logout", color = Color.White)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(onBackClick: () -> Unit) {
    Scaffold(
        containerColor = Color.Black,
        topBar = {
            C2CTopAppBar(
                title = "Edit Profile",
                showBackButton = true,
                onBackClick = onBackClick,
                onNotificationsClick = null,
                onProfileClick = null
            )
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding).background(Color.Black), contentAlignment = Alignment.Center) {
            Text("Edit Profile Screen - Coming Soon", color = Color.White)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(onBackClick: () -> Unit) {
    Scaffold(
        containerColor = Color.Black,
        topBar = {
            C2CTopAppBar(
                title = "Notifications",
                showBackButton = true,
                onBackClick = onBackClick,
                onNotificationsClick = null,
                onProfileClick = null
            )
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding).background(Color.Black), contentAlignment = Alignment.Center) {
            Text("Notifications Screen - Coming Soon", color = Color.White)
        }
    }
}