package com.example.bansachtructuyen;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.bansachtructuyen.data.UserDAO;
import com.example.bansachtructuyen.utils.AccountStorage;

public class ChangePasswordActivity extends AppCompatActivity {

    EditText edtOldPass, edtNewPass, edtConfirmPass;
    Button btnSave;
    ImageView btnBack;
    UserDAO userDAO;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 🔥 THÊM TRY-CATCH ĐỂ BẮT LỖI CRASH
        try {
            setContentView(R.layout.activity_change_password);

            initViews();
            userDAO = new UserDAO(this);

            // Nút quay lại
            if (btnBack != null) {
                btnBack.setOnClickListener(v -> finish());
            }

            // Nút Lưu
            if (btnSave != null) {
                btnSave.setOnClickListener(v -> handleChangePassword());
            }

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Lỗi mở trang: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void initViews() {
        edtOldPass = findViewById(R.id.edtOldPass);
        edtNewPass = findViewById(R.id.edtNewPass);
        edtConfirmPass = findViewById(R.id.edtConfirmPass);
        btnSave = findViewById(R.id.btnSave);
        btnBack = findViewById(R.id.btnBack);
    }

    private void handleChangePassword() {
        try {
            String oldPass = edtOldPass.getText().toString().trim();
            String newPass = edtNewPass.getText().toString().trim();
            String confirmPass = edtConfirmPass.getText().toString().trim();

            String username = AccountStorage.getCurrentUser(this);

            if (oldPass.isEmpty() || newPass.isEmpty() || confirmPass.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập đủ thông tin!", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!newPass.equals(confirmPass)) {
                Toast.makeText(this, "Mật khẩu xác nhận không khớp!", Toast.LENGTH_SHORT).show();
                return;
            }

            boolean isSuccess = userDAO.changePassword(username, oldPass, newPass);

            if (isSuccess) {
                Toast.makeText(this, "Đổi mật khẩu thành công!", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Mật khẩu cũ không đúng!", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Lỗi xử lý: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}