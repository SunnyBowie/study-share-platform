package com.example.share.ui.home;

import android.content.Intent;
import android.os.Bundle;
import android.text.util.Linkify;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.share.R;
import com.example.share.adapter.ReplyAdapter;
import com.example.share.api.ApiService;
import com.example.share.api.model.Material;
import com.example.share.api.model.PostDetail;
import com.example.share.ui.materials.MaterialDetailActivity;
import com.example.share.ui.profile.UserProfileActivity;
import com.example.share.util.TimeUtil;

public class PostDetailActivity extends AppCompatActivity {

    private long postId;
    private TextView tvTitle;
    private TextView tvMeta;
    private TextView tvContent;
    private LinearLayout materialsContainer;
    private RecyclerView repliesList;
    private EditText etReply;
    private ReplyAdapter replyAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_post_detail);
        postId = getIntent().getLongExtra("postId", 0);

        tvTitle = findViewById(R.id.tvTitle);
        tvMeta = findViewById(R.id.tvMeta);
        tvContent = findViewById(R.id.tvContent);
        materialsContainer = findViewById(R.id.materials_container);
        repliesList = findViewById(R.id.recycler_replies);
        etReply = findViewById(R.id.etReply);
        Button btnReply = findViewById(R.id.btnReply);

        repliesList.setLayoutManager(new LinearLayoutManager(this));
        replyAdapter = new ReplyAdapter();
        repliesList.setAdapter(replyAdapter);

        btnReply.setOnClickListener(v -> doReply());
        load();
    }

    private void load() {
        new Thread(() -> {
            try {
                PostDetail detail = ApiService.getPost(this, postId);
                runOnUiThread(() -> render(detail));
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this, "加载失败：" + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private void render(PostDetail detail) {
        tvTitle.setText(detail.title);
        tvMeta.setText(detail.authorName + " · " + TimeUtil.format(detail.createdAt));
        tvMeta.setOnClickListener(v -> startActivity(new Intent(this, UserProfileActivity.class)
                .putExtra("userId", detail.authorId)));
        tvContent.setText(detail.content);
        Linkify.addLinks(tvContent, Linkify.WEB_URLS);
        replyAdapter.submit(detail.replies);

        materialsContainer.removeAllViews();
        if (detail.materials == null || detail.materials.isEmpty()) {
            materialsContainer.setVisibility(View.GONE);
        } else {
            materialsContainer.setVisibility(View.VISIBLE);
            for (Material m : detail.materials) {
                TextView tv = new TextView(this);
                tv.setText("• " + m.title + "（" + m.originalName + "）");
                tv.setTextSize(14);
                tv.setPadding(0, 8, 0, 8);
                tv.setOnClickListener(v -> startActivity(new Intent(this, MaterialDetailActivity.class)
                        .putExtra("materialId", m.id)));
                materialsContainer.addView(tv);
            }
        }
    }

    private void doReply() {
        String content = etReply.getText().toString().trim();
        if (content.isEmpty()) {
            Toast.makeText(this, "请输入回复内容", Toast.LENGTH_SHORT).show();
            return;
        }
        new Thread(() -> {
            try {
                ApiService.reply(this, postId, content);
                runOnUiThread(() -> {
                    etReply.setText("");
                    load();
                });
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this, "回复失败：" + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        }).start();
    }
}
