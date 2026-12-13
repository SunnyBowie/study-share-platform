package com.example.share.ui.profile;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.share.R;
import com.example.share.api.ApiService;

public class EditProfileActivity extends AppCompatActivity {

    private EditText etNickname;
    private EditText etBio;
    private EditText etPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        etNickname = findViewById(R.id.etNickname);
        etBio = findViewById(R.id.etBio);
        etPassword = findViewById(R.id.etPassword);
        Button btnSave = findViewById(R.id.btnSave);
        btnSave.setOnClickListener(v -> save());
    }

    private void save() {
        String nickname = etNickname.getText().toString().trim();
        String bio = etBio.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        new Thread(() -> {
            try {
                ApiService.updateMe(this,
                        nickname.isEmpty() ? null : nickname,
                        bio.isEmpty() ? null : bio,
                        password.isEmpty() ? null : password);
                runOnUiThread(() -> {
                    Toast.makeText(this, "已保存", Toast.LENGTH_SHORT).show();
                    finish();
                });
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this, "保存失败：" + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        }).start();
    }
}
