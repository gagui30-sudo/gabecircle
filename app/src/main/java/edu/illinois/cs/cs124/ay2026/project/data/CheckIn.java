package edu.illinois.cs.cs124.ay2026.project.data;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/** Room entity that stores a single mood check-in. */
@Entity(tableName = "check_ins")
public class CheckIn {

    @PrimaryKey(autoGenerate = true)
    private int id;

    /** Mood rating chosen by the user on a scale of 1 to 10. */
    @ColumnInfo(name = "mood_score")
    private int moodScore;

    /** Optional free-text note the user wrote alongside the mood score. */
    @ColumnInfo(name = "note")
    private String note;

    /** Unix epoch milliseconds when the check-in was submitted. */
    @ColumnInfo(name = "timestamp")
    private long timestamp;

    /** Whether the user chose to share this check-in with their Circle group. */
    @ColumnInfo(name = "is_shared")
    private boolean isShared;

    // --- Getters and setters required by Room ---

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getMoodScore() {
        return moodScore;
    }

    public void setMoodScore(int moodScore) {
        this.moodScore = moodScore;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public boolean isShared() {
        return isShared;
    }

    public void setShared(boolean shared) {
        isShared = shared;
    }
}
