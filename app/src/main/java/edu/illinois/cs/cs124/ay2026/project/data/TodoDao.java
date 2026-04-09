package edu.illinois.cs.cs124.ay2026.project.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import java.util.List;

/** Data access object for {@link Todo} records. */
@Dao
public interface TodoDao {

    @Insert
    void insert(Todo todo);

    /** Toggle completed or update the text of an existing task. */
    @Update
    void update(Todo todo);

    @Delete
    void delete(Todo todo);

    /** Returns all todos — incomplete first, then completed; newest first within each group. */
    @Query("SELECT * FROM todos ORDER BY completed ASC, timestamp DESC")
    LiveData<List<Todo>> getAll();

    @Query("DELETE FROM todos")
    void deleteAll();
}
