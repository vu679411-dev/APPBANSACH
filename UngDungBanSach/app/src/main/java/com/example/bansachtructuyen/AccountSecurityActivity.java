package com.example.bansachtructuyen;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.bansachtructuyen.data.UserDAO;
import com.example.bansachtructuyen.model.User;
import com.example.bansachtructuyen.utils.AccountStorage;

public class AccountSecurityActivity extends AppCompatActivity {

    private UserDAO userDAO;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_account_security);

        userDAO = new UserDAO(this);

        // Nút back
        ImageView ivBack = findViewById(R.id.ivBack);
        if (ivBack != null) ivBack.setOnClickListener(v -> finish());

        // Lấy thông tin user hiện tại
        String username = AccountStorage.getCurrentUser(this);
        User user = userDAO.getUserByUsername(username);

        if (user != null) {
            // Điền dữ liệu vào các dòng (Sử dụng lại hàm setupItem như bên SettingActivity)
            setupItem(R.id.itemProfile, "Hồ sơ của tôi", v -> {
                // Chuyển sang trang sửa hồ sơ (AccountActivity)
                Intent intent = new Intent(this, AccountActivity.class);
                intent.putExtra("username", username);
                startActivity(intent);
            });

            setupItem(R.id.itemUsername, "Tên đăng nhập: " + user.getUsername(), null);
            setupItem(R.id.itemPhone, "Điện thoại: " + user.getPhone(), null);
            setupItem(R.id.itemEmail, "Email: " + user.getEmail(), null);

            setupItem(R.id.itemChangePass, "Đổi mật khẩu", v -> {
                startActivity(new Intent(this, ChangePasswordActivity.class));
            });

            setupItem(R.id.itemDevices, "Quản lý thiết bị", v -> {
                startActivity(new Intent(this, DeviceManagementActivity.class));
            });
        }
    }

    // Hàm hỗ trợ điền dữ liệu vào item
    private void setupItem(int itemId, String text, View.OnClickListener listener) {
        View item = findViewById(itemId);
        if (item != null) {
            TextView tvName = item.findViewById(R.id.tvSettingName);
            if (tvName != null) tvName.setText(text);

            if (listener != null) {
                item.setOnClickListener(listener);
            }
        }
    }
}