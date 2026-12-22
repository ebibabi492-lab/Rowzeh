package com.example.service

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import com.example.data.model.ScheduleConfig
import com.example.data.model.TimeInterval
import java.util.Calendar
import java.util.Locale
import kotlin.random.Random

object RowzehScheduler {

    const val ACTION_ROWZEH_ALARM = "com.example.ACTION_ROWZEH_ALARM"
    private const val ALARM_REQUEST_CODE = 1001
    private const val PREFS_NAME = "rowzeh_prefs"
    private const val KEY_LAST_AUTO_PLAYED_DAY = "last_auto_played_day_key"

    /**
     * Returns a local-timezone calendar key (e.g. "2026-12-22") used to guarantee
     * that scheduled automatic Rowzeh playback runs strictly once per day.
     */
    fun getDayKey(timeMillis: Long = System.currentTimeMillis()): String {
        val cal = Calendar.getInstance().apply { this.timeInMillis = timeMillis }
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)
        return String.format(Locale.US, "%04d-%02d-%02d", year, month, day)
    }

    /**
     * Checks whether an automatic scheduled Rowzeh has already been executed today.
     */
    fun hasAutoPlayedToday(
        context: Context,
        nowMillis: Long = System.currentTimeMillis()
    ): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val lastDay = prefs.getString(KEY_LAST_AUTO_PLAYED_DAY, null)
        return lastDay == getDayKey(nowMillis)
    }

    /**
     * Marks today as completed for automatic daily Rowzeh playback.
     * Should be called ONLY by the automatic alarm receiver, not manual tests/previews.
     */
    fun markAutoPlayedToday(
        context: Context,
        nowMillis: Long = System.currentTimeMillis()
    ) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_LAST_AUTO_PLAYED_DAY, getDayKey(nowMillis)).apply()
    }

    fun scheduleNextAlarm(
        context: Context,
        schedule: ScheduleConfig,
        intervals: List<TimeInterval>? = null,
        forceSkipToday: Boolean = false
    ): Long {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        val intent = Intent(context, RowzehAlarmReceiver::class.java).apply {
            action = ACTION_ROWZEH_ALARM
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            ALARM_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        if (!schedule.isEnabled) {
            alarmManager.cancel(pendingIntent)
            Log.d("RowzehScheduler", "Schedule is disabled, alarm cancelled")
            return 0L
        }

        val skipToday = forceSkipToday || hasAutoPlayedToday(context)
        val nextTriggerMillis = calculateNextTriggerTime(
            schedule = schedule,
            customIntervals = intervals,
            skipToday = skipToday
        )

        if (nextTriggerMillis <= 0L) {
            alarmManager.cancel(pendingIntent)
            Log.d("RowzehScheduler", "No eligible day selected, alarm cancelled")
            return 0L
        }

        val showIntent = Intent(context, com.example.MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingShow = PendingIntent.getActivity(
            context,
            ALARM_REQUEST_CODE + 1,
            showIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val canScheduleExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            try {
                alarmManager.canScheduleExactAlarms()
            } catch (_: Exception) {
                false
            }
        } else {
            true
        }

        try {
            if (canScheduleExact) {
                val alarmClockInfo = AlarmManager.AlarmClockInfo(nextTriggerMillis, pendingShow)
                alarmManager.setAlarmClock(alarmClockInfo, pendingIntent)
                Log.d("RowzehScheduler", "Scheduled exact once-per-day alarm for: $nextTriggerMillis (skipToday=$skipToday)")
            } else {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    nextTriggerMillis,
                    pendingIntent
                )
                Log.d("RowzehScheduler", "Scheduled inexact once-per-day alarm for: $nextTriggerMillis (skipToday=$skipToday)")
            }
        } catch (e: SecurityException) {
            Log.w("RowzehScheduler", "SecurityException scheduling exact alarm, falling back: ${e.message}")
            try {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    nextTriggerMillis,
                    pendingIntent
                )
            } catch (fallbackEx: Exception) {
                Log.e("RowzehScheduler", "Fallback alarm scheduling failed", fallbackEx)
            }
        } catch (e: Exception) {
            Log.e("RowzehScheduler", "Error setting alarm clock", e)
            try {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    nextTriggerMillis,
                    pendingIntent
                )
            } catch (fallbackEx: Exception) {
                Log.e("RowzehScheduler", "Fallback alarm scheduling failed", fallbackEx)
            }
        }

        return nextTriggerMillis
    }

    fun cancelAlarm(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, RowzehAlarmReceiver::class.java).apply {
            action = ACTION_ROWZEH_ALARM
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            ALARM_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }

    /**
     * Calculates the next random trigger time strictly enforcing AT MOST ONE playback per calendar day.
     *
     * When [skipToday] is true (e.g. today's Rowzeh has already played), search starts from tomorrow.
     * On the first eligible day that has valid time window(s), one window is selected at random
     * and a random timestamp inside that window is returned.
     */
    fun calculateNextTriggerTime(
        schedule: ScheduleConfig,
        customIntervals: List<TimeInterval>? = null,
        skipToday: Boolean = false,
        nowMillis: Long = System.currentTimeMillis()
    ): Long {
        val activeIntervals = customIntervals?.filter { it.isEnabled }

        // If no custom intervals are enabled, fallback to the primary window in ScheduleConfig
        val intervalsToUse: List<Pair<Pair<Int, Int>, Pair<Int, Int>>> =
            if (!activeIntervals.isNullOrEmpty()) {
                activeIntervals.map { (it.startHour to it.startMinute) to (it.endHour to it.endMinute) }
            } else {
                listOf((schedule.startHour to schedule.startMinute) to (schedule.endHour to schedule.endMinute))
            }

        val startDayOffset = if (skipToday) 1 else 0

        for (dayOffset in startDayOffset..7) {
            val candidateDay = Calendar.getInstance().apply {
                timeInMillis = nowMillis
                add(Calendar.DAY_OF_YEAR, dayOffset)
            }

            if (schedule.repeatMode == "WEEKLY") {
                val dayOfWeek = candidateDay.get(Calendar.DAY_OF_WEEK)
                val bitIndex = when (dayOfWeek) {
                    Calendar.SATURDAY -> 0
                    Calendar.SUNDAY -> 1
                    Calendar.MONDAY -> 2
                    Calendar.TUESDAY -> 3
                    Calendar.WEDNESDAY -> 4
                    Calendar.THURSDAY -> 5
                    Calendar.FRIDAY -> 6
                    else -> 0
                }
                val isDayActive = (schedule.weeklyDaysMask and (1 shl bitIndex)) != 0
                if (!isDayActive) {
                    continue
                }
            }

            val validWindows = mutableListOf<Pair<Long, Long>>()

            for (interval in intervalsToUse) {
                val startPair = interval.first
                val endPair = interval.second

                val windowStart = (candidateDay.clone() as Calendar).apply {
                    set(Calendar.HOUR_OF_DAY, startPair.first)
                    set(Calendar.MINUTE, startPair.second)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }

                val windowEnd = (candidateDay.clone() as Calendar).apply {
                    set(Calendar.HOUR_OF_DAY, endPair.first)
                    set(Calendar.MINUTE, endPair.second)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }

                if (windowEnd.timeInMillis <= windowStart.timeInMillis) {
                    windowEnd.add(Calendar.DAY_OF_YEAR, 1)
                }

                if (dayOffset == 0) {
                    if (nowMillis < windowEnd.timeInMillis) {
                        val effectiveStart = if (nowMillis > windowStart.timeInMillis) {
                            nowMillis + 60_000L // at least 1 minute in the future
                        } else {
                            windowStart.timeInMillis
                        }
                        if (effectiveStart < windowEnd.timeInMillis) {
                            validWindows.add(effectiveStart to windowEnd.timeInMillis)
                        }
                    }
                } else {
                    validWindows.add(windowStart.timeInMillis to windowEnd.timeInMillis)
                }
            }

            if (validWindows.isNotEmpty()) {
                // Pick exactly one valid window randomly for this day
                val chosenWindow = validWindows.random()
                val delta = chosenWindow.second - chosenWindow.first
                val randomOffset = if (delta > 0) Random.nextLong(delta) else 0L
                return chosenWindow.first + randomOffset
            }
        }

        // No active weekdays selected (e.g. weekly mode with mask = 0)
        return 0L
    }
}
