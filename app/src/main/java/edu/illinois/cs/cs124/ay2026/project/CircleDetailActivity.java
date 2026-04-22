package edu.illinois.cs.cs124.ay2026.project;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.firestore.ListenerRegistration;
import edu.illinois.cs.cs124.ay2026.project.data.CircleRepository;
import edu.illinois.cs.cs124.ay2026.project.data.FirestoreCircle;
import edu.illinois.cs.cs124.ay2026.project.data.FirestoreMember;
import java.util.Collections;

/**
 * Shows a single Circle's details: invite code, sharing instructions, and member list.
 * Launched from CirclesFragment when the user taps a circle card.
 */
public class CircleDetailActivity extends AppCompatActivity {

    /** Now a String (Firestore document ID) instead of an int. */
    public static final String EXTRA_CIRCLE_ID = "circle_id";

    private String circleId;
    private FirestoreCircle circle;

    private CircleMemberAdapter memberAdapter;
    private ListenerRegistration circleListener;
    private ListenerRegistration membersListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_circle_detail);

        circleId = getIntent().getStringExtra(EXTRA_CIRCLE_ID);
        if (circleId == null) {
            finish();
            return;
        }

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        // Member list
        memberAdapter = new CircleMemberAdapter();
        memberAdapter.setOnMemberClickListener(member -> {
            Intent intent = new Intent(this, ConversationActivity.class);
            intent.putExtra(ConversationActivity.EXTRA_MEMBER_ID,   member.getUserId());
            intent.putExtra(ConversationActivity.EXTRA_MEMBER_NAME, member.getDisplayName());
            intent.putExtra(ConversationActivity.EXTRA_LAST_SEEN,   member.getLastCheckInAt());
            startActivity(intent);
        });

        memberAdapter.setOnLogCheckInListener(member -> {
            long now = System.currentTimeMillis();
            CircleRepository.getInstance().updateLastCheckIn(circleId, member.getUserId(), now);
            Snackbar.make(findViewById(android.R.id.content),
                    member.getDisplayName() + " checked in \uD83D\uDCAB",
                    Snackbar.LENGTH_SHORT).show();
        });

        RecyclerView recycler = findViewById(R.id.recycler_members);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        recycler.setAdapter(memberAdapter);

        // Listen for circle details (name, invite code).
        circleListener = CircleRepository.getInstance()
                .observeUserCircles(circles -> {
                    for (FirestoreCircle c : circles) {
                        if (c.getId().equals(circleId)) {
                            circle = c;
                            bindCircle();
                            return;
                        }
                    }
                });

        // Listen for member list.
        membersListener = CircleRepository.getInstance()
                .observeMembers(circleId, members -> {
                    memberAdapter.setMembers(members != null ? members : Collections.emptyList());
                    TextView memberCount = findViewById(R.id.text_member_count);
                    int count = members != null ? members.size() : 0;
                    memberCount.setText(count + (count == 1 ? " member" : " members"));
                });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (circleListener != null) circleListener.remove();
        if (membersListener != null) membersListener.remove();
    }

    private void bindCircle() {
        if (circle == null) return;
        ((TextView) findViewById(R.id.text_circle_emoji)).setText(emojiFor(circle.getName()));
        ((TextView) findViewById(R.id.text_circle_name)).setText(circle.getName());
        ((TextView) findViewById(R.id.text_invite_code)).setText(circle.getInviteCode());

        findViewById(R.id.btn_copy_code).setOnClickListener(v -> copyCode());
        findViewById(R.id.btn_share).setOnClickListener(v -> shareCode());
    }

    private void copyCode() {
        if (circle == null) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("Circle invite code", circle.getInviteCode());
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Code copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareCode() {
        if (circle == null) return;
        String message = "I'd like you to join my " + circle.getName()
                + " circle on the Circle app.\n\n"
                + "Invite code: " + circle.getInviteCode() + "\n\n"
                + "Download Circle, open it, and enter this code on the Join a Circle screen.";

        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, message);
        startActivity(Intent.createChooser(shareIntent, "Invite to " + circle.getName()));
    }

    private String emojiFor(String name) {
        String lower = name.toLowerCase();
        if (lower.contains("famil"))  return "🏠";
        if (lower.contains("friend")) return "👥";
        if (lower.contains("work") || lower.contains("colleague")) return "💼";
        if (lower.contains("support") || lower.contains("group")) return "🤝";
        if (lower.contains("partner") || lower.contains("couple")) return "💑";
        return "🫂";
    }
}
