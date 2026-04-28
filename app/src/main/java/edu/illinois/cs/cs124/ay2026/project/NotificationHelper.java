package edu.illinois.cs.cs124.ay2026.project;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import androidx.annotation.RequiresApi;
import androidx.core.app.NotificationCompat;
import java.util.ArrayList;
import java.util.List;

/**
 * Manages the notification channel and builds the daily check-in reminder.
 *
 * <p>Call {@link #createChannel} once at app startup (in Application.onCreate).
 * Call {@link #showCheckInReminder} from the alarm receiver to post the notification.
 */
public class NotificationHelper {

    public static final String CHANNEL_ID              = "circle_checkin_reminders";
    public static final String CHANNEL_INACTIVITY      = "circle_inactivity_alerts";
    public static final String CHANNEL_SUPPORT         = "circle_support_requests";
    public static final String CHANNEL_CIRCLE_ACTIVITY = "circle_member_activity";

    static final int NOTIFICATION_ID              = 1001;
    static final int NOTIFICATION_INACTIVITY      = 1002;
    static final int NOTIFICATION_SUPPORT_SENT    = 1003;
    static final int NOTIFICATION_SUPPORT_RECV    = 1004;
    static final int NOTIFICATION_CIRCLE_ACTIVITY = 1005;

    /**
     * Creates all notification channels. Safe to call multiple times — no-op if they already exist.
     * Call this once in Application.onCreate.
     * Notification channels require API 26; this is a no-op on older devices.
     */
    public static void createChannel(Context context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return;
        createChannelsApi26(context);
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private static void createChannelsApi26(Context context) {
        NotificationManager nm = context.getSystemService(NotificationManager.class);

        NotificationChannel checkIn = new NotificationChannel(
                CHANNEL_ID, "Check-in Reminders", NotificationManager.IMPORTANCE_DEFAULT);
        checkIn.setDescription("Daily reminder to complete your Circle check-in");
        nm.createNotificationChannel(checkIn);

        NotificationChannel inactivity = new NotificationChannel(
                CHANNEL_INACTIVITY, "Inactivity Alerts", NotificationManager.IMPORTANCE_DEFAULT);
        inactivity.setDescription("Gentle reminders when a Circle member may need support");
        nm.createNotificationChannel(inactivity);

        NotificationChannel support = new NotificationChannel(
                CHANNEL_SUPPORT, "Circle Support", NotificationManager.IMPORTANCE_HIGH);
        support.setDescription("Notifications when a Circle member needs extra support");
        nm.createNotificationChannel(support);

        NotificationChannel activity = new NotificationChannel(
                CHANNEL_CIRCLE_ACTIVITY, "Circle Activity", NotificationManager.IMPORTANCE_DEFAULT);
        activity.setDescription("Notifications when Circle members complete their check-ins");
        nm.createNotificationChannel(activity);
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

    /**
     * Posts a notification listing Circle members who haven't checked in recently.
     * Fires from {@link InactivityCheckReceiver} when the daily check finds overdue members.
     */
    public static void showInactivityAlert(Context context, List<String> overdueNames) {
        String names = String.join(", ", overdueNames);
        String body = overdueNames.size() == 1
                ? names + " hasn't checked in recently. A kind message could mean a lot \uD83D\uDCAB"
                : names + " haven't checked in recently. Consider reaching out \uD83D\uDCAB";

        Intent tapIntent = new Intent(context, MainActivity.class);
        tapIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context, 0, tapIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Notification notification = new NotificationCompat.Builder(context, CHANNEL_INACTIVITY)
                .setSmallIcon(R.drawable.ic_check_in)
                .setContentTitle("Check in on your Circle \uD83E\uDEC2")
                .setContentText(body)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(body))
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)
                .build();

        context.getSystemService(NotificationManager.class)
                .notify(NOTIFICATION_INACTIVITY, notification);
    }

    /**
     * Posts two notifications when a user shares a support request with their Circle:
     * <ol>
     *   <li>A confirmation to the sender ("Your Circle has been notified")
     *   <li>A simulated preview of what Circle members would receive
     * </ol>
     */
    public static void showCircleSupportSent(Context context) {
        Intent tapIntent = new Intent(context, MainActivity.class);
        tapIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        PendingIntent pi = PendingIntent.getActivity(
                context, 0, tapIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        // 1. Confirmation to the person who sent the request.
        Notification sent = new NotificationCompat.Builder(context, CHANNEL_SUPPORT)
                .setSmallIcon(R.drawable.ic_check_in)
                .setContentTitle("Your Circle has been notified \uD83D\uDC99")
                .setContentText("Someone who cares about you will reach out soon. You\u2019re not alone.")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pi)
                .setAutoCancel(true)
                .build();
        context.getSystemService(NotificationManager.class)
                .notify(NOTIFICATION_SUPPORT_SENT, sent);

        // 2. Simulate what a Circle member would see on their device.
        Notification recv = new NotificationCompat.Builder(context, CHANNEL_SUPPORT)
                .setSmallIcon(R.drawable.ic_check_in)
                .setContentTitle("Someone in your Circle needs support \uD83D\uDC99")
                .setContentText("A member of your Circle could use a kind word right now. Reach out with a message.")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pi)
                .setAutoCancel(true)
                .build();
        context.getSystemService(NotificationManager.class)
                .notify(NOTIFICATION_SUPPORT_RECV, recv);
    }

    /**
     * Posts a notification when one or more Circle members checked in since the last poll.
     *
     * @param checkIns list of [displayName, moodEmoji] pairs — one entry per member
     */
    public static void showCircleMemberCheckedIn(Context context, List<String[]> checkIns) {
        if (checkIns.isEmpty()) return;

        String title, body;
        if (checkIns.size() == 1) {
            String name = checkIns.get(0)[0];
            String mood = checkIns.get(0)[1];
            title = name + " checked in" + (mood.isEmpty() ? "" : " " + mood);
            body = name + " completed their check-in. Open the app to see how they're doing.";
        } else {
            title = checkIns.size() + " Circle members checked in";
            List<String> names = new ArrayList<>();
            for (String[] entry : checkIns) names.add(entry[0]);
            body = String.join(", ", names) + " have all checked in today.";
        }

        Intent tapIntent = new Intent(context, MainActivity.class);
        tapIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        PendingIntent pi = PendingIntent.getActivity(context, 0, tapIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Notification notification = new NotificationCompat.Builder(context, CHANNEL_CIRCLE_ACTIVITY)
                .setSmallIcon(R.drawable.ic_check_in)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(body))
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setContentIntent(pi)
                .setAutoCancel(true)
                .build();

        context.getSystemService(NotificationManager.class)
                .notify(NOTIFICATION_CIRCLE_ACTIVITY, notification);
    }
}
