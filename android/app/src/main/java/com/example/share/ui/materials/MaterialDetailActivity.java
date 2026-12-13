package com.example.share.ui.materials;

import android.content.Intent;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import com.example.share.R;
import com.example.share.api.ApiService;
import com.example.share.api.model.Material;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;

public class MaterialDetailActivity extends AppCompatActivity {

    private long materialId;
    private Material material;
    private TextView tvTitle;
    private TextView tvMeta;
    private TextView tvDescription;
    private TextView tvTextPreview;
    private ImageView ivPreview;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_material_detail);
        materialId = getIntent().getLongExtra("materialId", 0);

        tvTitle = findViewById(R.id.tvTitle);
        tvMeta = findViewById(R.id.tvMeta);
        tvDescription = findViewById(R.id.tvDescription);
        ivPreview = findViewById(R.id.ivPreview);
        tvTextPreview = findViewById(R.id.tvTextPreview);
        Button btnDownload = findViewById(R.id.btnDownload);
        Button btnSave = findViewById(R.id.btnSave);

        btnDownload.setOnClickListener(v -> downloadAndOpen());
        btnSave.setOnClickListener(v -> saveToLibrary());
        load();
    }

    private void load() {
        new Thread(() -> {
            try {
                Material m = ApiService.getMaterial(this, materialId);
                runOnUiThread(() -> {
                    material = m;
                    render(m);
                });
                preview(m);
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this, "加载失败：" + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private void render(Material m) {
        tvTitle.setText(m.title);
        tvMeta.setText(m.ownerName + " · " + (m.category == null ? "" : m.category) + " · " + m.originalName);
        tvDescription.setText(m.description);
    }

    private void preview(Material m) {
        String name = m.originalName == null ? "" : m.originalName.toLowerCase();
        if (isImage(name)) {
            new Thread(() -> {
                try {
                    byte[] bytes = ApiService.download(this, materialId);
                    runOnUiThread(() -> {
                        ivPreview.setImageBitmap(BitmapFactory.decodeByteArray(bytes, 0, bytes.length));
                        ivPreview.setVisibility(View.VISIBLE);
                    });
                } catch (Exception ignored) {
                }
            }).start();
        } else if (isText(name)) {
            new Thread(() -> {
                try {
                    byte[] bytes = ApiService.download(this, materialId);
                    String text = new String(bytes, StandardCharsets.UTF_8);
                    runOnUiThread(() -> {
                        tvTextPreview.setText(text);
                        tvTextPreview.setVisibility(View.VISIBLE);
                    });
                } catch (Exception ignored) {
                }
            }).start();
        }
    }

    private void downloadAndOpen() {
        if (material == null) {
            return;
        }
        new Thread(() -> {
            try {
                byte[] bytes = ApiService.download(this, materialId);
                File dir = getExternalFilesDir("downloads");
                if (dir == null) {
                    dir = getCacheDir();
                }
                File f = new File(dir, material.originalName);
                try (FileOutputStream fos = new FileOutputStream(f)) {
                    fos.write(bytes);
                }
                Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", f);
                runOnUiThread(() -> {
                    Intent i = new Intent(Intent.ACTION_VIEW);
                    i.setDataAndType(uri, guessMime(material.originalName));
                    i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    try {
                        startActivity(i);
                    } catch (Exception e) {
                        Toast.makeText(this, "没有能打开该文件的应用，已保存到本地", Toast.LENGTH_LONG).show();
                    }
                });
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this, "下载失败：" + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private void saveToLibrary() {
        new Thread(() -> {
            try {
                ApiService.saveMaterial(this, materialId);
                runOnUiThread(() -> Toast.makeText(this, "已保存到我的资料库", Toast.LENGTH_SHORT).show());
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this, "保存失败：" + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private boolean isImage(String name) {
        return name.endsWith(".jpg") || name.endsWith(".jpeg") || name.endsWith(".png")
                || name.endsWith(".gif") || name.endsWith(".webp");
    }

    private boolean isText(String name) {
        return name.endsWith(".txt") || name.endsWith(".md");
    }

    private String guessMime(String name) {
        String n = name == null ? "" : name.toLowerCase();
        if (n.endsWith(".pdf")) return "application/pdf";
        if (n.endsWith(".png")) return "image/png";
        if (n.endsWith(".jpg") || n.endsWith(".jpeg")) return "image/jpeg";
        if (n.endsWith(".txt") || n.endsWith(".md")) return "text/plain";
        if (n.endsWith(".doc") || n.endsWith(".docx")) return "application/msword";
        if (n.endsWith(".ppt") || n.endsWith(".pptx")) return "application/vnd.ms-powerpoint";
        if (n.endsWith(".xls") || n.endsWith(".xlsx")) return "application/vnd.ms-excel";
        return "*/*";
    }
}
