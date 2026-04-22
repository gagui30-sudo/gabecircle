package edu.illinois.cs.cs124.ay2026.project;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.card.MaterialCardView;
import com.google.firebase.firestore.ListenerRegistration;
import edu.illinois.cs.cs124.ay2026.project.data.AppDatabase;
import edu.illinois.cs.cs124.ay2026.project.data.CheckIn;
import edu.illinois.cs.cs124.ay2026.project.data.CircleRepository;
import edu.illinois.cs.cs124.ay2026.project.data.FirestoreCircle;
import java.util.Calendar;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Dashboard / home screen.
 *
 * <p>Shows a time-based greeting, a circle selector dropdown, two gradient quick-action
 * cards (Check-In and Journal), and today's check-in status.
 */
public class HomeFragment extends Fragment {

    private static final int[][] GRADIENTS = {
        {0xFFBFDBFE, 0xFF93C5FD}, // blue
        {0xFFA7F3D0, 0xFF6EE7B7}, // sage
        {0xFFC4B5FD, 0xFFA78BFA}, // lavender
        {0xFFFDE68A, 0xFFFCD34D}, // amber
    };

    private String selectedCircleId = null;
    private boolean selectorExpanded = false;
    private List<FirestoreCircle> currentCircles = Collections.emptyList();
    private ListenerRegistration circlesListener;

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

        // Time-of-day greeting (personalised with saved name if available).
        TextView greetingText = view.findViewById(R.id.text_greeting);
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        String timeGreeting;
        if (hour < 12) {
            timeGreeting = getString(R.string.home_greeting_morning);
        } else if (hour < 17) {
            timeGreeting = getString(R.string.home_greeting_afternoon);
        } else {
            timeGreeting = getString(R.string.home_greeting_evening);
        }
        SharedPreferences prefs = requireContext()
                .getSharedPreferences(ProfileActivity.PREFS_NAME, android.content.Context.MODE_PRIVATE);
        String displayName = prefs.getString(ProfileActivity.KEY_DISPLAY_NAME, "").trim();
        if (!displayName.isEmpty()) {
            // Replace trailing "!" with ", <Name>!" e.g. "Good morning, Alex!"
            timeGreeting = timeGreeting.replace("!", ", " + displayName + "!");
        }
        greetingText.setText(timeGreeting);

        // Circle selector card.
        MaterialCardView selectorCard = view.findViewById(R.id.card_circle_selector);
        TextView selectedCircleText = view.findViewById(R.id.text_selected_circle);
        TextView arrowText = view.findViewById(R.id.text_selector_arrow);
        LinearLayout optionsContainer = view.findViewById(R.id.container_circle_options);

        selectorCard.setOnClickListener(v -> toggleOptions(optionsContainer, arrowText,
                selectedCircleText));

        AppDatabase db = AppDatabase.getInstance(requireContext());
        circlesListener = CircleRepository.getInstance().observeUserCircles(circles -> {
            currentCircles = circles != null ? circles : Collections.emptyList();
            refreshSelectorLabel(selectedCircleText);
            rebuildOptions(optionsContainer, selectedCircleText, arrowText);
        });

        // Quick-action cards — each gets a gradient and a nav click listener.
        applyGradient(view.findViewById(R.id.card_action_checkin), 0xFFBAE6FD, 0xFF38BDF8);
        applyGradient(view.findViewById(R.id.card_action_journal), 0xFFC4B5FD, 0xFF8B5CF6);

        BottomNavigationView bottomNav = requireActivity().findViewById(R.id.bottom_navigation);
        view.findViewById(R.id.card_action_checkin).setOnClickListener(
                v -> bottomNav.setSelectedItemId(R.id.nav_journal));
        view.findViewById(R.id.card_action_journal).setOnClickListener(
                v -> bottomNav.setSelectedItemId(R.id.nav_journal));

