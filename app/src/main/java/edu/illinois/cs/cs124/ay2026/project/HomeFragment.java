package edu.illinois.cs.cs124.ay2026.project;

import android.animation.ArgbEvaluator;
import android.animation.ValueAnimator;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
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
 * <p>Shows a time-based greeting, a circle selector dropdown, draggable decorative bubbles,
 * and today's check-in status.
 */
public class HomeFragment extends Fragment {

    private int selectedCircleId = -1;
    private int currentBgColor;
    private int[] circleColors;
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

        // Background color palette — cycles across circles by position.
        circleColors = new int[]{
            ContextCompat.getColor(requireContext(), R.color.bg_circle_family),
            ContextCompat.getColor(requireContext(), R.color.bg_circle_friends),
            ContextCompat.getColor(requireContext(), R.color.bg_circle_support)
        };
        currentBgColor = ContextCompat.getColor(requireContext(), R.color.background);

        // Set up the circle dropdown.
        AutoCompleteTextView dropdown = view.findViewById(R.id.dropdown_circles);
        dropdown.setOnItemClickListener((parent, v, position, id) -> {
            if (position == currentCircles.size()) {
                // "Add a Circle" selected — navigate to the Circles tab.
                dropdown.dismissDropDown();
                BottomNavigationView bottomNav =
                        requireActivity().findViewById(R.id.bottom_navigation);
                bottomNav.setSelectedItemId(R.id.nav_circles);
            } else {
                // A real circle was selected — update the background.
                selectedCircleId = currentCircles.get(position).getId();
                int targetColor = circleColors[position % circleColors.length];
                animateBackground(view, currentBgColor, targetColor);
                currentBgColor = targetColor;
            }
        });

        // Observe circles from the database and refresh the dropdown on every change.
        AppDatabase db = AppDatabase.getInstance(requireContext());
        db.circleDao().getAll().observe(getViewLifecycleOwner(), circles -> {
            if (circles == null) return;
            currentCircles = circles;
            refreshDropdown(dropdown, view);
        });

        // Make all decorative bubbles draggable.
        makeDraggable(view.findViewById(R.id.bubble_main));
        makeDraggable(view.findViewById(R.id.bubble_decor_1));
        makeDraggable(view.findViewById(R.id.bubble_decor_2));
        makeDraggable(view.findViewById(R.id.bubble_decor_3));
        makeDraggable(view.findViewById(R.id.bubble_decor_4));

        // Show the latest check-in status.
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

    /**
     * Rebuilds the dropdown adapter from {@code currentCircles} and restores the selection.
     * The last item is always the "Add a Circle" action.
     */
    private void refreshDropdown(AutoCompleteTextView dropdown, View rootView) {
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

        // Show the selected circle name without triggering the filter.
        if (!currentCircles.isEmpty()) {
            dropdown.setText(currentCircles.get(selectedIndex).getName(), false);
            int color = circleColors[selectedIndex % circleColors.length];
            rootView.setBackgroundColor(color);
            currentBgColor = color;
        }
    }

    // ──────────────────────── Bubble drag interaction ────────────────────────

    /**
     * Lets the user drag {@code bubble} freely; on release it springs back to its
     * original layout position with a gentle overshoot bounce.
     */
    private void makeDraggable(View bubble) {
        float[] offset = new float[2];
        bubble.setOnTouchListener((v, event) -> {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    offset[0] = v.getTranslationX() - event.getRawX();
                    offset[1] = v.getTranslationY() - event.getRawY();
                    v.animate().cancel();
                    // Block the ViewPager2 from stealing this touch as a horizontal swipe.
                    v.getParent().requestDisallowInterceptTouchEvent(true);
                    // Scale up slightly to give a "lifted" feel.
                    v.animate()
                            .scaleX(1.15f)
                            .scaleY(1.15f)
                            .setDuration(150)
                            .setInterpolator(new DecelerateInterpolator())
                            .start();
                    break;
                case MotionEvent.ACTION_MOVE:
                    v.setTranslationX(event.getRawX() + offset[0]);
                    v.setTranslationY(event.getRawY() + offset[1]);
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    // Re-enable ViewPager2 swipe now that the drag is done.
                    v.getParent().requestDisallowInterceptTouchEvent(false);
                    // Spring back to origin and scale back to normal simultaneously.
                    v.animate()
                            .translationX(0)
                            .translationY(0)
                            .scaleX(1.0f)
                            .scaleY(1.0f)
                            .setDuration(600)
                            .setInterpolator(new OvershootInterpolator(1.5f))
                            .start();
                    break;
                default:
                    break;
            }
            return true;
        });
    }

    // ──────────────────────── Background animation ────────────────────────

    /** Smoothly transitions the background color of {@code view} from {@code from} to {@code to}. */
    private void animateBackground(View view, int from, int to) {
        ValueAnimator animator = ValueAnimator.ofObject(new ArgbEvaluator(), from, to);
        animator.setDuration(400);
        animator.addUpdateListener(
                animation -> view.setBackgroundColor((int) animation.getAnimatedValue()));
        animator.start();
    }
}
