package com.bloom.fitness.notify

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Fires when a reminder alarm goes off: shows the notification, then schedules
 * the next one (workout = same time tomorrow, water = next daytime slot).
 */
class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.getStringExtra(ReminderScheduler.EXTRA_KIND)) {
            ReminderScheduler.KIND_WORKOUT -> {
                Notifications.show(
                    context,
                    Notifications.NOTIF_WORKOUT,
                    "Time to bloom 🌸",
                    "Your body goal is waiting. Just 10 minutes today - you've got this!"
                )
                val hour = intent.getIntExtra(ReminderScheduler.EXTRA_HOUR, 8)
                val minute = intent.getIntExtra(ReminderScheduler.EXTRA_MINUTE, 0)
                ReminderScheduler.scheduleWorkout(context, hour, minute)
            }
            ReminderScheduler.KIND_WATER -> {
                Notifications.show(
                    context,
                    Notifications.NOTIF_WATER,
                    "Water break 💧",
                    "Time for a glass of water. Small sips, big glow."
                )
                ReminderScheduler.scheduleNextWater(context)
            }
        }
    }
}
