package edu.illinois.cs.cs124.ay2026.project;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/**
 * Legacy broadcast receiver kept for manifest compatibility.
 * Inactivity checks are now handled by {@link InactivityCheckWorker} via WorkManager.
 */
public class InactivityCheckReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        // No-op — WorkManager handles inactivity checks now.
    }
}
