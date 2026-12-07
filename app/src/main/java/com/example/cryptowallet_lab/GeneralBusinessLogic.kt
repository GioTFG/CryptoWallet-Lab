package com.example.cryptowallet_lab

import androidx.lifecycle.ViewModel

enum class Screen { LOGIN, WALLET, MARKET, CRYPTO_DETAILS, ERROR }

data class GeneralUiState(
    val screen: Screen = Screen.LOGIN,
)

class GeneralViewModel: ViewModel() {
    val uiState: GeneralUiState = GeneralUiState()
}

interface CryptoRepository {
    suspend fun getAllCryptos(): List<Crypto>
    suspend fun getCryptoBySymbol(symbol: String): Crypto?
    suspend fun searchCrypto(query: String): List<Crypto>
    suspend fun getSession(username: String, password: String): Session?
    suspend fun getWallet(token: String): Wallet
}