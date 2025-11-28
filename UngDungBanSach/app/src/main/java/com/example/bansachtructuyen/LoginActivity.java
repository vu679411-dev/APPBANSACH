package com.example.bansachtructuyen;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import com.example.bansachtructuyen.data.UserDAO;
import com.example.bansachtructuyen.model.User;
import com.example.bansachtructuyen.utils.AccountStorage;
import com.example.bansachtructuyen.utils.CartManager;

public class LoginActivity extends AppCompatActivity {

    EditText edtUsername, edtPassword;
    ImageView ivTogglePassword;
    Button btnLogin, btnGoRegister;
    TextView tvForgotPassword, tvNoAccount;
    ImageButton btnLoginGoogle, btnLoginFacebook;
    CheckBox cbRemember;

    boolean isPasswordVisible = false;
    UserDAO userDAO;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        edtUsername = findViewById(R.id.edtUsername);
        edtPassword = findViewById(R.id.edtPassword);
        ivTogglePassword = findViewById(R.id.ivTogglePassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnGoRegister = findViewById(R.id.btnGoRegister);
        tvForgotPassword = findViewById(R.id.tvForgotPassword);
        tvNoAccount = findViewById(R.id.tvNoAccount);
        btnLoginGoogle = findViewById(R.id.btnLoginGoogle);
        btnLoginFacebook = findViewById(R.id.btnLoginFacebook);
        cbRemember = findViewById(R.id.cbRemember);

        String savedUser = AccountStorage.getLastAccount(this);
        if (savedUser != null && !savedUser.isEmpty()) {
            edtUsername.setText(savedUser);
        }

        userDAO = new UserDAO(this);

        ivTogglePassword.setOnClickListener(v -> {
            if (isPasswordVisible) {
                edtPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                ivTogglePassword.setImageResource(R.drawable.ic_eye_off);
                isPasswordVisible = false;
            } else {
                edtPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                ivTogglePassword.setImageResource(R.drawable.ic_eye);
                isPasswordVisible = true;
            }
            edtPassword.setSelection(edtPassword.length());
        });

        btnLogin.setOnClickListener(v -> {
            String user = edtUsername.getText().toString().trim();
            String pass = edtPassword.getText().toString().trim();

            if (user.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập đầy đủ!", Toast.LENGTH_SHORT).show();
                return;
            }

            if (user.equals("admin") && pass.equals("admin")) {
                Toast.makeText(this, "Chào mừng Admin!", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(LoginActivity.this, AdminActivity.class);
                startActivity(intent);
                finish();
                return;
            }

            User u = userDAO.login(user, pass);

            if (u != null) {
                Toast.makeText(this, "Đăng nhập thành công!", Toast.LENGTH_SHORT).show();

                AccountStorage.clear(this);
                new CartManager(this).clearCart();
                AccountStorage.setCurrentUser(this, u.getUsername());

                if (cbRemember.isChecked()) {
                    AccountStorage.addAccount(this, u.getUsername());
                }

                Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                intent.putExtra("username", u.getUsername());
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();

            } else {
                Toast.makeText(this, "Sai tài khoản hoặc mật khẩu!", Toast.LENGTH_SHORT).show();
            }
        });

        btnGoRegister.setOnClickListener(v -> startActivity(new Intent(this, RegisterActivity.class)));
        tvNoAccount.setOnClickListener(v -> startActivity(new Intent(this, RegisterActivity.class)));
        tvForgotPassword.setOnClickListener(v ->
                startActivity(new Intent(this, ForgotPasswordActivity.class))
        );
    }
}