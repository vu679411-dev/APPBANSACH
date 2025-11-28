package com.example.bansachtructuyen;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import com.example.bansachtructuyen.utils.AccountStorage;

public class AdminActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        // 1. Xử lý nút Quản lý Sách
        View btnManageBooks = findViewById(R.id.cardManageBooks);
        if (btnManageBooks != null) {
            btnManageBooks.setOnClickListener(v -> {
                // Chuyển sang trang Quản lý sách
                startActivity(new Intent(AdminActivity.this, AdminBookActivity.class));
            });
        }

        // 2. Xử lý nút Quản lý Đơn hàng
        View btnManageOrders = findViewById(R.id.cardManageOrders);
        if (btnManageOrders != null) {
            btnManageOrders.setOnClickListener(v -> {
                // Chuyển sang trang Quản lý đơn hàng
                startActivity(new Intent(AdminActivity.this, AdminOrderActivity.class));
            });
        }

        // 3. Xử lý Đăng xuất
        View btnLogout = findViewById(R.id.btnLogout);
        if (btnLogout != null) {
            btnLogout.setOnClickListener(v -> {
                AccountStorage.clear(this);
                Intent intent = new Intent(this, LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            });
            //

// Tìm CardView thay vì Button
            findViewById(R.id.cardStatistic).setOnClickListener(v -> {
                startActivity(new Intent(AdminActivity.this, StatisticActivity.class));
            });
            findViewById(R.id.cardManageReviews).setOnClickListener(v -> {
                startActivity(new Intent(AdminActivity.this, AdminReviewActivity.class));
            });
            // 5. 🔥 Quản lý Voucher (Mới)
            findViewById(R.id.cardManageVouchers).setOnClickListener(v -> {
                startActivity(new Intent(AdminActivity.this, AdminVoucherActivity.class));
            });
        }
    }
}