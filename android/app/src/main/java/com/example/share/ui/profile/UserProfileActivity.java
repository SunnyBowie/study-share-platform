package com.example.share.ui.profile;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.share.R;
import com.example.share.adapter.PostAdapter;
import com.example.share.api.ApiService;
import com.example.share.api.model.Post;
import com.example.share.api.model.User;
import com.example.share.ui.home.PostDetailActivity;

import java.util.List;

public class UserProfileActivity extends AppCompatActivity {

    private long userId;
    private TextView tvNickname;
    private TextView tvBio;
    private TextView tvCounts;
    private PostAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_profile);
        userId = getIntent().getLongExtra("userId", 0);

        tvNickname = findViewById(R.id.tvNickname);
        tvBio = findViewById(R.id.tvBio);
        tvCounts = findViewById(R.id.tvCounts);
        RecyclerView recyclerView = findViewById(R.id.recycler_posts);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new PostAdapter(post -> startActivity(
                new Intent(this, PostDetailActivity.class).putExtra("postId", post.id)),
                userId -> startActivity(new Intent(this, UserProfileActivity.class)
                        .putExtra("userId", userId)));
        recyclerView.setAdapter(adapter);
        load();
    }

    private void load() {
        new Thread(() -> {
            try {
                User u = ApiService.getUser(this, userId);
                List<Post> posts = ApiService.getUserPosts(this, userId);
                runOnUiThread(() -> {
                    tvNickname.setText(u.nickname);
                    tvBio.setText(u.bio);
                    tvCounts.setText("资料 " + u.materialCount + " · 帖子 " + u.postCount);
                    adapter.submit(posts);
                });
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this, "加载失败：" + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        }).start();
    }
}
