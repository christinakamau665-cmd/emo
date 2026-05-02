package com.emobilis.app.ui.auth

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import androidx.lifecycle.viewmodel.compose.viewModel
import com.emobilis.app.ui.theme.EmobilisPrimary
import com.emobilis.app.viewmodel.AuthState
import com.emobilis.app.viewmodel.AuthViewModel

@Composable
fun LoginScreen(
    onLoginSuccess: (String) -> Unit,
    onNavigateToRegister: () -> Unit,
    vm: AuthViewModel = viewModel()
) {
    var email          by remember { mutableStateOf("") }
    var password       by remember { mutableStateOf("") }
    var showPassword   by remember { mutableStateOf(false) }
    val state          by vm.authState.collectAsState()

    val deepMaroon = Color(0xFF3B0A2A)
    val richPurple = Color(0xFF6D1B6D)
    val midPink    = Color(0xFFB5326F)
    val gold       = Color(0xFFFFCC00)

    LaunchedEffect(state) {
        if (state is AuthState.Success) {
            onLoginSuccess((state as AuthState.Success).role)
            vm.resetState()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(deepMaroon, richPurple, midPink)))
    ) {
        // Decorative blobs
        Canvas(Modifier.fillMaxSize()) {
            drawCircle(Color(0xFF9575CD).copy(alpha = 0.3f), 160f, Offset(50f, 200f))
            drawCircle(Color(0xFFFF80AB).copy(alpha = 0.25f), 120f, Offset(size.width - 30f, size.height * 0.6f))
        }

        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(48.dp))

            // Sun + branding
            Box(
                modifier = Modifier.size(80.dp).background(gold.copy(0.15f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier.size(56.dp).background(
                        Brush.radialGradient(listOf(Color(0xFFFFEE58), gold)), CircleShape
                    )
                )
            }
            Spacer(Modifier.height(12.dp))
            Text("EMOBILIS", style = MaterialTheme.typography.headlineLarge.copy(
                fontWeight = FontWeight.ExtraBold, color = Color.White, letterSpacing = 6.sp
            ))
            Text("AWARD WINNING SCHOOL", style = MaterialTheme.typography.bodyMedium.copy(
                color = Color.White.copy(0.75f), letterSpacing = 2.sp
            ))
            Text("School Management System", style = MaterialTheme.typography.bodySmall.copy(
                color = gold.copy(0.85f)
            ))

            Spacer(Modifier.height(32.dp))

            // Login Card
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(28.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text("Sign In", style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold, color = richPurple
                    ))
                    Text("Access your student or staff portal", style = MaterialTheme.typography.bodySmall.copy(
                        color = Color(0xFF6B7280)
                    ))

                    OutlinedTextField(
                        value = email, onValueChange = { email = it },
                        label = { Text("Email Address") },
                        leadingIcon = { Icon(Icons.Default.Email, null, tint = richPurple) },
                        modifier = Modifier.fillMaxWidth(), singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = richPurple, focusedLabelColor = richPurple)
                    )

                    OutlinedTextField(
                        value = password, onValueChange = { password = it },
                        label = { Text("Password") },
                        leadingIcon = { Icon(Icons.Default.Lock, null, tint = richPurple) },
                        trailingIcon = {
                            IconButton(onClick = { showPassword = !showPassword }) {
                                Icon(if (showPassword) Icons.Default.Visibility else Icons.Default.VisibilityOff, null, tint = richPurple)
                            }
                        },
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(), singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = richPurple, focusedLabelColor = richPurple)
                    )

                    // Error message
                    AnimatedVisibility(visible = state is AuthState.Error) {
                        if (state is AuthState.Error) {
                            Surface(color = Color(0xFFFFEBEE), shape = RoundedCornerShape(8.dp)) {
                                Row(Modifier.padding(10.dp)) {
                                    Icon(Icons.Default.Warning, null, modifier = Modifier.size(16.dp), tint = Color(0xFFC62828))
                                    Spacer(Modifier.width(6.dp))
                                    Text((state as AuthState.Error).message,
                                        style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFFC62828)))
                                }
                            }
                        }
                    }

                    Button(
                        onClick = {
                            if (email.isNotBlank() && password.isNotBlank()) vm.login(email, password)
                        },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        enabled = state !is AuthState.Loading,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = richPurple)
                    ) {
                        if (state is AuthState.Loading)
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White, strokeWidth = 2.5.dp)
                        else
                            Text("Sign In", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                    }

                    TextButton(onClick = {}, modifier = Modifier.align(Alignment.End)) {
                        Text("Forgot Password?", color = richPurple)
                    }

                    HorizontalDivider()

                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                        Text("New student? ", style = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFF6B7280)))
                        Text("Register Here",
                            style = MaterialTheme.typography.bodyMedium.copy(color = richPurple, fontWeight = FontWeight.Bold),
                            modifier = Modifier.clickable(onClick = onNavigateToRegister)
                        )
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
            Text("© ${java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)} Emobilis · Nairobi, Kenya",
                style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(0.5f), textAlign = TextAlign.Center))
            Spacer(Modifier.height(24.dp))
        }
    }
}
