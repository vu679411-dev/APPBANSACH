package com.example.bansachtructuyen;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView; // Thêm import
import androidx.appcompat.app.AppCompatActivity;
import com.example.bansachtructuyen.adapter.VoucherUserAdapter; // Import Adapter mới
import com.example.bansachtructuyen.data.VoucherDAO;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class VoucherActivity extends AppCompatActivity {

    ListView lvVouchers;
    VoucherDAO voucherDAO;
    List<Map<String, String>> listData;
    VoucherUserAdapter adapter; // Dùng Adapter mới

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_voucher);

        lvVouchers = findViewById(R.id.lvVouchers);
        ImageView btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) btnBack.setOnClickListener(v -> finish());

        voucherDAO = new VoucherDAO(this);
        listData = new ArrayList<>();

        loadVouchers();

        // Xử lý chọn
        lvVouchers.setOnItemClickListener((parent, view, position, id) -> {
            Map<String, String> selected = listData.get(position);

            Intent intent = new Intent();
            intent.putExtra("VOUCHER_CODE", selected.get("code"));
            intent.putExtra("DISCOUNT_VALUE", Double.parseDouble(selected.get("discount")));

            setResult(RESULT_OK, intent);
            finish();
        });
    }

    private void loadVouchers() {
        listData = voucherDAO.getAllVouchers();

        // SỬ DỤNG ADAPTER MỚI
        if (listData != null && !listData.isEmpty()) {
            adapter = new VoucherUserAdapter(this, listData);
            lvVouchers.setAdapter(adapter);
            lvVouchers.setBackgroundColor(0xFFEEEEEE); // Màu nền xám nhẹ để nổi bật voucher trắng
        } else {
            // Nếu không có voucher, có thể hiện thông báo (Tùy chọn)
            // Toast.makeText(this, "Chưa có mã giảm giá nào", Toast.LENGTH_SHORT).show();
        }
    }
}