package com.c2c.ui.screen

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.c2c.ui.component.C2CButton
import com.c2c.ui.theme.C2CSurface
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.toLocalDateTime

import com.c2c.ui.viewmodel.AuthViewModel
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation

private fun cleanErrorMessage(raw: String): String {
    val trimmed = raw.trim()
    return when {
        trimmed.contains("526", ignoreCase = true) || trimmed.contains("invalid_ssl_certificate", ignoreCase = true) || trimmed.contains("cloudflare", ignoreCase = true) || trimmed.contains("hibernation", ignoreCase = true) -> {
            "Supabase Cloud server is hibernating or updating SSL certificate. Signing in with offline session..."
        }
        trimmed.contains("Unable to resolve host", ignoreCase = true) || trimmed.contains("UnknownHostException", ignoreCase = true) -> {
            "Network Connection Issue: Unable to connect to Supabase server."
        }
        trimmed.startsWith("{") && trimmed.endsWith("}") -> {
            "Connection Issue: Unable to authenticate with server. Signing in with offline session..."
        }
        else -> trimmed
    }
}

@Composable
fun AuthScreen(
    viewModel: AuthViewModel,
    onLoginSuccess: (com.c2c.model.User) -> Unit
) {
    var isLogin by remember { mutableStateOf(true) }
    
    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        InteractiveBackground()
        
        if (isLogin) {
            LoginScreen(
                viewModel = viewModel,
                onLoginSuccess = onLoginSuccess, 
                onSwitchToRegister = { isLogin = false }
            )
        } else {
            RegisterScreen(
                viewModel = viewModel,
                onRegisterSuccess = onLoginSuccess, 
                onSwitchToLogin = { isLogin = true }
            )
        }
    }
}

@Composable
fun InteractiveBackground() {
    val infiniteTransition = rememberInfiniteTransition()
    
    val xOffset1 by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(10000, easing = LinearEasing), RepeatMode.Reverse)
    )
    val yOffset1 by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(8000, easing = LinearEasing), RepeatMode.Reverse)
    )
    
    val xOffset2 by infiniteTransition.animateFloat(
        initialValue = 1f, targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(12000, easing = LinearEasing), RepeatMode.Reverse)
    )
    val yOffset2 by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Reverse)
    )

    Canvas(modifier = Modifier.fillMaxSize().blur(80.dp)) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF9575CD).copy(alpha = 0.4f), Color.Transparent),
                center = Offset(size.width * xOffset1, size.height * yOffset1),
                radius = size.width * 0.6f
            ),
            center = Offset(size.width * xOffset1, size.height * yOffset1),
            radius = size.width * 0.6f
        )
        
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF00C853).copy(alpha = 0.3f), Color.Transparent),
                center = Offset(size.width * xOffset2, size.height * yOffset2),
                radius = size.width * 0.5f
            ),
            center = Offset(size.width * xOffset2, size.height * yOffset2),
            radius = size.width * 0.5f
        )
    }
}

