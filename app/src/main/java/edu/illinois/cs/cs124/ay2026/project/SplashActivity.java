package edu.illinois.cs.cs124.ay2026.project;

import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.View;
import android.view.animation.OvershootInterpolator;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

/**
 * Splash screen shown every time the app launches.
 * The plant icon bounces in, then a gentle pulse loop plays until the user taps.
 * Tapping anywhere determines whether to route to OnboardingActivity or MainActivity.
 */
public class SplashActivity extends AppCompatActivity {

    private boolean navigated = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        View iconContainer = findViewById(R.id.icon_container);
        TextView tapHint = findViewById(R.id.text_tap_hint);
        View appName = findViewById(R.id.text_app_name);
        View tagline = findViewById(R.id.text_tagline);

        // Icon circle — soft sage glow matching the welcome screen.
        applyCircle(iconContainer, 0x33FFFFFF, 0x1AFFFFFF);

        // Start everything invisible; animate in.
        iconContainer.setScaleX(0f);
        iconContainer.setScaleY(0f);
        iconContainer.setAlpha(0f);
        appName.setAlpha(0f);
        appName.setTranslationY(24f);
        tagline.setAlpha(0f);
        tagline.setTranslationY(16f);
        tapHint.setAlpha(0f);

        // Icon bounces in with overshoot.
        iconContainer.animate()
                .scaleX(1f).scaleY(1f).alpha(1f)
                .setDuration(520)
                .setInterpolator(new OvershootInterpolator(1.6f))
                .withEndAction(() -> startPulse(iconContainer))
                .start();

        // App name slides up shortly after.
        appName.animate()
                .alpha(1f).translationY(0f)
                .setStartDelay(280)
                .setDuration(380)
                .start();

        // Tagline follows.
        tagline.animate()
                .alpha(1f).translationY(0f)
                .setStartDelay(420)
                .setDuration(380)
                .start();

        // Tap hint fades in last.
        tapHint.animate()
                .alpha(1f)
                .setStartDelay(700)
                .setDuration(400)
                .withEndAction(() -> startHintPulse(tapHint))
                .start();

        // Tap anywhere → proceed.
        findViewById(R.id.splash_root).setOnClickListener(v -> proceed());
    }

    /** Gentle scale pulse on the icon so it feels alive while waiting. */
    private void startPulse(View view) {
        ObjectAnimator pulse = ObjectAnimator.ofPropertyValuesHolder(view,
                PropertyValuesHolder.ofFloat(View.SCALE_X, 1f, 1.08f, 1f),
                PropertyValuesHolder.ofFloat(View.SCALE_Y, 1f, 1.08f, 1f));
        pulse.setDuration(1400);
        pulse.setRepeatCount(ObjectAnimator.INFINITE);
        pulse.start();
    }

    /** Slow alpha fade on the "tap" hint to draw the eye. */
    private void startHintPulse(View view) {
        ObjectAnimator hint = ObjectAnimator.ofFloat(view, View.ALPHA, 1f, 0.35f, 1f);
        hint.setDuration(1800);
        hint.setRepeatCount(ObjectAnimator.INFINITE);
        hint.start();
    }

    /** Routes to onboarding (first launch) or home (returning user). */
    private void proceed() {
        if (navigated) return;
        navigated = true;

        SharedPreferences prefs = getSharedPreferences("circle_prefs", MODE_PRIVATE);
        boolean onboardingComplete = prefs.getBoolean("onboarding_complete", false);

        Intent intent = onboardingComplete
                ? new Intent(this, MainActivity.class)
                : new Intent(this, OnboardingActivity.class);

        startActivity(intent);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    }

    /** White semi-transparent circle as the icon's glow backdrop. */
    private void applyCircle(View view, int colorStart, int colorEnd) {
        GradientDrawable circle = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{colorStart, colorEnd}
        );
        circle.setShape(GradientDrawable.OVAL);
        view.setBackground(circle);
    }
}
