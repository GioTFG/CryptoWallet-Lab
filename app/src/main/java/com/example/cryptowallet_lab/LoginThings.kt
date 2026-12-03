package com.example.cryptowallet_lab

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.cryptowallet_lab.ui.theme.CryptoWalletLabTheme

class LoginViewModel(
    val onSuccess: (username: String, password: String) -> Unit,
    val onFailure: (errorMessage: String) -> Unit,
) {
    fun onLogin(username: String, password: String) {

    }
}

@Composable
fun LoginScreen(
    modifier: Modifier = Modifier,
    onLogin: (String, String) -> Unit,
) {
    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxSize(),
    ) {
        val usernameState = rememberTextFieldState()
        val passwordState = rememberTextFieldState()

        Text("Welcome to CryptoWallet!")
        Text("Login to your account here")
        OutlinedTextField(
            state = usernameState,
            label = { Text("Username") },
            lineLimits = TextFieldLineLimits.SingleLine,
        )
        OutlinedTextField(
            state = passwordState,
            label = { Text("Password") },
            lineLimits = TextFieldLineLimits.SingleLine,
        )
        ElevatedButton(
            onClick = {
                onLogin(
                    usernameState.text.toString().trim(),
                    passwordState.text.toString().trim()
                )
            },
            enabled = usernameState.text.isNotBlank() && passwordState.text.isNotBlank(),
        ) { Text("Login") }
    }
}


@Preview(showBackground = true)
@Composable
fun LoginScreenPreview() {
    CryptoWalletLabTheme {
        LoginScreen(
            modifier = Modifier.fillMaxSize(),
            onLogin = { _, _ -> }
        )
    }
}