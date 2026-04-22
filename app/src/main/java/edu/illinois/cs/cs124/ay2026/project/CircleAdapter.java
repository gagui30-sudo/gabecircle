package edu.illinois.cs.cs124.ay2026.project;

import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import edu.illinois.cs.cs124.ay2026.project.data.FirestoreCircle;
import java.util.ArrayList;
import java.util.List;

/** Adapter that binds {@link FirestoreCircle} objects to bubble-style cards in the Circles tab. */
public class CircleAdapter extends RecyclerView.Adapter<CircleAdapter.CircleViewHolder> {

    // Gradient pairs cycled across cards — matches the app's bubble palette.
    private static final int[][] GRADIENTS = {
        {0xFFBFDBFE, 0xFF93C5FD}, // blue
        {0xFFA7F3D0, 0xFF6EE7B7}, // sage
        {0xFFC4B5FD, 0xFFA78BFA}, // lavender
        {0xFFFDE68A, 0xFFFCD34D}, // amber
    };

    private List<FirestoreCircle> circles = new ArrayList<>();

    public void setCircles(List<FirestoreCircle> newCircles) {
        circles = new ArrayList<>(newCircles);
        notifyDataSetChanged();
    }

    public FirestoreCircle getCircleAt(int position) {
        return circles.get(position);
    }

    @NonNull
    @Override
    public CircleViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_circle, parent, false);
        return new CircleViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CircleViewHolder holder, int position) {
        FirestoreCircle circle = circles.get(position);

        holder.nameText.setText(circle.getName());
        holder.emojiText.setText(emojiFor(circle.getName()));
        holder.metaText.setText("Code: " + circle.getInviteCode());

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), CircleDetailActivity.class);
            intent.putExtra(CircleDetailActivity.EXTRA_CIRCLE_ID, circle.getId());
            v.getContext().startActivity(intent);
        });

        // Apply gradient based on position so adjacent cards have different colours.
        int[] colors = GRADIENTS[position % GRADIENTS.length];
        GradientDrawable gradient = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{colors[0], colors[1]}
        );
        float radius = holder.itemView.getContext()
                .getResources().getDisplayMetrics().density * 24;
        gradient.setCornerRadius(radius);
        holder.cardContainer.setBackground(gradient);
    }

    @Override
    public int getItemCount() {
        return circles.size();
    }

    /**
     * Picks an emoji that loosely matches the circle's name.
     * Falls back to 🫂 for anything unrecognised.
     */
    private String emojiFor(String name) {
        String lower = name.toLowerCase();
        if (lower.contains("famil"))  return "🏠";
        if (lower.contains("friend")) return "👥";
        if (lower.contains("work") || lower.contains("colleague")) return "💼";
        if (lower.contains("support") || lower.contains("group")) return "🤝";
        if (lower.contains("partner") || lower.contains("couple")) return "💑";
        return "🫂";
    }

    static class CircleViewHolder extends RecyclerView.ViewHolder {
        final View cardContainer;
        final TextView emojiText;
        final TextView nameText;
        final TextView metaText;

        CircleViewHolder(@NonNull View itemView) {
            super(itemView);
            cardContainer = itemView.findViewById(R.id.card_container);
            emojiText     = itemView.findViewById(R.id.text_circle_emoji);
            nameText      = itemView.findViewById(R.id.text_circle_name);
            metaText      = itemView.findViewById(R.id.text_circle_meta);
        }
    }
}
