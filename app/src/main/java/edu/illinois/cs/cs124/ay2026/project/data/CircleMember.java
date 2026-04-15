package edu.illinois.cs.cs124.ay2026.project.data;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;

/** A member belonging to a {@link Circle}. */
@Entity(
        tableName = "circle_members",
        foreignKeys = @ForeignKey(
                entity = Circle.class,
                parentColumns = "id",
                childColumns = "circle_id",
                onDelete = ForeignKey.CASCADE))
public class CircleMember {

    @PrimaryKey(autoGenerate = true)
    private int id;

    @ColumnInfo(name = "circle_id", index = true)
    private int circleId;

    @NonNull
    @ColumnInfo(name = "name")
    private String name;

    @ColumnInfo(name = "is_owner")
    private boolean isOwner;

    @ColumnInfo(name = "joined_at")
    private long joinedAt;

    /**
     * Unix epoch milliseconds when this member last completed a check-in.
     * Defaults to joinedAt so new members don't immediately appear overdue.
     */
    @ColumnInfo(name = "last_check_in_at")
    private long lastCheckInAt;

    public CircleMember(@NonNull String name, int circleId, boolean isOwner) {
        this.name = name;
        this.circleId = circleId;
        this.isOwner = isOwner;
        this.joinedAt = System.currentTimeMillis();
        this.lastCheckInAt = this.joinedAt;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getCircleId() { return circleId; }
    public void setCircleId(int circleId) { this.circleId = circleId; }

    @NonNull
    public String getName() { return name; }
    public void setName(@NonNull String name) { this.name = name; }

    public boolean isOwner() { return isOwner; }
    public void setOwner(boolean owner) { isOwner = owner; }

    public long getJoinedAt() { return joinedAt; }
    public void setJoinedAt(long joinedAt) { this.joinedAt = joinedAt; }

    public long getLastCheckInAt() { return lastCheckInAt; }
    public void setLastCheckInAt(long lastCheckInAt) { this.lastCheckInAt = lastCheckInAt; }
}
