package edu.illinois.cs.cs124.ay2026.project;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/**
 * Runs once a day to check whether any Circle member is overdue for a check-in.
 *
 * <p>TODO: Inactivity checks now require reading from Firestore. BroadcastReceivers
 * have a short execution window that doesn't play well with async Firestore queries.
 * This needs to be reworked — options include a WorkManager task or a Cloud Function
 * that pushes a notification server-side. For now, the receiver reschedules itself
 * without checking, so the alarm stays alive for when we implement this properly.
 */
public class InactivityCheckReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        NotificationScheduler.scheduleInactivityCheck(context);
    }
}
