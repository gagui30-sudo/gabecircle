package edu.illinois.cs.cs124.ay2026.project.data;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/** Room entity that stores a single private journal entry. */
@Entity(tableName = "journal_entries")
public class JournalEntry {

    @PrimaryKey(autoGenerate = true)
    private int id;

    /** The full text of the journal entry written by the user. */
    @ColumnInfo(name = "content")
    private String content;

    /**
     * A short mood label chosen or inferred at the time of writing (e.g., "Grateful", "Anxious").
     */
    @ColumnInfo(name = "mood_tag")
    private String moodTag;

    /** Unix epoch milliseconds when the entry was saved. */
    @ColumnInfo(name = "timestamp")
    private long timestamp;

    /**
     * The daily prompt this entry was written in response to, or null if the user
     * opened a free-write entry via the FAB.
     */
    @ColumnInfo(name = "prompt")
    private String prompt;

    // --- Getters and setters required by Room ---

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getMoodTag() {
        return moodTag;
    }

    public void setMoodTag(String moodTag) {
        this.moodTag = moodTag;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public String getPrompt() {
        return prompt;
    }

    public void setPrompt(String prompt) {
        this.prompt = prompt;
    }
}
