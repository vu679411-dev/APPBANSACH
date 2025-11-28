package com.example.bansachtructuyen;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.bansachtructuyen.data.UserDAO; // Import DAO
import com.example.bansachtructuyen.utils.AccountStorage;

public class SettingActivity extends AppCompatActivity {

    private UserDAO userDAO; // Khai báo DAO

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_setting);

        userDAO = new UserDAO(this); // Khởi tạo DAO

        // 1. Nút Quay lại
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        // 2. Nút Đăng xuất
        findViewById(R.id.btnLogout).setOnClickListener(v -> logout());

        // 3. Cài đặt danh sách mục
        setupItem(R.id.itemAccount, "Tài khoản và bảo mật");
        setupItem(R.id.itemAddress, "Địa chỉ");
        setupItem(R.id.itemPrivacy, "Cài đặt riêng tư");
        setupItem(R.id.itemLanguage, "Ngôn ngữ / Language");
        setupItem(R.id.itemAbout, "Giới thiệu");
        setupItem(R.id.itemDelete, "Yêu cầu hủy tài khoản");
    }

    // Hàm hỗ trợ gán tên và sự kiện
    private void setupItem(int itemId, String title) {
        View item = findViewById(itemId);
        if (item != null) {
            TextView tvName = item.findViewById(R.id.tvSettingName);
            if (tvName != null) tvName.setText(title);
            item.setOnClickListener(v -> handleItemClick(title));
        }
    }

    // Xử lý sự kiện click
    private void handleItemClick(String title) {
        switch (title) {
            case "Tài khoản và bảo mật":
                startActivity(new Intent(this, AccountSecurityActivity.class));
                break;
            case "Địa chỉ":
                startActivity(new Intent(this, AddressActivity.class));
                break;
            case "Cài đặt riêng tư":
                startActivity(new Intent(this, PrivacyActivity.class));
                break;
            case "Ngôn ngữ / Language":
                showLanguageDialog();
                break;
            case "Giới thiệu":
                new AlertDialog.Builder(this)
                        .setTitle("Giới thiệu")
                        .setMessage("Ứng dụng Bán Sách Online\nPhiên bản: 1.0.0\nPhát triển bởi: Nhóm SV")
                        .setPositiveButton("Đóng", null)
                        .show();
                break;
            case "Yêu cầu hủy tài khoản":
                confirmDeleteAccount();
                break;
        }
    }

    // Hộp thoại chọn ngôn ngữ
    private void showLanguageDialog() {
        String[] langs = {"Tiếng Việt", "English", "日本語"};
        new AlertDialog.Builder(this)
                .setTitle("Chọn ngôn ngữ")
                .setSingleChoiceItems(langs, 0, (dialog, which) -> {
                    Toast.makeText(this, "Đã chọn: " + langs[which], Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                    // Muốn đổi thật cần code phức tạp hơn về Locale
                })
                .show();
    }

    // Xử lý xóa tài khoản
    private void confirmDeleteAccount() {
        new AlertDialog.Builder(this)
                .setTitle("CẢNH BÁO!")
                .setMessage("Hành động này không thể hoàn tác. Tất cả dữ liệu, đơn hàng và giỏ hàng sẽ bị xóa vĩnh viễn.\n\nBạn chắc chắn chứ?")
                .setPositiveButton("XÓA VĨNH VIỄN", (dialog, which) -> {
                    String currentUser = AccountStorage.getCurrentUser(this);
                    if (userDAO.deleteUser(currentUser)) {
                        Toast.makeText(this, "Đã xóa tài khoản.", Toast.LENGTH_LONG).show();
                        logout(); // Xóa xong thì đăng xuất luôn
                    } else {
                        Toast.makeText(this, "Lỗi: Không xóa được tài khoản.", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    // Hàm đăng xuất chung
    private void logout() {
        AccountStorage.clear(this);
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}