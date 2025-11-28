package com.example.bansachtructuyen;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

public class PrivacyActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Sử dụng layout checkout tạm thời hoặc tạo layout mới có TextView
        // Ở đây tôi tạo layout động bằng code cho nhanh, bạn không cần tạo file xml

        android.widget.ScrollView scroll = new android.widget.ScrollView(this);
        android.widget.TextView text = new android.widget.TextView(this);
        text.setText("CHÍNH SÁCH BẢO MẬT\n\n1. Chúng tôi cam kết bảo mật thông tin của bạn.\n2. Dữ liệu chỉ dùng để giao hàng.\n3. Không chia sẻ cho bên thứ 3.");
        text.setPadding(30, 30, 30, 30);
        text.setTextSize(16);

        scroll.addView(text);
        setContentView(scroll);

        setTitle("Chính sách riêng tư");
    }
}