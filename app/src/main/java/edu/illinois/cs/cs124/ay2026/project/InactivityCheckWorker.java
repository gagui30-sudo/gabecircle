package edu.illinois.cs.cs124.ay2026.project;

import android.content.Context;
import android.content.SharedPreferences;
import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Background worker that checks whether any Circle member is overdue for a check-in
 * and fires a local notification if so. Scheduled daily by WorkManager.
 */
public class InactivityCheckWorker extends Worker {

    public InactivityCheckWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        SharedPreferences prefs = getApplicationContext()
                .getSharedPreferences(SettingsActivity.PREFS_NAME, Context.MODE_PRIVATE);

        if (!prefs.getBoolean(SettingsActivity.KEY_NOTIFICATIONS, true)) {
            return Result.success();
        }

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return Result.success();
        String uid = user.getUid();

        int thresholdHours = prefs.getInt(SettingsActivity.KEY_INACTIVITY_THRESHOLD, 48);
        long thresholdMs = TimeUnit.HOURS.toMillis(thresholdHours);

        CountDownLatch latch = new CountDownLatch(1);
        List<String> overdueNames = new ArrayList<>();

        FirebaseFirestore.getInstance()
                .collection("circles")
                .whereArrayContains("memberUids", uid)
                .get()
                .addOnSuccessListener(circles -> {
                    if (circles.isEmpty()) {
                        latch.countDown();
                        return;
                    }

                    AtomicInteger pending = new AtomicInteger(circles.size());
                    long now = System.currentTimeMillis();

                    for (QueryDocumentSnapshot circle : circles) {
                        circle.getReference().collection("members")
                                .get()
                                .addOnSuccessListener(members -> {
                                    for (QueryDocumentSnapshot member : members) {
                                        if (member.getId().equals(uid)) continue;
                                        Long lastCheckIn = member.getLong("lastCheckInAt");
                                        if (lastCheckIn != null && (now - lastCheckIn) > thresholdMs) {
                                            String name = member.getString("displayName");
                                            if (name != null && !overdueNames.contains(name)) {
                                                overdueNames.add(name);
                                            }
                                        }
                                    }
                                    if (pending.decrementAndGet() == 0) {
                                        if (!overdueNames.isEmpty()) {
                                            NotificationHelper.showInactivityAlert(
                                                    getApplicationContext(), overdueNames);
                                        }
                                        latch.countDown();
                                    }
                                })
                                .addOnFailureListener(e -> {
                                    if (pending.decrementAndGet() == 0) latch.countDown();
                                });
                    }
                })
                .addOnFailureListener(e -> latch.countDown());

        try {
            latch.await(30, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        return Result.success();
    }
}
