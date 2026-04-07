package edu.illinois.cs.cs124.ay2026.project.data;

import java.util.List;

/** One category in the mental health resource library (e.g. "Crisis Lines"). */
public class ResourceCategory {

    public final int id;
    public final String title;
    public final String subtitle;
    public final String emoji;
    /** Start/end ARGB colors for the card gradient. */
    public final int colorStart;
    public final int colorEnd;
    public final List<ResourceItem> items;

    public ResourceCategory(int id, String title, String subtitle, String emoji,
                            int colorStart, int colorEnd, List<ResourceItem> items) {
        this.id = id;
        this.title = title;
        this.subtitle = subtitle;
        this.emoji = emoji;
        this.colorStart = colorStart;
        this.colorEnd = colorEnd;
        this.items = items;
    }
}
