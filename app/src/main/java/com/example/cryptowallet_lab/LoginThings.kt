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
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cryptowallet_lab.ui.theme.CryptoWalletLabTheme
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

data class LoginUiState(
    val loading: Boolean = false,
    val errorMessage: String? = null,
)

class LoginViewModel(
    val repo: CryptoRepository,
    val onSuccess: (username: String, token: String) -> Unit,
    val onFailure: (errorMessage: String) -> Unit,
) : ViewModel() {
    var uiState = LoginUiState()
        private set
    var token: String? = null

    fun onLogin(username: String, password: String) {
        viewModelScope.launch {
            uiState = uiState.copy(loading = true, errorMessage = null)
            try {
                val session = repo.getSession(username, password)
                when (session) {
                    null -> {
                        uiState = uiState.copy(
                            loading = false,
                            errorMessage = "Server responded with empty session"
                        )
                        onFailure("Server responded with empty session")
                    }

                    else -> {
                        uiState = uiState.copy(
                            loading = false,
                            errorMessage = null,
                        )
                        token = session.token
                        onSuccess(username, token!!) // Lo setto subito sopra
                    }
                }
            } catch (e: HttpException) {
                uiState = uiState.copy(
                    loading = false,
                    errorMessage = when (e.code()) {
                        400 -> "Error 400: Missing fields"
                        401 -> "Error 401: Wrong credentials"
                        else -> "Error: Something went wrong with your request, retry"
                    }
                )

                onFailure(uiState.errorMessage!!) // Lo setto subito sopra
            } catch (e: IOException) {
                uiState = uiState.copy(
                    loading = false,
                    errorMessage = "Could not connect to server. Is it running?",
                )
                onFailure(uiState.errorMessage!!) // Lo setto subito sopra
            }
        }
    }
}

@Composable
fun LoginScreen( //TODO: Implementa view model. Crea coso caricamento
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