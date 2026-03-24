package edu.illinois.cs.cs124.ay2026.project.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import java.util.List;

/** Data access object for {@link CheckIn} records. */
@Dao
public interface CheckInDao {

    /** Insert a new check-in. Room generates the primary key automatically. */
    @Insert
    void insert(CheckIn checkIn);

    /** Return all check-ins ordered from oldest to newest, wrapped in LiveData. */
    @Query("SELECT * FROM check_ins ORDER BY timestamp ASC")
    LiveData<List<CheckIn>> getAll();
}
