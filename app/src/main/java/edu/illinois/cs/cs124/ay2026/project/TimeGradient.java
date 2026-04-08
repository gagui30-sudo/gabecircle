package edu.illinois.cs.cs124.ay2026.project;

import android.graphics.drawable.GradientDrawable;
import android.view.View;
import java.util.Calendar;

/**
 * Returns a time-of-day gradient that is applied to every main tab's background.
 *
 * <p>Time periods and their palettes:
 * <ul>
 *   <li>05:00–07:59  Sunrise  — warm gold → blush pink
 *   <li>08:00–11:59  Morning  — cool sky blue → soft lavender  (default look)
 *   <li>12:00–16:59  Afternoon — bright cyan → pale violet
 *   <li>17:00–19:59  Sunset   — peach → dusty lavender
 *   <li>20:00–04:59  Night    — deep periwinkle → slate indigo
 * </ul>
 */
public final class TimeGradient {

    private TimeGradient() {}

    /** Builds and returns the gradient drawable for the current hour. */
    public static GradientDrawable get() {
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        int[] colors = colorsForHour(hour);
        return new GradientDrawable(GradientDrawable.Orientation.TL_BR, colors);
    }

    /**
     * Applies the time-appropriate gradient as the background of {@code view}.
     * Call this from {@code onResume()} so the colour refreshes each time a tab is visited.
     */
    public static void apply(View view) {
        if (view != null) {
            view.setBackground(get());
        }
    }

    private static int[] colorsForHour(int hour) {
        if (hour >= 5 && hour < 8) {
            // Sunrise — warm gold → blush pink
            return new int[]{0xFFFDE68A, 0xFFFCA5A5, 0xFFFBCFE8};
        } else if (hour < 12) {
            // Morning — sky blue → soft lavender
            return new int[]{0xFFEBF5FF, 0xFFF0EEFF, 0xFFF3EEFF};
        } else if (hour < 17) {
            // Afternoon — bright cyan-blue → pale violet
            return new int[]{0xFFCFFAFE, 0xFFDBEAFE, 0xFFEDE9FE};
        } else if (hour < 20) {
            // Sunset — warm peach → dusty lavender
            return new int[]{0xFFFED7AA, 0xFFFCA5A5, 0xFFDDD6FE};
        } else {
            // Night — deep periwinkle → slate indigo
            return new int[]{0xFFBFC8EA, 0xFF9BA5C9, 0xFF8892BF};
        }
    }
}
