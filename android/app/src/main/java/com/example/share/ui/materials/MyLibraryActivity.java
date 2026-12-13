package com.example.share.ui.materials;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.share.R;
import com.example.share.adapter.MaterialAdapter;
import com.example.share.api.ApiService;
import com.example.share.api.model.Material;

import java.util.List;

public class MyLibraryActivity extends AppCompatActivity {

    private MaterialAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_library);

        RecyclerView recyclerView = findViewById(R.id.recycler_materials);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new MaterialAdapter(material -> startActivity(
                new Intent(this, MaterialDetailActivity.class).putExtra("materialId", material.id)));
        recyclerView.setAdapter(adapter);
        load();
    }

    private void load() {
        new Thread(() -> {
            try {
                List<Material> mats = ApiService.myLibrary(this);
                runOnUiThread(() -> adapter.submit(mats));
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this, "加载失败：" + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        }).start();
    }
}
