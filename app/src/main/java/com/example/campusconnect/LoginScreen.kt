package com.example.campusconnect

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.campusconnect.ui.theme.CampusConnectTheme

@Composable
fun LoginScreen(
    onLogin: (String, String) -> Unit, // Changed to accept credentials
    onSignUp: () -> Unit,
    onContinueWithGoogle: () -> Unit,
    loginError: Boolean = false // New parameter to show error
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var visible by remember { mutableStateOf(false) }
    
    LaunchedEffect(Unit) {
        visible = true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(800)) + slideInVertically(tween(800)) { it / 2 }
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Default.AccountCircle,
                    contentDescription = "University Icon",
                    modifier = Modifier.size(64.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(text = "Welcome Back!", style = MaterialTheme.typography.headlineMedium)
                Text(
                    text = "Log in to discover and connect with campus clubs.",
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 32.dp)
                )
                Spacer(modifier = Modifier.height(32.dp))
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("University Email") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    isError = loginError
                )
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    singleLine = true,
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    trailingIcon = {
                        val image = if (passwordVisible)
                            Icons.Filled.Visibility
                        else Icons.Filled.VisibilityOff

                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(imageVector = image, "toggle password visibility")
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    isError = loginError
                )
                
                if (loginError) {
                    Text(
                        text = "Invalid email or password",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.align(Alignment.Start).padding(top = 4.dp)
                    )
                }

                TextButton(onClick = { /* Handle forgot password */ }, modifier = Modifier.align(Alignment.End)) {
                    Text("Forgot Password?")
                }
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = { onLogin(email, password) }, modifier = Modifier.fillMaxWidth()) {
                    Text("Log In")
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text("OR")
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedButton(onClick = onContinueWithGoogle, modifier = Modifier.fillMaxWidth()) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Google Icon",
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Continue with Google")
                }
                Spacer(modifier = Modifier.height(32.dp))
                Row {
                    Text("Don't have an account? ")
                    TextButton(onClick = onSignUp) {
                        Text("Sign Up")
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LoginScreenPreview() {
    CampusConnectTheme {
        LoginScreen({ _, _ -> }, {}, {})
    }
}
