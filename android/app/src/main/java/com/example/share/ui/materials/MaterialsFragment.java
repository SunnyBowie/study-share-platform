package com.example.share.ui.materials;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.share.R;
import com.example.share.adapter.MaterialAdapter;
import com.example.share.api.ApiService;
import com.example.share.api.model.Material;

import java.util.List;

public class MaterialsFragment extends Fragment {

    private static final String[] CATEGORIES = {"全部", "高数", "英语", "专业课", "其他"};

    private RecyclerView recyclerView;
    private LinearLayout categoryContainer;
    private MaterialAdapter adapter;
    private String currentCategory = null;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_materials, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        recyclerView = view.findViewById(R.id.recycler_materials);
        categoryContainer = view.findViewById(R.id.category_container);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new MaterialAdapter(material -> startActivity(
                new Intent(getContext(), MaterialDetailActivity.class).putExtra("materialId", material.id)));
        recyclerView.setAdapter(adapter);
        view.findViewById(R.id.btnUpload).setOnClickListener(v ->
                startActivity(new Intent(getContext(), UploadMaterialActivity.class)));
        buildCategories();
        load();
    }

    @Override
    public void onResume() {
        super.onResume();
        load();
    }

    private void buildCategories() {
        categoryContainer.removeAllViews();
        for (String c : CATEGORIES) {
            Button b = new Button(getContext());
            b.setText(c);
            b.setAllCaps(false);
            b.setOnClickListener(v -> {
                currentCategory = c.equals("全部") ? null : c;
                load();
            });
            categoryContainer.addView(b);
        }
    }

    private void load() {
        new Thread(() -> {
            try {
                List<Material> mats = ApiService.getMaterials(getActivity(), null, currentCategory, null);
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> adapter.submit(mats));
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
