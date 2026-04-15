package edu.illinois.cs.cs124.ay2026.project;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

/**
 * Restores the daily check-in alarm after the device reboots.
 *
 * <p>AlarmManager alarms are cleared when the device powers off.
 * This receiver listens for BOOT_COMPLETED and re-arms the alarm if
 * the user has notifications enabled.
 */
public class BootReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (!Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) return;

        SharedPreferences prefs = context.getSharedPreferences(
                SettingsActivity.PREFS_NAME, Context.MODE_PRIVATE);
        if (prefs.getBoolean(SettingsActivity.KEY_NOTIFICATIONS, true)) {
            NotificationScheduler.scheduleNext(context);
            NotificationScheduler.scheduleInactivityCheck(context);
        }
    }
}
