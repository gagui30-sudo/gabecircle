package edu.illinois.cs.cs124.ay2026.project.data;

/** A member of a Circle, stored as a subcollection document in Firestore. */
public class FirestoreMember {

    private String userId;
    private String displayName;
    private boolean isOwner;
    private long joinedAt;
    private long lastCheckInAt;
    private int lastMoodScore = -1; // -1 means no shared mood yet
    private String sharedNote;

    public FirestoreMember() {}

    public FirestoreMember(String userId, String displayName, boolean isOwner) {
        this.userId = userId;
        this.displayName = displayName;
        this.isOwner = isOwner;
        this.joinedAt = System.currentTimeMillis();
        this.lastCheckInAt = this.joinedAt;
    }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }

    public boolean isOwner() { return isOwner; }
    public void setOwner(boolean owner) { isOwner = owner; }

    public long getJoinedAt() { return joinedAt; }
    public void setJoinedAt(long joinedAt) { this.joinedAt = joinedAt; }

    public long getLastCheckInAt() { return lastCheckInAt; }
    public void setLastCheckInAt(long lastCheckInAt) { this.lastCheckInAt = lastCheckInAt; }

    public int getLastMoodScore() { return lastMoodScore; }
    public void setLastMoodScore(int lastMoodScore) { this.lastMoodScore = lastMoodScore; }

    public String getSharedNote() { return sharedNote; }
    public void setSharedNote(String sharedNote) { this.sharedNote = sharedNote; }
}
