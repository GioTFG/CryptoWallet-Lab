/**
 * @author Giovanni Ancora
 * @matricola 391457
 * Data assegnazione: 03/12/2026
 * Data consegna: 14/12/2026
 */

package com.example.cryptowallet_lab

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.cryptowallet_lab.ui.theme.CryptoWalletLabTheme

const val DEBUG_LOG_TAG = "GioDebug"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val cryptoRepo: FlaskCryptoRepository =
            FlaskCryptoRepository(InternetAccess.cryptoService)
        setContent {
            CryptoWalletLabTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                ) { innerPadding ->

                    val vm: GeneralViewModel =
                        viewModel(factory = viewModelFactory { initializer { GeneralViewModel() } })


                    CryptoWalletApp(
                        vm,
                        cryptoRepo,
                        modifier = Modifier
                            .padding(innerPadding)
                    )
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
        factory = viewModelFactory { initializer { LoginViewModel(repo) } }
    )

    val walletScreenViewModel = viewModel<WalletViewModel>(factory = viewModelFactory {
        initializer {
            WalletViewModel(
                repo = repo,
                onSuccess = { },
                onFailure = { errorMessage ->
                    vm.onConnectionError(
                        errorMessage, errorScreenViewModel::onErrorChange
                    )
                }
            )
        }
    })

    val marketViewModel = viewModel<MarketViewModel>(
        factory = viewModelFactory { initializer { MarketViewModel(repo = repo) } }
    )

    val cryptoDetailViewModel = viewModel<CryptoDetailViewModel>(
        factory = viewModelFactory { initializer { CryptoDetailViewModel(repo = repo) } }
    )

    Box(modifier = modifier) {
        when (vm.uiState.screen) {
            Screen.LOGIN -> {
                LoginScreen(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .fillMaxSize(),
                    vm = loginViewModel,
                    onSuccessfulLogin = { username, token ->
                        vm.onSucceededLogin(username, token)
                        walletScreenViewModel.getWallet(token)
                    },
                    onFailureLogin = { errorMessage ->
                        vm.onConnectionError(errorMessage, errorScreenViewModel::onErrorChange)
                    }
                )
            }

            Screen.WALLET -> {
                BackHandler { vm.onGoBack() }
                val token = vm.uiState.token
                if (token != null) {
//                    Column(
//                        verticalArrangement = Arrangement.Center,
//                        horizontalAlignment = Alignment.CenterHorizontally
//                    ) {
//                  Text("WIP: Schermo wallet")
                    WalletScreen(
                        token = token,
                        vm = walletScreenViewModel,
                        onLogoutClick = vm::onLogout,
                        onMarketClick = {
                            marketViewModel.getCryptoInfo { e ->
                                vm.onConnectionError(
                                    "Connection lost.",
                                    errorScreenViewModel::onErrorChange
                                )
                            }
                            vm.onGoMarket()
                        },
                        modifier = Modifier
//                            .align(Alignment.Center)
                            .fillMaxSize(),
                    )
//                    }
                } else {
                    vm.onConnectionError(
                        "Missing token for wallet loading",
                        errorScreenViewModel::onErrorChange
                    )
                }
            }

            Screen.CRYPTO_DETAILS -> {
                BackHandler { vm.onGoBack() }
                Column(
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val selectedCrypto = vm.uiState.selectedCrypto
                    if (selectedCrypto != null)
                        CryptoDetailScreen(
                            selectedCrypto.symbol,
                            vm::onGoBack,
                            vm = cryptoDetailViewModel,
                            modifier = Modifier
                        )
                }
            }

            Screen.MARKET -> {
                BackHandler { vm.onGoBack() }
                Column(
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    MarketScreen(
                        onBackClick = vm::onGoBack,
                        onCryptoClick = { crypto ->
                            vm.onCryptoClick(
                                crypto,
                                vmCallback = {
                                    cryptoDetailViewModel.getCrypto(
                                        crypto.symbol,
                                        { errorMessage ->
                                            vm.onConnectionError(
                                                errorMessage,
                                                errorScreenViewModel::onErrorChange
                                            )
                                        }
                                    )
                                }
                            )
                        },
                        onError = { errorMessage ->
                            vm.onConnectionError(errorMessage, errorScreenViewModel::onErrorChange)
                        },
                        vm = marketViewModel,
                        modifier = Modifier
                    )
                }
            }

            Screen.ERROR -> {
                BackHandler { vm.onGoBack() }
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