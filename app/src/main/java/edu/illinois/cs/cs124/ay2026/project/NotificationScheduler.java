package edu.illinois.cs.cs124.ay2026.project;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import java.util.Calendar;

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

    /**
     * Schedules (or re-schedules) the daily inactivity check for noon each day.
     * Uses request code 1 so it doesn't conflict with the check-in reminder (request code 0).
     */
    public static void scheduleInactivityCheck(Context context) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        PendingIntent pi = buildInactivityPendingIntent(context);

        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 12);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);

        if (cal.getTimeInMillis() <= System.currentTimeMillis()) {
            cal.add(Calendar.DAY_OF_YEAR, 1);
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.getTimeInMillis(), pi);
        } else {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.getTimeInMillis(), pi);
        }
    }

    private static PendingIntent buildPendingIntent(Context context) {
        Intent intent = new Intent(context, CheckInReminderReceiver.class);
        return PendingIntent.getBroadcast(
                context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
    }

    private static PendingIntent buildInactivityPendingIntent(Context context) {
        Intent intent = new Intent(context, InactivityCheckReceiver.class);
        return PendingIntent.getBroadcast(
                context, 1, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
    }
}
