package edu.illinois.cs.cs124.ay2026.project;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

/**
 * Receives the daily alarm broadcast, shows the check-in reminder notification,
 * and reschedules the alarm for the same time tomorrow.
 *
 * <p>AlarmManager's exact repeating alarms are restricted on API 31+, so we
 * manually reschedule on each fire instead of using setRepeating.
 */
public class CheckInReminderReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        SharedPreferences prefs = context.getSharedPreferences(
                SettingsActivity.PREFS_NAME, Context.MODE_PRIVATE);

        // Only fire if the user still has notifications enabled.
        if (!prefs.getBoolean(SettingsActivity.KEY_NOTIFICATIONS, true)) {
            return;
        }

        NotificationHelper.showCheckInReminder(context);

        // Reschedule for the same time tomorrow.
        NotificationScheduler.scheduleNext(context);
    }
}
