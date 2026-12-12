package com.example.cryptowallet_lab

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

enum class Screen { LOGIN, WALLET, MARKET, CRYPTO_DETAILS, ERROR }

data class GeneralUiState(
    val username: String? = null,
    val token: String? = null,

    val selectedCrypto: Crypto? = null,

    val screen: Screen = Screen.LOGIN,
    val errorMessage: String? = null,
)

class GeneralViewModel : ViewModel() {
    var uiState: GeneralUiState by mutableStateOf(GeneralUiState())
        private set

    fun onSucceededLogin(username: String, token: String) {
        uiState = uiState.copy(
            username = username,
            token = token,
            screen = Screen.WALLET,
            errorMessage = null,
        )
    }

    fun onConnectionError(errorMessage: String, callback: (message: String) -> Unit) {
        uiState = uiState.copy(
            screen = Screen.ERROR,
            errorMessage = errorMessage,
        )
        callback(errorMessage)
    }

    fun onErrorRead() {
        resetUiState()
    }

    fun onLogout() {
        resetUiState()
    }

    fun resetUiState() {
        uiState = GeneralUiState()
    }

    fun onGoMarket() {
        uiState = uiState.copy(
            screen = Screen.MARKET
        )
    }

    fun onCryptoClick(crypto: Crypto, vmCallback: (Crypto) -> Unit) {
        uiState = uiState.copy(
            screen = Screen.CRYPTO_DETAILS,
            selectedCrypto = crypto,
        )
        vmCallback(crypto)
    }

    fun onGoBack() {
        when (uiState.screen) {
            Screen.LOGIN -> {}
            Screen.WALLET -> resetUiState()
            Screen.MARKET -> uiState = uiState.copy(screen = Screen.WALLET)
            Screen.ERROR -> onErrorRead()
            Screen.CRYPTO_DETAILS -> uiState = uiState.copy(screen = Screen.MARKET, selectedCrypto = null)
        }
    }
}

interface CryptoRepository {
    suspend fun getAllCryptos(): List<Crypto>
    suspend fun getCryptoBySymbol(symbol: String): Crypto?
    suspend fun searchCrypto(query: String): List<Crypto>
    suspend fun getSession(username: String, password: String): Session?
    suspend fun getWallet(token: String): Wallet
}