package com.example.share.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.share.R;
import com.example.share.api.model.Reply;
import com.example.share.util.TimeUtil;

import java.util.ArrayList;
import java.util.List;

public class ReplyAdapter extends RecyclerView.Adapter<ReplyAdapter.VH> {

    private final List<Reply> items = new ArrayList<>();

    public void submit(List<Reply> replies) {
        items.clear();
        if (replies != null) {
            items.addAll(replies);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_reply, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Reply r = items.get(position);
        h.author.setText(r.authorName + " · " + TimeUtil.format(r.createdAt));
        h.content.setText(r.content);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final TextView author;
        final TextView content;

        VH(@NonNull View itemView) {
            super(itemView);
            author = itemView.findViewById(R.id.tvReplyAuthor);
            content = itemView.findViewById(R.id.tvReplyContent);
        }
    }
}
