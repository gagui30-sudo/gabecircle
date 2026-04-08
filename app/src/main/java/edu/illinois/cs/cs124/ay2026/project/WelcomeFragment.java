package edu.illinois.cs.cs124.ay2026.project;

import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

/**
 * Onboarding step 1 — introduces Circle with a bubbly card layout matching
 * the app's visual style (gradient background, bubble feature cards).
 */
public class WelcomeFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_onboarding_welcome, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Icon circle — soft sage gradient to give the plant icon a glowing backdrop.
        applyCircle(view.findViewById(R.id.icon_circle), 0xFFA7F3D0, 0xFF6EE7B7);

        // Feature cards — same gradient palette used across the app.
        applyGradient(view.findViewById(R.id.card_checkin_container),  0xFFBFDBFE, 0xFF93C5FD); // blue
        applyGradient(view.findViewById(R.id.card_journal_container),  0xFFC4B5FD, 0xFFA78BFA); // lavender
        applyGradient(view.findViewById(R.id.card_circles_container),  0xFFA7F3D0, 0xFF6EE7B7); // sage
        applyGradient(view.findViewById(R.id.card_resources_container), 0xFFFDE68A, 0xFFFCD34D); // amber
    }

    /** Welcome step has no required input — always valid. */
    public boolean isValid() {
        return true;
    }

    /** Applies a circular gradient (oval shape) as the icon backdrop. */
    private void applyCircle(View container, int colorStart, int colorEnd) {
        GradientDrawable circle = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{colorStart, colorEnd}
        );
        circle.setShape(GradientDrawable.OVAL);
        container.setBackground(circle);
    }

    /** Applies a rounded-rectangle gradient to a card's inner container. */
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
