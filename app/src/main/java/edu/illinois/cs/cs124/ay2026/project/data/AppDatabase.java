package edu.illinois.cs.cs124.ay2026.project.data;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import java.util.concurrent.Executors;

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
 * </ul>
 */
@Database(
        entities = {CheckIn.class, JournalEntry.class, Circle.class, Todo.class,
                    CircleMember.class, Message.class},
        version = 7,
        exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    private static volatile AppDatabase instance;

    private static final String DATABASE_NAME = "circle_database";

    public abstract CheckInDao checkInDao();
    public abstract JournalEntryDao journalEntryDao();
    public abstract CircleDao circleDao();
    public abstract TodoDao todoDao();
    public abstract CircleMemberDao circleMemberDao();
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
                            .addCallback(new RoomDatabase.Callback() {
                                @Override
                                public void onCreate(@NonNull SupportSQLiteDatabase db) {
                                    super.onCreate(db);
                                    Executors.newSingleThreadExecutor().execute(() -> {
                                        AppDatabase database = AppDatabase.getInstance(context);
                                        String ownerName = currentUserName();

                                        Circle family = new Circle("Family");
                                        Circle friends = new Circle("Friends");
                                        Circle support = new Circle("Support Group");

                                        database.circleDao().insert(family);
                                        database.circleDao().insert(friends);
                                        database.circleDao().insert(support);

                                        // Seed the signed-in user as owner in each circle.
                                        for (Circle c : database.circleDao().getAllSync()) {
                                            database.circleMemberDao().insert(
                                                    new CircleMember(ownerName, c.getId(), true));
                                        }
                                    });
                                }
                            })
                            .build();
                }
            }
        }
        return instance;
    }

    private static String currentUserName() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null && user.getDisplayName() != null && !user.getDisplayName().isEmpty()) {
            return user.getDisplayName();
        }
        return "You";
    }
}
