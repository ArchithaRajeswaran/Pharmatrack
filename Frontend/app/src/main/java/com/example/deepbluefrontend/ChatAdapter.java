package com.example.deepbluefrontend;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class ChatAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_USER = 1;
    private static final int TYPE_BOT = 2;

    private final List<ChatMessage> messages;

    public ChatAdapter(List<ChatMessage> messages) {
        this.messages = messages;
    }

    @Override
    public int getItemViewType(int position) {
        return messages.get(position).getSender() == ChatMessage.Sender.USER ? TYPE_USER : TYPE_BOT;
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        if (viewType == TYPE_USER) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_message_user, parent, false);
            return new UserHolder(view);
        } else {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_message_bot, parent, false);
            return new BotHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
        ChatMessage msg = messages.get(position);
        if (holder instanceof UserHolder) {
            ((UserHolder) holder).txt.setText(msg.getText());
        } else {
            ((BotHolder) holder).txt.setText(msg.getText());
        }
    }

    @Override
    public int getItemCount() { return messages.size(); }

    static class UserHolder extends RecyclerView.ViewHolder {
        TextView txt;
        UserHolder(View v) { super(v); txt = v.findViewById(R.id.userMessageText); }
    }

    static class BotHolder extends RecyclerView.ViewHolder {
        TextView txt;
        BotHolder(View v) { super(v); txt = v.findViewById(R.id.botMessageText); }
    }
}
