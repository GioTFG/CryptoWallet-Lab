package com.example.cryptowallet_lab

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.cryptowallet_lab.ui.theme.CryptoWalletLabTheme
import com.example.cryptowallet_lab.ui.theme.Typography
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

//TODO: Cambia stato per fare enum class
data class WalletUiState(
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
        // Ho fatto dei giri enormi e mi sono accorto solo ora che potevo
        // semplicemente far restituire il wallet qui senza averlo nella ui state.
        // Non modifico per tenere traccia del mio errore se e quando in futuro riprenderò
        // questo codice, per non ripeterlo.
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

    fun onMarketClick(token: String) {

    }

    fun onLogoutClick(token: String, callback: () -> Unit) {
        uiState = WalletUiState()
        callback()
    }
}

@Composable
fun WalletScreen(
    token: String,
    vm: WalletViewModel,
    onLogoutClick: () -> Unit,
    onMarketClick: () -> Unit,
    modifier: Modifier,
) {
    Column(
        modifier,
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
                ScreenTopBar(
                    labelText = "Your wallet",
                    buttonText = "Logout",
                    onButtonClick = onLogoutClick, onBackClick = null,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.weight(0.2f))
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .padding(15.dp)
                        .fillMaxSize()
                ) {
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
                } //TODO: Gestire schermata "impossibile" di Wallet not loaded

                Spacer(Modifier.size(12.dp))

                LazyColumn(
                    verticalArrangement = Arrangement.Top,
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .weight(3.5f)
                        .padding(horizontal = 15.dp)
                ) {
                    when {
                        vm.uiState.wallet == null -> {}
                        vm.uiState.wallet!!.holdings.isEmpty() ->
                            item { EmptyWalletMessage(Modifier.fillParentMaxSize()) }

                        else -> item {
                            for (h in vm.uiState.wallet!!.holdings)
                                HoldingCard(h)
                        }
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth(0.5f)
                        .weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    Button(
                        onClick = onMarketClick
                    ) { Text("Market") }
                    Button(
                        onClick = { vm.getWallet(token) }
                    ) { Text("Refresh") }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun WalletScreenPreview() {
    val vm = viewModel<WalletViewModel>(factory = viewModelFactory {
        initializer {
            WalletViewModel(
                repo = TestCryptoRepository(),
                onSuccess = { _ -> },
                onFailure = { _ -> },
            )
        }
    })

    vm.getWallet("ciao")
    CryptoWalletLabTheme() {
        WalletScreen(
            "ciao", vm, {}, {}, Modifier,
        )
    }
}