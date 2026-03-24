package edu.illinois.cs.cs124.ay2026.project;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import edu.illinois.cs.cs124.ay2026.project.data.AppDatabase;
import edu.illinois.cs.cs124.ay2026.project.data.JournalEntry;
import java.util.concurrent.Executors;

/**
 * Journal screen.
 *
 * <p>Displays the user's private journal entries in a RecyclerView. A FAB opens a dialog that lets
 * them write a new entry.
 */
public class JournalFragment extends Fragment {

    private JournalAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_journal, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        RecyclerView recyclerView = view.findViewById(R.id.recycler_journal);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));

        adapter = new JournalAdapter();
        recyclerView.setAdapter(adapter);

        AppDatabase db = AppDatabase.getInstance(requireContext());
        db.journalEntryDao().getAll().observe(getViewLifecycleOwner(), entries -> {
            if (entries != null) {
                adapter.setEntries(entries);
            }
        });

        FloatingActionButton fab = view.findViewById(R.id.fab_new_entry);
        fab.setOnClickListener(v -> showNewEntryDialog());
    }

    /** Shows a dialog with a text field for writing a new journal entry. */
    private void showNewEntryDialog() {
        View dialogView = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_new_journal_entry, null);
        EditText contentInput = dialogView.findViewById(R.id.input_journal_content);
        EditText moodTagInput = dialogView.findViewById(R.id.input_mood_tag);

        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.journal_new_entry_title)
                .setView(dialogView)
                .setPositiveButton(R.string.action_save, (dialog, which) -> {
                    String content = contentInput.getText() != null
                            ? contentInput.getText().toString().trim() : "";
                    String moodTag = moodTagInput.getText() != null
                            ? moodTagInput.getText().toString().trim() : "";

                    if (!content.isEmpty()) {
                        saveEntry(content, moodTag);
                    }
                })
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }

    /** Persists a new journal entry to Room on a background thread. */
    private void saveEntry(String content, String moodTag) {
        JournalEntry entry = new JournalEntry();
        entry.setContent(content);
        entry.setMoodTag(moodTag.isEmpty() ? getString(R.string.journal_default_mood_tag) : moodTag);
        entry.setTimestamp(System.currentTimeMillis());

        AppDatabase db = AppDatabase.getInstance(requireContext());
        Executors.newSingleThreadExecutor().execute(() -> db.journalEntryDao().insert(entry));
    }
}
