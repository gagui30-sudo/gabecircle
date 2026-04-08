package edu.illinois.cs.cs124.ay2026.project;

import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import edu.illinois.cs.cs124.ay2026.project.data.AppDatabase;
import edu.illinois.cs.cs124.ay2026.project.data.CheckIn;
import edu.illinois.cs.cs124.ay2026.project.data.Circle;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;

/**
 * Dashboard / home screen.
 *
 * <p>Shows a time-based greeting, a circle selector dropdown, two gradient quick-action
 * cards (Check-In and Journal), and today's check-in status.
 */
public class HomeFragment extends Fragment {

    private int selectedCircleId = -1;
    private List<Circle> currentCircles = Collections.emptyList();

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Time-of-day greeting.
        TextView greetingText = view.findViewById(R.id.text_greeting);
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        int greetingRes;
        if (hour < 12) {
            greetingRes = R.string.home_greeting_morning;
        } else if (hour < 17) {
            greetingRes = R.string.home_greeting_afternoon;
        } else {
            greetingRes = R.string.home_greeting_evening;
        }
        greetingText.setText(greetingRes);

        // Circle dropdown.
        AutoCompleteTextView dropdown = view.findViewById(R.id.dropdown_circles);
        dropdown.setOnItemClickListener((parent, v, position, id) -> {
            if (position == currentCircles.size()) {
                dropdown.dismissDropDown();
                BottomNavigationView bottomNav =
                        requireActivity().findViewById(R.id.bottom_navigation);
                bottomNav.setSelectedItemId(R.id.nav_circles);
            } else {
                selectedCircleId = currentCircles.get(position).getId();
            }
        });

        AppDatabase db = AppDatabase.getInstance(requireContext());
        db.circleDao().getAll().observe(getViewLifecycleOwner(), circles -> {
            if (circles == null) return;
            currentCircles = circles;
            refreshDropdown(dropdown);
        });

        // Quick-action cards — each gets a gradient and a nav click listener.
        applyGradient(view.findViewById(R.id.card_action_checkin), 0xFFBAE6FD, 0xFF38BDF8);
        applyGradient(view.findViewById(R.id.card_action_journal), 0xFFC4B5FD, 0xFF8B5CF6);

        BottomNavigationView bottomNav = requireActivity().findViewById(R.id.bottom_navigation);
        view.findViewById(R.id.card_action_checkin).setOnClickListener(
                v -> bottomNav.setSelectedItemId(R.id.nav_check_in));
        view.findViewById(R.id.card_action_journal).setOnClickListener(
                v -> bottomNav.setSelectedItemId(R.id.nav_journal));

        // Today's check-in status.
        TextView checkInStatusText = view.findViewById(R.id.text_checkin_status);
        db.checkInDao().getAll().observe(getViewLifecycleOwner(), (List<CheckIn> checkIns) -> {
            if (checkIns == null || checkIns.isEmpty()) {
                checkInStatusText.setText(R.string.home_no_checkin_yet);
            } else {
                CheckIn latest = checkIns.get(checkIns.size() - 1);
                checkInStatusText.setText(
                        getString(R.string.home_last_mood_score, latest.getMoodScore()));
            }
        });
    }

    // ──────────────────────── Dropdown ────────────────────────

    private void refreshDropdown(AutoCompleteTextView dropdown) {
        List<String> items = new ArrayList<>();
        int selectedIndex = 0;

        for (int i = 0; i < currentCircles.size(); i++) {
            Circle c = currentCircles.get(i);
            items.add(c.getName());
            if (c.getId() == selectedCircleId || (selectedCircleId == -1 && i == 0)) {
                selectedIndex = i;
                selectedCircleId = c.getId();
            }
        }
        items.add(getString(R.string.add_circle_option));

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(), android.R.layout.simple_dropdown_item_1line, items);
        dropdown.setAdapter(adapter);

        if (!currentCircles.isEmpty()) {
            dropdown.setText(currentCircles.get(selectedIndex).getName(), false);
        }
    }

    // ──────────────────────── Helpers ────────────────────────

    /**
     * Applies a top-left → bottom-right gradient with rounded corners to {@code container}.
     * Matches the style used by ResourceCategoryAdapter for the category cards.
     */
    @Override
    public void onResume() {
        super.onResume();
        TimeGradient.apply(getView());
    }

    private void applyGradient(View container, int colorStart, int colorEnd) {
        GradientDrawable gradient = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{colorStart, colorEnd}
        );
        float radius = requireContext().getResources().getDisplayMetrics().density * 24;
        gradient.setCornerRadius(radius);
        container.setBackground(gradient);
    }
}
