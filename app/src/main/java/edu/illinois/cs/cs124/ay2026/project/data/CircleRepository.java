package edu.illinois.cs.cs124.ay2026.project.data;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Single source of truth for all Circle data.
 *
 * <p>Replaces CircleDao and CircleMemberDao. All reads are real-time Firestore
 * listeners; writes go directly to Firestore and are reflected back through
 * those same listeners.
 *
 * <p>Firestore structure:
 * <pre>
 *   circles/{circleId}
 *     name:        String
 *     ownerUid:    String
 *     inviteCode:  String
 *     createdAt:   long (epoch ms)
 *     memberUids:  List<String>   ← lets us query "circles this user belongs to"
 *
 *   circles/{circleId}/members/{userId}
 *     displayName:    String
 *     isOwner:        boolean
 *     joinedAt:       long
 *     lastCheckInAt:  long
 * </pre>
 */
public class CircleRepository {

    private static final String CIRCLES = "circles";
    private static final String MEMBERS = "members";

    // Callbacks used by fragments to react to live data changes.
    public interface OnCirclesUpdated {
        void onCirclesUpdated(List<FirestoreCircle> circles);
    }

    public interface OnMembersUpdated {
        void onMembersUpdated(List<FirestoreMember> members);
    }

    public interface OnComplete {
        void onSuccess();
        void onError(String message);
    }

    // Singleton — one instance for the whole app.
    private static CircleRepository instance;

    public static CircleRepository getInstance() {
        if (instance == null) {
            instance = new CircleRepository();
        }
        return instance;
    }

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    private CircleRepository() {}

    // ── Helpers ──────────────────────────────────────────────────────────────

