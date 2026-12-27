package com.bobbit.cryptowidget

import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.text.NumberFormat
import java.util.Locale
import java.util.concurrent.TimeUnit

object PriceRepository {
    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .build()

    fun fetchUsdPrices(coinIds: List<String>): Map<String, Double> {
        if (coinIds.isEmpty()) return emptyMap()
        val ids = coinIds.joinToString(",")
        val url =
            "https://api.coingecko.com/api/v3/simple/price?ids=$ids&vs_currencies=usd"
        val req = Request.Builder()
            .url(url)
            .header("Accept", "application/json")
            .header("User-Agent", "CryptoWidget/1.0")
            .get()
            .build()
        client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) {
                throw IllegalStateException("HTTP ${resp.code}")
            }
            val body = resp.body?.string() ?: throw IllegalStateException("empty body")
            val json = JSONObject(body)
            val out = linkedMapOf<String, Double>()
            for (id in coinIds) {
                if (!json.has(id)) continue
                val obj = json.getJSONObject(id)
                if (obj.has("usd")) {
                    out[id] = obj.getDouble("usd")
                }
            }
            return out
        }
    }

    fun formatPrice(usd: Double): String {
        val nf = NumberFormat.getNumberInstance(Locale.US)
        nf.maximumFractionDigits = when {
            usd >= 1000 -> 0
            usd >= 1 -> 2
            usd >= 0.01 -> 4
            else -> 6
        }
        nf.minimumFractionDigits = 0
        return "$" + nf.format(usd)
    }

    fun shortName(id: String): String = when (id) {
        "bitcoin" -> "BTC"
        "ethereum" -> "ETH"
        "solana" -> "SOL"
        "ripple" -> "XRP"
        "cardano" -> "ADA"
        "dogecoin" -> "DOGE"
        "tether" -> "USDT"
        "binancecoin" -> "BNB"
        "polkadot" -> "DOT"
        "litecoin" -> "LTC"
        "tron" -> "TRX"
        "avalanche-2" -> "AVAX"
        "shiba-inu" -> "SHIB"
        "chainlink" -> "LINK"
        "toncoin" -> "TON"
        else -> id.take(6).uppercase()
    }

    fun buildWidgetText(prices: Map<String, Double>): String {
        if (prices.isEmpty()) return "داده نیست"
        return prices.entries.joinToString("\n") { (id, price) ->
            "${shortName(id)}  ${formatPrice(price)}"
        }
    }
}
