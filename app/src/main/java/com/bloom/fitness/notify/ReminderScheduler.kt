package com.bloom.fitness.notify

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import java.util.Calendar

/**
 * Schedules the daily workout nudge and periodic water nudges with AlarmManager.
 * Falls back to inexact alarms when the OS has not granted exact-alarm access,
 * so reminders still fire (just not to the exact minute).
 */
object ReminderScheduler {

    const val REQ_WORKOUT = 1001
    const val REQ_WATER = 1002

    const val EXTRA_KIND = "kind"
    const val EXTRA_HOUR = "hour"
    const val EXTRA_MINUTE = "minute"
    const val KIND_WORKOUT = "workout"
    const val KIND_WATER = "water"

    private const val WATER_START_HOUR = 8
    private const val WATER_END_HOUR = 20
    private const val WATER_INTERVAL_HOURS = 3

    fun syncAll(
        context: Context,
        workoutEnabled: Boolean,
        workoutHour: Int,
        workoutMinute: Int,
        waterEnabled: Boolean
    ) {
        if (workoutEnabled) scheduleWorkout(context, workoutHour, workoutMinute)
        else cancel(context, REQ_WORKOUT, KIND_WORKOUT)

        if (waterEnabled) scheduleNextWater(context)
        else cancel(context, REQ_WATER, KIND_WATER)
    }

    fun scheduleWorkout(context: Context, hour: Int, minute: Int) {
        val next = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_YEAR, 1)
        }
        val intent = Intent(context, ReminderReceiver::class.java)
            .putExtra(EXTRA_KIND, KIND_WORKOUT)
            .putExtra(EXTRA_HOUR, hour)
            .putExtra(EXTRA_MINUTE, minute)
        setAlarm(context, pendingIntent(context, REQ_WORKOUT, intent), next.timeInMillis)
    }

    /** Picks the next water slot within the daytime window and schedules it. */
    fun scheduleNextWater(context: Context) {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val target = Calendar.getInstance().apply {
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            when {
                hour < WATER_START_HOUR -> set(Calendar.HOUR_OF_DAY, WATER_START_HOUR)
                hour >= WATER_END_HOUR -> {
                    add(Calendar.DAY_OF_YEAR, 1)
                    set(Calendar.HOUR_OF_DAY, WATER_START_HOUR)
                }
                else -> {
                    val next = ((hour - WATER_START_HOUR) / WATER_INTERVAL_HOURS + 1) *
                        WATER_INTERVAL_HOURS + WATER_START_HOUR
                    if (next >= WATER_END_HOUR) {
                        add(Calendar.DAY_OF_YEAR, 1)
                        set(Calendar.HOUR_OF_DAY, WATER_START_HOUR)
                    } else {
                        set(Calendar.HOUR_OF_DAY, next)
                    }
                }
            }
        }
        val intent = Intent(context, ReminderReceiver::class.java).putExtra(EXTRA_KIND, KIND_WATER)
        setAlarm(context, pendingIntent(context, REQ_WATER, intent), target.timeInMillis)
    }

    private fun setAlarm(context: Context, pi: PendingIntent, triggerAt: Long) {
        val am = context.getSystemService(AlarmManager::class.java) ?: return
        val canExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) am.canScheduleExactAlarms() else true
        try {
            if (canExact) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
            else am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
        } catch (_: SecurityException) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
        }
    }

    private fun cancel(context: Context, requestCode: Int, kind: String) {
        val am = context.getSystemService(AlarmManager::class.java) ?: return
        val intent = Intent(context, ReminderReceiver::class.java).putExtra(EXTRA_KIND, kind)
        am.cancel(pendingIntent(context, requestCode, intent))
    }

    private fun pendingIntent(context: Context, requestCode: Int, intent: Intent): PendingIntent =
        PendingIntent.getBroadcast(
            context, requestCode, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
}
