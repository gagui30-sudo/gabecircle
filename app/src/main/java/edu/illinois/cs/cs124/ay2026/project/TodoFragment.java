package edu.illinois.cs.cs124.ay2026.project;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import edu.illinois.cs.cs124.ay2026.project.data.AppDatabase;
import edu.illinois.cs.cs124.ay2026.project.data.Todo;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Executors;

/**
 * To-Do tab — lets the user track tasks as bubble cards.
 * Tasks can be added inline, checked off, and swiped to delete.
 */
public class TodoFragment extends Fragment {

    private TodoAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_todo, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        TextInputEditText input = view.findViewById(R.id.input_todo);
        TextView emptyState = view.findViewById(R.id.text_todo_empty);

        RecyclerView recycler = view.findViewById(R.id.recycler_todo);
        recycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new TodoAdapter();
        recycler.setAdapter(adapter);

        // Toggle completed when the checkbox is tapped.
        adapter.setOnToggleListener(todo -> {
            todo.setCompleted(!todo.isCompleted());
            Executors.newSingleThreadExecutor().execute(() ->
                    AppDatabase.getInstance(requireContext()).todoDao().update(todo));
        });

        AppDatabase.getInstance(requireContext())
                .todoDao()
                .getAll()
                .observe(getViewLifecycleOwner(), todos -> {
                    List<Todo> list = todos != null ? todos : Collections.emptyList();
                    adapter.setItems(list);
                    emptyState.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
                });

        // Add button and keyboard "Done" both submit the task.
        view.findViewById(R.id.button_add_todo).setOnClickListener(v -> submitTask(input));
        input.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE
                    || (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER)) {
                submitTask(input);
                return true;
            }
            return false;
        });

        attachSwipeToDelete(recycler, view);
    }

    @Override
    public void onResume() {
        super.onResume();
        TimeGradient.apply(getView());
    }

    private void submitTask(TextInputEditText input) {
        String text = input.getText() != null ? input.getText().toString().trim() : "";
        if (text.isEmpty()) return;

        Todo todo = new Todo();
        todo.setText(text);
        todo.setCompleted(false);
        todo.setTimestamp(System.currentTimeMillis());

        Executors.newSingleThreadExecutor().execute(() ->
                AppDatabase.getInstance(requireContext()).todoDao().insert(todo));

        input.setText("");
    }

    private void attachSwipeToDelete(RecyclerView recycler, View root) {
        float density = requireContext().getResources().getDisplayMetrics().density;

        ItemTouchHelper.SimpleCallback callback =
                new ItemTouchHelper.SimpleCallback(0,
                        ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {

            private final Paint bgPaint = buildBgPaint();
            private final Paint lblPaint = buildLabelPaint(density);

            @Override
            public boolean onMove(@NonNull RecyclerView rv,
                                  @NonNull RecyclerView.ViewHolder vh,
                                  @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder vh, int direction) {
                int pos = vh.getAdapterPosition();
                if (pos == RecyclerView.NO_ID) return;
                Todo todo = adapter.getItemAt(pos);
                Executors.newSingleThreadExecutor().execute(() ->
                        AppDatabase.getInstance(requireContext()).todoDao().delete(todo));
                Snackbar.make(root, "Task deleted", Snackbar.LENGTH_LONG)
                        .setAction("Undo", v -> Executors.newSingleThreadExecutor().execute(() ->
                                AppDatabase.getInstance(requireContext()).todoDao().insert(todo)))
                        .show();
            }

            @Override
            public void onChildDraw(@NonNull Canvas c, @NonNull RecyclerView rv,
                                    @NonNull RecyclerView.ViewHolder vh,
                                    float dX, float dY, int actionState, boolean active) {
                View item = vh.itemView;
                android.graphics.RectF bg = dX > 0
                        ? new android.graphics.RectF(item.getLeft(), item.getTop(),
                                item.getLeft() + dX, item.getBottom())
                        : new android.graphics.RectF(item.getRight() + dX, item.getTop(),
                                item.getRight(), item.getBottom());
                c.drawRoundRect(bg, 20 * density, 20 * density, bgPaint);
                float lx = dX > 0
                        ? item.getLeft() + bg.width() / 2f
                        : item.getRight() - bg.width() / 2f;
                float ly = item.getTop() + item.getHeight() / 2f
                        - (lblPaint.descent() + lblPaint.ascent()) / 2f;
                c.drawText("Delete", lx, ly, lblPaint);
                super.onChildDraw(c, rv, vh, dX, dY, actionState, active);
            }

            private Paint buildBgPaint() {
                Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
                p.setColor(0xFFE53935);
                return p;
            }

            private Paint buildLabelPaint(float density) {
                Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
                p.setColor(0xFFFFFFFF);
                p.setTextSize(14 * density);
                p.setTypeface(Typeface.DEFAULT_BOLD);
                p.setTextAlign(Paint.Align.CENTER);
                return p;
            }
        };

        new ItemTouchHelper(callback).attachToRecyclerView(recycler);
    }
}
