package edu.illinois.cs.cs124.ay2026.project;

import android.Manifest;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.viewpager2.widget.ViewPager2;
import com.google.android.material.bottomnavigation.BottomNavigationView;

/**
 * Main activity — hosts a ViewPager2 so tabs can be swiped between,
 * with the bottom navigation bar kept in sync.
 */
public class MainActivity extends AppCompatActivity {

    // Bottom-nav item IDs in the same order as MainPagerAdapter tabs.
    private static final int[] NAV_IDS = {
        R.id.nav_circles,
        R.id.nav_journal,
        R.id.nav_home,
        R.id.nav_todo,
        R.id.nav_resources
    };

    private static final int REQUEST_NOTIFICATION_PERMISSION = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        requestNotificationPermissionIfNeeded();

        ViewPager2 viewPager = findViewById(R.id.view_pager);
        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);

        viewPager.setAdapter(new MainPagerAdapter(this));
        viewPager.setPageTransformer(new ZoomPageTransformer());
        // Disable outer swipe — the wellness tab hosts its own inner ViewPager2,
        // and nested horizontal pagers conflict on touch. Bottom nav handles tab switching.
        viewPager.setUserInputEnabled(false);

        // Swipe → update bottom nav.
        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                int itemId = NAV_IDS[position];
                if (bottomNav.getSelectedItemId() != itemId) {
                    bottomNav.setSelectedItemId(itemId);
                }
            }
        });

        // Tap bottom nav → scroll ViewPager2 to that tab.
        bottomNav.setOnItemSelectedListener(item -> {
            int position = indexOfNavId(item.getItemId());
            if (position < 0) return false;
            if (viewPager.getCurrentItem() != position) {
                viewPager.setCurrentItem(position, true);
            }
            return true;
        });

        // Defer initial page to after layout so onPageSelected fires correctly
        // and the bottom nav highlight lands on Home rather than the default first item.
        viewPager.post(() -> viewPager.setCurrentItem(MainPagerAdapter.TAB_HOME, false));
    }

    /**
     * Asks for POST_NOTIFICATIONS on Android 13+ the first time the user opens the app.
     * If granted (or already granted), schedules the daily alarm if notifications are enabled.
     */
    private void requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(
                        this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS},
                        REQUEST_NOTIFICATION_PERMISSION
                );
                return; // Alarm will be scheduled in onRequestPermissionsResult if granted.
            }
        }
        maybeScheduleAlarm();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_NOTIFICATION_PERMISSION) {
            // Schedule regardless — the user may grant it later via system settings.
            maybeScheduleAlarm();
        }
    }

    /** Schedules the daily alarm if the user has notifications enabled. */
    private void maybeScheduleAlarm() {
        SharedPreferences prefs = getSharedPreferences(SettingsActivity.PREFS_NAME, MODE_PRIVATE);
        if (prefs.getBoolean(SettingsActivity.KEY_NOTIFICATIONS, true)) {
            NotificationScheduler.scheduleNext(this);
        }
    }

    /** Returns the tab position for a bottom-nav item ID, or -1 if not found. */
    private int indexOfNavId(int itemId) {
        for (int i = 0; i < NAV_IDS.length; i++) {
            if (NAV_IDS[i] == itemId) return i;
        }
        return -1;
    }

    /**
     * Page transformer that scales and fades pages as they move off-centre,
     * giving the feeling of zooming into or out of a space on a map.
     */
    private static class ZoomPageTransformer implements ViewPager2.PageTransformer {

        private static final float MIN_SCALE = 0.82f;
        private static final float MIN_ALPHA = 0.5f;

        @Override
        public void transformPage(@NonNull View page, float position) {
            if (position < -1 || position > 1) {
                // Page is off-screen — fully hide it.
                page.setAlpha(0f);
            } else {
                float scale = Math.max(MIN_SCALE, 1f - Math.abs(position) * (1f - MIN_SCALE));
                float alpha = MIN_ALPHA + (scale - MIN_SCALE) / (1f - MIN_SCALE) * (1f - MIN_ALPHA);

                page.setScaleX(scale);
                page.setScaleY(scale);
                page.setAlpha(alpha);

                // Compensate for the default slide so pages overlap at centre.
                float offset = page.getWidth() * (1f - scale) / 2f;
                if (position < 0) {
                    page.setTranslationX(offset);
                } else {
                    page.setTranslationX(-offset);
                }
            }
        }
    }
}
