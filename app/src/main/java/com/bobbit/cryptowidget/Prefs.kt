package com.bobbit.cryptowidget

import android.content.Context

object Prefs {
    private const val NAME = "crypto_widget_prefs"
    private const val KEY_COINS = "coins"
    private const val KEY_LAST_TEXT = "last_text"
    private const val KEY_LAST_TIME = "last_time"

    private fun sp(ctx: Context) =
        ctx.getSharedPreferences(NAME, Context.MODE_PRIVATE)

    fun getCoins(ctx: Context): List<String> {
        val raw = sp(ctx).getString(KEY_COINS, "bitcoin,ethereum,solana") ?: "bitcoin,ethereum,solana"
        return raw.split(",", " ", "\n", "\t")
            .map { it.trim().lowercase() }
            .filter { it.isNotEmpty() }
            .distinct()
            .take(12)
    }

    fun setCoins(ctx: Context, coinsCsv: String) {
        sp(ctx).edit().putString(KEY_COINS, coinsCsv.trim()).apply()
    }

    fun getCoinsRaw(ctx: Context): String =
        sp(ctx).getString(KEY_COINS, "bitcoin,ethereum,solana") ?: "bitcoin,ethereum,solana"

    fun setLastDisplay(ctx: Context, text: String, time: String) {
        sp(ctx).edit()
            .putString(KEY_LAST_TEXT, text)
            .putString(KEY_LAST_TIME, time)
            .apply()
    }

    fun getLastText(ctx: Context): String =
        sp(ctx).getString(KEY_LAST_TEXT, "—") ?: "—"

    fun getLastTime(ctx: Context): String =
        sp(ctx).getString(KEY_LAST_TIME, "--") ?: "--"
}
