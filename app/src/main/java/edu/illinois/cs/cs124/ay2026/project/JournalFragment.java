package edu.illinois.cs.cs124.ay2026.project;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.LinearInterpolator;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import edu.illinois.cs.cs124.ay2026.project.data.AppDatabase;
import edu.illinois.cs.cs124.ay2026.project.data.CheckIn;
import edu.illinois.cs.cs124.ay2026.project.data.JournalEntry;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.concurrent.Executors;

/**
 * Journal screen.
 *
 * <p>Shows a rotating daily prompt and the user's private journal entries. Entries can be written
 * in response to the daily prompt or as free-write notes via the FAB. After each save, the entry
 * text is scanned for emotionally significant words:
 * <ul>
 *   <li>Concerning words → supportive dialog with crisis resources.
 *   <li>Positive words (2+) → balloon celebration overlay with an encouragement message.
 *   <li>Neutral → brief Snackbar confirmation.
 * </ul>
 */
public class JournalFragment extends Fragment {

    private JournalAdapter adapter;

    // Balloon colors used in the celebration overlay.
    private static final int[] BALLOON_COLORS = {
        0xFFEF9A9A, // soft red
        0xFFA5D6A7, // soft green
        0xFF90CAF9, // soft blue
        0xFFFFE082, // soft yellow
        0xFFCE93D8, // soft purple
        0xFFFFAB91, // soft orange
    };

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_journal, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Prompt card gradient (lavender).
        applyGradient(view.findViewById(R.id.prompt_card_container), 0xFFC4B5FD, 0xFF8B5CF6);

        // Set up the journal entry list.
        RecyclerView recyclerView = view.findViewById(R.id.recycler_journal);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new JournalAdapter();
        recyclerView.setAdapter(adapter);
        attachSwipeToDelete(recyclerView);

        View emptyState = view.findViewById(R.id.layout_journal_empty);

        AppDatabase.getInstance(requireContext())
                .journalEntryDao()
                .getAll()
                .observe(getViewLifecycleOwner(), entries -> {
                    List<JournalEntry> list = entries != null ? entries : Collections.emptyList();
                    adapter.setEntries(list);
                    emptyState.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
                });

        // Mood trend chart — shows once there are at least 2 check-ins.
        View cardMoodTrend = view.findViewById(R.id.card_mood_trend);
        MoodChartView moodChart = view.findViewById(R.id.mood_chart_journal);
        TextView textMoodStats = view.findViewById(R.id.text_mood_stats);

        AppDatabase.getInstance(requireContext())
                .checkInDao()
                .getAll()
                .observe(getViewLifecycleOwner(), checkIns -> {
                    if (checkIns != null && checkIns.size() >= 2) {
                        moodChart.setData(checkIns);
                        textMoodStats.setText(buildMoodStats(checkIns));
                        cardMoodTrend.setVisibility(View.VISIBLE);
                    } else {
                        cardMoodTrend.setVisibility(View.GONE);
                    }
                });

        // Daily prompt card — load AI prompt, fall back to static on failure.
        TextView promptView = view.findViewById(R.id.text_daily_prompt);
        View respondButton = view.findViewById(R.id.button_respond_to_prompt);

        // Show a placeholder while the AI prompt loads.
        promptView.setText(R.string.journal_prompt_loading);
        respondButton.setEnabled(false);

        loadAiPrompt(promptView, respondButton);

