package edu.illinois.cs.cs124.ay2026.project;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;
import java.util.Calendar;
import java.util.concurrent.TimeUnit;

/**
 * Schedules and cancels the daily check-in reminder alarm.
 *
 * <p>We use {@link AlarmManager#setExactAndAllowWhileIdle} so the alarm fires even when
 * the device is in Doze mode. Because exact repeating alarms were restricted in API 31+,
 * we reschedule for the next day inside {@link CheckInReminderReceiver} each time it fires.
 * {@link BootReceiver} re-arms the alarm after a device reboot.
 */
public class NotificationScheduler {

    public static final String KEY_REMINDER_HOUR   = "pref_reminder_hour";
    public static final String KEY_REMINDER_MINUTE = "pref_reminder_minute";

    public static final int DEFAULT_HOUR   = 8;
    public static final int DEFAULT_MINUTE = 0;

    /**
     * Schedules the next alarm using the hour/minute stored in SharedPreferences.
     * If that time has already passed today, the alarm is set for tomorrow.
     */
    public static void scheduleNext(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(
                SettingsActivity.PREFS_NAME, Context.MODE_PRIVATE);
        int hour   = prefs.getInt(KEY_REMINDER_HOUR,   DEFAULT_HOUR);
        int minute = prefs.getInt(KEY_REMINDER_MINUTE, DEFAULT_MINUTE);
        scheduleAt(context, hour, minute);
    }

    /**
     * Schedules (or re-schedules) the alarm for the given hour and minute.
     * Saves the new time to SharedPreferences so it survives reboots.
     */
    public static void scheduleAt(Context context, int hour, int minute) {
        // Persist the chosen time.
        context.getSharedPreferences(SettingsActivity.PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putInt(KEY_REMINDER_HOUR, hour)
                .putInt(KEY_REMINDER_MINUTE, minute)
                .apply();

        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        PendingIntent pi = buildPendingIntent(context);

        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, hour);
        cal.set(Calendar.MINUTE, minute);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);

        // If the target time has already passed today, fire tomorrow instead.
        if (cal.getTimeInMillis() <= System.currentTimeMillis()) {
            cal.add(Calendar.DAY_OF_YEAR, 1);
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
            // SCHEDULE_EXACT_ALARM not granted — use inexact (fires within a ~15-min window).
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.getTimeInMillis(), pi);
        } else {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.getTimeInMillis(), pi);
        }
    }

    /** Cancels any pending check-in reminder alarm. */
    public static void cancel(Context context) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        alarmManager.cancel(buildPendingIntent(context));
    }

    private static final String INACTIVITY_WORK_TAG = "inactivity_check";

    /**
     * Schedules a periodic WorkManager task to run the inactivity check once a day.
     * Safe to call multiple times — KEEP policy means it won't replace an already-scheduled job.
     */
    public static void scheduleInactivityCheck(Context context) {
        PeriodicWorkRequest request = new PeriodicWorkRequest.Builder(
                InactivityCheckWorker.class, 24, TimeUnit.HOURS)
                .addTag(INACTIVITY_WORK_TAG)
                .build();
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                INACTIVITY_WORK_TAG,
                ExistingPeriodicWorkPolicy.KEEP,
                request);
    }

    private static final String ACTIVITY_WORK_TAG = "circle_activity_check";

    /**
     * Schedules a periodic WorkManager task to poll for new Circle member check-ins every 3 hours.
     * Safe to call multiple times — KEEP policy means it won't replace an already-scheduled job.
     */
    public static void scheduleCircleActivityCheck(Context context) {
        PeriodicWorkRequest request = new PeriodicWorkRequest.Builder(
                CircleActivityCheckWorker.class, 3, TimeUnit.HOURS)
                .addTag(ACTIVITY_WORK_TAG)
                .build();
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                ACTIVITY_WORK_TAG,
                ExistingPeriodicWorkPolicy.KEEP,
                request);
    }

    private static PendingIntent buildPendingIntent(Context context) {
        Intent intent = new Intent(context, CheckInReminderReceiver.class);
        return PendingIntent.getBroadcast(
                context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
    }

}