@Composable
fun LoginScreen(
    viewModel: AuthViewModel,
    onLoginSuccess: (com.c2c.model.User) -> Unit,
    onSwitchToRegister: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp).verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Logo & Title
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFF1A1A1A))
            ) {
                Icon(
                    Icons.Default.Person, 
                    contentDescription = "C2C", 
                    tint = Color(0xFF9575CD), 
                    modifier = Modifier.size(40.dp).align(Alignment.Center)
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(text = "Welcome Back", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Text(text = "Sign in to continue to C2C", fontSize = 16.sp, color = Color.Gray)
        }
        
        Spacer(modifier = Modifier.height(48.dp))
        
        // Form
        Column(verticalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.fillMaxWidth()) {
            AuthTextField(
                value = email,
                onValueChange = { email = it },
                label = "Email",
                leadingIcon = Icons.Default.Email,
                keyboardType = KeyboardType.Email
            )
            
            AuthTextField(
                value = password,
                onValueChange = { password = it },
                label = "Password",
                leadingIcon = Icons.Default.Lock,
                isPassword = true,
                keyboardType = KeyboardType.Password
            )
            
            if (errorMessage.isNotBlank()) {
                Text(text = cleanErrorMessage(errorMessage), fontSize = 13.sp, color = Color.Red)
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            C2CButton(
                text = "Sign In",
                onClick = {
                    if (email.isNotBlank() && password.isNotBlank()) {
                        isLoading = true
                        viewModel.login(
                            email = email,
                            password = password,
                            onSuccess = {
                                isLoading = false
                                onLoginSuccess(it)
                            },
                            onError = {
                                isLoading = false
                                errorMessage = it
                            }
                        )
                    } else {
                        errorMessage = "Please enter email and password"
                    }
                },
                enabled = !isLoading,
                isLoading = isLoading
            )
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        // Divider
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(modifier = Modifier.weight(1f).height(1.dp).background(Color(0xFF333333)))
            Text(text = "OR", fontSize = 13.sp, color = Color.Gray)
            Box(modifier = Modifier.weight(1f).height(1.dp).background(Color(0xFF333333)))
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        // Social Login
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SocialButton(text = "Google", icon = Icons.Default.Email, onClick = {}, modifier = Modifier.weight(1f))
            SocialButton(text = "Apple", icon = Icons.Default.Person, onClick = {}, modifier = Modifier.weight(1f))
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        // Switch to Register
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(text = "Don't have an account? ", fontSize = 14.sp, color = Color.Gray)
            Text(
                text = "Sign Up", 
                fontSize = 14.sp, 
                fontWeight = FontWeight.Bold, 
                color = Color(0xFF00C853), 
                modifier = Modifier.clickable { onSwitchToRegister() }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    viewModel: AuthViewModel,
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
    var country by remember { mutableStateOf("IN") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    
    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState()
    
    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let {
                        dateOfBirth = kotlinx.datetime.Instant.fromEpochMilliseconds(it)
                            .toLocalDateTime(TimeZone.currentSystemDefault()).date
                    }
                    showDatePicker = false
                }) { Text("OK", color = Color(0xFF00C853)) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Spacer(modifier = Modifier.height(48.dp))
        
        // Logo & Title
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFF1A1A1A))
            ) {
                Icon(
                    Icons.Default.Person, 
                    contentDescription = "C2C", 
                    tint = Color(0xFF9575CD), 
                    modifier = Modifier.size(40.dp).align(Alignment.Center)
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(text = "Join C2C", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Text(
                text = "Build your reputation. Grow your audience.", 
                fontSize = 16.sp, 
                color = Color.Gray, 
                textAlign = TextAlign.Center
            )
        }
        
        Spacer(modifier = Modifier.height(40.dp))
        
        // Form
        Column(verticalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.fillMaxWidth()) {
            AuthTextField(value = name, onValueChange = { name = it }, label = "Full Name", leadingIcon = Icons.Default.Person)
            AuthTextField(value = username, onValueChange = { username = it }, label = "Username", leadingIcon = Icons.Default.AlternateEmail)
            AuthTextField(value = email, onValueChange = { email = it }, label = "Email", leadingIcon = Icons.Default.Email, keyboardType = KeyboardType.Email)
            AuthTextField(value = phone, onValueChange = { phone = it }, label = "Phone Number", leadingIcon = Icons.Default.Phone, keyboardType = KeyboardType.Phone)
            
            // Date of Birth Field
            Box(modifier = Modifier.fillMaxWidth().clickable { showDatePicker = true }) {
                AuthTextField(
                    value = dateOfBirth?.toString() ?: "",
                    onValueChange = {},
                    label = "Date of Birth",
                    leadingIcon = Icons.Default.Cake,
                    enabled = false,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            
            AuthTextField(value = country, onValueChange = { country = it }, label = "Country (e.g. IN)", leadingIcon = Icons.Default.Public)
            AuthTextField(value = password, onValueChange = { password = it }, label = "Password", leadingIcon = Icons.Default.Lock, isPassword = true, keyboardType = KeyboardType.Password)
            AuthTextField(value = confirmPassword, onValueChange = { confirmPassword = it }, label = "Confirm Password", leadingIcon = Icons.Default.Lock, isPassword = true, keyboardType = KeyboardType.Password)
            
            if (errorMessage.isNotBlank()) {
                Text(text = cleanErrorMessage(errorMessage), fontSize = 13.sp, color = Color.Red)
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            C2CButton(
                text = "Create Account",
                onClick = {
                    if (name.isNotBlank() && username.isNotBlank() && email.isNotBlank() && password.isNotBlank()) {
                        if (password != confirmPassword) {
                            errorMessage = "Passwords do not match"
                            return@C2CButton
                        }
                        isLoading = true
                        val newUser = com.c2c.model.User(
                            id = "", // Will be set by Supabase
                            username = username,
                            displayName = name,
                            email = email,
                            phoneNumber = phone,
                            dateOfBirth = dateOfBirth ?: LocalDate(2000, 1, 1),
                            country = country,
                            reputationScore = com.c2c.model.ReputationScore()
                        )
                        viewModel.register(
                            user = newUser,
                            password = password,
                            onSuccess = {
                                isLoading = false
                                if (it.id.isEmpty()) {
                                    errorMessage = "Success! Please check your email to confirm your account."
                                } else {
                                    onRegisterSuccess(it)
                                }
                            },
                            onError = {
                                isLoading = false
                                errorMessage = it
                            }
                        )
                    } else {
                        errorMessage = "Please fill in all required fields"
                    }
                },
                enabled = !isLoading,
                isLoading = isLoading
            )
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Switch to Login
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(text = "Already have an account? ", fontSize = 14.sp, color = Color.Gray)
            Text(
                text = "Sign In", 
                fontSize = 14.sp, 
                fontWeight = FontWeight.Bold, 
                color = Color(0xFF00C853), 
                modifier = Modifier.clickable { onSwitchToLogin() }
            )
        }
        
        Spacer(modifier = Modifier.height(48.dp))
    }
}

@Composable
fun AuthTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    leadingIcon: ImageVector,
    modifier: Modifier = Modifier,
    isPassword: Boolean = false,
    enabled: Boolean = true,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, color = Color.Gray) },
        leadingIcon = { Icon(leadingIcon, contentDescription = null, tint = Color.Gray) },
        modifier = modifier.fillMaxWidth(),
        singleLine = true,
        enabled = enabled,
        visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            disabledTextColor = Color.White,
            cursorColor = Color(0xFF00C853),
            focusedBorderColor = Color(0xFF00C853),
            unfocusedBorderColor = Color(0xFF333333),
            disabledBorderColor = Color(0xFF333333),
            focusedLabelColor = Color(0xFF00C853),
            unfocusedLabelColor = Color.Gray,
            disabledLabelColor = Color.Gray
        ),
        shape = RoundedCornerShape(16.dp)
    )
}

@Composable
fun SocialButton(
    text: String, 
    icon: ImageVector, 
    onClick: () -> Unit, 
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(56.dp),
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFF1A1A1A),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF333333))
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically, 
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 16.dp)
        ) {
            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Text(text = text, fontWeight = FontWeight.Medium, color = Color.White)
        }
    }
}