        // FAB opens a free-write entry with no attached prompt.
        view.findViewById(R.id.fab_new_entry)
                .setOnClickListener(v -> showNewEntryDialog(null));
    }

    /**
     * Requests an AI-generated journal prompt from Claude. On success the prompt card is updated
     * and the respond button enabled. On failure falls back to the static prompts array.
     */
    private void loadAiPrompt(TextView promptView, View respondButton) {
        String apiKey = BuildConfig.CLAUDE_API_KEY;
        int dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR);

        // Fallback prompt from the static array — used if no API key or request fails.
        String[] staticPrompts = getResources().getStringArray(R.array.journal_prompts);
        String fallback = staticPrompts[dayOfYear % staticPrompts.length];

        if (apiKey == null || apiKey.isEmpty()) {
            applyPrompt(promptView, respondButton, fallback);
            return;
        }

        ClaudeApiClient claude = new ClaudeApiClient(apiKey);
        Executors.newSingleThreadExecutor().execute(() -> {
            String prompt;
            try {
                prompt = claude.generateJournalPrompt(dayOfYear);
            } catch (Exception e) {
                Log.w("JournalFragment", "AI prompt failed, using fallback", e);
                prompt = fallback;
            }
            String finalPrompt = prompt;
            if (isAdded()) {
                requireActivity().runOnUiThread(() ->
                        applyPrompt(promptView, respondButton, finalPrompt));
            }
        });
    }

    private void applyPrompt(TextView promptView, View respondButton, String prompt) {
        promptView.setText(prompt);
        respondButton.setEnabled(true);
        respondButton.setOnClickListener(v -> showNewEntryDialog(prompt));
    }

    /**
     * Opens the new-entry dialog. When {@code prompt} is non-null, a reminder card showing the
     * prompt appears at the top so the user can write in response to it.
     */
    @Override
    public void onResume() {
        super.onResume();
        TimeGradient.apply(getView());
    }

    private void showNewEntryDialog(@Nullable String prompt) {
        View dialogView = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_new_journal_entry, null);

        View promptCard = dialogView.findViewById(R.id.card_prompt_display);
        TextView promptText = dialogView.findViewById(R.id.text_prompt_display);
        EditText contentInput = dialogView.findViewById(R.id.input_journal_content);
        EditText moodTagInput = dialogView.findViewById(R.id.input_mood_tag);

        if (prompt != null) {
            promptCard.setVisibility(View.VISIBLE);
            promptText.setText(prompt);
        } else {
            promptCard.setVisibility(View.GONE);
        }

        AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.journal_new_entry_title)
                .setView(dialogView)
                .setPositiveButton(R.string.action_save, (d, which) -> {
                    String content = contentInput.getText() != null
                            ? contentInput.getText().toString().trim() : "";
                    String moodTag = moodTagInput.getText() != null
                            ? moodTagInput.getText().toString().trim() : "";
                    if (!content.isEmpty()) {
                        saveEntry(content, moodTag, prompt);
                    }
                })
                .setNegativeButton(R.string.action_cancel, null)
                .create();

        // Auto-focus the text field and show the keyboard when the dialog opens.
        dialog.setOnShowListener(d -> {
            contentInput.requestFocus();
            InputMethodManager imm = (InputMethodManager)
                    requireContext().getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.showSoftInput(contentInput, InputMethodManager.SHOW_IMPLICIT);
            }
        });

        dialog.show();
    }

    /** Persists the entry to Room on a background thread, then shows sentiment-based feedback. */
    private void saveEntry(String content, String moodTag, @Nullable String prompt) {
        JournalEntry entry = new JournalEntry();
        entry.setContent(content);
        entry.setMoodTag(moodTag.isEmpty() ? getString(R.string.journal_default_mood_tag) : moodTag);
        entry.setTimestamp(System.currentTimeMillis());
        entry.setPrompt(prompt);

        AppDatabase db = AppDatabase.getInstance(requireContext());
        Executors.newSingleThreadExecutor().execute(() -> {
            db.journalEntryDao().insert(entry);
            if (isAdded()) {
                requireActivity().runOnUiThread(() -> showSaveFeedback(content));
            }
        });
    }

    /**
     * Reacts to the emotional tone detected in the entry text.
     *
     * <ul>
     *   <li>CONCERNING → supportive dialog with crisis resources
     *   <li>POSITIVE   → balloon celebration overlay with encouragement
     *   <li>NEUTRAL    → brief "Entry saved" Snackbar
     * </ul>
     */
    private void showSaveFeedback(String content) {
        View view = getView();
        if (view == null) return;

        switch (analyzeEntry(content)) {
            case CONCERNING:
                new MaterialAlertDialogBuilder(requireContext())
                        .setTitle(R.string.journal_sentiment_concern_title)
                        .setMessage(R.string.journal_sentiment_concern_message)
                        .setPositiveButton(android.R.string.ok, null)
                        .show();
                break;
            case POSITIVE:
                showCelebration(randomEncouragement());
                break;
            default:
                Snackbar.make(view, R.string.journal_saved, Snackbar.LENGTH_SHORT).show();
        }
    }

    // -------------------------------------------------------------------------
    // Balloon celebration overlay
    // -------------------------------------------------------------------------

    /**
     * Adds a full-screen overlay to the activity's content frame. Six pastel balloons float up
     * from below the screen while an encouragement message is displayed in the center.
     * The overlay auto-dismisses after 3.5 seconds or immediately on tap.
     */
    private void showCelebration(String message) {
        int screenH = requireContext().getResources().getDisplayMetrics().heightPixels;
        int screenW = requireContext().getResources().getDisplayMetrics().widthPixels;

        FrameLayout overlay = new FrameLayout(requireContext());
        overlay.setBackgroundColor(0xCC101025);

        Random rng = new Random();

        for (int i = 0; i < 6; i++) {
            // Each balloon is a vertical stack: circle on top, thin string below.
            LinearLayout balloon = new LinearLayout(requireContext());
            balloon.setOrientation(LinearLayout.VERTICAL);
            balloon.setGravity(Gravity.CENTER_HORIZONTAL);

            // Balloon body.
            View body = new View(requireContext());
            int sizePx = dpToPx(44 + rng.nextInt(20)); // 44–64 dp
            GradientDrawable circle = new GradientDrawable();
            circle.setShape(GradientDrawable.OVAL);
            circle.setColor(BALLOON_COLORS[i % BALLOON_COLORS.length]);
            body.setBackground(circle);
            balloon.addView(body, new LinearLayout.LayoutParams(sizePx, sizePx));

            // String.
            View string = new View(requireContext());
            string.setBackgroundColor(0xAABBBBBB);
            int stringH = dpToPx(44 + rng.nextInt(28)); // 44–72 dp
            balloon.addView(string, new LinearLayout.LayoutParams(dpToPx(2), stringH));

            // Start each balloon just below the screen at a random horizontal position.
            int xPos = (int) (rng.nextFloat() * Math.max(1, screenW - dpToPx(80)));
            balloon.setTranslationX(xPos);
            balloon.setTranslationY(screenH + sizePx + dpToPx(80));

            overlay.addView(balloon, new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.WRAP_CONTENT,
                    FrameLayout.LayoutParams.WRAP_CONTENT));

            // Animate upward at slightly different speeds and delays.
            balloon.animate()
                    .translationYBy(-(screenH + dpToPx(200)))
                    .setDuration(2000L + rng.nextInt(1000))
                    .setStartDelay(i * 200L)
                    .setInterpolator(new LinearInterpolator())
                    .start();
        }

        // Encouragement message — white bold text centered over the balloons.
        TextView msgView = new TextView(requireContext());
        msgView.setText(message);
        msgView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        msgView.setTextColor(Color.WHITE);
        msgView.setTypeface(null, Typeface.BOLD);
        msgView.setGravity(Gravity.CENTER);
        msgView.setShadowLayer(10f, 0f, 3f, 0xFF000000);
        int pad = dpToPx(32);
        msgView.setPadding(pad, pad, pad, pad);

        overlay.addView(msgView, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER));

        overlay.setOnClickListener(v -> dismissOverlay(overlay));
        overlay.postDelayed(() -> dismissOverlay(overlay), 3500L);

        FrameLayout contentFrame = requireActivity().findViewById(android.R.id.content);
        contentFrame.addView(overlay, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));
    }

    private void dismissOverlay(View overlay) {
        if (overlay.getParent() == null) return;
        overlay.animate()
                .alpha(0f)
                .setDuration(400)
                .withEndAction(() -> {
                    ViewGroup parent = (ViewGroup) overlay.getParent();
                    if (parent != null) parent.removeView(overlay);
                })
                .start();
    }

    /** Picks a random encouragement message from the resource array. */
    private String randomEncouragement() {
        String[] messages = getResources().getStringArray(R.array.encouragement_messages);
        return messages[new Random().nextInt(messages.length)];
    }

    // -------------------------------------------------------------------------
    // Sentiment analysis
    // -------------------------------------------------------------------------

    /**
     * Delegates to {@link SentimentAnalyzer}, loading the word lists from resources
     * so they remain easy to edit in arrays.xml.
     */
    private SentimentAnalyzer.Sentiment analyzeEntry(String content) {
        SentimentAnalyzer analyzer = new SentimentAnalyzer(
                getResources().getStringArray(R.array.concerning_words),
                getResources().getStringArray(R.array.positive_words));
        return analyzer.analyze(content);
    }

    // -------------------------------------------------------------------------
    // Swipe-to-delete
    // -------------------------------------------------------------------------

    /**
     * Attaches an {@link androidx.recyclerview.widget.ItemTouchHelper} that lets the user swipe
     * any entry card left or right to delete it. A red background with a "Delete" label slides
     * in behind the card as it moves. On release, the entry is removed from Room and a Snackbar
     * with an Undo action appears.
     */
    private void attachSwipeToDelete(RecyclerView recyclerView) {
        ItemTouchHelper.SimpleCallback callback =
                new ItemTouchHelper.SimpleCallback(0,
                        ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {

            private final android.graphics.Paint bgPaint = buildBgPaint();
            private final android.graphics.Paint labelPaint = buildLabelPaint();

            @Override
            public boolean onMove(@NonNull RecyclerView rv,
                                  @NonNull RecyclerView.ViewHolder vh,
                                  @NonNull RecyclerView.ViewHolder target) {
                return false; // drag-and-drop not supported
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getAdapterPosition();
                if (position == RecyclerView.NO_ID) return;
                JournalEntry entry = adapter.getEntryAt(position);
                deleteEntry(entry);
                View root = getView();
                if (root == null) return;
                Snackbar.make(root, R.string.journal_deleted, Snackbar.LENGTH_LONG)
                        .setAction(R.string.action_undo, v -> reinsertEntry(entry))
                        .show();
            }

            @Override
            public void onChildDraw(@NonNull android.graphics.Canvas c,
                                    @NonNull RecyclerView rv,
                                    @NonNull RecyclerView.ViewHolder vh,
                                    float dX, float dY, int actionState,
                                    boolean isCurrentlyActive) {
                View item = vh.itemView;
                // Draw red background in the revealed area.
                android.graphics.RectF bg;
                if (dX > 0) {
                    bg = new android.graphics.RectF(item.getLeft(), item.getTop(),
                            item.getLeft() + dX, item.getBottom());
                } else {
                    bg = new android.graphics.RectF(item.getRight() + dX, item.getTop(),
                            item.getRight(), item.getBottom());
                }
                c.drawRoundRect(bg, dpToPx(20), dpToPx(20), bgPaint);

                // Draw "Delete" label centred in the revealed strip.
                float labelX = dX > 0
                        ? item.getLeft() + bg.width() / 2f
                        : item.getRight() - bg.width() / 2f;
                float labelY = item.getTop() + item.getHeight() / 2f
                        - (labelPaint.descent() + labelPaint.ascent()) / 2f;
                c.drawText(getString(R.string.action_delete), labelX, labelY, labelPaint);

                super.onChildDraw(c, rv, vh, dX, dY, actionState, isCurrentlyActive);
            }

            private android.graphics.Paint buildBgPaint() {
                android.graphics.Paint p = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
                p.setColor(0xFFE53935); // Material Red 600
                return p;
            }

            private android.graphics.Paint buildLabelPaint() {
                android.graphics.Paint p = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
                p.setColor(android.graphics.Color.WHITE);
                p.setTextSize(dpToPx(14));
                p.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
                p.setTextAlign(android.graphics.Paint.Align.CENTER);
                return p;
            }
        };

        new ItemTouchHelper(callback).attachToRecyclerView(recyclerView);
    }

    private void deleteEntry(JournalEntry entry) {
        Executors.newSingleThreadExecutor().execute(() ->
                AppDatabase.getInstance(requireContext()).journalEntryDao().delete(entry));
    }

    private void reinsertEntry(JournalEntry entry) {
        Executors.newSingleThreadExecutor().execute(() ->
                AppDatabase.getInstance(requireContext()).journalEntryDao().insert(entry));
    }

    /**
     * Builds a short stats string for the mood trend card header.
     *
     * <p>Uses the same 7-entry window as the chart so the numbers match what's drawn.
     * Example output: "7.2 avg  ↑" or "5.0 avg  →"
     */
    private String buildMoodStats(List<CheckIn> all) {
        int start = Math.max(0, all.size() - 7);
        List<CheckIn> window = all.subList(start, all.size());

        double sum = 0;
        for (CheckIn c : window) sum += c.getMoodScore();
        double avg = sum / window.size();

        // Trend: compare the last entry to the first in the window.
        String trend = "";
        if (window.size() >= 2) {
            float first = window.get(0).getMoodScore();
            float last  = window.get(window.size() - 1).getMoodScore();
            float diff  = last - first;
            if (diff > 1f)      trend = "  ↑";
            else if (diff < -1f) trend = "  ↓";
            else                 trend = "  →";
        }

        return String.format(Locale.getDefault(), "%.1f avg%s", avg, trend);
    }

    private void applyGradient(View container, int colorStart, int colorEnd) {
        GradientDrawable gradient = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{colorStart, colorEnd}
        );
        float radius = requireContext().getResources().getDisplayMetrics().density * 24;
        gradient.setCornerRadius(radius);
        container.setBackground(gradient);
    }

    private int dpToPx(int dp) {
        return Math.round(dp * requireContext().getResources().getDisplayMetrics().density);
    }
}
