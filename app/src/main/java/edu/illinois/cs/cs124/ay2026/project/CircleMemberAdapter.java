package edu.illinois.cs.cs124.ay2026.project;

import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import edu.illinois.cs.cs124.ay2026.project.data.CircleMember;
import java.util.ArrayList;
import java.util.List;

/** Adapter that renders {@link CircleMember} rows in the Circle detail screen. */
public class CircleMemberAdapter extends RecyclerView.Adapter<CircleMemberAdapter.MemberViewHolder> {

    // Avatar colours cycled per member.
    private static final int[] AVATAR_COLORS = {
        0xFF6EE7B7, 0xFF93C5FD, 0xFFA78BFA, 0xFFFCD34D, 0xFFFCA5A5, 0xFF6EE7B7
    };

    private List<CircleMember> members = new ArrayList<>();

    public void setMembers(List<CircleMember> newMembers) {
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
        CircleMember member = members.get(position);

        holder.nameText.setText(member.getName());
        holder.badgeText.setText(member.isOwner() ? "Owner" : "Member");

        // Initials from first letter of name.
        String initials = member.getName().isEmpty()
                ? "?" : String.valueOf(member.getName().charAt(0)).toUpperCase();
        holder.initialsText.setText(initials);

        // Circular avatar background.
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(AVATAR_COLORS[position % AVATAR_COLORS.length]);
        holder.avatarContainer.setBackground(circle);
    }

    @Override
    public int getItemCount() {
        return members.size();
    }

    static class MemberViewHolder extends RecyclerView.ViewHolder {
        final FrameLayout avatarContainer;
        final TextView initialsText;
        final TextView nameText;
        final TextView badgeText;

        MemberViewHolder(@NonNull View itemView) {
            super(itemView);
            avatarContainer = itemView.findViewById(R.id.avatar_container);
            initialsText    = itemView.findViewById(R.id.text_avatar_initials);
            nameText        = itemView.findViewById(R.id.text_member_name);
            badgeText       = itemView.findViewById(R.id.text_member_badge);
        }
    }
}
