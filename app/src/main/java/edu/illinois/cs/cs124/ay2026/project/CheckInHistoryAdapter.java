package edu.illinois.cs.cs124.ay2026.project;

import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import edu.illinois.cs.cs124.ay2026.project.data.CheckIn;
import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/** Displays past check-ins as compact bubble cards, newest first. */
public class CheckInHistoryAdapter
        extends RecyclerView.Adapter<CheckInHistoryAdapter.ViewHolder> {

    private List<CheckIn> items = Collections.emptyList();
    private final SimpleDateFormat dateFormat =
            new SimpleDateFormat("EEE, MMM d · h:mm a", Locale.getDefault());

    void setItems(List<CheckIn> newItems) {
        items = newItems;
        notifyDataSetChanged();
    }

    CheckIn getItemAt(int position) {
        return items.get(position);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_check_in_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CheckIn checkIn = items.get(position);

        holder.moodText.setText(String.valueOf(checkIn.getMoodScore()));
        holder.dateText.setText(dateFormat.format(new Date(checkIn.getTimestamp())));
        holder.noteText.setText(checkIn.getNote());

        applyMoodBubble(holder.moodText, checkIn.getMoodScore());
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    /** Colors the mood score bubble based on the score range. */
    private void applyMoodBubble(TextView view, int score) {
        int bgColor;
        int textColor;

        if (score <= 3) {
            bgColor = 0xFFFECDD3;   // light red
            textColor = 0xFFB91C1C;
        } else if (score <= 6) {
            bgColor = 0xFFFEF9C3;   // light yellow
            textColor = 0xFF854D0E;
        } else {
            bgColor = 0xFFD1FAE5;   // light green
            textColor = 0xFF065F46;
        }

        GradientDrawable bubble = new GradientDrawable();
        bubble.setShape(GradientDrawable.OVAL);
        bubble.setColor(bgColor);
        view.setBackground(bubble);
        view.setTextColor(textColor);
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView moodText;
        final TextView dateText;
        final TextView noteText;

        ViewHolder(View itemView) {
            super(itemView);
            moodText = itemView.findViewById(R.id.text_history_mood);
            dateText = itemView.findViewById(R.id.text_history_date);
            noteText = itemView.findViewById(R.id.text_history_note);
        }
    }
}
