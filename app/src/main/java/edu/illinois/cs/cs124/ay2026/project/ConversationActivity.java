package edu.illinois.cs.cs124.ay2026.project;

import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.textfield.TextInputEditText;
import edu.illinois.cs.cs124.ay2026.project.data.AppDatabase;
import edu.illinois.cs.cs124.ay2026.project.data.Message;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Full-screen private conversation between the current user and one Circle member.
 *
 * <p>Sent messages appear on the right in blue bubbles; received messages appear on
 * the left with the member's avatar. Messages are stored locally in Room.
 */
public class ConversationActivity extends AppCompatActivity {

    public static final String EXTRA_MEMBER_ID   = "member_id";   // String (Firebase UID)
    public static final String EXTRA_MEMBER_NAME = "member_name";
    public static final String EXTRA_LAST_SEEN   = "last_seen_ms";

    private static final int[] AVATAR_COLORS = {
        0xFF6EE7B7, 0xFF93C5FD, 0xFFA78BFA, 0xFFFCD34D, 0xFFFCA5A5
    };

    private String memberId;
    private String memberName;

    private MessageAdapter adapter;
    private RecyclerView recycler;
    private LinearLayout emptyLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_conversation);

        memberId   = getIntent().getStringExtra(EXTRA_MEMBER_ID);
        memberName = getIntent().getStringExtra(EXTRA_MEMBER_NAME);
        long lastSeenMs = getIntent().getLongExtra(EXTRA_LAST_SEEN, 0L);

        if (memberId == null || memberName == null) {
            finish();
            return;
        }

        bindHeader(lastSeenMs);

        adapter  = new MessageAdapter();
        recycler = findViewById(R.id.recycler_messages);
        emptyLayout = findViewById(R.id.layout_empty);

        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setStackFromEnd(true); // newest messages at the bottom
        recycler.setLayoutManager(layoutManager);
        recycler.setAdapter(adapter);

        AppDatabase.getInstance(this)
                .messageDao()
                .getConversation(memberId)
                .observe(this, this::onMessagesChanged);


        TextInputEditText input = findViewById(R.id.input_message);
        findViewById(R.id.btn_send).setOnClickListener(v -> {
            CharSequence raw = input.getText();
            String text = raw != null ? raw.toString().trim() : "";
            if (text.isEmpty()) return;

            sendMessage(text);
            input.setText("");
            hideKeyboard();
        });

        TextView emptyText = findViewById(R.id.text_empty);
        emptyText.setText("Start the conversation with " + memberName + "!");

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
    }

    // ── Header ──────────────────────────────────────────────────────

    private void bindHeader(long lastSeenMs) {
        ((TextView) findViewById(R.id.header_member_name)).setText(memberName);

        // Last seen label.
        TextView lastSeenView = findViewById(R.id.header_last_seen);
        if (lastSeenMs > 0) {
            long daysAgo = TimeUnit.MILLISECONDS.toDays(System.currentTimeMillis() - lastSeenMs);
            if (daysAgo == 0) {
                lastSeenView.setText("Active today");
            } else if (daysAgo == 1) {
                lastSeenView.setText("Last seen yesterday");
            } else {
                lastSeenView.setText("Last seen " + daysAgo + " days ago");
            }
        } else {
            lastSeenView.setVisibility(View.GONE);
        }

        // Avatar.
        String initials = memberName.isEmpty()
                ? "?" : String.valueOf(memberName.charAt(0)).toUpperCase();
        ((TextView) findViewById(R.id.header_avatar_initials)).setText(initials);

        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(AVATAR_COLORS[Math.abs(memberName.hashCode()) % AVATAR_COLORS.length]);
        ((FrameLayout) findViewById(R.id.header_avatar_container)).setBackground(circle);
    }

    // ── Messages ─────────────────────────────────────────────────────

    private void onMessagesChanged(List<Message> messages) {
        if (messages == null || messages.isEmpty()) {
            recycler.setVisibility(View.GONE);
            emptyLayout.setVisibility(View.VISIBLE);
        } else {
            recycler.setVisibility(View.VISIBLE);
            emptyLayout.setVisibility(View.GONE);
            adapter.setMessages(messages);
            recycler.scrollToPosition(messages.size() - 1);
        }
    }

    private void sendMessage(String text) {
        long now = System.currentTimeMillis();
        Message message = new Message(memberName, text, memberId, now, true);
        Executors.newSingleThreadExecutor().execute(() ->
                AppDatabase.getInstance(this).messageDao().insert(message));
    }

    // ── Keyboard ─────────────────────────────────────────────────────

    private void hideKeyboard() {
        View view = getCurrentFocus();
        if (view != null) {
            InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
    }
}
