package com.example.share.ui.materials;

import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.share.R;
import com.example.share.api.ApiService;

import java.io.InputStream;

public class UploadMaterialActivity extends AppCompatActivity {

    private static final int PICK_FILE = 1001;

    private Uri fileUri;
    private String fileName;
    private TextView tvFileName;
    private EditText etTitle;
    private EditText etCategory;
    private EditText etDescription;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_upload_material);

        tvFileName = findViewById(R.id.tvFileName);
        etTitle = findViewById(R.id.etTitle);
        etCategory = findViewById(R.id.etCategory);
        etDescription = findViewById(R.id.etDescription);
        Button btnPick = findViewById(R.id.btnPickFile);
        Button btnUpload = findViewById(R.id.btnUpload);

        btnPick.setOnClickListener(v -> {
            Intent i = new Intent(Intent.ACTION_GET_CONTENT);
            i.setType("*/*");
            i.addCategory(Intent.CATEGORY_OPENABLE);
            startActivityForResult(i, PICK_FILE);
        });
        btnUpload.setOnClickListener(v -> upload());
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_FILE && resultCode == RESULT_OK && data != null) {
            fileUri = data.getData();
            fileName = queryName(fileUri);
            tvFileName.setText("已选择：" + fileName);
        }
    }

    private String queryName(Uri uri) {
        String name = null;
        try (Cursor c = getContentResolver().query(uri, null, null, null, null)) {
            if (c != null && c.moveToFirst()) {
                int idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (idx >= 0) {
                    name = c.getString(idx);
                }
            }
        } catch (Exception ignored) {
        }
        return name == null ? "file" : name;
    }

    private void upload() {
        if (fileUri == null) {
            Toast.makeText(this, "请先选择文件", Toast.LENGTH_SHORT).show();
            return;
        }
        String title = etTitle.getText().toString().trim();
        if (title.isEmpty()) {
            Toast.makeText(this, "请输入标题", Toast.LENGTH_SHORT).show();
            return;
        }
        String category = etCategory.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        new Thread(() -> {
            try {
                byte[] bytes;
                try (InputStream in = getContentResolver().openInputStream(fileUri)) {
                    bytes = in.readAllBytes();
                }
                ApiService.uploadMaterial(this, bytes, fileName, title, description, category);
                runOnUiThread(() -> {
                    Toast.makeText(this, "上传成功", Toast.LENGTH_SHORT).show();
                    finish();
                });
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this, "上传失败：" + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        }).start();
    }
}
