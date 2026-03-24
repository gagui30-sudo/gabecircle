package edu.illinois.cs.cs124.ay2026.project.data;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

/**
 * Room database singleton for the Circle app.
 *
 * <p>Includes both the {@link CheckIn} and {@link JournalEntry} entities. The version number must
 * be incremented and a migration provided whenever the schema changes.
 */
@Database(entities = {CheckIn.class, JournalEntry.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    private static volatile AppDatabase instance;

    private static final String DATABASE_NAME = "circle_database";

    /** Returns the DAO for check-in records. */
    public abstract CheckInDao checkInDao();

    /** Returns the DAO for journal entry records. */
    public abstract JournalEntryDao journalEntryDao();

    /**
     * Returns the application-scoped singleton database instance, creating it on first call.
     *
     * <p>Using the application context prevents activity leaks.
     */
    public static AppDatabase getInstance(Context context) {
        if (instance == null) {
            synchronized (AppDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    DATABASE_NAME)
                            .build();
                }
            }
        }
        return instance;
    }
}
