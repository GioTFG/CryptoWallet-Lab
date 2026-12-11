package com.example.cryptowallet_lab

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class User(
    val id: Int,
    val username: String,
    val name: String,
    val surname: String,
)

@JsonClass(generateAdapter = true)
data class Session(
    val token: String,
    val user: User,
)

@JsonClass(generateAdapter = true)
data class Credentials(
    val username: String,
    val password: String,
)

@JsonClass(generateAdapter = true)
data class Crypto(
    val symbol: String,
    val name: String,
    val price: Double,
    @Json(name = "change_percent") val changePercent: Double,
    @Json(name = "info_url") val infoUrl: String,
    @Json(name = "updated_at") val updatedAt: String,
)

@JsonClass(generateAdapter = true)
data class Holding(
    val symbol: String,
    val name: String,
    val amount: Double,
    val price: Double,
    val value: Double,
)

@JsonClass(generateAdapter = true)
data class Wallet(
    val user: User,
    val cash: Double,
    val holdings: List<Holding>,
    @Json(name = "total_value") val totalValue: Double,
    @Json(name = "net_worth") val netWorth: Double,
    @Json(name = "updated_at") val updatedAt: String,
)