package com.example.cryptowallet_lab

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

data class LoginUiState(
    val loading: Boolean = false,
    val errorMessage: String? = null,
)

class LoginViewModel(
    val repo: CryptoRepository,
) : ViewModel() {
    var uiState by mutableStateOf(LoginUiState())
        private set
    var token: String? = null

    fun onLogin(
        username: String,
        password: String,
        onSuccess: (username: String, token: String) -> Unit,
        onFailure: (errorMessage: String) -> Unit
    ) {
        Log.d(DEBUG_LOG_TAG, "Partito onLogin")
        viewModelScope.launch {
            uiState = uiState.copy(loading = true, errorMessage = null)
            try {
                val session = repo.getSession(username, password)
                when (session) {
                    null -> {
                        Log.d(DEBUG_LOG_TAG, "Sessione nulla")
                        uiState = uiState.copy(
                            loading = false,
                            errorMessage = "Server responded with empty session"
                        )
                        onFailure("Server responded with empty session")
                    }

                    else -> {
                        Log.d(DEBUG_LOG_TAG, "Login con successo")
                        uiState = uiState.copy(
                            loading = false,
                            errorMessage = null,
                        )
                        token = session.token
                        onSuccess(username, token!!) // Lo setto subito sopra
                    }
                }
            } catch (e: HttpException) {
                Log.e(DEBUG_LOG_TAG, "errore HttpException: ", e)
                uiState = uiState.copy(
                    loading = false,
                    errorMessage = when (e.code()) {
                        400 -> "Error 400: Missing fields"
                        401 -> "Error 401: Wrong credentials"
                        else -> "Error: Something went wrong with your request, retry"
                    }
                )

//                onFailure(uiState.errorMessage!!) // Lo setto subito sopra
            } catch (e: IOException) {
                Log.e(DEBUG_LOG_TAG, "errore IOException", e)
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
fun LoginScreen(
    modifier: Modifier = Modifier,
    vm: LoginViewModel,
    onSuccessfulLogin: (username: String, token: String) -> Unit,
    onFailureLogin: (errorMessage: String) -> Unit,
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
        OutlinedSecureTextField(
            state = passwordState,
            label = { Text("Password") },
//            lineLimits = TextFieldLineLimits.SingleLine,
        )
        Spacer(Modifier.size(12.dp))
        ElevatedButton(
            onClick = {
                vm.onLogin(
                    usernameState.text.toString().trim(),
                    passwordState.text.toString().trim(),
                    onSuccessfulLogin,
                    onFailureLogin,
                )
            },
            enabled = usernameState.text.isNotBlank() && passwordState.text.isNotBlank() && !vm.uiState.loading,
        ) { Text("Login") }
        Spacer(Modifier.size(24.dp))

        if (vm.uiState.loading) CircularProgressIndicator()
        if (vm.uiState.errorMessage != null) Text(
            vm.uiState.errorMessage!!,
            color = MaterialTheme.colorScheme.error
        )
    }
}


//@Preview(showBackground = true)
//@Composable
//fun LoginScreenPreview() {
//    CryptoWalletLabTheme {
//        LoginScreen(
//            modifier = Modifier.fillMaxSize(),
//            onLogin = { _, _ -> },
//        )
//    }
//}