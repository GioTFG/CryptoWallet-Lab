/**
 * @author Giovanni Ancora
 * @matricola 391457
 * Data assegnazione: 03/12/2026
 * Data consegna: 14/12/2026
 */

package com.example.cryptowallet_lab

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.cryptowallet_lab.ui.theme.CryptoWalletLabTheme

const val DEBUG_LOG_TAG = "GioDebug"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CryptoWalletLabTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->

                    val vm: GeneralViewModel =
                        viewModel(factory = viewModelFactory { initializer { GeneralViewModel() } })
                    val cryptoRepo: FlaskCryptoRepository =
                        FlaskCryptoRepository(InternetAccess.cryptoService)

                    CryptoWalletApp(vm, cryptoRepo, modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun CryptoWalletApp(
    vm: GeneralViewModel,
    repo: CryptoRepository,
    modifier: Modifier = Modifier,
) {
    val errorScreenViewModel = viewModel<ErrorScreenViewModel>(factory = viewModelFactory {
        initializer {
            ErrorScreenViewModel(
                startingMessage = vm.uiState.errorMessage,
                onNullError = vm::onErrorRead,
            )
        }
    })

    val loginViewModel = viewModel<LoginViewModel>(
        factory = viewModelFactory {
            initializer {
                LoginViewModel(
                    repo,
                    vm::onSucceededLogin,
                    { message ->
                        vm.onConnectionError(
                            message, errorScreenViewModel::onErrorChange
                        )
                    }
                )
            }
        }
    )

    val walletScreenViewModel = viewModel<WalletViewModel>(factory = viewModelFactory {
        initializer {
            WalletViewModel(
                repo = repo,
                onSuccess = { token -> Log.i(DEBUG_LOG_TAG, "Wallet per $token caricato con successo") },
                onFailure = { errorMessage ->
                    vm.onConnectionError(
                        errorMessage, errorScreenViewModel::onErrorChange
                    )
                }
            )
        }
    })

    Box {
        when (vm.uiState.screen) {
            Screen.LOGIN -> {
                LoginScreen(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .fillMaxSize(),
                    vm = loginViewModel
                )
            }

            Screen.WALLET -> {
                Column(
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
//                  Text("WIP: Schermo wallet")
                    WalletScreen(
                        vm = walletScreenViewModel,
                        modifier = Modifier
//                            .align(Alignment.Center)
                            .fillMaxSize(),
                    )
                }
            }

            Screen.CRYPTO_DETAILS -> {
                Column(
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) { Text("WIP: Schermo crypto details") }
            }

            Screen.MARKET -> {
                Column(
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) { Text("WIP: Schermo market") }
            }

            Screen.ERROR -> {
                Column(
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    ErrorScreen(
                        vm = errorScreenViewModel
                    )
                }
            }

        }
    }
}