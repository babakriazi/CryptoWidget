package com.bobbit.cryptowidget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.widget.RemoteViews
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object WidgetUpdater {

    fun updateAll(context: Context) {
        val mgr = AppWidgetManager.getInstance(context)
        val ids = mgr.getAppWidgetIds(
            ComponentName(context, CryptoWidgetProvider::class.java)
        )
        var text: String
        var time: String
        try {
            val coins = Prefs.getCoins(context)
            val prices = PriceRepository.fetchUsdPrices(coins)
            text = PriceRepository.buildWidgetText(prices)
            time = SimpleDateFormat("HH:mm", Locale.US).format(Date())
            Prefs.setLastDisplay(context, text, time)
        } catch (e: Exception) {
            text = Prefs.getLastText(context).ifBlank { "خطا: ${e.message?.take(40)}" }
            time = Prefs.getLastTime(context)
            if (text == "—") {
                text = "خطا در دریافت"
                time = "--"
                Prefs.setLastDisplay(context, text, time)
            }
        }
        if (ids.isEmpty()) return
        for (id in ids) {
            val views = RemoteViews(context.packageName, R.layout.widget_crypto)
            views.setTextViewText(R.id.widget_prices, text)
            views.setTextViewText(R.id.widget_time, time)
            mgr.updateAppWidget(id, views)
        }
    }

    fun applyCached(context: Context, appWidgetId: Int) {
        val views = RemoteViews(context.packageName, R.layout.widget_crypto)
        views.setTextViewText(R.id.widget_prices, Prefs.getLastText(context))
        views.setTextViewText(R.id.widget_time, Prefs.getLastTime(context))
        AppWidgetManager.getInstance(context).updateAppWidget(appWidgetId, views)
    }
}
