package edu.illinois.cs.cs124.ay2026.project;

import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import edu.illinois.cs.cs124.ay2026.project.data.AppDatabase;
import edu.illinois.cs.cs124.ay2026.project.data.CheckIn;
import edu.illinois.cs.cs124.ay2026.project.data.JournalEntry;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executors;

/**
 * Center page of the WellnessContainerFragment — the "Today" dashboard.
 *
 * <p>Shows a mood trend chart, three quick-glance stats (streak, avg mood, journal count this
 * week), and previews of the user's most recent check-ins and journal entries.
 */
public class WellnessHubFragment extends Fragment {

    private static final SimpleDateFormat DATE_FMT =
            new SimpleDateFormat("MMM d", Locale.getDefault());

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
            @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_wellness_hub, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        bindGreeting(view);
        loadData(view);
    }

    private void bindGreeting(View view) {
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        String greeting;
        if (hour < 12) greeting = "Good morning";
        else if (hour < 17) greeting = "Good afternoon";
        else greeting = "Good evening";
        ((TextView) view.findViewById(R.id.text_hub_greeting)).setText(greeting);
    }

    private void loadData(View view) {
        AppDatabase db = AppDatabase.getInstance(requireContext());
        Executors.newSingleThreadExecutor().execute(() -> {
            List<CheckIn> recent = db.checkInDao().getRecent(30);
            List<JournalEntry> journals = db.journalEntryDao().getRecent(30);

            // MoodChartView expects oldest → newest
            List<CheckIn> oldestFirst = new ArrayList<>(recent);
            Collections.reverse(oldestFirst);

            int streak = computeStreak(recent);
            float avgMood = computeAvgMood(recent);
            int journalCountWeek = countThisWeek(journals);
            List<JournalEntry> journalPreview = journals.size() > 3 ? journals.subList(0, 3) : journals;

            if (!isAdded() || getView() == null) return;
            requireActivity().runOnUiThread(() -> {
                bindChart(view, oldestFirst);
                bindStats(view, streak, avgMood, journalCountWeek);
                bindRecentCheckIns(view, recent);
                bindRecentJournals(view, journalPreview);
            });
        });
    }

    private void bindChart(View view, List<CheckIn> oldestFirst) {
        ((MoodChartView) view.findViewById(R.id.hub_mood_chart)).setData(oldestFirst);
    }

    private void bindStats(View view, int streak, float avgMood, int journalCount) {
        ((TextView) view.findViewById(R.id.text_streak)).setText(String.valueOf(streak));
        String avgText = avgMood > 0
                ? String.format(Locale.getDefault(), "%.1f", avgMood)
                : "—";
        ((TextView) view.findViewById(R.id.text_avg_mood)).setText(avgText);
        ((TextView) view.findViewById(R.id.text_journal_count)).setText(String.valueOf(journalCount));
    }

    private void bindRecentCheckIns(View view, List<CheckIn> checkIns) {
        if (checkIns.isEmpty()) return;
        view.findViewById(R.id.card_recent_checkins).setVisibility(View.VISIBLE);
        LinearLayout container = view.findViewById(R.id.container_recent_checkins);
        int limit = Math.min(3, checkIns.size());
        for (int i = 0; i < limit; i++) {
            if (i > 0) container.addView(divider());
            container.addView(buildCheckInRow(checkIns.get(i)));
        }
    }

    private View buildCheckInRow(CheckIn ci) {
        LinearLayout row = new LinearLayout(requireContext());
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        TextView emoji = new TextView(requireContext());
        emoji.setText(moodEmoji(ci.getMoodScore()));
        emoji.setTextSize(20);
        row.addView(emoji, new LinearLayout.LayoutParams(dp(40), dp(40)));

        LinearLayout col = new LinearLayout(requireContext());
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(dp(8), 0, 0, 0);

        String note = ci.getNote();
        if (note != null && !note.isEmpty()) {
            TextView noteView = new TextView(requireContext());
            noteView.setText(note.length() > 80 ? note.substring(0, 80) + "..." : note);
            noteView.setTextSize(13);
            noteView.setTextColor(0xFF374151);
            noteView.setMaxLines(2);
            col.addView(noteView);
        }

        TextView dateView = new TextView(requireContext());
        dateView.setText(DATE_FMT.format(new Date(ci.getTimestamp())));
        dateView.setTextSize(11);
        dateView.setTextColor(0xFF9CA3AF);
        col.addView(dateView);

        LinearLayout.LayoutParams colLp = new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        row.addView(col, colLp);
        return row;
    }

    private void bindRecentJournals(View view, List<JournalEntry> entries) {
        if (entries.isEmpty()) return;
        view.findViewById(R.id.card_recent_journals).setVisibility(View.VISIBLE);
        LinearLayout container = view.findViewById(R.id.container_recent_journals);
        for (int i = 0; i < entries.size(); i++) {
            if (i > 0) container.addView(divider());
            container.addView(buildJournalRow(entries.get(i)));
        }
    }

    private View buildJournalRow(JournalEntry entry) {
        LinearLayout row = new LinearLayout(requireContext());
        row.setOrientation(LinearLayout.VERTICAL);

        // Tag + date header
        LinearLayout header = new LinearLayout(requireContext());
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        String tag = entry.getMoodTag();
        if (tag != null && !tag.isEmpty()) {
            TextView tagView = new TextView(requireContext());
            tagView.setText(tag);
            tagView.setTextSize(12);
            tagView.setTextColor(0xFF6C2BD9);
            LinearLayout.LayoutParams tagLp = new LinearLayout.LayoutParams(0,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            header.addView(tagView, tagLp);
        }

        TextView dateView = new TextView(requireContext());
        dateView.setText(DATE_FMT.format(new Date(entry.getTimestamp())));
        dateView.setTextSize(11);
        dateView.setTextColor(0xFF9CA3AF);
        header.addView(dateView);
        row.addView(header);

        // Content preview
        String content = entry.getContent();
        if (content != null && !content.isEmpty()) {
            TextView contentView = new TextView(requireContext());
            contentView.setText(content.length() > 100 ? content.substring(0, 100) + "..." : content);
            contentView.setTextSize(13);
            contentView.setTextColor(0xFF374151);
            contentView.setMaxLines(2);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.topMargin = dp(2);
            row.addView(contentView, lp);
        }
        return row;
    }

    private View divider() {
        View v = new View(requireContext());
        v.setBackgroundColor(0x18000000);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 1);
        lp.topMargin = dp(8);
        lp.bottomMargin = dp(8);
        v.setLayoutParams(lp);
        return v;
    }

    // ── Statistics helpers ────────────────────────────────────────────────────

    private int computeStreak(List<CheckIn> checkIns) {
        if (checkIns.isEmpty()) return 0;
        long oneDayMs = 24L * 60 * 60 * 1000;
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long todayStart = cal.getTimeInMillis();

        int streak = 0;
        for (int daysBack = 0; daysBack <= 30; daysBack++) {
            long dayStart = todayStart - daysBack * oneDayMs;
            long dayEnd = dayStart + oneDayMs;
            boolean found = false;
            for (CheckIn ci : checkIns) {
                if (ci.getTimestamp() >= dayStart && ci.getTimestamp() < dayEnd) {
                    found = true;
                    break;
                }
            }
            if (found) {
                streak++;
            } else if (daysBack == 0) {
                // No check-in today yet — don't break streak, keep walking back
            } else {
                break;
            }
        }
        return streak;
    }

    private float computeAvgMood(List<CheckIn> checkIns) {
        long cutoff = System.currentTimeMillis() - 7L * 24 * 60 * 60 * 1000;
        float sum = 0;
        int count = 0;
        for (CheckIn ci : checkIns) {
            if (ci.getTimestamp() >= cutoff) {
                sum += ci.getMoodScore();
                count++;
            }
        }
        return count > 0 ? sum / count : 0;
    }

    private int countThisWeek(List<JournalEntry> entries) {
        long cutoff = System.currentTimeMillis() - 7L * 24 * 60 * 60 * 1000;
        int count = 0;
        for (JournalEntry e : entries) {
            if (e.getTimestamp() >= cutoff) count++;
        }
        return count;
    }

    private String moodEmoji(int score) {
        if (score <= 2) return "😔";
        if (score <= 4) return "😞";
        if (score <= 6) return "😐";
        if (score <= 8) return "🙂";
        return "😄";
    }

    private int dp(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }
}
