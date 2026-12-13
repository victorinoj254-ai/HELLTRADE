package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import retrofit2.http.GET
import retrofit2.http.Query

@JsonClass(generateAdapter = true)
data class CoinGeckoPriceDto(
    @Json(name = "usd") val usd: Double? = null,
    @Json(name = "usd_24h_change") val usd24hChange: Double? = null
)

@JsonClass(generateAdapter = true)
data class FrankfurterLatestDto(
    @Json(name = "amount") val amount: Double? = null,
    @Json(name = "base") val base: String? = null,
    @Json(name = "date") val date: String? = null,
    @Json(name = "rates") val rates: Map<String, Double>? = null
)

interface CoinGeckoApi {
    @GET("api/v3/simple/price")
    suspend fun getSimplePrices(
        @Query("ids") ids: String = "bitcoin,ethereum,solana,ripple",
        @Query("vs_currencies") vsCurrencies: String = "usd",
        @Query("include_24hr_change") include24hChange: Boolean = true
    ): Map<String, CoinGeckoPriceDto>
}

interface FrankfurterApi {
    @GET("latest")
    suspend fun getLatestUsdRates(
        @Query("from") from: String = "USD",
        @Query("to") to: String = "EUR,GBP,JPY,CAD,AUD,NZD"
    ): FrankfurterLatestDto
}
