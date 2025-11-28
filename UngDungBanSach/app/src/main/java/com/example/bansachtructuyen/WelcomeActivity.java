package com.example.bansachtructuyen;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.bansachtructuyen.adapter.LanguageAdapter;
import com.example.bansachtructuyen.utils.LocaleHelper;

public class WelcomeActivity extends AppCompatActivity {

    Spinner spinnerLanguage;
    ImageView ivLogo;
    Button btnLogin;
    TextView tvRegister;

    private static final String PREFS = "app_prefs";
    private static final String KEY_LANG = "selected_lang";

    String[] languages = {"Tiếng Việt", "English", "日本語"};
    String[] langCodes = {"vi", "en", "ja"};   // mapping với thư mục values-vi, values-en, values-ja
    int[] flags = {R.drawable.ic_flag_vn, R.drawable.ic_flag_us, R.drawable.ic_flag_jp};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 👉 Load ngôn ngữ đã lưu (sau super.onCreate, trước setContentView)
        loadSavedLanguage();

        setContentView(R.layout.activity_welcome);

        // Ánh xạ view
        spinnerLanguage = findViewById(R.id.spinnerLanguage);
        ivLogo = findViewById(R.id.ivLogo);
        btnLogin = findViewById(R.id.btnLogin);
        tvRegister = findViewById(R.id.tvRegister);

        // Set adapter custom cho Spinner
        LanguageAdapter adapter = new LanguageAdapter(this, languages, flags);
        spinnerLanguage.setAdapter(adapter);

        // 👉 Set spinner theo ngôn ngữ đã lưu
        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        int savedPos = prefs.getInt(KEY_LANG, 0);
        spinnerLanguage.setSelection(savedPos);

        // Sự kiện chọn ngôn ngữ
        spinnerLanguage.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, android.view.View view, int position, long id) {
                int currentPos = prefs.getInt(KEY_LANG, 0);
                if (position != currentPos) {
                    // 👉 Lưu ngôn ngữ
                    saveLanguage(position);

                    // 👉 Đổi locale theo langCode
                    LocaleHelper.setLocale(WelcomeActivity.this, langCodes[position]);

                    // 👉 Restart Activity để cập nhật UI text
                    recreate();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        // Nút Đăng nhập
        btnLogin.setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
        });

        // Nút Đăng ký
        tvRegister.setOnClickListener(v -> {
            startActivity(new Intent(this, RegisterActivity.class));
        });
    }

    // 👉 Lưu lựa chọn ngôn ngữ
    private void saveLanguage(int position) {
        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        prefs.edit().putInt(KEY_LANG, position).apply();
    }

    // 👉 Load ngôn ngữ đã chọn trước đó
    private void loadSavedLanguage() {
        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        int savedPos = prefs.getInt(KEY_LANG, 0); // mặc định = Tiếng Việt
        String langCode = langCodes[savedPos];
        LocaleHelper.setLocale(this, langCode);
    }
}
