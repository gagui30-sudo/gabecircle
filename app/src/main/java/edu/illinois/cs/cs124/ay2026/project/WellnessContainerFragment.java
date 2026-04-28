package edu.illinois.cs.cs124.ay2026.project;

import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

/**
 * Tab host that puts Journal, Today (wellness hub), and Check-In side by side.
 *
 * <p>Starts on the Today page. The user can swipe left for Journal or right for Check-In,
 * or tap the pill tabs at the top to jump directly.
 */
public class WellnessContainerFragment extends Fragment {

    /** Set by other screens before navigating here to open a specific page (0=Journal, 2=CheckIn). */
    static int pendingPage = -1;

    private ViewPager2 pager;
    private TextView tabJournal, tabToday, tabCheckIn;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
            @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_wellness_container, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        pager       = view.findViewById(R.id.wellness_pager);
        tabJournal  = view.findViewById(R.id.tab_journal);
        tabToday    = view.findViewById(R.id.tab_today);
        tabCheckIn  = view.findViewById(R.id.tab_checkin);

        pager.setAdapter(new InnerAdapter(this));
        pager.setOffscreenPageLimit(2); // keep all 3 pages alive to avoid reload flicker
        pager.setCurrentItem(1, false);

        pager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                updateTabs(position);
            }
        });

        updateTabs(1);
        tabJournal.setOnClickListener(v -> pager.setCurrentItem(0, true));
        tabToday.setOnClickListener(v   -> pager.setCurrentItem(1, true));
        tabCheckIn.setOnClickListener(v -> pager.setCurrentItem(2, true));
    }

    @Override
    public void onResume() {
        super.onResume();
        if (pendingPage >= 0 && pager != null) {
            pager.setCurrentItem(pendingPage, false);
            pendingPage = -1;
        }
    }

    private void updateTabs(int active) {
        styleTab(tabJournal, active == 0);
        styleTab(tabToday,   active == 1);
        styleTab(tabCheckIn, active == 2);
    }

    private void styleTab(TextView tab, boolean active) {
        float density = getResources().getDisplayMetrics().density;
        if (active) {
            GradientDrawable pill = new GradientDrawable();
            pill.setShape(GradientDrawable.RECTANGLE);
            pill.setColor(0xFFFFFFFF);
            pill.setCornerRadius(50 * density);
            tab.setBackground(pill);
            tab.setTextColor(0xFF1C64F2);
            tab.setTypeface(null, Typeface.BOLD);
        } else {
            tab.setBackground(null);
            tab.setTextColor(0xFF6B7280);
            tab.setTypeface(null, Typeface.NORMAL);
        }
    }

    // ── Inner adapter ─────────────────────────────────────────────────────────

    private static class InnerAdapter extends FragmentStateAdapter {

        InnerAdapter(@NonNull Fragment fragment) {
            super(fragment);
        }

        @NonNull
        @Override
        public Fragment createFragment(int position) {
            switch (position) {
                case 0: return new JournalFragment();
                case 1: return new WellnessHubFragment();
                case 2: return new CheckInFragment();
                default: throw new IllegalArgumentException("Unexpected position: " + position);
            }
        }

        @Override
        public int getItemCount() {
            return 3;
        }
    }
}
