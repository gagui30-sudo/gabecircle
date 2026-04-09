package edu.illinois.cs.cs124.ay2026.project.data;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;
import java.util.concurrent.Executors;

/**
 * Room database singleton for the Circle app.
 *
 * <p>Version history:
 * <ul>
 *   <li>1 — initial schema (CheckIn, JournalEntry)
 *   <li>2 — added Circle entity; fallbackToDestructiveMigration used during development
 *   <li>3 — added prompt column to JournalEntry
 * </ul>
 */
@Database(
        entities = {CheckIn.class, JournalEntry.class, Circle.class, Todo.class},
        version = 4,
        exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    private static volatile AppDatabase instance;

    private static final String DATABASE_NAME = "circle_database";

    /** Returns the DAO for check-in records. */
    public abstract CheckInDao checkInDao();

    /** Returns the DAO for journal entry records. */
    public abstract JournalEntryDao journalEntryDao();

    /** Returns the DAO for circle/group records. */
    public abstract CircleDao circleDao();

    /** Returns the DAO for to-do task records. */
    public abstract TodoDao todoDao();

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
                            // Safe to use during development; replace with a real Migration before release.
                            .fallbackToDestructiveMigration()
                            .addCallback(new RoomDatabase.Callback() {
                                @Override
                                public void onCreate(@NonNull SupportSQLiteDatabase db) {
                                    super.onCreate(db);
                                    // Seed default circles on first install.
                                    Executors.newSingleThreadExecutor().execute(() -> {
                                        AppDatabase database = AppDatabase.getInstance(context);
                                        database.circleDao().insert(new Circle("Family"));
                                        database.circleDao().insert(new Circle("Friends"));
                                        database.circleDao().insert(new Circle("Support Group"));
                                    });
                                }
                            })
                            .build();
                }
            }
        }
        return instance;
    }
}
