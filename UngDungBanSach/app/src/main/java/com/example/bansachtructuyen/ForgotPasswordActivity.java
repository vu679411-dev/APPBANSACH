package com.example.bansachtructuyen;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.bansachtructuyen.data.UserDAO;
import com.example.bansachtructuyen.model.User;

public class ForgotPasswordActivity extends AppCompatActivity {

    private EditText edtEmail;
    private Button btnSend;
    private UserDAO userDAO;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        edtEmail = findViewById(R.id.edtEmail);
        btnSend = findViewById(R.id.btnSendReset);
        userDAO = new UserDAO(this);

        ImageView btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        btnSend.setOnClickListener(v -> {
            String email = edtEmail.getText().toString().trim();

            if (email.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập email!", Toast.LENGTH_SHORT).show();
                return;
            }

            UserDAO userDAO = new UserDAO(this);

            // 👉 kiểm tra email
            if (!userDAO.checkEmailExists(email)) {
                Toast.makeText(this, "Email không tồn tại trong hệ thống!", Toast.LENGTH_LONG).show();
                return;
            }

            // Nếu email tồn tại -> chuyển sang OTP
            Toast.makeText(this, "Đã gửi mã OTP đến " + email, Toast.LENGTH_LONG).show();

            Intent intent = new Intent(ForgotPasswordActivity.this, OtpVerifyActivity.class);
            intent.putExtra("email", email);
            startActivity(intent);
        });

    }
}
