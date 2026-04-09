package edu.illinois.cs.cs124.ay2026.project.data;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/** Room entity that stores a single to-do task. */
@Entity(tableName = "todos")
public class Todo {

    @PrimaryKey(autoGenerate = true)
    private int id;

    /** The task description written by the user. */
    @ColumnInfo(name = "text")
    private String text;

    /** Whether the user has marked this task done. */
    @ColumnInfo(name = "completed")
    private boolean completed;

    /** Unix epoch milliseconds when the task was created. */
    @ColumnInfo(name = "timestamp")
    private long timestamp;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}
