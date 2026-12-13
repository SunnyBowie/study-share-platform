package com.example.share.ui.profile;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.share.R;
import com.example.share.adapter.PostAdapter;
import com.example.share.api.ApiService;
import com.example.share.api.model.Post;
import com.example.share.api.model.User;
import com.example.share.ui.home.PostDetailActivity;
import com.example.share.ui.login.LoginActivity;
import com.example.share.ui.materials.MyLibraryActivity;
import com.example.share.util.SessionManager;

import java.util.List;

public class ProfileFragment extends Fragment {

    private TextView tvNickname;
    private TextView tvBio;
    private TextView tvCounts;
    private RecyclerView recyclerView;
    private PostAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        tvNickname = view.findViewById(R.id.tvNickname);
        tvBio = view.findViewById(R.id.tvBio);
        tvCounts = view.findViewById(R.id.tvCounts);
        recyclerView = view.findViewById(R.id.recycler_my_posts);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new PostAdapter(post -> startActivity(
                new Intent(getContext(), PostDetailActivity.class).putExtra("postId", post.id)),
                userId -> startActivity(new Intent(getContext(), UserProfileActivity.class)
                        .putExtra("userId", userId)));
        recyclerView.setAdapter(adapter);

        view.findViewById(R.id.btnEditProfile).setOnClickListener(v ->
                startActivity(new Intent(getContext(), EditProfileActivity.class)));
        view.findViewById(R.id.btnMyLibrary).setOnClickListener(v ->
                startActivity(new Intent(getContext(), MyLibraryActivity.class)));
        view.findViewById(R.id.btnLogout).setOnClickListener(v -> {
            SessionManager.clear(requireContext());
            Intent i = new Intent(getContext(), LoginActivity.class);
            i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
        });
        load();
    }

    private void load() {
        new Thread(() -> {
            try {
                User me = ApiService.me(getActivity());
                List<Post> posts = ApiService.getUserPosts(getActivity(), me.id);
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        tvNickname.setText(me.nickname);
                        tvBio.setText(me.bio);
                        tvCounts.setText("资料 " + me.materialCount + " · 帖子 " + me.postCount);
                        adapter.submit(posts);
                    });
                }
            } catch (Exception e) {
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() ->
                            Toast.makeText(getActivity(), "加载失败：" + e.getMessage(), Toast.LENGTH_SHORT).show());
                }
            }
        }).start();
    }
}
