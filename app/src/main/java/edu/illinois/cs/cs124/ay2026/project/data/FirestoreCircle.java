package edu.illinois.cs.cs124.ay2026.project.data;

/** A Circle group as stored in Firestore. Replaces the Room-backed {@code Circle} entity. */
public class FirestoreCircle {

    private String id;
    private String name;
    private String inviteCode;
    private String ownerUid;

    public FirestoreCircle() {}

    public FirestoreCircle(String id, String name, String inviteCode, String ownerUid) {
        this.id = id;
        this.name = name;
        this.inviteCode = inviteCode;
        this.ownerUid = ownerUid;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getInviteCode() { return inviteCode; }
    public void setInviteCode(String inviteCode) { this.inviteCode = inviteCode; }

    public String getOwnerUid() { return ownerUid; }
    public void setOwnerUid(String ownerUid) { this.ownerUid = ownerUid; }
}
