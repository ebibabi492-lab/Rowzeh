package com.example.service

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.R
import com.example.data.local.AppDatabase
import com.example.data.repository.RowzehRepository
import com.example.widget.RowzehAppWidgetProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class RowzehAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action
        Log.d("RowzehAlarmReceiver", "Received broadcast: $action")

        val db = AppDatabase.getInstance(context)
        val repository = RowzehRepository(db.trackDao(), db.scheduleDao(), db.timeIntervalDao())

        if (action == Intent.ACTION_BOOT_COMPLETED ||
            action == Intent.ACTION_TIME_CHANGED ||
            action == Intent.ACTION_TIMEZONE_CHANGED
        ) {
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val schedule = repository.getScheduleSync()
                    val intervals = repository.getEnabledIntervalsSync()
                    if (schedule != null && schedule.isEnabled) {
                        // scheduleNextAlarm automatically skips today if already auto-played today
                        val nextTime = RowzehScheduler.scheduleNextAlarm(context, schedule, intervals)
                        repository.updateNextSchedule(nextTime)
                    }
                } catch (e: Exception) {
                    Log.e("RowzehAlarmReceiver", "Error rescheduling after $action", e)
                } finally {
                    pendingResult.finish()
                }
            }
            return
        }

        if (action == RowzehScheduler.ACTION_ROWZEH_ALARM) {
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val schedule = repository.getScheduleSync()
                    val intervals = repository.getEnabledIntervalsSync()
                    if (schedule != null && schedule.isEnabled) {
                        // Strict once-per-day guard: prevent duplicate playback on the same day
                        if (RowzehScheduler.hasAutoPlayedToday(context)) {
                            Log.d("RowzehAlarmReceiver", "Already auto-played today; scheduling for next eligible day.")
                            val nextMillis = RowzehScheduler.scheduleNextAlarm(
                                context = context,
                                schedule = schedule,
                                intervals = intervals,
                                forceSkipToday = true
                            )
                            repository.updateNextSchedule(nextMillis)
                            RowzehAppWidgetProvider.updateAllWidgets(context)
                            return@launch
                        }

                        // Mark today BEFORE triggering playback so concurrent/duplicate deliveries are ignored
                        RowzehScheduler.markAutoPlayedToday(context)

                        // 1. Pick a random track from user's selected list
                        val track = repository.getRandomIncludedTrack()

                        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                        if (track != null) {
                            // 2. Post the pre-alert notification: "زمان روضه"
                            val notification = RowzehNotificationHelper.buildAlertNotification(
                                context,
                                track.title
                            )
                            nm.notify(RowzehNotificationHelper.NOTIFICATION_ALERT_ID, notification)

                            // 3. Play the audio file via Foreground Service
                            RowzehPlaybackService.startPlayTrack(
                                context = context,
                                filePath = track.filePath,
                                title = track.title,
                                speaker = track.speaker,
                                volumePercent = schedule.volumePercent
                            )
                        } else {
                            val notification = RowzehNotificationHelper.buildAlertNotification(
                                context,
                                context.getString(R.string.alert_time_for_rowzeh_desc)
                            )
                            nm.notify(RowzehNotificationHelper.NOTIFICATION_ALERT_ID, notification)
                        }

                        // 4. Schedule strictly for the next eligible day (never again today)
                        val nextMillis = RowzehScheduler.scheduleNextAlarm(
                            context = context,
                            schedule = schedule,
                            intervals = intervals,
                            forceSkipToday = true
                        )
                        repository.updateNextSchedule(nextMillis)

                        // 5. Update Home Screen Widget
                        RowzehAppWidgetProvider.updateAllWidgets(context)
                    }
                } catch (e: Exception) {
                    Log.e("RowzehAlarmReceiver", "Error handling rowzeh alarm", e)
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }
}
