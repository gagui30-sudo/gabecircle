package edu.illinois.cs.cs124.ay2026.project;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.widget.ViewPager2;

/**
 * Hosts the 6-step onboarding flow using a ViewPager2.
 * Swiping is disabled — the user navigates with Next / Back buttons.
 * On completing the last step, marks onboarding as done and launches MainActivity.
 */
public class OnboardingActivity extends AppCompatActivity {

    private ViewPager2 viewPager;
    private Button btnNext;
    private Button btnBack;
    private LinearLayout dotContainer;
    private OnboardingPagerAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_onboarding);

        viewPager = findViewById(R.id.onboarding_view_pager);
        btnNext = findViewById(R.id.btn_next);
        btnBack = findViewById(R.id.btn_back);
        dotContainer = findViewById(R.id.dot_container);

        adapter = new OnboardingPagerAdapter(this);
        viewPager.setAdapter(adapter);
        // Disable swipe so the user can't skip validation.
        viewPager.setUserInputEnabled(false);

        buildDots(OnboardingPagerAdapter.NUM_STEPS);
        updateUi(0);

        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                updateUi(position);
            }
        });

        btnNext.setOnClickListener(v -> {
            int current = viewPager.getCurrentItem();
            Fragment fragment = getSupportFragmentManager()
                    .findFragmentByTag("f" + current);

            // Account step uses async Firebase — handle separately.
            if (fragment instanceof AccountFragment) {
                btnNext.setEnabled(false);
                btnNext.setText(R.string.onboarding_creating_account);
                ((AccountFragment) fragment).createAccount(new AccountFragment.OnAccountCreated() {
                    @Override
                    public void onSuccess() {
                        runOnUiThread(() -> {
                            btnNext.setEnabled(true);
                            updateUi(current);
                            viewPager.setCurrentItem(current + 1, true);
                        });
                    }

                    @Override
                    public void onError(String message) {
                        runOnUiThread(() -> {
                            btnNext.setEnabled(true);
                            updateUi(current);
                            if (message != null) {
                                Toast.makeText(OnboardingActivity.this,
                                        message, Toast.LENGTH_LONG).show();
                            }
                        });
                    }
                });
                return;
            }

            if (!validateStep(fragment)) return;

            if (current < OnboardingPagerAdapter.NUM_STEPS - 1) {
                viewPager.setCurrentItem(current + 1, true);
            } else {
                finishOnboarding();
            }
        });

        btnBack.setOnClickListener(v -> {
            int current = viewPager.getCurrentItem();
            if (current > 0) {
                viewPager.setCurrentItem(current - 1, true);
            }
        });
    }

    /** Calls isValid() on the current fragment if it supports validation. */
    private boolean validateStep(Fragment fragment) {
        if (fragment instanceof WelcomeFragment) return ((WelcomeFragment) fragment).isValid();
        if (fragment instanceof GoalFragment) return ((GoalFragment) fragment).isValid();
        if (fragment instanceof CircleSetupFragment) return ((CircleSetupFragment) fragment).isValid();
        if (fragment instanceof FrequencyFragment) return ((FrequencyFragment) fragment).isValid();
        if (fragment instanceof PrivacyFragment) return ((PrivacyFragment) fragment).isValid();
        return true;
    }

    /** Updates button labels, Back visibility, and dot highlights for the given step. */
    private void updateUi(int position) {
        int last = OnboardingPagerAdapter.NUM_STEPS - 1;
        btnNext.setText(position == last
                ? getString(R.string.action_get_started)
                : getString(R.string.action_next));
        btnBack.setVisibility(position == 0 ? View.INVISIBLE : View.VISIBLE);
        highlightDot(position);
    }

    /** Builds the row of dot indicators. */
    private void buildDots(int count) {
        int dotSize = (int) (10 * getResources().getDisplayMetrics().density);
        int dotMargin = (int) (6 * getResources().getDisplayMetrics().density);

        for (int i = 0; i < count; i++) {
            ImageView dot = new ImageView(this);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(dotSize, dotSize);
            params.setMargins(dotMargin, 0, dotMargin, 0);
            dot.setLayoutParams(params);
            dot.setImageResource(R.drawable.dot_inactive);
            dotContainer.addView(dot);
        }
    }

    /** Sets the dot at the given position to active; all others go inactive. */
    private void highlightDot(int activePosition) {
        for (int i = 0; i < dotContainer.getChildCount(); i++) {
            ImageView dot = (ImageView) dotContainer.getChildAt(i);
            dot.setImageResource(i == activePosition ? R.drawable.dot_active : R.drawable.dot_inactive);
        }
    }

    /** Launches the main app after onboarding is complete. */
    private void finishOnboarding() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
