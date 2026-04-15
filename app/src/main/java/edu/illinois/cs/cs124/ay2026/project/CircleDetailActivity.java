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
import edu.illinois.cs.cs124.ay2026.project.data.AppDatabase;
import edu.illinois.cs.cs124.ay2026.project.data.Circle;
import java.util.Collections;
import java.util.concurrent.Executors;

/**
 * Shows a single Circle's details: invite code, sharing instructions, and member list.
 * Launched from CirclesFragment when the user taps a circle card.
 */
public class CircleDetailActivity extends AppCompatActivity {

    public static final String EXTRA_CIRCLE_ID = "circle_id";

    private Circle circle;
    private CircleMemberAdapter memberAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_circle_detail);

        int circleId = getIntent().getIntExtra(EXTRA_CIRCLE_ID, -1);
        if (circleId == -1) {
            finish();
            return;
        }

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        memberAdapter = new CircleMemberAdapter();
        memberAdapter.setOnMemberClickListener(member -> {
            Intent intent = new Intent(this, ConversationActivity.class);
            intent.putExtra(ConversationActivity.EXTRA_MEMBER_ID,   member.getId());
            intent.putExtra(ConversationActivity.EXTRA_MEMBER_NAME, member.getName());
            intent.putExtra(ConversationActivity.EXTRA_LAST_SEEN,   member.getLastCheckInAt());
            startActivity(intent);
        });

        memberAdapter.setOnLogCheckInListener(member -> {
            long now = System.currentTimeMillis();
            Executors.newSingleThreadExecutor().execute(() ->
                    AppDatabase.getInstance(this)
                            .circleMemberDao()
                            .updateLastCheckIn(member.getId(), now));
            Snackbar.make(findViewById(android.R.id.content),
                    member.getName() + " checked in \uD83D\uDCAB",
                    Snackbar.LENGTH_SHORT).show();
        });
        RecyclerView recycler = findViewById(R.id.recycler_members);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        recycler.setAdapter(memberAdapter);

        // Load circle data off the main thread, then populate the UI.
        Executors.newSingleThreadExecutor().execute(() -> {
            circle = AppDatabase.getInstance(this).circleDao().getByIdSync(circleId);
            if (circle == null) {
                finish();
                return;
            }
            runOnUiThread(this::bindCircle);
        });

        // Members are observed via LiveData.
        AppDatabase.getInstance(this)
                .circleMemberDao()
                .getMembersForCircle(circleId)
                .observe(this, members -> {
                    memberAdapter.setMembers(members != null ? members : Collections.emptyList());
                    TextView memberCount = findViewById(R.id.text_member_count);
                    int count = members != null ? members.size() : 0;
                    memberCount.setText(count + (count == 1 ? " member" : " members"));
                });
    }

    private void bindCircle() {
        ((TextView) findViewById(R.id.text_circle_emoji)).setText(emojiFor(circle.getName()));
        ((TextView) findViewById(R.id.text_circle_name)).setText(circle.getName());
        ((TextView) findViewById(R.id.text_invite_code)).setText(circle.getInviteCode());

        findViewById(R.id.btn_copy_code).setOnClickListener(v -> copyCode());
        findViewById(R.id.btn_share).setOnClickListener(v -> shareCode());
    }

    private void copyCode() {
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("Circle invite code", circle.getInviteCode());
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Code copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareCode() {
        String message = "I'd like you to join my " + circle.getName() + " circle on the Circle app.\n\n"
                + "Invite code: " + circle.getInviteCode() + "\n\n"
                + "Download Circle, open it, and enter this code on the Join a Circle screen during setup.";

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
