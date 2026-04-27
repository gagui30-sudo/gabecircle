package edu.illinois.cs.cs124.ay2026.project;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.FrameLayout;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import edu.illinois.cs.cs124.ay2026.project.data.AppDatabase;
import edu.illinois.cs.cs124.ay2026.project.data.CheckIn;
import edu.illinois.cs.cs124.ay2026.project.data.CircleRepository;
import edu.illinois.cs.cs124.ay2026.project.data.JournalEntry;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.concurrent.Executors;

/**
 * Combined mood check-in and journal screen.
 *
 * <p>The user picks a mood via emoji chips, writes a journal-style reflection,
 * and optionally shares it with their Circle. Submitting saves both a CheckIn
 * record and a JournalEntry so the entry appears in the Journal tab too.
 */
public class CheckInFragment extends Fragment {

    /** Emoji chips in order from lowest to highest mood. */
    private static final int[] CHIP_IDS = {
        R.id.chip_mood_1,
        R.id.chip_mood_2,
        R.id.chip_mood_3,
        R.id.chip_mood_4,
        R.id.chip_mood_5,
    };

    /** Mood scores (1–10) mapped from each chip position. */
    private static final int[] CHIP_SCORES = {2, 4, 6, 8, 10};

    /** Mood labels used when saving a JournalEntry. */
    private static final String[] MOOD_TAGS = {
        "Struggling", "Low", "Okay", "Good", "Great"
    };

    private Handler timerHandler;
    private Runnable timerRunnable;

    private int selectedChipIndex = 2; // default: middle chip (😐, score 6)
    private String currentAiPrompt = "";
    private View[] chipViews;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_check_in, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Companion avatar — circular purple gradient.
        applyAvatarGradient(view.findViewById(R.id.companion_avatar));

        // Date shown next to the avatar row.
        ((TextView) view.findViewById(R.id.text_checkin_date))
                .setText(new SimpleDateFormat("MMM d", Locale.getDefault())
                        .format(new Date()));

        TextView aiPromptView = view.findViewById(R.id.text_ai_prompt);
        loadAiPrompt(aiPromptView);

        // Mood chip columns — each is a LinearLayout container with emoji + label.
        chipViews = new View[CHIP_IDS.length];
        for (int i = 0; i < CHIP_IDS.length; i++) {
            chipViews[i] = view.findViewById(CHIP_IDS[i]);
            final int index = i;
            chipViews[i].setOnClickListener(v -> selectChip(index));
        }
        selectChip(selectedChipIndex); // apply default highlight

        // Shuffle button — loads a topic-aware follow-up prompt.
        view.findViewById(R.id.button_shuffle_prompt)
                .setOnClickListener(v -> loadFreshPrompt(
                        view.findViewById(R.id.text_ai_prompt)));

        TextInputEditText noteInput = view.findViewById(R.id.input_note);
        Switch shareSwitch = view.findViewById(R.id.switch_share);
        MaterialButton submitButton = view.findViewById(R.id.button_submit_checkin);

        submitButton.setOnClickListener(v -> saveEntry(noteInput, shareSwitch, aiPromptView));

