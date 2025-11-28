package com.example.bansachtructuyen;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.bansachtructuyen.data.UserDAO;
import com.example.bansachtructuyen.model.User;

public class AccountActivity extends AppCompatActivity {

    // EditText chỉnh sửa
    private EditText edtUsername, edtEmail, edtPhone;

    // TextView hiển thị ở bảng trên
    private TextView tvProfileUsername, tvProfileEmail, tvProfilePhone;

    private Button btnUpdate;
    private ImageButton btnBack; // nút back

    private UserDAO userDAO;
    private User currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_account);

        initViews();
        userDAO = new UserDAO(this);

        // Lấy username từ Intent
        String username = getIntent().getStringExtra("username");
        if (username != null) {
            loadUserData(username);
        } else {
            Toast.makeText(this, "Không tìm thấy người dùng!", Toast.LENGTH_SHORT).show();
            finish();
        }

        // 🔹 Xử lý nút quay lại
        btnBack.setOnClickListener(v -> finish());

        // 🔥 Cập nhật thông tin user
        btnUpdate.setOnClickListener(v -> {
            if (currentUser != null) {

                // username không thay đổi
                currentUser.setEmail(edtEmail.getText().toString().trim());
                currentUser.setPhone(edtPhone.getText().toString().trim());

                int result = userDAO.updateUser(currentUser);

                if (result > 0) {
                    Toast.makeText(this, "Cập nhật thành công!", Toast.LENGTH_SHORT).show();

                    // Cập nhật lại bảng thông tin hiển thị
                    tvProfileUsername.setText(currentUser.getUsername());
                    tvProfileEmail.setText(currentUser.getEmail());
                    tvProfilePhone.setText(currentUser.getPhone());

                } else {
                    Toast.makeText(this, "Cập nhật thất bại!", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    // Ánh xạ view
    private void initViews() {
        edtUsername = findViewById(R.id.edtUsername);
        edtEmail = findViewById(R.id.edtEmail);
        edtPhone = findViewById(R.id.edtPhone);

        tvProfileUsername = findViewById(R.id.tvProfileUsername);
        tvProfileEmail = findViewById(R.id.tvProfileEmail);
        tvProfilePhone = findViewById(R.id.tvProfilePhone);

        btnUpdate = findViewById(R.id.btnUpdate);
        btnBack = findViewById(R.id.btnBack); // ánh xạ nút back

        edtUsername.setEnabled(false); // luôn khóa username
    }

    // Load thông tin user từ DB
    private void loadUserData(String username) {
        currentUser = userDAO.getUserByUsername(username);
        if (currentUser != null) {

            // Bảng thông tin
            tvProfileUsername.setText(currentUser.getUsername());
            tvProfileEmail.setText(currentUser.getEmail());
            tvProfilePhone.setText(currentUser.getPhone());

            // Hiển thị chỉnh sửa
            edtUsername.setText(currentUser.getUsername());
            edtEmail.setText(currentUser.getEmail());
            edtPhone.setText(currentUser.getPhone());

        } else {
            Toast.makeText(this, "Không tìm thấy tài khoản!", Toast.LENGTH_SHORT).show();
        }
    }
}
