package edu.illinois.cs.cs124.ay2026.project.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import java.util.List;

/** Data access object for {@link CheckIn} records. */
@Dao
public interface CheckInDao {

    /** Insert a new check-in. Room generates the primary key automatically. */
    @Insert
    void insert(CheckIn checkIn);

    /** Delete a specific check-in (used by swipe-to-delete in history). */
    @Delete
    void delete(CheckIn checkIn);

    /** Return all check-ins ordered from oldest to newest, wrapped in LiveData. */
    @Query("SELECT * FROM check_ins ORDER BY timestamp ASC")
    LiveData<List<CheckIn>> getAll();

    /** Return all check-ins newest first, for the history list. */
    @Query("SELECT * FROM check_ins ORDER BY timestamp DESC")
    LiveData<List<CheckIn>> getAllDescending();

    /** Return the most recent {@code limit} check-ins, newest first. Used to personalize AI prompts. */
    @Query("SELECT * FROM check_ins ORDER BY timestamp DESC LIMIT :limit")
    List<CheckIn> getRecent(int limit);

    /** Return the most recent check-in submitted today, or null if none exists yet. */
    @Query("SELECT * FROM check_ins WHERE timestamp >= :dayStart AND timestamp < :dayEnd ORDER BY timestamp DESC LIMIT 1")
    CheckIn getCheckInForToday(long dayStart, long dayEnd);

    @Query("DELETE FROM check_ins")
    void deleteAll();
}