    private String currentUid() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        return user != null ? user.getUid() : "";
    }

    private String currentDisplayName() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null && user.getDisplayName() != null && !user.getDisplayName().isEmpty()) {
            return user.getDisplayName();
        }
        return "You";
    }

    // ── Reads (real-time listeners) ───────────────────────────────────────────

    /**
     * Listens to all circles the current user belongs to.
     *
     * <p>The listener fires immediately with the current data, then again
     * whenever anything changes. Call {@link ListenerRegistration#remove()} when
     * the screen is gone to avoid memory leaks.
     */
    public ListenerRegistration observeUserCircles(OnCirclesUpdated listener) {
        String uid = currentUid();
        return db.collection(CIRCLES)
                .whereArrayContains("memberUids", uid)
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null || snapshots == null) return;
                    List<FirestoreCircle> circles = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : snapshots) {
                        circles.add(new FirestoreCircle(
                                doc.getId(),
                                doc.getString("name"),
                                doc.getString("inviteCode"),
                                doc.getString("ownerUid")
                        ));
                    }
                    listener.onCirclesUpdated(circles);
                });
    }

    /**
     * Listens to the member list of a specific circle.
     *
     * <p>Same lifecycle rules as {@link #observeUserCircles}.
     */
    public ListenerRegistration observeMembers(String circleId, OnMembersUpdated listener) {
        return db.collection(CIRCLES).document(circleId).collection(MEMBERS)
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null || snapshots == null) return;
                    List<FirestoreMember> members = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : snapshots) {
                        FirestoreMember m = new FirestoreMember();
                        m.setUserId(doc.getId());
                        m.setDisplayName(doc.getString("displayName"));
                        Boolean owner = doc.getBoolean("isOwner");
                        m.setOwner(owner != null && owner);
                        Long joined = doc.getLong("joinedAt");
                        m.setJoinedAt(joined != null ? joined : 0L);
                        Long lastCheck = doc.getLong("lastCheckInAt");
                        m.setLastCheckInAt(lastCheck != null ? lastCheck : m.getJoinedAt());
                        Long moodScore = doc.getLong("lastMoodScore");
                        m.setLastMoodScore(moodScore != null ? moodScore.intValue() : -1);
                        m.setSharedNote(doc.getString("sharedNote"));
                        members.add(m);
                    }
                    listener.onMembersUpdated(members);
                });
    }

    // ── Writes ────────────────────────────────────────────────────────────────

    /**
     * Creates a new Circle and adds the current user as owner.
     *
     * <p>Two Firestore writes happen in sequence:
     * 1. Create the circle document.
     * 2. Add the owner to the members subcollection.
     */
    public void createCircle(String name, OnComplete callback) {
        String uid = currentUid();

        Map<String, Object> circleData = new HashMap<>();
        circleData.put("name", name);
        circleData.put("ownerUid", uid);
        circleData.put("inviteCode", generateInviteCode());
        circleData.put("createdAt", System.currentTimeMillis());
        circleData.put("memberUids", Arrays.asList(uid));

        db.collection(CIRCLES).add(circleData)
                .addOnSuccessListener(ref -> {
                    Map<String, Object> memberData = new HashMap<>();
                    memberData.put("displayName", currentDisplayName());
                    memberData.put("isOwner", true);
                    memberData.put("joinedAt", System.currentTimeMillis());
                    memberData.put("lastCheckInAt", System.currentTimeMillis());

                    ref.collection(MEMBERS).document(uid).set(memberData)
                            .addOnSuccessListener(v -> callback.onSuccess())
                            .addOnFailureListener(e -> callback.onError(e.getMessage()));
                })
                .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    /**
     * Deletes a Circle document. The members subcollection is not auto-deleted
     * by Firestore — orphaned member docs are harmless at this scale.
     */
    public void deleteCircle(String circleId) {
        db.collection(CIRCLES).document(circleId).delete();
    }

    /** Updates the lastCheckInAt timestamp for a specific member. */
    public void updateLastCheckIn(String circleId, String userId, long timestamp) {
        db.collection(CIRCLES).document(circleId)
                .collection(MEMBERS).document(userId)
                .update("lastCheckInAt", timestamp);
    }

    /**
     * Looks up a circle by invite code and adds the current user as a member.
     *
     * <p>Firestore doesn't support case-insensitive queries, so we store and
     * compare invite codes in uppercase.
     */
    public void joinCircleByCode(String rawCode, OnComplete callback) {
        String code = rawCode.trim().toUpperCase();
        String uid = currentUid();

        db.collection(CIRCLES)
                .whereEqualTo("inviteCode", code)
                .limit(1)
                .get()
                .addOnSuccessListener(snapshots -> {
                    if (snapshots.isEmpty()) {
                        callback.onError("No circle found with that code.");
                        return;
                    }

                    QueryDocumentSnapshot doc =
                            (QueryDocumentSnapshot) snapshots.getDocuments().get(0);
                    String circleId = doc.getId();

                    // Add uid to the memberUids array on the circle document.
                    db.collection(CIRCLES).document(circleId)
                            .update("memberUids",
                                    com.google.firebase.firestore.FieldValue.arrayUnion(uid))
                            .addOnSuccessListener(v -> {
                                // Add the member document to the subcollection.
                                Map<String, Object> memberData = new HashMap<>();
                                memberData.put("displayName", currentDisplayName());
                                memberData.put("isOwner", false);
                                memberData.put("joinedAt", System.currentTimeMillis());
                                memberData.put("lastCheckInAt", System.currentTimeMillis());

                                db.collection(CIRCLES).document(circleId)
                                        .collection(MEMBERS).document(uid)
                                        .set(memberData)
                                        .addOnSuccessListener(v2 -> callback.onSuccess())
                                        .addOnFailureListener(e -> callback.onError(e.getMessage()));
                            })
                            .addOnFailureListener(e -> callback.onError(e.getMessage()));
                })
                .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    /**
     * Updates the current user's member document in every circle they belong to.
     * Always writes lastCheckInAt; writes lastMoodScore and sharedNote only when isShared is true.
     */
    public void updateSharedCheckIn(int moodScore, String note, boolean isShared, long timestamp) {
        String uid = currentUid();
        if (uid.isEmpty()) return;

        db.collection(CIRCLES)
                .whereArrayContains("memberUids", uid)
                .get()
                .addOnSuccessListener(snapshots -> {
                    for (QueryDocumentSnapshot circle : snapshots) {
                        Map<String, Object> updates = new HashMap<>();
                        updates.put("lastCheckInAt", timestamp);
                        if (isShared) {
                            updates.put("lastMoodScore", moodScore);
                            updates.put("sharedNote", note);
                        }
                        db.collection(CIRCLES).document(circle.getId())
                                .collection(MEMBERS).document(uid)
                                .update(updates);
                    }
                });
    }

    // ── Invite code generator ─────────────────────────────────────────────────

    /** Generates a random 6-character code, avoiding visually ambiguous characters. */
    private static String generateInviteCode() {
        String chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
        Random random = new Random();
        StringBuilder sb = new StringBuilder(6);
        for (int i = 0; i < 6; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();
    }
}
