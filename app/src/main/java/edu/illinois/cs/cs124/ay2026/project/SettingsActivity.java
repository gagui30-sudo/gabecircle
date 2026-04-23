package edu.illinois.cs.cs124.ay2026.project;

import android.app.TimePickerDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import edu.illinois.cs.cs124.ay2026.project.data.AppDatabase;
import java.util.Locale;
import java.util.concurrent.Executors;

/**
 * App settings — display name, default share preference, notification toggle + time picker,
 * and data management. Values are persisted in SharedPreferences so they survive process restarts.
 */
public class SettingsActivity extends AppCompatActivity {

    public static final String PREFS_NAME                = "circle_settings";
    public static final String KEY_DISPLAY_NAME           = "pref_display_name";
    public static final String KEY_DEFAULT_SHARE          = "pref_default_share";
    public static final String KEY_NOTIFICATIONS          = "pref_notifications";
    public static final String KEY_INACTIVITY_THRESHOLD   = "pref_inactivity_threshold";

    private TextView reminderTimeLabel;
    private TextView inactivityThresholdLabel;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        // Back button.
        findViewById(R.id.button_back).setOnClickListener(v -> finish());

        // Display name.
        TextInputEditText nameInput = findViewById(R.id.input_display_name);
        nameInput.setText(prefs.getString(KEY_DISPLAY_NAME, ""));
        nameInput.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) {
                String name = nameInput.getText() != null
                        ? nameInput.getText().toString().trim() : "";
                prefs.edit().putString(KEY_DISPLAY_NAME, name).apply();
            }
        });

        // Default share toggle.
        Switch shareSwitch = findViewById(R.id.switch_default_share);
        shareSwitch.setChecked(prefs.getBoolean(KEY_DEFAULT_SHARE, false));
        shareSwitch.setOnCheckedChangeListener((btn, checked) ->
                prefs.edit().putBoolean(KEY_DEFAULT_SHARE, checked).apply());

        // Notifications toggle — actually schedules / cancels the daily alarm.
        Switch notifSwitch = findViewById(R.id.switch_notifications);
        notifSwitch.setChecked(prefs.getBoolean(KEY_NOTIFICATIONS, true));
        notifSwitch.setOnCheckedChangeListener((btn, checked) -> {
            prefs.edit().putBoolean(KEY_NOTIFICATIONS, checked).apply();
            if (checked) {
                NotificationScheduler.scheduleNext(this);
            } else {
                NotificationScheduler.cancel(this);
            }
            updateReminderTimeRowVisibility(checked);
        });

        // Reminder time row — tapping opens a time picker.
        reminderTimeLabel = findViewById(R.id.text_reminder_time_value);
        refreshReminderTimeLabel();
        updateReminderTimeRowVisibility(prefs.getBoolean(KEY_NOTIFICATIONS, true));

        findViewById(R.id.row_reminder_time).setOnClickListener(v -> showTimePicker());

        // Inactivity threshold row — tapping opens a choice dialog.
        inactivityThresholdLabel = findViewById(R.id.text_inactivity_threshold_value);
        refreshInactivityThresholdLabel();
        findViewById(R.id.row_inactivity_threshold).setOnClickListener(v -> showThresholdPicker());

        // Clear all data.
        findViewById(R.id.button_clear_data).setOnClickListener(v ->
                new MaterialAlertDialogBuilder(this)
                        .setTitle("Clear all data?")
                        .setMessage("This will permanently delete all your check-ins, journal entries, "
                                + "circles, and to-dos. This cannot be undone.")
                        .setPositiveButton("Delete everything", (d, which) -> clearAllData())
                        .setNegativeButton("Cancel", null)
                        .show());
    }

    private void showTimePicker() {
        int hour   = prefs.getInt(NotificationScheduler.KEY_REMINDER_HOUR,
                NotificationScheduler.DEFAULT_HOUR);
        int minute = prefs.getInt(NotificationScheduler.KEY_REMINDER_MINUTE,
                NotificationScheduler.DEFAULT_MINUTE);

        new TimePickerDialog(this, (view, h, m) -> {
            NotificationScheduler.scheduleAt(this, h, m);
            refreshReminderTimeLabel();
            Toast.makeText(this, "Reminder set for " + formatTime(h, m), Toast.LENGTH_SHORT).show();
        }, hour, minute, false).show();
    }

    private void showThresholdPicker() {
        String[] options = {"24 hours (1 day)", "48 hours (2 days)", "72 hours (3 days)"};
        int[] hours = {24, 48, 72};
        int current = prefs.getInt(KEY_INACTIVITY_THRESHOLD, 48);
        int selected = 1; // default 48h
        for (int i = 0; i < hours.length; i++) {
            if (hours[i] == current) { selected = i; break; }
        }

        new MaterialAlertDialogBuilder(this)
                .setTitle("Inactivity alert threshold")
                .setSingleChoiceItems(options, selected, (d, which) -> {
                    prefs.edit().putInt(KEY_INACTIVITY_THRESHOLD, hours[which]).apply();
                    refreshInactivityThresholdLabel();
                    d.dismiss();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void refreshInactivityThresholdLabel() {
        int hours = prefs.getInt(KEY_INACTIVITY_THRESHOLD, 48);
        inactivityThresholdLabel.setText(hours + " hrs");
    }

    private void refreshReminderTimeLabel() {
        int hour   = prefs.getInt(NotificationScheduler.KEY_REMINDER_HOUR,
                NotificationScheduler.DEFAULT_HOUR);
        int minute = prefs.getInt(NotificationScheduler.KEY_REMINDER_MINUTE,
                NotificationScheduler.DEFAULT_MINUTE);
        reminderTimeLabel.setText(formatTime(hour, minute));
    }

    private void updateReminderTimeRowVisibility(boolean notificationsEnabled) {
        int visibility = notificationsEnabled
                ? android.view.View.VISIBLE : android.view.View.GONE;
        findViewById(R.id.divider_reminder_time).setVisibility(visibility);
        findViewById(R.id.row_reminder_time).setVisibility(visibility);
    }

    private static String formatTime(int hour, int minute) {
        String amPm = hour < 12 ? "AM" : "PM";
        int displayHour = hour % 12;
        if (displayHour == 0) displayHour = 12;
        return String.format(Locale.getDefault(), "%d:%02d %s", displayHour, minute, amPm);
    }

    private void clearAllData() {
        Executors.newSingleThreadExecutor().execute(() -> {
            AppDatabase db = AppDatabase.getInstance(getApplicationContext());
            db.checkInDao().deleteAll();
            db.journalEntryDao().deleteAll();
            db.todoDao().deleteAll();
            runOnUiThread(() ->
                    Toast.makeText(this, "All data cleared", Toast.LENGTH_SHORT).show());
        });
    }
}
