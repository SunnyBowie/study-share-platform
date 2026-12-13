package com.example.share.ui.home;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.share.R;
import com.example.share.api.ApiService;
import com.example.share.api.model.Material;

import java.util.ArrayList;
import java.util.List;

public class CreatePostActivity extends AppCompatActivity {

    private EditText etTitle;
    private EditText etContent;
    private TextView tvPicked;
    private final List<Material> allMaterials = new ArrayList<>();
    private final List<Long> selectedIds = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_post);

        etTitle = findViewById(R.id.etTitle);
        etContent = findViewById(R.id.etContent);
        tvPicked = findViewById(R.id.tvPickedMaterials);
        Button btnPick = findViewById(R.id.btnPickMaterials);
        Button btnSubmit = findViewById(R.id.btnSubmit);

        btnPick.setOnClickListener(v -> loadMaterialsForPicker());
        btnSubmit.setOnClickListener(v -> submit());
    }

    private void loadMaterialsForPicker() {
        new Thread(() -> {
            try {
                List<Material> mats = ApiService.getMaterials(this, null, null, null);
                runOnUiThread(() -> showPickerDialog(mats));
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this, "加载资料失败：" + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private void showPickerDialog(List<Material> mats) {
        allMaterials.clear();
        allMaterials.addAll(mats);
        String[] names = new String[mats.size()];
        boolean[] checked = new boolean[mats.size()];
        for (int i = 0; i < mats.size(); i++) {
            names[i] = mats.get(i).title;
            checked[i] = selectedIds.contains(mats.get(i).id);
        }
        new AlertDialog.Builder(this)
                .setTitle("选择要链接的资料")
                .setMultiChoiceItems(names, checked, (dialog, which, isChecked) -> {
                    long id = allMaterials.get(which).id;
                    if (isChecked) {
                        if (!selectedIds.contains(id)) selectedIds.add(id);
                    } else {
                        selectedIds.remove(id);
                    }
                })
                .setPositiveButton("确定", (d, w) -> updatePickedLabel())
                .setNegativeButton("取消", null)
                .show();
    }

    private void updatePickedLabel() {
        tvPicked.setText(selectedIds.isEmpty() ? "" : "已选择 " + selectedIds.size() + " 个资料");
    }

    private void submit() {
        String title = etTitle.getText().toString().trim();
        String content = etContent.getText().toString().trim();
        if (title.isEmpty()) {
            Toast.makeText(this, "请输入标题", Toast.LENGTH_SHORT).show();
            return;
        }
        new Thread(() -> {
            try {
                ApiService.createPost(this, title, content, selectedIds);
                runOnUiThread(() -> {
                    Toast.makeText(this, "发布成功", Toast.LENGTH_SHORT).show();
                    finish();
                });
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this, "发布失败：" + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        }).start();
    }
}
