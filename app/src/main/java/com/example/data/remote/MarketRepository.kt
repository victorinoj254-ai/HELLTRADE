package com.example.data.remote

import com.example.model.LiveQuote
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

class MarketRepository {

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .build()

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val coinGeckoApi: CoinGeckoApi = Retrofit.Builder()
        .baseUrl("https://api.coingecko.com/")
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(CoinGeckoApi::class.java)

    private val frankfurterApi: FrankfurterApi = Retrofit.Builder()
        .baseUrl("https://api.frankfurter.app/")
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(FrankfurterApi::class.java)

    suspend fun fetchLiveQuotes(): Map<String, LiveQuote> = coroutineScope {
        val quotes = mutableMapOf<String, LiveQuote>()

        val cryptoDeferred = async {
            runCatching { coinGeckoApi.getSimplePrices() }.getOrNull()
        }
        val fxDeferred = async {
            runCatching { frankfurterApi.getLatestUsdRates() }.getOrNull()
        }

        val cgData = cryptoDeferred.await()
        if (cgData != null) {
            val mapping = mapOf(
                "BTCUSD" to cgData["bitcoin"],
                "ETHUSD" to cgData["ethereum"],
                "SOLUSD" to cgData["solana"],
                "XRPUSD" to cgData["ripple"]
            )
            mapping.forEach { (assetId, dto) ->
                val price = dto?.usd
                if (price != null) {
                    quotes[assetId] = LiveQuote(
                        price = price,
                        changePct = dto.usd24hChange ?: 0.0,
                        status = "24/7 (CoinGecko)",
                        source = "CoinGecko API"
                    )
                }
            }
        }

        val fxData = fxDeferred.await()
        val rates = fxData?.rates
        if (rates != null) {
            val dateLabel = fxData.date ?: "Atual"
            val eurPerUsd = rates["EUR"]
            val gbpPerUsd = rates["GBP"]
            val jpyPerUsd = rates["JPY"]
            val cadPerUsd = rates["CAD"]
            val audPerUsd = rates["AUD"]
            val nzdPerUsd = rates["NZD"]

            val eurUsd = eurPerUsd?.takeIf { it > 0.0 }?.let { 1.0 / it }
            val gbpUsd = gbpPerUsd?.takeIf { it > 0.0 }?.let { 1.0 / it }
            val audUsd = audPerUsd?.takeIf { it > 0.0 }?.let { 1.0 / it }
            val nzdUsd = nzdPerUsd?.takeIf { it > 0.0 }?.let { 1.0 / it }

            val fxMap = mapOf(
                "EURUSD" to eurUsd,
                "GBPUSD" to gbpUsd,
                "USDJPY" to jpyPerUsd,
                "USDCAD" to cadPerUsd,
                "AUDUSD" to audUsd,
                "NZDUSD" to nzdUsd,
                "EURJPY" to if (eurUsd != null && jpyPerUsd != null) eurUsd * jpyPerUsd else null,
                "GBPJPY" to if (gbpUsd != null && jpyPerUsd != null) gbpUsd * jpyPerUsd else null
            )

            fxMap.forEach { (assetId, rate) ->
                if (rate != null) {
                    quotes[assetId] = LiveQuote(
                        price = rate,
                        changePct = null,
                        status = "Ref. BCE ($dateLabel)",
                        source = "Frankfurter / BCE"
                    )
                }
            }
        }

        quotes
    }
}
