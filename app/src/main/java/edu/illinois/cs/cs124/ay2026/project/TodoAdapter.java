package edu.illinois.cs.cs124.ay2026.project;

import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import edu.illinois.cs.cs124.ay2026.project.data.Todo;
import java.util.ArrayList;
import java.util.List;

/** Displays to-do tasks as bubble cards. Completed tasks are struck through and dimmed. */
public class TodoAdapter extends RecyclerView.Adapter<TodoAdapter.ViewHolder> {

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

        // Suppress the CheckBox listener while binding to avoid triggering it.
        holder.checkBox.setOnCheckedChangeListener(null);
        holder.checkBox.setChecked(todo.isCompleted());

        if (todo.isCompleted()) {
            holder.textView.setPaintFlags(
                    holder.textView.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            holder.textView.setAlpha(0.45f);
        } else {
            holder.textView.setPaintFlags(
                    holder.textView.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);
            holder.textView.setAlpha(1f);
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

    static class ViewHolder extends RecyclerView.ViewHolder {
        final CheckBox checkBox;
        final TextView textView;

        ViewHolder(View itemView) {
            super(itemView);
            checkBox = itemView.findViewById(R.id.checkbox_todo);
            textView = itemView.findViewById(R.id.text_todo);
        }
    }
}
