package com.example.bansachtructuyen;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import java.util.concurrent.atomic.AtomicReference;

public class OtpVerifyActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_otp_verify);

        TextView txtEmail = findViewById(R.id.txtEmail);
        EditText edtOtp = findViewById(R.id.edtOtp);
        Button btnConfirm = findViewById(R.id.btnConfirmOtp);

        AtomicReference<String> email = new AtomicReference<>(getIntent().getStringExtra("email"));
        txtEmail.setText("Mã OTP đã gửi đến: " + email);

        btnConfirm.setOnClickListener(v -> {
            email.set(getIntent().getStringExtra("email"));

            Intent i = new Intent(this, ResetPasswordActivity.class);
            i.putExtra("email", email.get());   // 📌 truyền email
            startActivity(i);
        });

    }
}
