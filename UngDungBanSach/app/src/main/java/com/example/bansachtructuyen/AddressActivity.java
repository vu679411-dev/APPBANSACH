package com.example.bansachtructuyen;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import com.example.bansachtructuyen.data.DBHelper;


import java.util.ArrayList;

public class AddressActivity extends AppCompatActivity {

    private LinearLayout layoutAddresses;
    private ActivityResultLauncher<Intent> addAddressLauncher;
    private DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_address);

        dbHelper = new DBHelper(this);
        layoutAddresses = findViewById(R.id.layoutAddresses);

        ImageView btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        // Load dữ liệu từ DB khi mở màn hình
        loadAddressFromDB();

        // 1. Đặt registerForActivityResult lên đầu
        addAddressLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {

                        String name = result.getData().getStringExtra("name");
                        String phone = result.getData().getStringExtra("phone");
                        String address = result.getData().getStringExtra("address");

                        dbHelper.addAddress(name, phone, address);
                        addAddressView(name, phone, address);
                    }
                }
        );

// 2. Sau đó mới gán sự kiện nút
        findViewById(R.id.btnAddAddress).setOnClickListener(v -> {
            Intent intent = new Intent(AddressActivity.this, AddAddressActivity.class);
            addAddressLauncher.launch(intent);
        });

    }

    // Load dữ liệu từ SQLite
    private void loadAddressFromDB() {
        ArrayList<String[]> list = dbHelper.getAllAddresses();
        for (String[] item : list) {
            addAddressView(item[0], item[1], item[2]);
        }
    }

    // Thêm một địa chỉ vào giao diện
    private void addAddressView(String name, String phone, String address) {
        LinearLayout item = new LinearLayout(this);
        item.setOrientation(LinearLayout.VERTICAL);
        item.setPadding(24, 24, 24, 24);
        item.setBackgroundColor(0xFFFFFFFF);

        TextView tvName = new TextView(this);
        tvName.setText(name);
        tvName.setTextSize(16);
        tvName.setTextColor(0xFF000000);
        tvName.setTypeface(null, android.graphics.Typeface.BOLD);

        TextView tvPhone = new TextView(this);
        tvPhone.setText(phone);
        tvPhone.setTextSize(14);

        TextView tvAddress = new TextView(this);
        tvAddress.setText(address);
        tvAddress.setTextSize(14);

        item.addView(tvName);
        item.addView(tvPhone);
        item.addView(tvAddress);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, 0, 0, 20);

        layoutAddresses.addView(item, params);
    }
}
