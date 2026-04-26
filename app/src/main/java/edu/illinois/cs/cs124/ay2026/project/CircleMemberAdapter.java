package edu.illinois.cs.cs124.ay2026.project;

import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import edu.illinois.cs.cs124.ay2026.project.data.FirestoreMember;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/** Adapter that renders {@link FirestoreMember} rows in the Circle detail screen. */
public class CircleMemberAdapter extends RecyclerView.Adapter<CircleMemberAdapter.MemberViewHolder> {

    /** Members inactive beyond this threshold are flagged as overdue. */
    static final long INACTIVE_THRESHOLD_MS = TimeUnit.DAYS.toMillis(2);

    // Avatar colours cycled per member.
    private static final int[] AVATAR_COLORS = {
        0xFF6EE7B7, 0xFF93C5FD, 0xFFA78BFA, 0xFFFCD34D, 0xFFFCA5A5, 0xFF6EE7B7
    };

    /** Callback fired when the user taps "Log ✓" for a member. */
    public interface OnLogCheckInListener {
        void onLogCheckIn(FirestoreMember member);
    }

    /** Callback fired when the user taps the member row to open a conversation. */
    public interface OnMemberClickListener {
        void onMemberClick(FirestoreMember member);
    }

    private List<FirestoreMember> members = new ArrayList<>();
    private OnLogCheckInListener logListener;
    private OnMemberClickListener memberClickListener;

    public void setOnLogCheckInListener(OnLogCheckInListener listener) {
        this.logListener = listener;
    }

    public void setOnMemberClickListener(OnMemberClickListener listener) {
        this.memberClickListener = listener;
    }

    public void setMembers(List<FirestoreMember> newMembers) {
        members = new ArrayList<>(newMembers);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public MemberViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_circle_member, parent, false);
        return new MemberViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MemberViewHolder holder, int position) {
        FirestoreMember member = members.get(position);

        holder.nameText.setText(member.getDisplayName());
        holder.badgeText.setText(member.isOwner() ? "Owner" : "Member");

        // Initials from first letter of name.
        String displayName = member.getDisplayName() != null ? member.getDisplayName() : "?";
        String initials = displayName.isEmpty()
                ? "?" : String.valueOf(displayName.charAt(0)).toUpperCase();
        holder.initialsText.setText(initials);

        // Circular avatar background.
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(AVATAR_COLORS[position % AVATAR_COLORS.length]);
        holder.avatarContainer.setBackground(circle);

        // Last check-in label — show days ago and flag overdue members.
        long lastCheckIn = member.getLastCheckInAt();
        if (lastCheckIn == 0) {
            holder.lastCheckInText.setText("Not checked in yet");
            holder.lastCheckInText.setTextColor(0xFF9E9E9E);
        } else {
            long msAgo = System.currentTimeMillis() - lastCheckIn;
            long daysAgo = TimeUnit.MILLISECONDS.toDays(msAgo);
            if (daysAgo == 0) {
                holder.lastCheckInText.setText("Checked in today");
                holder.lastCheckInText.setTextColor(0xFF4CAF50); // green
            } else if (daysAgo == 1) {
                holder.lastCheckInText.setText("Checked in yesterday");
                holder.lastCheckInText.setTextColor(0xFF9E9E9E); // grey
            } else {
                holder.lastCheckInText.setText("Last seen " + daysAgo + " days ago");
                holder.lastCheckInText.setTextColor(0xFFFF9800); // amber — overdue
            }
        }

        // Shared mood + note (visible whenever the member shared their mood score).
        int moodScore = member.getLastMoodScore();
        String sharedNote = member.getSharedNote();
        if (moodScore > 0) {
            String moodLabel = moodLabel(moodScore);
            if (sharedNote != null && !sharedNote.isEmpty()) {
                String preview = sharedNote.length() > 60
                        ? sharedNote.substring(0, 60) + "..." : sharedNote;
                holder.sharedMoodText.setText(
                        moodEmoji(moodScore) + " " + moodLabel + ": " + preview);
            } else {
                holder.sharedMoodText.setText(moodEmoji(moodScore) + " Feeling " + moodLabel);
            }
            holder.sharedMoodText.setVisibility(View.VISIBLE);
        } else {
            holder.sharedMoodText.setVisibility(View.GONE);
        }

        // "Log ✓" button records a fresh check-in for this member.
        holder.logCheckInBtn.setOnClickListener(v -> {
            if (logListener != null) {
                logListener.onLogCheckIn(member);
            }
        });

        // Tapping the row opens a private conversation with this member.
        holder.itemView.setOnClickListener(v -> {
            if (memberClickListener != null) {
                memberClickListener.onMemberClick(member);
            }
        });
    }

    @Override
    public int getItemCount() {
        return members.size();
    }

    private static String moodEmoji(int score) {
        if (score <= 2) return "😔";
        if (score <= 4) return "😞";
        if (score <= 6) return "😐";
        if (score <= 8) return "🙂";
        return "😊";
    }

    private static String moodLabel(int score) {
        if (score <= 2) return "Rough";
        if (score <= 4) return "Low";
        if (score <= 6) return "Okay";
        if (score <= 8) return "Good";
        return "Great";
    }

    static class MemberViewHolder extends RecyclerView.ViewHolder {
        final FrameLayout avatarContainer;
        final TextView initialsText;
        final TextView nameText;
        final TextView badgeText;
        final TextView lastCheckInText;
        final TextView sharedMoodText;
        final MaterialButton logCheckInBtn;

        MemberViewHolder(@NonNull View itemView) {
            super(itemView);
            avatarContainer  = itemView.findViewById(R.id.avatar_container);
            initialsText     = itemView.findViewById(R.id.text_avatar_initials);
            nameText         = itemView.findViewById(R.id.text_member_name);
            badgeText        = itemView.findViewById(R.id.text_member_badge);
            lastCheckInText  = itemView.findViewById(R.id.text_last_checkin);
            sharedMoodText   = itemView.findViewById(R.id.text_shared_mood);
            logCheckInBtn    = itemView.findViewById(R.id.btn_log_checkin);
        }
    }
}
