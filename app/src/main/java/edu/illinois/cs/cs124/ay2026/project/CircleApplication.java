package edu.illinois.cs.cs124.ay2026.project;

import android.app.Application;
import android.content.SharedPreferences;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;

/**
 * Custom Application class that restores the user's saved theme and language
 * before any Activity is created.
 */
public class CircleApplication extends Application {

    @Override
    public void onCreate() {
        super.onCreate();

        // Create all notification channels early so they exist before any alarm fires.
        NotificationHelper.createChannel(this);

        // Schedule the daily inactivity check (no-op if already scheduled; safe to call each launch).
        NotificationScheduler.scheduleInactivityCheck(this);

        // Schedule the 3-hour poll for new Circle member check-ins.
        NotificationScheduler.scheduleCircleActivityCheck(this);

        SharedPreferences prefs = getSharedPreferences(ProfileActivity.PREFS_NAME, MODE_PRIVATE);

        // Restore appearance mode.
        String appearance = prefs.getString(ProfileActivity.KEY_APPEARANCE, "time");
        if ("dark".equals(appearance)) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }

        // Restore language.
        String lang = prefs.getString(ProfileActivity.KEY_LANGUAGE, "");
        if (!lang.isEmpty()) {
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(lang));
        }
    }
}
