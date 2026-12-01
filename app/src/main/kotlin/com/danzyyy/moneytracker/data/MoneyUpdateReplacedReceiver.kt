package com.danzyyy.moneytracker.data

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Cleans cached update APKs once Android finishes replacing the package,
 * preventing stale "Install update" banners for the already-running version.
 */
class MoneyUpdateReplacedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        if (context == null || intent?.action != Intent.ACTION_MY_PACKAGE_REPLACED) return
        AppUpdateManager(context.applicationContext).clearCachedApksAndPendingState()
    }
}
