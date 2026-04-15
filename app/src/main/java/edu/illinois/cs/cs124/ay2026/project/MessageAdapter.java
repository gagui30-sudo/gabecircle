package edu.illinois.cs.cs124.ay2026.project;

import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import edu.illinois.cs.cs124.ay2026.project.data.Message;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/** Renders a conversation thread as alternating sent/received bubble rows. */
public class MessageAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int VIEW_SENT     = 0;
    private static final int VIEW_RECEIVED = 1;

    private static final int[] AVATAR_COLORS = {
        0xFF6EE7B7, 0xFF93C5FD, 0xFFA78BFA, 0xFFFCD34D, 0xFFFCA5A5
    };

    private final SimpleDateFormat timeFormat =
            new SimpleDateFormat("h:mm a", Locale.getDefault());

    private List<Message> messages = new ArrayList<>();

    public void setMessages(List<Message> newMessages) {
        messages = new ArrayList<>(newMessages);
        notifyDataSetChanged();
    }

    @Override
    public int getItemViewType(int position) {
        return messages.get(position).isSentByMe() ? VIEW_SENT : VIEW_RECEIVED;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        if (viewType == VIEW_SENT) {
            View view = inflater.inflate(R.layout.item_message_sent, parent, false);
            return new SentViewHolder(view);
        } else {
            View view = inflater.inflate(R.layout.item_message_received, parent, false);
            return new ReceivedViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        Message message = messages.get(position);
        String time = timeFormat.format(new Date(message.getTimestamp()));

        if (holder instanceof SentViewHolder) {
            SentViewHolder sent = (SentViewHolder) holder;
            sent.messageText.setText(message.getContent());
            sent.timestampText.setText(time);
        } else {
            ReceivedViewHolder recv = (ReceivedViewHolder) holder;
            recv.messageText.setText(message.getContent());
            recv.timestampText.setText(time);

            // Avatar initials + color.
            String name = message.getMemberName();
            String initials = name.isEmpty() ? "?" : String.valueOf(name.charAt(0)).toUpperCase();
            recv.initialsText.setText(initials);

            GradientDrawable circle = new GradientDrawable();
            circle.setShape(GradientDrawable.OVAL);
            circle.setColor(AVATAR_COLORS[Math.abs(name.hashCode()) % AVATAR_COLORS.length]);
            recv.avatarContainer.setBackground(circle);
        }
    }

    @Override
    public int getItemCount() {
        return messages.size();
    }

    static class SentViewHolder extends RecyclerView.ViewHolder {
        final TextView messageText;
        final TextView timestampText;

        SentViewHolder(@NonNull View itemView) {
            super(itemView);
            messageText   = itemView.findViewById(R.id.text_message);
            timestampText = itemView.findViewById(R.id.text_timestamp);
        }
    }

    static class ReceivedViewHolder extends RecyclerView.ViewHolder {
        final TextView messageText;
        final TextView timestampText;
        final FrameLayout avatarContainer;
        final TextView initialsText;

        ReceivedViewHolder(@NonNull View itemView) {
            super(itemView);
            messageText     = itemView.findViewById(R.id.text_message);
            timestampText   = itemView.findViewById(R.id.text_timestamp);
            avatarContainer = itemView.findViewById(R.id.avatar_container);
            initialsText    = itemView.findViewById(R.id.text_avatar_initials);
        }
    }
}
