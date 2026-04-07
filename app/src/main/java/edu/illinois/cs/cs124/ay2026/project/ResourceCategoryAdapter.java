package edu.illinois.cs.cs124.ay2026.project;

import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
import edu.illinois.cs.cs124.ay2026.project.data.ResourceCategory;

/** Drives the 2-column category grid on the Resources tab. */
public class ResourceCategoryAdapter
        extends RecyclerView.Adapter<ResourceCategoryAdapter.ViewHolder> {

    public interface OnCategoryClickListener {
        void onCategoryClick(ResourceCategory category);
    }

    private final List<ResourceCategory> categories;
    private final OnCategoryClickListener listener;

    public ResourceCategoryAdapter(List<ResourceCategory> categories,
                                   OnCategoryClickListener listener) {
        this.categories = categories;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_resource_category, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ResourceCategory category = categories.get(position);

        holder.textEmoji.setText(category.emoji);
        holder.textTitle.setText(category.title);
        holder.textSubtitle.setText(category.subtitle);
        holder.textCount.setText(category.items.size() + " resources");

        // Apply the category gradient to the card container.
        GradientDrawable gradient = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{category.colorStart, category.colorEnd}
        );
        float radius = holder.itemView.getResources().getDisplayMetrics().density * 24;
        gradient.setCornerRadius(radius);
        holder.cardContainer.setBackground(gradient);

        holder.itemView.setOnClickListener(v -> listener.onCategoryClick(category));
    }

    @Override
    public int getItemCount() {
        return categories.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final View cardContainer;
        final TextView textEmoji;
        final TextView textTitle;
        final TextView textSubtitle;
        final TextView textCount;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            cardContainer = itemView.findViewById(R.id.card_container);
            textEmoji = itemView.findViewById(R.id.text_emoji);
            textTitle = itemView.findViewById(R.id.text_category_title);
            textSubtitle = itemView.findViewById(R.id.text_category_subtitle);
            textCount = itemView.findViewById(R.id.text_resource_count);
        }
    }
}
