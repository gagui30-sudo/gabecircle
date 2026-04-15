package edu.illinois.cs.cs124.ay2026.project.data;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;

/** A single chat message in a private conversation with a Circle member. */
@Entity(
        tableName = "messages",
        foreignKeys = @ForeignKey(
                entity = CircleMember.class,
                parentColumns = "id",
                childColumns = "member_id",
                onDelete = ForeignKey.CASCADE))
public class Message {

    @PrimaryKey(autoGenerate = true)
    private int id;

    /** The Circle member this conversation is with. */
    @ColumnInfo(name = "member_id", index = true)
    private int memberId;

    /**
     * Denormalized member name so messages remain readable even if the
     * member record is later edited.
     */
    @NonNull
    @ColumnInfo(name = "member_name")
    private String memberName;

    @NonNull
    @ColumnInfo(name = "content")
    private String content;

    @ColumnInfo(name = "timestamp")
    private long timestamp;

    /** True if the current user sent this message; false if it was received. */
    @ColumnInfo(name = "is_sent_by_me")
    private boolean isSentByMe;

    public Message(@NonNull String memberName, @NonNull String content,
                   int memberId, long timestamp, boolean isSentByMe) {
        this.memberName  = memberName;
        this.content     = content;
        this.memberId    = memberId;
        this.timestamp   = timestamp;
        this.isSentByMe  = isSentByMe;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getMemberId() { return memberId; }
    public void setMemberId(int memberId) { this.memberId = memberId; }

    @NonNull public String getMemberName() { return memberName; }
    public void setMemberName(@NonNull String memberName) { this.memberName = memberName; }

    @NonNull public String getContent() { return content; }
    public void setContent(@NonNull String content) { this.content = content; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    public boolean isSentByMe() { return isSentByMe; }
    public void setSentByMe(boolean sentByMe) { isSentByMe = sentByMe; }
}
