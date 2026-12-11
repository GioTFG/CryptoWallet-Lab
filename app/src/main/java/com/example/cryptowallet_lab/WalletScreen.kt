package com.example.cryptowallet_lab

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.cryptowallet_lab.ui.theme.Typography
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

data class WalletUiState(
    val username: String? = null,
    val token: String? = null,
    val loading: Boolean = false,
    val wallet: Wallet? = null,
    val errorMessage: String? = null,
)

class WalletViewModel(
    val repo: CryptoRepository,
    val onSuccess: (token: String) -> Unit,
    val onFailure: (errorMessage: String) -> Unit,
) : ViewModel() {
    var uiState: WalletUiState by mutableStateOf(WalletUiState())
        private set

    fun getWallet(token: String) {
        viewModelScope.launch {
            uiState = uiState.copy(loading = true)
            Log.d(DEBUG_LOG_TAG, "WalletVM: Loading wallet...")
            try {
                uiState = uiState.copy(wallet = repo.getWallet(token), loading = false)
                Log.d(DEBUG_LOG_TAG, "WalletVM: Wallet loaded succesfully")
                onSuccess(token)
            } catch (e: HttpException) {
                uiState = uiState.copy(
                    wallet = null,
                    loading = false,
                    errorMessage = when (e.code()) {
//                        401 -> "Error 401: Wrong token"
                        else -> "Error ${e.code()}: ${e.message}"
                    }
                )
                onFailure(uiState.errorMessage!!)
                Log.e(DEBUG_LOG_TAG, "WalletVM: Http error on loading wallet")
            } catch (e: IOException) {
                uiState = uiState.copy(
                    loading = false,
                    wallet = null,
                    errorMessage = "Connection to the server lost. Did it crash?"
                )
                onFailure(uiState.errorMessage!!)
                Log.e(DEBUG_LOG_TAG, "WalletVM: Connection error on loading wallet")
            } catch (e: Exception) {
                Log.e(DEBUG_LOG_TAG, "Errore inatteso caricando il wallet", e)
                throw e // diagnostica temporanea
            }
        }
    }
}

@Composable
fun WalletScreen(
    token: String,
    modifier: Modifier,
    vm: WalletViewModel,
) {

    // LaunchedEffect l'ho cercato su internet perché non mi venivano in mente
    // altri modi per far partire getWallet nel WalletVM dall'esterno.
    // Ciò che c'è qui dentro viene eseguito alla prima composizione della
    // schermata e poi solo se cambia il parametro passato.
    LaunchedEffect(token) {
        vm.getWallet(token)
    }

    Column(
        Modifier.padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        when (vm.uiState.loading) {
            true -> {
                LoadingBox(
                    modifier = Modifier.fillMaxSize(),
                    "Loading wallet..."
                )
            }

            false -> {
                Row(
                    modifier = Modifier.weight(0.3f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        "Your wallet",
                        style = Typography.titleLarge,
//            color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(0.3f)
                    )
                    Button(
                        onClick = { vm.getWallet(token) },
                    ) { Text("Refresh") }
                }
                Spacer(Modifier.weight(0.3f))
                Card (modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()) {
                    Column(
                        modifier = modifier.padding(10.dp),
                    ) {
                        Text("Net Worth", style = Typography.titleMedium)
                        Text(
                            "$${vm.uiState.wallet?.netWorth ?: "Not loaded"}",
                            style = Typography.headlineLarge
                        )
                        Text(
                            "Cryptos: $${vm.uiState.wallet?.totalValue ?: "Not loaded"}" +
                                    " - Cash: $${vm.uiState.wallet?.cash ?: "Not loaded"}"
                        )
                    }
                }
                Column(
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(4f)
                ) {
                }
            }
        }


    }
}
