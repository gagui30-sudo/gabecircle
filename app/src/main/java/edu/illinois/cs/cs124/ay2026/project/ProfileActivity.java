package edu.illinois.cs.cs124.ay2026.project;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

/**
 * Profile screen — lets the user set their name, username, profile picture,
 * appearance mode, and language preference.
 */
public class ProfileActivity extends AppCompatActivity {

    // ── SharedPreferences keys (also used by CircleApplication on startup) ──
    public static final String PREFS_NAME = "circle_settings";
    public static final String KEY_DISPLAY_NAME  = "pref_display_name";
    public static final String KEY_USERNAME       = "pref_username";
    public static final String KEY_APPEARANCE     = "pref_appearance";   // "time" | "light" | "dark"
    public static final String KEY_LANGUAGE       = "pref_language";     // BCP-47 tag or ""
    public static final String KEY_PROFILE_PIC_PATH = "pref_profile_pic_path";

    private static final String[][] LANGUAGES = {
        {"", "System default"},
        {"en", "English"},
        {"es", "Español"},
        {"fr", "Français"},
        {"pt", "Português"},
    };

    private SharedPreferences prefs;
    private ImageView profileImageView;
    private TextInputEditText nameInput;
    private TextInputEditText usernameInput;
    private MaterialButtonToggleGroup appearanceToggle;
    private TextView languageValue;

    private final ActivityResultLauncher<Intent> imagePickerLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(),
                    result -> {
                        if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                            Uri uri = result.getData().getData();
                            if (uri != null) {
                                saveAndDisplayProfilePic(uri);
                            }
                        }
                    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        profileImageView = findViewById(R.id.image_profile);
        nameInput        = findViewById(R.id.input_display_name);
        usernameInput    = findViewById(R.id.input_username);
        appearanceToggle = findViewById(R.id.toggle_appearance);
        languageValue    = findViewById(R.id.text_language_value);

        // Back button.
        findViewById(R.id.button_back).setOnClickListener(v -> finish());

        loadSavedValues();
        setupListeners();
    }

    // ── Load ────────────────────────────────────────────────────────────────

    private void loadSavedValues() {
        // Profile picture.
        String picPath = prefs.getString(KEY_PROFILE_PIC_PATH, "");
        if (!picPath.isEmpty()) {
            File file = new File(picPath);
            if (file.exists()) {
                profileImageView.setImageBitmap(BitmapFactory.decodeFile(picPath));
            }
        }

        // Name / username.
        nameInput.setText(prefs.getString(KEY_DISPLAY_NAME, ""));
        usernameInput.setText(prefs.getString(KEY_USERNAME, ""));

        // Appearance toggle.
        String appearance = prefs.getString(KEY_APPEARANCE, "time");
        switch (appearance) {
            case "light":
                appearanceToggle.check(R.id.btn_appearance_light);
                break;
            case "dark":
                appearanceToggle.check(R.id.btn_appearance_dark);
                break;
            default:
                appearanceToggle.check(R.id.btn_appearance_time);
        }

        // Language label.
        String savedLang = prefs.getString(KEY_LANGUAGE, "");
        languageValue.setText(labelForTag(savedLang));
    }

    // ── Listeners ───────────────────────────────────────────────────────────

    private void setupListeners() {
        // Profile picture tap.
        profileImageView.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            imagePickerLauncher.launch(intent);
        });

        // Name — auto-save on change.
        nameInput.addTextChangedListener(new SimpleTextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                prefs.edit().putString(KEY_DISPLAY_NAME, s.toString().trim()).apply();
            }
        });

        // Username — auto-save on change.
        usernameInput.addTextChangedListener(new SimpleTextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                prefs.edit().putString(KEY_USERNAME, s.toString().trim()).apply();
            }
        });

        // Appearance toggle.
        appearanceToggle.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (!isChecked) return;
            String mode;
            if (checkedId == R.id.btn_appearance_light) {
                mode = "light";
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            } else if (checkedId == R.id.btn_appearance_dark) {
                mode = "dark";
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            } else {
                mode = "time";
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
            }
            prefs.edit().putString(KEY_APPEARANCE, mode).apply();
        });

        // Language row tap — show picker dialog.
        findViewById(R.id.row_language).setOnClickListener(v -> showLanguagePicker());
    }

    // ── Profile picture ─────────────────────────────────────────────────────

    private void saveAndDisplayProfilePic(Uri uri) {
        try (InputStream in = getContentResolver().openInputStream(uri)) {
            if (in == null) return;
            Bitmap bmp = BitmapFactory.decodeStream(in);
            File outFile = new File(getFilesDir(), "profile_pic.jpg");
            try (FileOutputStream out = new FileOutputStream(outFile)) {
                bmp.compress(Bitmap.CompressFormat.JPEG, 85, out);
            }
            prefs.edit().putString(KEY_PROFILE_PIC_PATH, outFile.getAbsolutePath()).apply();
            profileImageView.setImageBitmap(bmp);
        } catch (IOException e) {
            Toast.makeText(this, "Could not save photo.", Toast.LENGTH_SHORT).show();
        }
    }

    // ── Language picker ──────────────────────────────────────────────────────

    private void showLanguagePicker() {
        String[] labels = new String[LANGUAGES.length];
        for (int i = 0; i < LANGUAGES.length; i++) {
            labels[i] = LANGUAGES[i][1];
        }
        String currentTag = prefs.getString(KEY_LANGUAGE, "");
        int currentIndex = 0;
        for (int i = 0; i < LANGUAGES.length; i++) {
            if (LANGUAGES[i][0].equals(currentTag)) {
                currentIndex = i;
                break;
            }
        }
        final int[] selected = {currentIndex};
        new MaterialAlertDialogBuilder(this)
                .setTitle("Language")
                .setSingleChoiceItems(labels, currentIndex, (dialog, which) -> selected[0] = which)
                .setPositiveButton("Apply", (dialog, which) -> applyLanguage(LANGUAGES[selected[0]][0]))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void applyLanguage(String tag) {
        prefs.edit().putString(KEY_LANGUAGE, tag).apply();
        languageValue.setText(labelForTag(tag));
        if (tag.isEmpty()) {
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.getEmptyLocaleList());
        } else {
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tag));
        }
    }

    private String labelForTag(String tag) {
        for (String[] pair : LANGUAGES) {
            if (pair[0].equals(tag)) return pair[1];
        }
        return "System default";
    }

    // ── Helper ───────────────────────────────────────────────────────────────

    /** Convenience TextWatcher that only requires afterTextChanged to be overridden. */
    private abstract static class SimpleTextWatcher implements TextWatcher {
        @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
        @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
    }
}
