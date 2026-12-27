package com.bobbit.cryptowidget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent

class CryptoWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (id in appWidgetIds) {
            WidgetUpdater.applyCached(context, id)
        }
        PriceWorker.schedule(context)
        PriceWorker.runOnce(context)
    }

    override fun onEnabled(context: Context) {
        PriceWorker.schedule(context)
        PriceWorker.runOnce(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_REFRESH) {
            PriceWorker.runOnce(context)
        }
    }

    companion object {
        const val ACTION_REFRESH = "com.bobbit.cryptowidget.ACTION_REFRESH"
    }
}
