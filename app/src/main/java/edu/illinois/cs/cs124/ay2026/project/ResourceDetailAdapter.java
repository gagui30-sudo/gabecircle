package edu.illinois.cs.cs124.ay2026.project;

import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.graphics.ColorUtils;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import java.util.List;
import edu.illinois.cs.cs124.ay2026.project.data.ResourceItem;

/** Drives the list of individual resources inside a category detail screen. */
public class ResourceDetailAdapter
        extends RecyclerView.Adapter<ResourceDetailAdapter.ViewHolder> {

    public interface OnItemActionListener {
        void onAction(ResourceItem item);
    }

    private final List<ResourceItem> items;
    private final int accentColor;
    private final OnItemActionListener listener;

    public ResourceDetailAdapter(List<ResourceItem> items, int accentColor,
                                 OnItemActionListener listener) {
        this.items = items;
        this.accentColor = accentColor;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_resource, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ResourceItem item = items.get(position);

        holder.textTitle.setText(item.title);
        holder.textDescription.setText(item.description);

        boolean isPhone = item.type == ResourceItem.Type.PHONE;
        holder.buttonAction.setText(isPhone ? "Call" : "Open Link");

        // Tint the Material button using the proper API (preserves ripple).
        holder.buttonAction.setBackgroundTintList(ColorStateList.valueOf(accentColor));

        // Use dark text on light accent colors, white on dark ones.
        int textColor = ColorUtils.calculateLuminance(accentColor) > 0.4
                ? 0xFF111827 : 0xFFFFFFFF;
        holder.buttonAction.setTextColor(textColor);

        holder.buttonAction.setOnClickListener(v -> listener.onAction(item));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView textTitle;
        final TextView textDescription;
        final MaterialButton buttonAction;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            textTitle = itemView.findViewById(R.id.text_resource_title);
            textDescription = itemView.findViewById(R.id.text_resource_description);
            buttonAction = itemView.findViewById(R.id.button_resource_action);
        }
    }
}