        setupHistory(view);
        checkIfAlreadyDoneToday(aiPromptView);
    }

    @Override
    public void onResume() {
        super.onResume();
        TimeGradient.apply(getView());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        stopCountdownTimer();
    }

    // ──────────────────────── Mood chips ────────────────────────

    /** Highlights the selected chip column and resets the others. */
    private void selectChip(int index) {
        selectedChipIndex = index;
        float density = requireContext().getResources().getDisplayMetrics().density;
        float radius = 14 * density;
        int selectedColor = requireContext().getColor(R.color.mood_chip_selected);

        for (int i = 0; i < chipViews.length; i++) {
            GradientDrawable bg = new GradientDrawable();
            bg.setShape(GradientDrawable.RECTANGLE);
            bg.setCornerRadius(radius);
            bg.setColor(i == selectedChipIndex ? selectedColor : 0x00000000);
            chipViews[i].setBackground(bg);
        }
    }

    // ──────────────────────── Companion avatar ──────────────────

    private void applyAvatarGradient(FrameLayout avatar) {
        float density = requireContext().getResources().getDisplayMetrics().density;
        GradientDrawable bg = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{0xFF10B981, 0xFF06B6D4});
        bg.setShape(GradientDrawable.OVAL);
        bg.setCornerRadius(23 * density);
        avatar.setBackground(bg);
    }

    // ──────────────────────── AI prompt ────────────────────────

    private void loadAiPrompt(TextView promptView) {
        String apiKey = BuildConfig.CLAUDE_API_KEY.trim();
        if (apiKey.isEmpty()) {
            fadeInPrompt(promptView, fallbackPrompt());
            return;
        }

        // Return the cached prompt if it was already generated today.
        SharedPreferences cache = requireContext()
                .getSharedPreferences("checkin_prompt_cache", Context.MODE_PRIVATE);
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        if (today.equals(cache.getString("date", ""))) {
            String cached = cache.getString("prompt", "");
            if (!cached.isEmpty()) {
                currentAiPrompt = cached;
                fadeInPrompt(promptView, cached);
                return;
            }
        }

        AppDatabase db = AppDatabase.getInstance(requireContext());
        ClaudeApiClient claude = new ClaudeApiClient(apiKey);

        Executors.newSingleThreadExecutor().execute(() -> {
            List<CheckIn> recent = db.checkInDao().getRecent(5);
            try {
                String prompt = claude.generateCheckInPrompt(recent);
                currentAiPrompt = prompt;
                cache.edit().putString("date", today).putString("prompt", prompt).apply();
                if (isAdded()) {
                    requireActivity().runOnUiThread(() -> fadeInPrompt(promptView, prompt));
                }
            } catch (Exception e) {
                Log.e("ClaudeApi", "Failed to load AI prompt", e);
                if (isAdded()) {
                    requireActivity().runOnUiThread(() -> fadeInPrompt(promptView, fallbackPrompt()));
                }
            }
        });
    }

    private void fadeInPrompt(TextView promptView, String text) {
        promptView.animate().alpha(0f).setDuration(150).withEndAction(() -> {
            promptView.setText(text);
            promptView.animate().alpha(1f).setDuration(350).start();
        }).start();
    }

    /**
     * Bypasses the daily cache and asks Claude for a topic-specific follow-up
     * based on what the user has written in past check-ins.
     */
    private void loadFreshPrompt(TextView promptView) {
        String apiKey = BuildConfig.CLAUDE_API_KEY.trim();
        if (apiKey.isEmpty()) {
            fadeInPrompt(promptView, fallbackPrompt());
            return;
        }

        fadeInPrompt(promptView, getString(R.string.companion_thinking));

        AppDatabase db = AppDatabase.getInstance(requireContext());
        ClaudeApiClient claude = new ClaudeApiClient(apiKey);

        Executors.newSingleThreadExecutor().execute(() -> {
            List<CheckIn> recent = db.checkInDao().getRecent(7);
            try {
                String prompt = claude.generateTopicFollowUpPrompt(recent);
                currentAiPrompt = prompt;
                if (isAdded()) {
                    requireActivity().runOnUiThread(() -> fadeInPrompt(promptView, prompt));
                }
            } catch (Exception e) {
                Log.e("ClaudeApi", "Failed to load fresh prompt", e);
                if (isAdded()) {
                    requireActivity().runOnUiThread(() -> fadeInPrompt(promptView, fallbackPrompt()));
                }
            }
        });
    }

    private String fallbackPrompt() {
        String[] prompts = getResources().getStringArray(R.array.checkin_fallback_prompts);
        return prompts[new Random().nextInt(prompts.length)];
    }

    // ──────────────────────── Save ────────────────────────

    private void saveEntry(TextInputEditText noteInput, Switch shareSwitch,
            TextView aiPromptView) {
        CharSequence raw = noteInput.getText();
        String note = raw != null ? raw.toString().trim() : "";

        if (note.isEmpty()) {
            noteInput.setError(getString(R.string.check_in_note_required));
            return;
        }

        int moodScore = CHIP_SCORES[selectedChipIndex];
        String moodTag = MOOD_TAGS[selectedChipIndex];
        boolean isShared = shareSwitch.isChecked();
        long timestamp = System.currentTimeMillis();
        String prompt = currentAiPrompt.isEmpty()
                ? aiPromptView.getText().toString() : currentAiPrompt;

        AppDatabase db = AppDatabase.getInstance(requireContext());
        Executors.newSingleThreadExecutor().execute(() -> {
            CheckIn checkIn = new CheckIn();
            checkIn.setMoodScore(moodScore);
            checkIn.setNote(note);
            checkIn.setTimestamp(timestamp);
            checkIn.setShared(isShared);
            db.checkInDao().insert(checkIn);
            CircleRepository.getInstance().updateSharedCheckIn(moodScore, note, isShared, timestamp);

            JournalEntry entry = new JournalEntry();
            entry.setContent(note);
            entry.setMoodTag(moodTag);
            entry.setTimestamp(timestamp);
            entry.setPrompt(prompt);
            db.journalEntryDao().insert(entry);

            if (isAdded()) {
                requireActivity().runOnUiThread(() -> {
                    noteInput.setText("");
                    shareSwitch.setChecked(false);
                    selectChip(2);
                    showSaveFeedback(moodScore, note);
                    showCompletedState(moodScore, note);
                });
            }
        });
    }

    // ──────────────────────── Sentiment feedback ────────────────────────

    private void showSaveFeedback(int moodScore, String content) {
        View view = getView();
        if (view == null) return;

        SentimentAnalyzer analyzer = new SentimentAnalyzer(
                getResources().getStringArray(R.array.concerning_words),
                getResources().getStringArray(R.array.positive_words));

        switch (analyzer.analyze(content)) {
            case CONCERNING:
                // Crisis flow — CrisisConsentBottomSheet handles the follow-up.
                showCrisisConsentDialog(content);
                break;
            case POSITIVE:
                showCelebration(randomEncouragement());
                loadAndShowFollowUp(moodScore, content);
                break;
            default:
                Snackbar.make(view, R.string.check_in_saved, Snackbar.LENGTH_SHORT).show();
                loadAndShowFollowUp(moodScore, content);
        }
    }

    /**
     * Fetches a follow-up question from Claude in the background and shows it in a dialog
     * once it arrives. Silently skips if the API key is not configured.
     */
    private void loadAndShowFollowUp(int moodScore, String note) {
        String apiKey = BuildConfig.CLAUDE_API_KEY;
        if (apiKey.isEmpty()) return;

        ClaudeApiClient claude = new ClaudeApiClient(apiKey);
        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                String question = claude.generateFollowUpQuestion(moodScore, note);
                if (isAdded()) {
                    requireActivity().runOnUiThread(() -> showFollowUpDialog(question));
                }
            } catch (IOException e) {
                Log.e("ClaudeApi", "Failed to generate follow-up question", e);
                // Follow-up is optional — fail silently.
            }
        });
    }

    private void showFollowUpDialog(String question) {
        if (!isAdded()) return;
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("One more thought 💭")
                .setMessage(question)
                .setPositiveButton("Reflect on this", null)
                .show();
    }

    /**
     * Shows the bubbly crisis bottom sheet when a concerning check-in is detected.
     * The sheet handles AI personalization, Circle consent, and crisis resources inline.
     */
    private void showCrisisConsentDialog(String content) {
        String apiKey = BuildConfig.CLAUDE_API_KEY;
        CrisisConsentBottomSheet.newInstance(content, apiKey)
                .show(getParentFragmentManager(), "crisis_consent");
    }

    private static final int[] BALLOON_COLORS = {
        0xFFEF9A9A, 0xFFA5D6A7, 0xFF90CAF9,
        0xFFFFE082, 0xFFCE93D8, 0xFFFFAB91,
    };

    private void showCelebration(String message) {
        int screenH = requireContext().getResources().getDisplayMetrics().heightPixels;
        int screenW = requireContext().getResources().getDisplayMetrics().widthPixels;
        float density = requireContext().getResources().getDisplayMetrics().density;
        Random rng = new Random();

        FrameLayout overlay = new FrameLayout(requireContext());
        overlay.setBackgroundColor(0xCC101025);

        for (int i = 0; i < 6; i++) {
            LinearLayout balloon = new LinearLayout(requireContext());
            balloon.setOrientation(LinearLayout.VERTICAL);
            balloon.setGravity(Gravity.CENTER_HORIZONTAL);

            View body = new View(requireContext());
            int sizePx = (int) ((44 + rng.nextInt(20)) * density);
            GradientDrawable circle = new GradientDrawable();
            circle.setShape(GradientDrawable.OVAL);
            circle.setColor(BALLOON_COLORS[i % BALLOON_COLORS.length]);
            body.setBackground(circle);
            balloon.addView(body, new LinearLayout.LayoutParams(sizePx, sizePx));

            View string = new View(requireContext());
            string.setBackgroundColor(0xAABBBBBB);
            int stringH = (int) ((44 + rng.nextInt(28)) * density);
            balloon.addView(string, new LinearLayout.LayoutParams((int) (2 * density), stringH));

            int xPos = (int) (rng.nextFloat() * Math.max(1, screenW - (int) (80 * density)));
            balloon.setTranslationX(xPos);
            balloon.setTranslationY(screenH + sizePx + (int) (80 * density));
            overlay.addView(balloon, new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.WRAP_CONTENT,
                    FrameLayout.LayoutParams.WRAP_CONTENT));

            balloon.animate()
                    .translationYBy(-(screenH + (int) (200 * density)))
                    .setDuration(2000L + rng.nextInt(1000))
                    .setStartDelay(i * 200L)
                    .setInterpolator(new android.view.animation.LinearInterpolator())
                    .start();
        }

        TextView msgView = new TextView(requireContext());
        msgView.setText(message);
        msgView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        msgView.setTextColor(Color.WHITE);
        msgView.setTypeface(null, Typeface.BOLD);
        msgView.setGravity(Gravity.CENTER);
        msgView.setShadowLayer(10f, 0f, 3f, 0xFF000000);
        int pad = (int) (32 * density);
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
        overlay.animate().alpha(0f).setDuration(400).withEndAction(() -> {
            ViewGroup parent = (ViewGroup) overlay.getParent();
            if (parent != null) parent.removeView(overlay);
        }).start();
    }

    private String randomEncouragement() {
        String[] messages = getResources().getStringArray(R.array.encouragement_messages);
        return messages[new Random().nextInt(messages.length)];
    }

    // ──────────────────────── Daily check-in gate ────────────────────────

    private void checkIfAlreadyDoneToday(TextView aiPromptView) {
        AppDatabase db = AppDatabase.getInstance(requireContext());
        Executors.newSingleThreadExecutor().execute(() -> {
            Calendar cal = Calendar.getInstance();
            cal.set(Calendar.HOUR_OF_DAY, 0);
            cal.set(Calendar.MINUTE, 0);
            cal.set(Calendar.SECOND, 0);
            cal.set(Calendar.MILLISECOND, 0);
            long dayStart = cal.getTimeInMillis();
            long dayEnd = dayStart + 24L * 60 * 60 * 1000;
            CheckIn existing = db.checkInDao().getCheckInForToday(dayStart, dayEnd);
            if (existing != null && isAdded()) {
                String note = existing.getNote() != null ? existing.getNote() : "";
                requireActivity().runOnUiThread(() ->
                        showCompletedState(existing.getMoodScore(), note));
            }
        });
    }

    private void showCompletedState(int moodScore, String note) {
        View view = getView();
        if (view == null) return;
        ((TextView) view.findViewById(R.id.text_ai_prompt))
                .setText("You've checked in today. Well done for showing up for yourself.");
        view.findViewById(R.id.button_shuffle_prompt).setVisibility(View.GONE);
        view.findViewById(R.id.card_response).setVisibility(View.GONE);
        view.findViewById(R.id.button_submit_checkin).setVisibility(View.GONE);
        View cardCompleted = view.findViewById(R.id.card_completed);
        cardCompleted.setVisibility(View.VISIBLE);
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(0xFF10B981);
        cardCompleted.findViewById(R.id.text_checkmark).setBackground(circle);
        ((TextView) cardCompleted.findViewById(R.id.text_completed_mood))
                .setText(moodEmojiFromScore(moodScore));
        TextView noteView = cardCompleted.findViewById(R.id.text_completed_note);
        if (note != null && !note.isEmpty()) {
            String preview = note.length() > 120 ? note.substring(0, 120) + "..." : note;
            noteView.setText(preview);
            noteView.setVisibility(View.VISIBLE);
        } else {
            noteView.setVisibility(View.GONE);
        }
        startCountdownTimer(cardCompleted.findViewById(R.id.text_next_checkin_timer));
    }

    private void startCountdownTimer(TextView timerView) {
        stopCountdownTimer();
        timerHandler = new Handler(Looper.getMainLooper());
        timerRunnable = new Runnable() {
            @Override
            public void run() {
                if (!isAdded() || timerView == null) return;
                Calendar tomorrow = Calendar.getInstance();
                tomorrow.add(Calendar.DAY_OF_YEAR, 1);
                tomorrow.set(Calendar.HOUR_OF_DAY, 0);
                tomorrow.set(Calendar.MINUTE, 0);
                tomorrow.set(Calendar.SECOND, 0);
                tomorrow.set(Calendar.MILLISECOND, 0);
                long millis = tomorrow.getTimeInMillis() - System.currentTimeMillis();
                long hours = millis / (60 * 60 * 1000);
                long minutes = (millis % (60 * 60 * 1000)) / (60 * 1000);
                long seconds = (millis % (60 * 1000)) / 1000;
                timerView.setText(String.format(Locale.getDefault(),
                        "Next check-in in %02d:%02d:%02d", hours, minutes, seconds));
                timerHandler.postDelayed(this, 1000);
            }
        };
        timerHandler.post(timerRunnable);
    }

    private void stopCountdownTimer() {
        if (timerHandler != null && timerRunnable != null) {
            timerHandler.removeCallbacks(timerRunnable);
        }
    }

    private String moodEmojiFromScore(int score) {
        if (score <= 2) return "😔";
        if (score <= 4) return "😕";
        if (score <= 6) return "😐";
        if (score <= 8) return "😊";
        return "😄";
    }

    // ──────────────────────── History ────────────────────────

    private void setupHistory(View view) {
        LinearLayout historySection = view.findViewById(R.id.section_history);
        RecyclerView recycler = view.findViewById(R.id.recycler_history);
        TextView toggleText = view.findViewById(R.id.text_history_toggle);
        View chartCard = view.findViewById(R.id.card_mood_chart);
        MoodChartView chartView = view.findViewById(R.id.mood_chart);

        JournalAdapter journalAdapter = new JournalAdapter();
        recycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        recycler.setAdapter(journalAdapter);
        attachSwipeToDeleteHistory(recycler, journalAdapter, view);

        // Chart data comes from check-ins (mood scores), entries from journal.
        AppDatabase db = AppDatabase.getInstance(requireContext());

        db.checkInDao().getAll().observe(getViewLifecycleOwner(), checkIns -> {
            if (checkIns != null && checkIns.size() >= 2) {
                chartView.setData(checkIns);
                chartCard.setVisibility(View.VISIBLE);
            } else {
                chartCard.setVisibility(View.GONE);
            }
        });

        db.journalEntryDao()
                .getAll()
                .observe(getViewLifecycleOwner(), entries -> {
                    if (entries != null && !entries.isEmpty()) {
                        journalAdapter.setEntries(entries);
                        historySection.setVisibility(View.VISIBLE);
                    } else {
                        historySection.setVisibility(View.GONE);
                    }
                });

        toggleText.setOnClickListener(v -> {
            if (recycler.getVisibility() == View.VISIBLE) {
                recycler.setVisibility(View.GONE);
                toggleText.setText("Show");
            } else {
                recycler.setVisibility(View.VISIBLE);
                toggleText.setText("Hide");
            }
        });
    }

    private void attachSwipeToDeleteHistory(RecyclerView recycler,
            JournalAdapter journalAdapter, View root) {
        float density = requireContext().getResources().getDisplayMetrics().density;

        ItemTouchHelper.SimpleCallback cb = new ItemTouchHelper.SimpleCallback(
                0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {

            private final android.graphics.Paint bgPaint = buildBgPaint();
            private final android.graphics.Paint lblPaint = buildLblPaint(density);

            @Override
            public boolean onMove(@NonNull RecyclerView rv,
                                  @NonNull RecyclerView.ViewHolder vh,
                                  @NonNull RecyclerView.ViewHolder t) { return false; }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder vh, int dir) {
                int pos = vh.getAdapterPosition();
                if (pos == RecyclerView.NO_ID) return;
                JournalEntry entry = journalAdapter.getEntryAt(pos);
                Executors.newSingleThreadExecutor().execute(() ->
                        AppDatabase.getInstance(requireContext())
                                .journalEntryDao().delete(entry));
                Snackbar.make(root, R.string.journal_deleted, Snackbar.LENGTH_LONG)
                        .setAction(R.string.action_undo, v ->
                                Executors.newSingleThreadExecutor().execute(() ->
                                        AppDatabase.getInstance(requireContext())
                                                .journalEntryDao().insert(entry)))
                        .show();
            }

            @Override
            public void onChildDraw(@NonNull android.graphics.Canvas c,
                                    @NonNull RecyclerView rv,
                                    @NonNull RecyclerView.ViewHolder vh,
                                    float dX, float dY, int state, boolean active) {
                View item = vh.itemView;
                android.graphics.RectF bg = dX > 0
                        ? new android.graphics.RectF(item.getLeft(), item.getTop(),
                                item.getLeft() + dX, item.getBottom())
                        : new android.graphics.RectF(item.getRight() + dX, item.getTop(),
                                item.getRight(), item.getBottom());
                c.drawRoundRect(bg, 20 * density, 20 * density, bgPaint);
                float lx = dX > 0 ? item.getLeft() + bg.width() / 2f
                        : item.getRight() - bg.width() / 2f;
                float ly = item.getTop() + item.getHeight() / 2f
                        - (lblPaint.descent() + lblPaint.ascent()) / 2f;
                c.drawText(getString(R.string.action_delete), lx, ly, lblPaint);
                super.onChildDraw(c, rv, vh, dX, dY, state, active);
            }

            private android.graphics.Paint buildBgPaint() {
                android.graphics.Paint p =
                        new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
                p.setColor(0xFFE53935);
                return p;
            }

            private android.graphics.Paint buildLblPaint(float density) {
                android.graphics.Paint p =
                        new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
                p.setColor(android.graphics.Color.WHITE);
                p.setTextSize(14 * density);
                p.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
                p.setTextAlign(android.graphics.Paint.Align.CENTER);
                return p;
            }
        };
        new ItemTouchHelper(cb).attachToRecyclerView(recycler);
    }
}