        // Settings button → Profile screen.
        view.findViewById(R.id.button_settings).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), ProfileActivity.class)));

        // Stats row + today's status, all driven by the same check-in LiveData.
        TextView streakView = view.findViewById(R.id.text_streak_value);
        TextView weekAvgView = view.findViewById(R.id.text_week_avg_value);
        TextView totalView = view.findViewById(R.id.text_total_value);
        TextView checkInStatusText = view.findViewById(R.id.text_checkin_status);

        db.checkInDao().getAll().observe(getViewLifecycleOwner(), (List<CheckIn> checkIns) -> {
            if (checkIns == null || checkIns.isEmpty()) {
                streakView.setText("0");
                weekAvgView.setText("—");
                totalView.setText("0");
                checkInStatusText.setText(R.string.home_no_checkin_yet);
                return;
            }

            streakView.setText(String.valueOf(calculateStreak(checkIns)));
            float avg = calculateWeekAvg(checkIns);
            weekAvgView.setText(avg > 0 ? String.format(Locale.getDefault(), "%.1f", avg) : "—");
            totalView.setText(String.valueOf(checkIns.size()));

            CheckIn latest = checkIns.get(checkIns.size() - 1);
            checkInStatusText.setText(
                    getString(R.string.home_last_mood_score, latest.getMoodScore()));
        });
    }

    // ──────────────────────── Circle selector ────────────────────────

    private void refreshSelectorLabel(TextView label) {
        if (currentCircles.isEmpty()) {
            label.setText(R.string.home_no_circles);
            selectedCircleId = null;
            return;
        }
        boolean found = false;
        for (FirestoreCircle c : currentCircles) {
            if (c.getId().equals(selectedCircleId)) {
                label.setText(c.getName());
                found = true;
                break;
            }
        }
        if (!found) {
            selectedCircleId = currentCircles.get(0).getId();
            label.setText(currentCircles.get(0).getName());
        }
    }

    private void toggleOptions(LinearLayout container, TextView arrow, TextView label) {
        selectorExpanded = !selectorExpanded;
        container.setVisibility(selectorExpanded ? View.VISIBLE : View.GONE);
        arrow.setText(selectorExpanded ? "▴" : "▾");
    }

    private void collapse(LinearLayout container, TextView arrow) {
        selectorExpanded = false;
        container.setVisibility(View.GONE);
        arrow.setText("▾");
    }

    /** Clears and repopulates the bubble card list from the current circles. */
    private void rebuildOptions(LinearLayout container, TextView label, TextView arrow) {
        container.removeAllViews();
        float density = requireContext().getResources().getDisplayMetrics().density;

        for (int i = 0; i < currentCircles.size(); i++) {
            FirestoreCircle circle = currentCircles.get(i);
            int[] colors = GRADIENTS[i % GRADIENTS.length];
            View card = buildOptionCard(circle.getName(), emojiFor(circle.getName()),
                    colors, density);
            card.setOnClickListener(v -> {
                selectedCircleId = circle.getId();
                label.setText(circle.getName());
                collapse(container, arrow);
            });
            container.addView(card);
        }

        // "Add a Circle" option — white card with + icon.
        View addCard = buildOptionCard(
                getString(R.string.add_circle_option), "+",
                new int[]{0xFFF0FDF4, 0xFFDCFCE7}, density);
        addCard.setOnClickListener(v -> {
            collapse(container, arrow);
            BottomNavigationView nav = requireActivity().findViewById(R.id.bottom_navigation);
            nav.setSelectedItemId(R.id.nav_circles);
        });
        container.addView(addCard);
    }

    private View buildOptionCard(String name, String emoji, int[] colors, float density) {
        MaterialCardView card = new MaterialCardView(requireContext());
        int marginPx = (int) (8 * density);
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        cardParams.setMargins(0, 0, 0, marginPx);
        card.setLayoutParams(cardParams);
        card.setRadius(20 * density);
        card.setCardElevation(3 * density);
        card.setStrokeWidth(0);
        card.setClickable(true);
        card.setFocusable(true);

        GradientDrawable bg = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR, colors);
        bg.setCornerRadius(20 * density);

        LinearLayout row = new LinearLayout(requireContext());
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(android.view.Gravity.CENTER_VERTICAL);
        int pad = (int) (16 * density);
        row.setPadding(pad, pad, pad, pad);
        row.setBackground(bg);

        TextView emojiView = new TextView(requireContext());
        emojiView.setText(emoji);
        emojiView.setTextSize(22);
        LinearLayout.LayoutParams emojiParams = new LinearLayout.LayoutParams(
                (int) (40 * density), (int) (40 * density));
        emojiView.setLayoutParams(emojiParams);
        emojiView.setGravity(android.view.Gravity.CENTER);

        TextView nameView = new TextView(requireContext());
        nameView.setText(name);
        nameView.setTextSize(16);
        nameView.setTypeface(null, android.graphics.Typeface.BOLD);
        nameView.setTextColor(0xFF111827);
        LinearLayout.LayoutParams nameParams = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        nameParams.setMarginStart((int) (12 * density));
        nameView.setLayoutParams(nameParams);

        row.addView(emojiView);
        row.addView(nameView);
        card.addView(row);
        return card;
    }

    private String emojiFor(String name) {
        String lower = name.toLowerCase();
        if (lower.contains("famil"))  return "🏠";
        if (lower.contains("friend")) return "👥";
        if (lower.contains("work") || lower.contains("colleague")) return "💼";
        if (lower.contains("support") || lower.contains("group")) return "🤝";
        if (lower.contains("partner") || lower.contains("couple")) return "💑";
        return "🫂";
    }

    // ──────────────────────── Stats helpers ────────────────────────

    /** Counts consecutive days ending today that have at least one check-in. */
    private int calculateStreak(List<CheckIn> checkIns) {
        Set<Long> checkedDays = new HashSet<>();
        Calendar cal = Calendar.getInstance();
        for (CheckIn c : checkIns) {
            cal.setTimeInMillis(c.getTimestamp());
            cal.set(Calendar.HOUR_OF_DAY, 0);
            cal.set(Calendar.MINUTE, 0);
            cal.set(Calendar.SECOND, 0);
            cal.set(Calendar.MILLISECOND, 0);
            checkedDays.add(cal.getTimeInMillis());
        }
        Calendar today = Calendar.getInstance();
        today.set(Calendar.HOUR_OF_DAY, 0);
        today.set(Calendar.MINUTE, 0);
        today.set(Calendar.SECOND, 0);
        today.set(Calendar.MILLISECOND, 0);
        int streak = 0;
        long dayMs = 24L * 60 * 60 * 1000;
        long day = today.getTimeInMillis();
        while (checkedDays.contains(day)) {
            streak++;
            day -= dayMs;
        }
        return streak;
    }

    /** Average mood score over the last 7 days, or 0 if no check-ins in that window. */
    private float calculateWeekAvg(List<CheckIn> checkIns) {
        long weekAgo = System.currentTimeMillis() - 7L * 24 * 60 * 60 * 1000;
        int sum = 0, count = 0;
        for (CheckIn c : checkIns) {
            if (c.getTimestamp() >= weekAgo) {
                sum += c.getMoodScore();
                count++;
            }
        }
        return count > 0 ? (float) sum / count : 0f;
    }

    // ──────────────────────── Helpers ────────────────────────

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (circlesListener != null) circlesListener.remove();
    }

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
