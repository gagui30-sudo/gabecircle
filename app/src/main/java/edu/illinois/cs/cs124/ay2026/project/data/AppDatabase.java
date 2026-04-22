package edu.illinois.cs.cs124.ay2026.project.data;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

/**
 * Room database singleton for the Circle app.
 *
 * <p>Version history:
 * <ul>
 *   <li>1 — initial schema (CheckIn, JournalEntry)
 *   <li>2 — added Circle entity
 *   <li>3 — added prompt column to JournalEntry
 *   <li>4 — added Todo entity
 *   <li>5 — added invite_code to Circle; added CircleMember entity
 *   <li>6 — added last_check_in_at to CircleMember
 *   <li>7 — added Message entity for private conversations
 *   <li>8 — removed Circle and CircleMember (moved to Firestore); member_id in
 *            Message changed from int to String (Firebase UID)
 * </ul>
 */
@Database(
        entities = {CheckIn.class, JournalEntry.class, Todo.class, Message.class},
        version = 8,
        exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    private static volatile AppDatabase instance;

    private static final String DATABASE_NAME = "circle_database";

    public abstract CheckInDao checkInDao();
    public abstract JournalEntryDao journalEntryDao();
    public abstract TodoDao todoDao();
    public abstract MessageDao messageDao();

    public static AppDatabase getInstance(Context context) {
        if (instance == null) {
            synchronized (AppDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    DATABASE_NAME)
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return instance;
    }
}
