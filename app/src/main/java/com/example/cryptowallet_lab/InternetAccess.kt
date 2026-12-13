package com.example.cryptowallet_lab

import com.squareup.moshi.Moshi
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.create
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface CryptoService {
    @GET("cryptos")
    suspend fun getCryptos(): List<Crypto>

    @GET("cryptos/{symbol}")
    suspend fun getCrypto(@Path("symbol") symbol: String): Crypto

    @GET("cryptos/search")
    suspend fun searchCryptos(@Query("q") query: String): List<Crypto>

    @POST("login")
    suspend fun getSession(@Body credentials: Credentials): Session

    @GET("wallet")
    suspend fun getWallet(@Query("token") token: String): Wallet
}

//TODO: Vedi perché non parte la connessione anche se va da browser
//      potrebbe essere per i permessi nel manifest per le cose
//      http plaintext.
object InternetAccess {
    private const val BASE_URL = "http://127.0.0.1:5000/" // Funziona perché ho fatto port forwarding con
                                                          // adb reverse tcp:5000 tcp:5000
                                                          // dato che con 10.0.2.2 non andava
                                                          // Neanche con targetSdk=36
                                                          // Per tornare a condizioni di prima
                                                          // adb reverse --remove tcp:5000
    private val moshi = Moshi.Builder().build()
    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    val cryptoService: CryptoService =
        retrofit.create(CryptoService::class.java)
}

class FlaskCryptoRepository(
    private val service: CryptoService
) : CryptoRepository {
    override suspend fun getAllCryptos(): List<Crypto> =
        service.getCryptos()

    override suspend fun getCryptoBySymbol(symbol: String): Crypto = service.getCrypto(symbol)
    override suspend fun searchCrypto(query: String): List<Crypto> = service.searchCryptos(query)

    override suspend fun getSession(username: String, password: String): Session =
        service.getSession(Credentials(username, password))

    override suspend fun getWallet(token: String): Wallet = service.getWallet(token)
}