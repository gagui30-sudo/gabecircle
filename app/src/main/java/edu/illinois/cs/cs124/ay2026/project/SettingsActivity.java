package edu.illinois.cs.cs124.ay2026.project;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Switch;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import edu.illinois.cs.cs124.ay2026.project.data.AppDatabase;
import java.util.concurrent.Executors;

/**
 * App settings — display name, default share preference, notification toggle, data management.
 * Values are persisted in SharedPreferences so they survive process restarts.
 */
public class SettingsActivity extends AppCompatActivity {

    public static final String PREFS_NAME      = "circle_settings";
    public static final String KEY_DISPLAY_NAME = "pref_display_name";
    public static final String KEY_DEFAULT_SHARE = "pref_default_share";
    public static final String KEY_NOTIFICATIONS = "pref_notifications";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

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

        // Notifications toggle (stored; FCM wiring is a future step).
        Switch notifSwitch = findViewById(R.id.switch_notifications);
        notifSwitch.setChecked(prefs.getBoolean(KEY_NOTIFICATIONS, true));
        notifSwitch.setOnCheckedChangeListener((btn, checked) ->
                prefs.edit().putBoolean(KEY_NOTIFICATIONS, checked).apply());

        // Clear all data.
        findViewById(R.id.button_clear_data).setOnClickListener(v ->
                new MaterialAlertDialogBuilder(this)
                        .setTitle("Clear all data?")
                        .setMessage("This will permanently delete all your check-ins, journal entries, circles, and to-dos. This cannot be undone.")
                        .setPositiveButton("Delete everything", (d, which) -> clearAllData())
                        .setNegativeButton("Cancel", null)
                        .show());
    }

    private void clearAllData() {
        Executors.newSingleThreadExecutor().execute(() -> {
            AppDatabase db = AppDatabase.getInstance(getApplicationContext());
            db.checkInDao().deleteAll();
            db.journalEntryDao().deleteAll();
            db.circleDao().deleteAll();
            db.todoDao().deleteAll();
            runOnUiThread(() ->
                    Toast.makeText(this, "All data cleared", Toast.LENGTH_SHORT).show());
        });
    }
}
