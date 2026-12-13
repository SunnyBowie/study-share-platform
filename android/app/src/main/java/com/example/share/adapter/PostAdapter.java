package com.example.share.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.share.R;
import com.example.share.api.model.Post;
import com.example.share.util.TimeUtil;

import java.util.ArrayList;
import java.util.List;

public class PostAdapter extends RecyclerView.Adapter<PostAdapter.VH> {

    public interface OnPostClick {
        void onClick(Post post);
    }

    public interface OnAuthorClick {
        void onClick(long userId);
    }

    private final List<Post> items = new ArrayList<>();
    private final OnPostClick listener;
    private final OnAuthorClick authorListener;

    public PostAdapter(OnPostClick listener, OnAuthorClick authorListener) {
        this.listener = listener;
        this.authorListener = authorListener;
    }

    public void submit(List<Post> posts) {
        items.clear();
        if (posts != null) {
            items.addAll(posts);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_post, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Post p = items.get(position);
        h.title.setText(p.title);
        h.content.setText(p.content);
        h.author.setText(p.authorName);
        h.author.setOnClickListener(v -> authorListener.onClick(p.authorId));
        h.meta.setText(p.replyCount + " 回复 · " + TimeUtil.format(p.createdAt));
        h.itemView.setOnClickListener(v -> listener.onClick(p));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final TextView title;
        final TextView content;
        final TextView author;
        final TextView meta;

        VH(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.tvTitle);
            content = itemView.findViewById(R.id.tvContent);
            author = itemView.findViewById(R.id.tvAuthor);
            meta = itemView.findViewById(R.id.tvMeta);
        }
    }
}
