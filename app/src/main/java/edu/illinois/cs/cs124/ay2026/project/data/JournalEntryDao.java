package edu.illinois.cs.cs124.ay2026.project.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import java.util.List;

/** Data access object for {@link JournalEntry} records. */
@Dao
public interface JournalEntryDao {

    /** Insert a new journal entry. Room generates the primary key automatically. */
    @Insert
    void insert(JournalEntry entry);

    /** Permanently remove a single journal entry. */
    @Delete
    void delete(JournalEntry entry);

    /** Return all journal entries ordered from newest to oldest, wrapped in LiveData. */
    @Query("SELECT * FROM journal_entries ORDER BY timestamp DESC")
    LiveData<List<JournalEntry>> getAll();

    /** Return the most recent {@code limit} journal entries, newest first. For background-thread use. */
    @Query("SELECT * FROM journal_entries ORDER BY timestamp DESC LIMIT :limit")
    List<JournalEntry> getRecent(int limit);

    @Query("DELETE FROM journal_entries")
    void deleteAll();
}
