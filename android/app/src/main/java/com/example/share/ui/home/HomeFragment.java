package com.example.share.ui.home;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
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
import com.example.share.ui.profile.UserProfileActivity;

import java.util.List;

public class HomeFragment extends Fragment {

    private RecyclerView recyclerView;
    private PostAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        recyclerView = view.findViewById(R.id.recycler_posts);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new PostAdapter(post -> {
            Intent i = new Intent(getContext(), PostDetailActivity.class);
            i.putExtra("postId", post.id);
            startActivity(i);
        }, userId -> {
            Intent i = new Intent(getContext(), UserProfileActivity.class);
            i.putExtra("userId", userId);
            startActivity(i);
        });
        recyclerView.setAdapter(adapter);
        load();
    }

    private void load() {
        new Thread(() -> {
            try {
                List<Post> posts = ApiService.getPosts(getActivity());
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> adapter.submit(posts));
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
