
package com.example.smartsubstation.auth

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AuthScreen(
    authManager: AuthManager,
    onLoginSuccess: () -> Unit
) {
    val context = LocalContext.current
    val authManager = remember {
        AuthManager(context)
    }

    var isRegistration by remember { mutableStateOf(false) }

    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var fullName by remember { mutableStateOf("") }

    var message by remember { mutableStateOf("") }
    var registeredUsername by remember { mutableStateOf("") }
    var registeredPassword by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "SmartSubstation",
            fontSize = 28.sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = if (isRegistration) {
                "Реєстрація оператора"
            } else {
                "Авторизація оператора"
            },
            fontSize = 20.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        if (isRegistration) {
            OutlinedTextField(
                value = fullName,
                onValueChange = { fullName = it },
                label = { Text("Повне ім'я") },
                modifier = Modifier.fillMaxWidth()
            )
        }

        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Логін") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Пароль") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )

        if (isRegistration) {
            OutlinedTextField(
                value = confirmPassword,
                onValueChange = { confirmPassword = it },
                label = { Text("Підтвердження пароля") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                message = if (isRegistration) {
                    when {
                        fullName.isBlank() ||
                                username.isBlank() ||
                                password.isBlank() ||
                                confirmPassword.isBlank() ->
                            "Заповніть усі поля"

                        password != confirmPassword ->
                            "Паролі не збігаються"

                        password.length < 6 ->
                            "Пароль має містити мінімум 6 символів"

                        else -> {
                            registeredUsername = username.trim()
                            registeredPassword = password

                            isRegistration = false
                            username = ""
                            password = ""
                            confirmPassword = ""
                            fullName = ""

                            "Реєстрацію успішно виконано. Увійдіть."
                        }
                    }
                } else {
                    if (
                        username.trim() == registeredUsername &&
                        password == registeredPassword &&
                        registeredUsername.isNotEmpty()
                    ) {
                        if (authManager.login(username.trim(), password)) {
                            onLoginSuccess()
                            ""
                        } else {
                            "Помилка авторизації"
                        }
                    } else {
                        "Невірний логін або пароль"
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                if (isRegistration) "Зареєструватися"
                else "Увійти"
            )
        }

        TextButton(
            onClick = {
                isRegistration = !isRegistration
                message = ""
            }
        ) {
            Text(
                if (isRegistration) {
                    "Повернутися до авторизації"
                } else {
                    "Створити обліковий запис"
                }
            )
        }

        if (message.isNotEmpty()) {
            Text(
                text = message,
                modifier = Modifier.padding(top = 8.dp),
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
