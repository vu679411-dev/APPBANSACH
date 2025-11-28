package com.example.bansachtructuyen;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class AddAddressActivity extends AppCompatActivity {

    private EditText edtName, edtPhone, edtStreet;
    private Button btnDone;
    private Switch switchDefault;

    // 🔹 Biến địa chỉ
    private LinearLayout layoutSelectAddress;
    private TextView txtAddressTitle;
    private String province = null, district = null, ward = null;

    // 🔹 Hai lựa chọn: Nhà riêng / Văn phòng
    private Button btnHome, btnOffice;
    private String addressType = null;   // "home" hoặc "office"

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_address);

        // Ánh xạ view
        edtName = findViewById(R.id.edtName);
        edtPhone = findViewById(R.id.edtPhone);
        edtStreet = findViewById(R.id.edtStreet);
        btnDone = findViewById(R.id.btnDone);
        switchDefault = findViewById(R.id.switchDefault);

        layoutSelectAddress = findViewById(R.id.layoutSelectAddress);
        txtAddressTitle = findViewById(R.id.txtAddressTitle);

        btnHome = findViewById(R.id.btnHome);
        btnOffice = findViewById(R.id.btnOffice);

        ImageView btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        // 🔹 Disable nút Hoàn thành ban đầu
        setDoneButtonEnabled(false);

        // Theo dõi các ô nhập text
        TextWatcher watcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void afterTextChanged(Editable s) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                checkFields();
            }
        };

        edtName.addTextChangedListener(watcher);
        edtPhone.addTextChangedListener(watcher);
        edtStreet.addTextChangedListener(watcher);

        // 🔹 Chọn địa chỉ
        layoutSelectAddress.setOnClickListener(v -> {
            Intent intent = new Intent(AddAddressActivity.this, SelectAddressActivity.class);
            startActivityForResult(intent, 1001);
        });

        // 🔥 CHỌN "Nhà riêng"
        btnHome.setOnClickListener(v -> {
            addressType = "home";
            highlightSelectedButton(btnHome, btnOffice);
            checkFields();
        });

        // 🔥 CHỌN "Văn phòng"
        btnOffice.setOnClickListener(v -> {
            addressType = "office";
            highlightSelectedButton(btnOffice, btnHome);
            checkFields();
        });

        // 🔹 Nhấn Hoàn thành
        btnDone.setOnClickListener(v -> {
            if (!checkFields()) {
                Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin!", Toast.LENGTH_SHORT).show();
                return;
            }

            String fullAddress = edtStreet.getText().toString().trim()
                    + ", " + ward + ", " + district + ", " + province;

            Intent data = new Intent();
            data.putExtra("name", edtName.getText().toString().trim());
            data.putExtra("phone", edtPhone.getText().toString().trim());
            data.putExtra("address", fullAddress);
            data.putExtra("addressType", addressType);
            data.putExtra("isDefault", switchDefault.isChecked());

            setResult(RESULT_OK, data);
            finish();
        });
    }

    // Nhận dữ liệu từ SelectAddressActivity
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 1001 && resultCode == RESULT_OK && data != null) {

            province = data.getStringExtra("province");
            district = data.getStringExtra("district");
            ward = data.getStringExtra("ward");

            txtAddressTitle.setText(ward + ", " + district + ", " + province);
            txtAddressTitle.setTextColor(getResources().getColor(android.R.color.black));

            checkFields();
        }
    }

    // Kiểm tra tất cả fields
    private boolean checkFields() {
        boolean filled =
                !edtName.getText().toString().trim().isEmpty()
                        && !edtPhone.getText().toString().trim().isEmpty()
                        && !edtStreet.getText().toString().trim().isEmpty()
                        && province != null && district != null && ward != null
                        && addressType != null; // 🔥 Bắt buộc phải chọn loại địa chỉ

        setDoneButtonEnabled(filled);
        return filled;
    }

    // Bật / tắt nút Hoàn thành
    private void setDoneButtonEnabled(boolean enabled) {
        btnDone.setEnabled(enabled);
        btnDone.setBackgroundColor(getResources().getColor(
                enabled ? android.R.color.holo_red_dark : android.R.color.darker_gray
        ));

    }

    // 🔥 Hàm làm nổi nút được chọn
    private void highlightSelectedButton(Button selected, Button unselected) {
        selected.setBackgroundColor(getResources().getColor(android.R.color.holo_blue_light));
        selected.setTextColor(getResources().getColor(android.R.color.white));

        unselected.setBackgroundColor(getResources().getColor(android.R.color.darker_gray));
        unselected.setTextColor(getResources().getColor(android.R.color.black));
    }
}
