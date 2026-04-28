package edu.illinois.cs.cs124.ay2026.project;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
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
import edu.illinois.cs.cs124.ay2026.project.data.FirestoreMember;
import edu.illinois.cs.cs124.ay2026.project.data.Todo;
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

    private static final int[][] GRADIENTS = {
        {0xFFBFDBFE, 0xFF93C5FD}, // blue
        {0xFFA7F3D0, 0xFF6EE7B7}, // sage
        {0xFFC4B5FD, 0xFFA78BFA}, // lavender
        {0xFFFDE68A, 0xFFFCD34D}, // amber
    };

    private String selectedCircleId = null;
    private String observedCircleId = null;
    private boolean selectorExpanded = false;
    private List<FirestoreCircle> currentCircles = Collections.emptyList();
    private ListenerRegistration circlesListener;
    private ListenerRegistration membersListener;

    private View activityCard;
    private TextView summaryText;
    private LinearLayout membersContainer;
    private LinearLayout moodBarContainer;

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

        activityCard = view.findViewById(R.id.card_circle_activity);
        summaryText = view.findViewById(R.id.text_circle_activity_summary);
        membersContainer = view.findViewById(R.id.container_circle_members);
        moodBarContainer = view.findViewById(R.id.container_mood_bar);

        selectorCard.setOnClickListener(v -> toggleOptions(optionsContainer, arrowText,
                selectedCircleText));

        AppDatabase db = AppDatabase.getInstance(requireContext());
        circlesListener = CircleRepository.getInstance().observeUserCircles(circles -> {
            currentCircles = circles != null ? circles : Collections.emptyList();
            refreshSelectorLabel(selectedCircleText);
            rebuildOptions(optionsContainer, selectedCircleText, arrowText);
            observeCircleMembers(selectedCircleId);
        });

        // Quick-action cards — each gets a gradient and a nav click listener.
        applyGradient(view.findViewById(R.id.card_action_checkin), 0xFFBAE6FD, 0xFF38BDF8);
        applyGradient(view.findViewById(R.id.card_action_journal), 0xFFC4B5FD, 0xFF8B5CF6);

        BottomNavigationView bottomNav = requireActivity().findViewById(R.id.bottom_navigation);
        view.findViewById(R.id.card_action_checkin).setOnClickListener(v -> {
            WellnessContainerFragment.pendingPage = 2;
            bottomNav.setSelectedItemId(R.id.nav_journal);
        });
        view.findViewById(R.id.card_action_journal).setOnClickListener(v -> {
            WellnessContainerFragment.pendingPage = 0;
            bottomNav.setSelectedItemId(R.id.nav_journal);
        });

        // Settings button → Profile screen.
        view.findViewById(R.id.button_settings).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), ProfileActivity.class)));

        // Today's check-in status card.
        TextView checkInStatusText = view.findViewById(R.id.text_checkin_status);
        db.checkInDao().getAll().observe(getViewLifecycleOwner(), checkIns -> {
            if (checkIns == null || checkIns.isEmpty()) {
                checkInStatusText.setText(R.string.home_no_checkin_yet);
                return;
            }
            CheckIn latest = checkIns.get(checkIns.size() - 1);
            checkInStatusText.setText(
                    getString(R.string.home_last_mood_score, latest.getMoodScore()));
        });

        setupTodoPreview(view);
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
                observeCircleMembers(selectedCircleId);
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

    // ──────────────────────── Todo preview ────────────────────────

    private void setupTodoPreview(View view) {
        LinearLayout container = view.findViewById(R.id.container_todo_preview);
        TextView emptyText = view.findViewById(R.id.text_todo_empty);

        BottomNavigationView nav = requireActivity().findViewById(R.id.bottom_navigation);
        view.findViewById(R.id.card_todo_preview).setOnClickListener(
                v -> nav.setSelectedItemId(R.id.nav_todo));
        view.findViewById(R.id.text_todo_see_all).setOnClickListener(
                v -> nav.setSelectedItemId(R.id.nav_todo));

        AppDatabase.getInstance(requireContext()).todoDao().getAll()
                .observe(getViewLifecycleOwner(), todos -> {
                    container.removeAllViews();

                    List<Todo> incomplete = new ArrayList<>();
                    if (todos != null) {
                        for (Todo t : todos) {
                            if (!t.isCompleted()) incomplete.add(t);
                        }
                    }

                    if (incomplete.isEmpty()) {
                        emptyText.setVisibility(View.VISIBLE);
                        return;
                    }
                    emptyText.setVisibility(View.GONE);

                    float density = requireContext().getResources().getDisplayMetrics().density;
                    int showCount = Math.min(3, incomplete.size());

                    int colorText = requireContext().getColor(R.color.on_surface);
                    int colorMuted = requireContext().getColor(R.color.on_surface_variant);
                    int colorDivider = requireContext().getColor(R.color.surface_variant);

                    for (int i = 0; i < showCount; i++) {
                        if (i > 0) {
                            View divider = new View(requireContext());
                            divider.setBackgroundColor(colorDivider);
                            container.addView(divider, new LinearLayout.LayoutParams(
                                    LinearLayout.LayoutParams.MATCH_PARENT, (int) density));
                        }
                        TextView row = new TextView(requireContext());
                        row.setText("▸  " + incomplete.get(i).getText());
                        row.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 14);
                        row.setTextColor(colorText);
                        int pad = (int) (10 * density);
                        row.setPadding(0, pad, 0, pad);
                        container.addView(row, new LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT));
                    }

                    if (incomplete.size() > 3) {
                        int extra = incomplete.size() - 3;
                        TextView more = new TextView(requireContext());
                        more.setText("+" + extra + " more task" + (extra == 1 ? "" : "s") + "  →");
                        more.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 12);
                        more.setTextColor(colorMuted);
                        more.setPadding(0, (int) (8 * density), 0, 0);
                        container.addView(more, new LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT));
                    }
                });
    }

    // ──────────────────────── Circle activity feed ───────────────────────────

    private void observeCircleMembers(String circleId) {
        if (java.util.Objects.equals(circleId, observedCircleId)) return;
        if (membersListener != null) {
            membersListener.remove();
            membersListener = null;
        }
        observedCircleId = circleId;
        if (circleId == null) {
            if (activityCard != null) activityCard.setVisibility(View.GONE);
            return;
        }
        membersListener = CircleRepository.getInstance().observeMembers(circleId, members -> {
            if (!isAdded() || getView() == null) return;
            bindCircleActivity(members);
        });
    }

    private void bindCircleActivity(List<FirestoreMember> members) {
        if (members == null || members.isEmpty()) {
            activityCard.setVisibility(View.GONE);
            return;
        }
        activityCard.setVisibility(View.VISIBLE);

        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long todayStart = cal.getTimeInMillis();
        long todayEnd = todayStart + 24L * 60 * 60 * 1000;

        int checkedIn = 0;
        for (FirestoreMember m : members) {
            if (m.getLastCheckInAt() >= todayStart && m.getLastCheckInAt() < todayEnd) checkedIn++;
        }
        summaryText.setText(checkedIn + " of " + members.size() + " checked in today");

        // Checked-in members first, then those who haven't.
        List<FirestoreMember> sorted = new ArrayList<>(members);
        sorted.sort((a, b) -> {
            boolean aIn = a.getLastCheckInAt() >= todayStart && a.getLastCheckInAt() < todayEnd;
            boolean bIn = b.getLastCheckInAt() >= todayStart && b.getLastCheckInAt() < todayEnd;
            return aIn == bIn ? 0 : (aIn ? -1 : 1);
        });

        float density = requireContext().getResources().getDisplayMetrics().density;
        buildMoodBar(sorted, todayStart, todayEnd);
        membersContainer.removeAllViews();
        for (int i = 0; i < sorted.size(); i++) {
            if (i > 0) {
                View divider = new View(requireContext());
                divider.setBackgroundColor(0x18000000);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, 1);
                lp.topMargin = (int) (8 * density);
                lp.bottomMargin = (int) (8 * density);
                divider.setLayoutParams(lp);
                membersContainer.addView(divider);
            }
            membersContainer.addView(buildMemberRow(sorted.get(i), todayStart, todayEnd, density));
        }
    }

    private View buildMemberRow(FirestoreMember member, long todayStart, long todayEnd,
            float density) {
        boolean checkedIn = member.getLastCheckInAt() >= todayStart
                && member.getLastCheckInAt() < todayEnd;

        LinearLayout row = new LinearLayout(requireContext());
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        // Avatar circle with first initial, green if checked in.
        TextView avatar = new TextView(requireContext());
        String name = member.getDisplayName() != null ? member.getDisplayName() : "?";
        avatar.setText(name.substring(0, 1).toUpperCase());
        avatar.setTextColor(Color.WHITE);
        avatar.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        avatar.setTypeface(null, Typeface.BOLD);
        avatar.setGravity(Gravity.CENTER);
        GradientDrawable avatarBg = new GradientDrawable();
        avatarBg.setShape(GradientDrawable.OVAL);
        avatarBg.setColor(checkedIn ? 0xFF10B981 : 0xFFD1D5DB);
        avatar.setBackground(avatarBg);
        int avatarSize = (int) (36 * density);
        LinearLayout.LayoutParams avatarLp = new LinearLayout.LayoutParams(avatarSize, avatarSize);
        avatarLp.setMarginEnd((int) (12 * density));
        row.addView(avatar, avatarLp);

        // Name + status line.
        LinearLayout col = new LinearLayout(requireContext());
        col.setOrientation(LinearLayout.VERTICAL);

        TextView nameView = new TextView(requireContext());
        nameView.setText(name);
        nameView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        nameView.setTextColor(0xFF111827);
        nameView.setTypeface(null, Typeface.BOLD);
        col.addView(nameView);

        TextView statusView = new TextView(requireContext());
        if (checkedIn) {
            String sharedNote = member.getSharedNote();
            if (sharedNote != null && !sharedNote.isEmpty()) {
                String preview = sharedNote.length() > 50
                        ? sharedNote.substring(0, 50) + "…" : sharedNote;
                statusView.setText(preview);
            } else {
                statusView.setText("Checked in today");
            }
            statusView.setTextColor(0xFF059669);
        } else {
            statusView.setText("Hasn't checked in today");
            statusView.setTextColor(0xFF9CA3AF);
        }
        statusView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        col.addView(statusView);

        row.addView(col, new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        // Mood emoji badge on the right.
        if (checkedIn && member.getLastMoodScore() > 0) {
            TextView badge = new TextView(requireContext());
            badge.setText(moodEmoji(member.getLastMoodScore()));
            badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
            badge.setGravity(Gravity.CENTER);
            row.addView(badge, new LinearLayout.LayoutParams(
                    (int) (36 * density), (int) (36 * density)));
        }

        return row;
    }

    private String moodEmoji(int score) {
        if (score <= 2) return "😔";
        if (score <= 4) return "😞";
        if (score <= 6) return "😐";
        if (score <= 8) return "🙂";
        return "😄";
    }

    /**
     * Fills the mood bar with one colored segment per member.
     * Checked-in members get a mood color; others get grey.
     * Members are shown in the same sorted order as the list below.
     */
    private void buildMoodBar(List<FirestoreMember> members, long todayStart, long todayEnd) {
        moodBarContainer.removeAllViews();
        for (FirestoreMember member : members) {
            boolean checkedIn = member.getLastCheckInAt() >= todayStart
                    && member.getLastCheckInAt() < todayEnd;
            View segment = new View(requireContext());
            segment.setBackgroundColor(checkedIn ? moodColor(member.getLastMoodScore()) : 0xFFE5E7EB);
            moodBarContainer.addView(segment, new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.MATCH_PARENT, 1f));
        }
    }

    private int moodColor(int score) {
        if (score <= 0) return 0xFF10B981; // checked in but no shared mood
        if (score <= 2) return 0xFFEF5350; // red
        if (score <= 4) return 0xFFFF8A65; // orange
        if (score <= 6) return 0xFFFFD54F; // amber
        if (score <= 8) return 0xFF81C784; // light green
        return 0xFF4CAF50;                 // green
    }

    // ──────────────────────── Helpers ────────────────────────

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (circlesListener != null) circlesListener.remove();
        if (membersListener != null) membersListener.remove();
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
