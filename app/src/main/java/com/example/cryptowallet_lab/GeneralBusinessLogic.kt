package com.example.cryptowallet_lab

interface CryptoRepository {
    suspend fun getAllCryptos(): List<Crypto>
    suspend fun getCryptoBySymbol(symbol: String): Crypto?
    suspend fun searchCrypto(query: String): List<Crypto>
    suspend fun getSession(username: String, password: String): Session?
    suspend fun getWallet(token: String): Wallet
}