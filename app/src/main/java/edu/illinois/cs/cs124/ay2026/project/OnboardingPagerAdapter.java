package edu.illinois.cs.cs124.ay2026.project;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

/**
 * Supplies the 6 onboarding step fragments to the ViewPager2 in OnboardingActivity.
 * Each position maps to one step of the onboarding flow.
 */
public class OnboardingPagerAdapter extends FragmentStateAdapter {

    static final int NUM_STEPS = 6;

    public OnboardingPagerAdapter(@NonNull FragmentActivity activity) {
        super(activity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0: return new WelcomeFragment();
            case 1: return new AccountFragment();
            case 2: return new GoalFragment();
            case 3: return new CircleSetupFragment();
            case 4: return new FrequencyFragment();
            case 5: return new PrivacyFragment();
            default: throw new IllegalArgumentException("Unknown onboarding step: " + position);
        }
    }

    @Override
    public int getItemCount() {
        return NUM_STEPS;
    }
}
