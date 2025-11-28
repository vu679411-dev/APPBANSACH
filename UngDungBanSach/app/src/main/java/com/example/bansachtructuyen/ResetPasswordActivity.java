package com.example.bansachtructuyen;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.bansachtructuyen.data.DBHelper;

public class ResetPasswordActivity extends AppCompatActivity {

    private EditText edtPass, edtPass2;
    private Button btnReset;
    private String email = "";
    private DBHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reset_password);

        edtPass = findViewById(R.id.edtPass);
        edtPass2 = findViewById(R.id.edtPass2);
        btnReset = findViewById(R.id.btnReset);

        db = new DBHelper(this);

        // 📌 Lấy email từ Intent
        email = getIntent().getStringExtra("email");
        if (email == null) email = "";

        btnReset.setOnClickListener(v -> {

            String pass = edtPass.getText().toString().trim();
            String pass2 = edtPass2.getText().toString().trim();

            if (pass.isEmpty() || pass2.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập đầy đủ!", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!pass.equals(pass2)) {
                Toast.makeText(this, "Mật khẩu không khớp!", Toast.LENGTH_SHORT).show();
                return;
            }

            // ⚠ Cập nhật mật khẩu theo email
            boolean updateSuccess = db.updatePasswordByEmail(email, pass);

            if (!updateSuccess) {
                Toast.makeText(this,
                        "Lỗi: Không thể cập nhật mật khẩu!",
                        Toast.LENGTH_LONG).show();
                return;
            }

            Toast.makeText(this, "Đặt lại mật khẩu thành công!", Toast.LENGTH_LONG).show();

            // Quay về màn hình đăng nhập
            Intent intent = new Intent(ResetPasswordActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }
}
