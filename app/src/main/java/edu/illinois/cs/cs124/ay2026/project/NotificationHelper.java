package edu.illinois.cs.cs124.ay2026.project;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import androidx.core.app.NotificationCompat;

/**
 * Manages the notification channel and builds the daily check-in reminder.
 *
 * <p>Call {@link #createChannel} once at app startup (in Application.onCreate).
 * Call {@link #showCheckInReminder} from the alarm receiver to post the notification.
 */
public class NotificationHelper {

    public static final String CHANNEL_ID = "circle_checkin_reminders";
    static final int NOTIFICATION_ID = 1001;

    /** Creates the notification channel. Safe to call multiple times — no-op if it already exists. */
    public static void createChannel(Context context) {
        NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                "Check-in Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
        );
        channel.setDescription("Daily reminder to complete your Circle check-in");
        NotificationManager nm = context.getSystemService(NotificationManager.class);
        nm.createNotificationChannel(channel);
    }

    /** Builds and posts the check-in reminder notification. */
    public static void showCheckInReminder(Context context) {
        // Tapping the notification opens the app's main screen.
        Intent tapIntent = new Intent(context, MainActivity.class);
        tapIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context, 0, tapIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        Notification notification = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_check_in)
                .setContentTitle("Time for your Circle check-in \uD83C\uDF31")
                .setContentText("How are you feeling today? Your Circle is thinking of you.")
                .setStyle(new NotificationCompat.BigTextStyle()
                        .bigText("How are you feeling today? Your Circle is thinking of you."
                                + " Tap to check in — it only takes a moment."))
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)
                .build();

        NotificationManager nm = context.getSystemService(NotificationManager.class);
        nm.notify(NOTIFICATION_ID, notification);
    }
}
