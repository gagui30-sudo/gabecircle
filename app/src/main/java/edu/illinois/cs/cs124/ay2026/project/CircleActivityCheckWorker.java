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
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Background worker that polls Firestore for new Circle member check-ins
 * and fires a local notification when someone has checked in since the last poll.
 *
 * <p>Runs every 3 hours via WorkManager. Stores the last-seen check-in timestamp
 * per member UID in SharedPreferences so it only notifies about genuinely new check-ins.
 */
public class CircleActivityCheckWorker extends Worker {

    static final String PREFS_NAME        = "circle_activity_prefs";
    static final String PREFIX_LAST_SEEN  = "last_seen_";

    public CircleActivityCheckWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        SharedPreferences settings = getApplicationContext()
                .getSharedPreferences(SettingsActivity.PREFS_NAME, Context.MODE_PRIVATE);
        if (!settings.getBoolean(SettingsActivity.KEY_NOTIFICATIONS, true)) {
            return Result.success();
        }

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return Result.success();
        String myUid = user.getUid();

        SharedPreferences seenPrefs = getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);

        // Thread-safe collections — Firestore callbacks can fire concurrently.
        List<String[]> newCheckIns = Collections.synchronizedList(new ArrayList<>());
        Set<String> notifiedUids   = Collections.synchronizedSet(new HashSet<>());

        CountDownLatch latch = new CountDownLatch(1);

        FirebaseFirestore.getInstance()
                .collection("circles")
                .whereArrayContains("memberUids", myUid)
                .get()
                .addOnSuccessListener(circles -> {
                    if (circles.isEmpty()) {
                        latch.countDown();
                        return;
                    }

                    AtomicInteger pending = new AtomicInteger(circles.size());

                    for (QueryDocumentSnapshot circle : circles) {
                        circle.getReference().collection("members")
                                .get()
                                .addOnSuccessListener(members -> {
                                    for (QueryDocumentSnapshot member : members) {
                                        String memberId = member.getId();
                                        if (memberId.equals(myUid)) continue;

                                        Long lastCheckIn = member.getLong("lastCheckInAt");
                                        if (lastCheckIn == null) continue;

                                        long lastSeen = seenPrefs.getLong(
                                                PREFIX_LAST_SEEN + memberId, 0);

                                        // New check-in and not yet queued (member may be in multiple circles).
                                        if (lastCheckIn > lastSeen && notifiedUids.add(memberId)) {
                                            String name = member.getString("displayName");
                                            Long score  = member.getLong("lastMoodScore");
                                            String mood = score != null ? moodEmoji(score.intValue()) : "";
                                            newCheckIns.add(new String[]{
                                                name != null ? name : "Someone", mood
                                            });
                                            seenPrefs.edit()
                                                    .putLong(PREFIX_LAST_SEEN + memberId, lastCheckIn)
                                                    .apply();
                                        }
                                    }

                                    if (pending.decrementAndGet() == 0) {
                                        if (!newCheckIns.isEmpty()) {
                                            NotificationHelper.showCircleMemberCheckedIn(
                                                    getApplicationContext(), newCheckIns);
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

    private String moodEmoji(int score) {
        if (score <= 2) return "😔";
        if (score <= 4) return "😞";
        if (score <= 6) return "😐";
        if (score <= 8) return "🙂";
        return "😄";
    }
}
