package edu.illinois.cs.cs124.ay2026.project;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

/**
 * Provides one fragment per tab in the order they appear in the bottom navigation bar:
 * Home → Journal (check-in + journal merged) → To-Do → Circles → Resources
 */
public class MainPagerAdapter extends FragmentStateAdapter {

    static final int TAB_HOME      = 0;
    static final int TAB_JOURNAL   = 1;
    static final int TAB_TODO      = 2;
    static final int TAB_CIRCLES   = 3;
    static final int TAB_RESOURCES = 4;
    static final int TAB_COUNT     = 5;

    public MainPagerAdapter(@NonNull FragmentActivity activity) {
        super(activity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case TAB_HOME:      return new HomeFragment();
            case TAB_JOURNAL:   return new CheckInFragment();
            case TAB_TODO:      return new TodoFragment();
            case TAB_CIRCLES:   return new CirclesFragment();
            case TAB_RESOURCES: return new ResourcesFragment();
            default: throw new IllegalArgumentException("Unexpected tab position: " + position);
        }
    }

    @Override
    public int getItemCount() {
        return TAB_COUNT;
    }
}
