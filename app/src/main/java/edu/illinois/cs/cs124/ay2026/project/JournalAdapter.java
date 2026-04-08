package edu.illinois.cs.cs124.ay2026.project;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import edu.illinois.cs.cs124.ay2026.project.data.JournalEntry;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/** Adapter that binds a list of {@link JournalEntry} objects to the journal RecyclerView. */
public class JournalAdapter extends RecyclerView.Adapter<JournalAdapter.EntryViewHolder> {

    private static final SimpleDateFormat DATE_FORMAT =
            new SimpleDateFormat("MMM d, yyyy  h:mm a", Locale.getDefault());

    private List<JournalEntry> entries = new ArrayList<>();

    /** Replace the current data set and refresh the list. */
    public void setEntries(List<JournalEntry> newEntries) {
        entries = new ArrayList<>(newEntries);
        notifyDataSetChanged();
    }

    /** Returns the entry at the given adapter position. */
    public JournalEntry getEntryAt(int position) {
        return entries.get(position);
    }

    @NonNull
    @Override
    public EntryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_journal_entry, parent, false);
        return new EntryViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull EntryViewHolder holder, int position) {
        JournalEntry entry = entries.get(position);
        holder.moodTagText.setText(entry.getMoodTag());
        holder.timestampText.setText(DATE_FORMAT.format(new Date(entry.getTimestamp())));

        // Show up to 120 characters as a preview to keep rows concise.
        String content = entry.getContent();
        if (content.length() > 120) {
            holder.contentPreviewText.setText(content.substring(0, 120).concat("…"));
        } else {
            holder.contentPreviewText.setText(content);
        }

    }

    @Override
    public int getItemCount() {
        return entries.size();
    }

    /** ViewHolder that caches references to the views inside each list item. */
    static class EntryViewHolder extends RecyclerView.ViewHolder {
        final TextView moodTagText;
        final TextView timestampText;
        final TextView contentPreviewText;

        EntryViewHolder(@NonNull View itemView) {
            super(itemView);
            moodTagText = itemView.findViewById(R.id.text_mood_tag);
            timestampText = itemView.findViewById(R.id.text_timestamp);
            contentPreviewText = itemView.findViewById(R.id.text_content_preview);
        }
    }
}
