package edu.illinois.cs.cs124.ay2026.project;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
/**
 * Invisible launcher activity. Checks whether onboarding has been completed and
 * routes the user either to OnboardingActivity (first launch) or MainActivity
 * (returning user). Finishes immediately so it never appears on the back stack.
 */
public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences prefs = getSharedPreferences("circle_prefs", MODE_PRIVATE);
        boolean onboardingComplete = prefs.getBoolean("onboarding_complete", false);

        Intent intent = onboardingComplete
                ? new Intent(this, MainActivity.class)
                : new Intent(this, OnboardingActivity.class);

        startActivity(intent);
        finish();
    }
}
