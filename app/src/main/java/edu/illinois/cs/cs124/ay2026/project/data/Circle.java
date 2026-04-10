package edu.illinois.cs.cs124.ay2026.project.data;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;
import java.util.Random;

/** A named group (Circle) that the user belongs to. */
@Entity(tableName = "circles")
public class Circle {

    @PrimaryKey(autoGenerate = true)
    private int id;

    @NonNull
    @ColumnInfo(name = "name")
    private String name;

    @NonNull
    @ColumnInfo(name = "invite_code")
    private String inviteCode;

    public Circle(@NonNull String name) {
        this.name = name;
        this.inviteCode = generateInviteCode();
    }

    /** Generates a random 6-character invite code (e.g. "X7K2PQ"). */
    public static String generateInviteCode() {
        // Avoids visually ambiguous characters like 0/O and 1/I.
        String chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
        Random random = new Random();
        StringBuilder sb = new StringBuilder(6);
        for (int i = 0; i < 6; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    @NonNull
    public String getName() { return name; }
    public void setName(@NonNull String name) { this.name = name; }

    @NonNull
    public String getInviteCode() { return inviteCode; }
    public void setInviteCode(@NonNull String inviteCode) { this.inviteCode = inviteCode; }
}
