package io.github.haku47.fuwari.ui.screens.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.haku47.fuwari.ui.components.FuwaMascot
import io.github.haku47.fuwari.ui.components.Fuwari3DButton
import io.github.haku47.fuwari.ui.components.Fuwari3DCard
import io.github.haku47.fuwari.ui.components.MascotMood
import io.github.haku47.fuwari.ui.theme.FuwariTheme

@Composable
fun AuthScreen(
    uiState: AuthUiState,
    onSwitchMode: (AuthMode) -> Unit,
    onLogin: (String, String) -> Unit,
    onRegister: (String, String, String, String, String, String) -> Unit,
    onLookupQuestion: (String) -> Unit,
    onResetPassword: (String, String, String, String) -> Unit,
    onContinueAsGuest: () -> Unit
) {
    val colors = FuwariTheme.colors
    val isId = uiState.isIndonesian

    var identifier by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var securityQuestion by remember {
        mutableStateOf(if (isId) "Apa kota kelahiranmu?" else "What is your birth city?")
    }
    var securityAnswer by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        FuwaMascot(mood = MascotMood.HAPPY, size = 84.dp)
        Spacer(Modifier.height(10.dp))
        Text(
            text = "Fuwari (ふわり)",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
            color = colors.textPrimary
        )
        Text(
            text = if (isId) "Komunitas Belajar Bahasa Jepang Open-Source" else "Open-Source Japanese Learning Community",
            style = MaterialTheme.typography.bodySmall,
            color = colors.textSecondary,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(18.dp))

        // Mode Switcher (Login / Register)
        if (uiState.mode != AuthMode.FORGOT_PASSWORD) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val tabs = listOf(
                    AuthMode.LOGIN to (if (isId) "Masuk" else "Login"),
                    AuthMode.REGISTER to (if (isId) "Daftar" else "Register")
                )
                tabs.forEach { (mode, label) ->
                    val selected = uiState.mode == mode
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) colors.skyPrimary else colors.surfaceCard,
                        border = BorderStroke(1.5.dp, if (selected) colors.skyPrimary else colors.cardBorder),
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onSwitchMode(mode) }
                    ) {
                        Text(
                            text = label,
                            color = if (selected) Color.White else colors.textPrimary,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 11.dp)
                        )
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
        }

        Fuwari3DCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (uiState.mode) {
                    AuthMode.LOGIN -> {
                        OutlinedTextField(
                            value = identifier,
                            onValueChange = { identifier = it },
                            label = { Text(if (isId) "Email atau Username" else "Email or Username") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        PasswordField(
                            value = password,
                            onValueChange = { password = it },
                            label = if (isId) "Password" else "Password",
                            visible = showPassword,
                            onToggleVisibility = { showPassword = !showPassword }
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(onClick = { onSwitchMode(AuthMode.FORGOT_PASSWORD) }) {
                                Text(
                                    text = if (isId) "Lupa Password?" else "Forgot Password?",
                                    color = colors.skyPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    AuthMode.REGISTER -> {
                        OutlinedTextField(
                            value = username,
                            onValueChange = { username = it },
                            label = { Text(if (isId) "Username (min. 3 karakter)" else "Username (min. 3 chars)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("Email") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            modifier = Modifier.fillMaxWidth()
                        )
                        PasswordField(
                            value = password,
                            onValueChange = { password = it },
                            label = if (isId) "Password (min. 6 karakter)" else "Password (min. 6 chars)",
                            visible = showPassword,
                            onToggleVisibility = { showPassword = !showPassword }
                        )
                        PasswordField(
                            value = confirmPassword,
                            onValueChange = { confirmPassword = it },
                            label = if (isId) "Konfirmasi Password" else "Confirm Password",
                            visible = showPassword,
                            onToggleVisibility = { showPassword = !showPassword }
                        )
                        OutlinedTextField(
                            value = securityQuestion,
                            onValueChange = { securityQuestion = it },
                            label = { Text(if (isId) "Pertanyaan Keamanan (Lupa Password)" else "Security Question (Recovery)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = securityAnswer,
                            onValueChange = { securityAnswer = it },
                            label = { Text(if (isId) "Jawaban Keamanan" else "Security Answer") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    AuthMode.FORGOT_PASSWORD -> {
                        Text(
                            text = if (isId) "Reset Password Akun" else "Reset Account Password",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = colors.textPrimary
                        )
                        OutlinedTextField(
                            value = identifier,
                            onValueChange = { identifier = it },
                            label = { Text(if (isId) "Email atau Username" else "Email or Username") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (uiState.recoveryQuestion == null) {
                            Fuwari3DButton(
                                onClick = { onLookupQuestion(identifier) },
                                enabled = !uiState.isLoading,
                                containerColor = colors.skyPrimary,
                                shadowColor = colors.skyShadow,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(if (isId) "CARI PERTANYAAN KEAMANAN" else "FIND SECURITY QUESTION")
                            }
                        } else {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = colors.skyContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = uiState.recoveryQuestion,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.skyPrimary,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                            OutlinedTextField(
                                value = securityAnswer,
                                onValueChange = { securityAnswer = it },
                                label = { Text(if (isId) "Jawaban Keamanan" else "Security Answer") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            PasswordField(
                                value = password,
                                onValueChange = { password = it },
                                label = if (isId) "Password Baru" else "New Password",
                                visible = showPassword,
                                onToggleVisibility = { showPassword = !showPassword }
                            )
                            PasswordField(
                                value = confirmPassword,
                                onValueChange = { confirmPassword = it },
                                label = if (isId) "Konfirmasi Password Baru" else "Confirm New Password",
                                visible = showPassword,
                                onToggleVisibility = { showPassword = !showPassword }
                            )
                            Fuwari3DButton(
                                onClick = { onResetPassword(identifier, securityAnswer, password, confirmPassword) },
                                enabled = !uiState.isLoading,
                                containerColor = colors.matchaPrimary,
                                shadowColor = colors.matchaShadow,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(if (isId) "SIMPAN PASSWORD BARU" else "SAVE NEW PASSWORD")
                            }
                        }
                        TextButton(
                            onClick = { onSwitchMode(AuthMode.LOGIN) },
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        ) {
                            Text(
                                text = if (isId) "Kembali ke Masuk" else "Back to Login",
                                color = colors.textSecondary
                            )
                        }
                    }
                }

                uiState.errorMessage?.let { err ->
                    Text(
                        text = err,
                        color = colors.coralPrimary,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold
                    )
                }

                uiState.successMessage?.let { msg ->
                    Text(
                        text = msg,
                        color = colors.matchaPrimary,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (uiState.mode == AuthMode.LOGIN) {
                    Fuwari3DButton(
                        onClick = { onLogin(identifier, password) },
                        enabled = !uiState.isLoading,
                        containerColor = colors.skyPrimary,
                        shadowColor = colors.skyShadow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (isId) "MASUK" else "LOGIN")
                    }
                } else if (uiState.mode == AuthMode.REGISTER) {
                    Fuwari3DButton(
                        onClick = {
                            onRegister(
                                username,
                                email,
                                password,
                                confirmPassword,
                                securityQuestion,
                                securityAnswer
                            )
                        },
                        enabled = !uiState.isLoading,
                        containerColor = colors.matchaPrimary,
                        shadowColor = colors.matchaShadow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (isId) "DAFTAR AKUN" else "CREATE ACCOUNT")
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        TextButton(onClick = onContinueAsGuest, enabled = !uiState.isLoading) {
            Text(
                text = if (isId) "Lanjut sebagai Tamu (100% Offline)" else "Continue as Guest (100% Offline)",
                color = colors.textSecondary,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun PasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    visible: Boolean,
    onToggleVisibility: () -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        trailingIcon = {
            IconButton(onClick = onToggleVisibility) {
                Icon(
                    imageVector = if (visible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                    contentDescription = "Toggle password"
                )
            }
        },
        modifier = Modifier.fillMaxWidth()
    )
}
