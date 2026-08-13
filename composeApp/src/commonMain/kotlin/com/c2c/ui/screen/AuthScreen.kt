package com.c2c.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.c2c.ui.component.C2CButton
import com.c2c.ui.theme.C2CSurface
import kotlinx.datetime.LocalDate

@Composable
fun AuthScreen(
    onLoginSuccess: (com.c2c.model.User) -> Unit,
    onSwitchToRegister: () -> Unit,
    onSwitchToLogin: () -> Unit
) {
    var isLogin by remember { mutableStateOf(true) }
    
    if (isLogin) {
        LoginScreen(onLoginSuccess = onLoginSuccess, onSwitchToRegister = { isLogin = false })
    } else {
        RegisterScreen(onRegisterSuccess = onLoginSuccess, onSwitchToLogin = { isLogin = true })
    }
}

@Composable
fun LoginScreen(
    onLoginSuccess: (com.c2c.model.User) -> Unit,
    onSwitchToRegister: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    
    C2CSurface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Logo & Title
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Icon(Icons.Default.Person, contentDescription = "C2C", tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(40.dp).align(Alignment.Center))
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(text = "Welcome Back", fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Text(text = "Sign in to continue to C2C", fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            
            // Form
            Column(verticalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email or Phone") },
                    leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                    visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                
                if (errorMessage.isNotBlank()) {
                    Text(text = errorMessage, fontSize = 13.sp, color = MaterialTheme.colorScheme.error)
                }
                
                C2CButton(
                    text = "Sign In",
                    onClick = {
                        if (email.isNotBlank() && password.isNotBlank()) {
                            val mockUser = com.c2c.model.User(
                                id = "demo_user_1",
                                username = "alexcreator",
                                displayName = "Alex Chen",
                                email = email,
                                phoneNumber = "+1234567890",
                                dateOfBirth = LocalDate(1995, 6, 15),
                                country = "US",
                                bio = "Tech educator & builder 🚀",
                                avatarUrl = "https://api.dicebear.com/7.x/avataaars/svg?seed=alex",
                                reputationScore = com.c2c.model.ReputationScore(
                                    currentScore = 45_000,
                                    rank = com.c2c.model.CreatorRank.Gold
                                ),
                                followerCount = 12_500,
                                followingCount = 342,
                                postCount = 87,
                                isVerified = true,
                                isIdentityVerified = true
                            )
                            onLoginSuccess(mockUser)
                        } else {
                            errorMessage = "Please enter email and password"
                        }
                    },
                    enabled = !isLoading
                )
            }
            
            // Divider
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(modifier = Modifier.weight(1f).height(1.dp).background(MaterialTheme.colorScheme.outlineVariant))
                Text(text = "OR", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Box(modifier = Modifier.weight(1f).height(1.dp).background(MaterialTheme.colorScheme.outlineVariant))
            }
            
            // Social Login
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SocialButton(text = "Google", icon = Icons.Default.Email, onClick = {})
                SocialButton(text = "Apple", icon = Icons.Default.Person, onClick = {})
            }
            
            // Switch to Register
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(text = "Don't have an account? ", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(text = "Sign Up", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier
                    .clickable { onSwitchToRegister() }
                )
            }
        }
    }
}

@Composable
fun RegisterScreen(
    onRegisterSuccess: (com.c2c.model.User) -> Unit,
    onSwitchToLogin: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var dateOfBirth by remember { mutableStateOf<LocalDate?>(null) }
    var country by remember { mutableStateOf("US") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    
    val scrollState = rememberScrollState()

    C2CSurface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(scrollState).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Logo & Title
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Icon(Icons.Default.Person, contentDescription = "C2C", tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(40.dp).align(Alignment.Center))
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(text = "Join C2C", fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Text(text = "Build your reputation. Grow your audience.", fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            }
            
            // Form
            Column(verticalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Full Name") },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("Username") },
                    leadingIcon = { Icon(Icons.Default.AlternateEmail, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone Number") },
                    leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                
                // Date of Birth
                OutlinedTextField(
                    value = dateOfBirth?.toString() ?: "",
                    onValueChange = {},
                    label = { Text("Date of Birth") },
                    leadingIcon = { Icon(Icons.Default.Cake, contentDescription = null) },
                    readOnly = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { /* show date picker */ }
                )
                
                // Country Selector
                OutlinedTextField(
                    value = country,
                    onValueChange = { country = it },
                    label = { Text("Country") },
                    leadingIcon = { Icon(Icons.Default.Public, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                    visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                
                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it },
                    label = { Text("Confirm Password") },
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                    visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                
                if (errorMessage.isNotBlank()) {
                    Text(text = errorMessage, fontSize = 13.sp, color = MaterialTheme.colorScheme.error)
                }
                
                // Terms
                Text(
                    text = "By signing up, you agree to our Terms of Service, Privacy Policy, and Community Guidelines.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
                
                C2CButton(
                    text = "Create Account",
                    onClick = {
                        if (name.isNotBlank() && username.isNotBlank()) {
                            val newUser = com.c2c.model.User(
                                id = "user_${System.currentTimeMillis()}",
                                username = username,
                                displayName = name,
                                email = email,
                                phoneNumber = phone,
                                dateOfBirth = dateOfBirth ?: LocalDate(2000, 1, 1),
                                country = country,
                                reputationScore = com.c2c.model.ReputationScore()
                            )
                            onRegisterSuccess(newUser)
                        } else {
                            errorMessage = "Please fill in all fields"
                        }
                    },
                    enabled = !isLoading
                )
            }
            
            // Switch to Login
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(text = "Already have an account? ", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(text = "Sign In", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier
                    .clickable { onSwitchToLogin() }
                )
            }
        }
    }
}

@Composable
fun SocialButton(text: String, icon: ImageVector, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.width(150.dp).height(48.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        )
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
            Text(text = text, fontWeight = FontWeight.Medium)
        }
    }
}