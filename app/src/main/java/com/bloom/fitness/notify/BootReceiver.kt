package com.bloom.fitness.notify

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.bloom.fitness.data.prefs.SettingsStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** Re-registers reminders after the phone reboots, so nudges keep working. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action != Intent.ACTION_BOOT_COMPLETED && action != Intent.ACTION_LOCKED_BOOT_COMPLETED) return

        val pending = goAsync()
        val appContext = context.applicationContext
        CoroutineScope(Dispatchers.Default).launch {
            try {
                val settings = SettingsStore(appContext).settings.first()
                ReminderScheduler.syncAll(
                    appContext,
                    settings.workoutReminderEnabled,
                    settings.workoutHour,
                    settings.workoutMinute,
                    settings.waterReminderEnabled
                )
            } finally {
                pending.finish()
            }
        }
    }
}
