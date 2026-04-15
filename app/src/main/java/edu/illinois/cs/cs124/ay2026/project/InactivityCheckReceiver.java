package edu.illinois.cs.cs124.ay2026.project;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import edu.illinois.cs.cs124.ay2026.project.data.AppDatabase;
import edu.illinois.cs.cs124.ay2026.project.data.CircleMember;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;

/**
 * Runs once a day to check whether any Circle member is overdue for a check-in.
 *
 * <p>If one or more members haven't been logged in {@link CircleMemberAdapter#INACTIVE_THRESHOLD_MS},
 * a gentle inactivity notification is posted reminding the user to reach out.
 * After firing, it reschedules itself for the next day.
 */
public class InactivityCheckReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        // Run the DB query off the main thread.
        Executors.newSingleThreadExecutor().execute(() -> {
            List<CircleMember> allMembers =
                    AppDatabase.getInstance(context).circleMemberDao().getAllSync();

            long now = System.currentTimeMillis();
            List<String> overdueNames = new ArrayList<>();

            for (CircleMember member : allMembers) {
                long msAgo = now - member.getLastCheckInAt();
                if (msAgo >= CircleMemberAdapter.INACTIVE_THRESHOLD_MS) {
                    overdueNames.add(member.getName());
                }
            }

            if (!overdueNames.isEmpty()) {
                NotificationHelper.showInactivityAlert(context, overdueNames);
            }

            // Reschedule for tomorrow.
            NotificationScheduler.scheduleInactivityCheck(context);
        });
    }
}
