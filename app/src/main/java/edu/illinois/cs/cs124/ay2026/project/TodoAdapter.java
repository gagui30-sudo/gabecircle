package edu.illinois.cs.cs124.ay2026.project;

import android.graphics.Color;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.card.MaterialCardView;
import edu.illinois.cs.cs124.ay2026.project.data.Todo;
import java.util.ArrayList;
import java.util.List;

/** Displays to-do tasks as bubbly, color-tinted cards with auto-selected emoji. */
public class TodoAdapter extends RecyclerView.Adapter<TodoAdapter.ViewHolder> {

    // Soft lavender for pending tasks, soft mint for completed.
    private static final int COLOR_PENDING   = Color.parseColor("#EDE9FE");
    private static final int COLOR_COMPLETED = Color.parseColor("#D1FAE5");

    interface OnToggleListener {
        void onToggle(Todo todo);
    }

    private List<Todo> items = new ArrayList<>();
    private OnToggleListener toggleListener;

    void setItems(List<Todo> newItems) {
        items = new ArrayList<>(newItems);
        notifyDataSetChanged();
    }

    void setOnToggleListener(OnToggleListener listener) {
        toggleListener = listener;
    }

    Todo getItemAt(int position) {
        return items.get(position);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_todo, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Todo todo = items.get(position);

        // Card color: mint when done, lavender when pending.
        holder.card.setCardBackgroundColor(
                todo.isCompleted() ? COLOR_COMPLETED : COLOR_PENDING);

        // Emoji auto-picked from task keywords.
        holder.emojiView.setText(getEmoji(todo.getText()));

        // Suppress the CheckBox listener while binding to avoid triggering it.
        holder.checkBox.setOnCheckedChangeListener(null);
        holder.checkBox.setChecked(todo.isCompleted());

        if (todo.isCompleted()) {
            holder.textView.setPaintFlags(
                    holder.textView.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            holder.textView.setAlpha(0.5f);
            holder.emojiView.setAlpha(0.5f);
        } else {
            holder.textView.setPaintFlags(
                    holder.textView.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);
            holder.textView.setAlpha(1f);
            holder.emojiView.setAlpha(1f);
        }
        holder.textView.setText(todo.getText());

        holder.checkBox.setOnCheckedChangeListener((btn, isChecked) -> {
            if (toggleListener != null) toggleListener.onToggle(todo);
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    /**
     * Picks a friendly emoji based on keywords in the task text.
     * Falls back to a sparkle if nothing matches.
     */
    static String getEmoji(String text) {
        if (text == null) return "✨";
        String lower = text.toLowerCase();

        if (containsAny(lower, "study", "exam", "homework", "read", "class", "lecture", "essay", "assignment"))
            return "📚";
        if (containsAny(lower, "eat", "food", "lunch", "dinner", "breakfast", "meal", "cook", "recipe", "groceries", "grocery"))
            return "🍽️";
        if (containsAny(lower, "call", "phone", "message", "text", "email", "reply", "contact"))
            return "📞";
        if (containsAny(lower, "work", "project", "meeting", "report", "presentation", "deadline", "task"))
            return "💼";
        if (containsAny(lower, "exercise", "gym", "run", "walk", "workout", "yoga", "stretch", "jog"))
            return "🏃";
        if (containsAny(lower, "buy", "shop", "store", "order", "purchase", "pick up"))
            return "🛒";
        if (containsAny(lower, "clean", "laundry", "wash", "dishes", "vacuum", "tidy", "organize"))
            return "🧹";
        if (containsAny(lower, "sleep", "rest", "nap", "bed"))
            return "💤";
        if (containsAny(lower, "doctor", "dentist", "appointment", "hospital", "medicine", "health"))
            return "🏥";
        if (containsAny(lower, "pay", "bill", "bank", "money", "rent", "fee", "invoice"))
            return "💳";
        if (containsAny(lower, "friend", "birthday", "party", "celebrate", "gift", "hangout"))
            return "🎉";
        if (containsAny(lower, "water", "plant", "garden"))
            return "🌿";
        if (containsAny(lower, "write", "journal", "note", "plan", "list"))
            return "📝";
        if (containsAny(lower, "travel", "trip", "flight", "pack", "hotel", "drive"))
            return "✈️";

        return "✨";
    }

    private static boolean containsAny(String text, String... keywords) {
        for (String kw : keywords) {
            if (text.contains(kw)) return true;
        }
        return false;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final MaterialCardView card;
        final TextView emojiView;
        final TextView textView;
        final CheckBox checkBox;

        ViewHolder(View itemView) {
            super(itemView);
            card      = (MaterialCardView) itemView;
            emojiView = itemView.findViewById(R.id.text_todo_emoji);
            textView  = itemView.findViewById(R.id.text_todo);
            checkBox  = itemView.findViewById(R.id.checkbox_todo);
        }
    }
}
