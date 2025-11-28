package com.example.bansachtructuyen;

import android.content.Intent;
import android.database.Cursor; // ✅ Import Cursor
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import com.example.bansachtructuyen.data.OrderDAO; // ✅ Import DAO

public class NotifyActivity extends AppCompatActivity {

    private LinearLayout layoutOrderUpdates;
    private TextView tvNoOrders;
    private BottomNavigationView bottomNav;
    ImageView ivCart;

    private OrderDAO orderDAO; // ✅ Khai báo DAO

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notify);

        initViews();

        // Khởi tạo Database
        orderDAO = new OrderDAO(this);

        // ✅ Thay thế dữ liệu giả bằng dữ liệu thật từ DB
        loadNotificationsFromDB();

        handleEvents();
    }

    private void initViews() {
        ivCart = findViewById(R.id.ivCart);
        layoutOrderUpdates = findViewById(R.id.layoutOrderUpdates);
        tvNoOrders = findViewById(R.id.tvNoOrders);
        bottomNav = findViewById(R.id.bottomNav);

        // Đặt item hiện tại được chọn
        bottomNav.setSelectedItemId(R.id.nav_notify);
    }

    // 🔥 HÀM MỚI: Load thông báo từ SQLite
    private void loadNotificationsFromDB() {
        // Xóa các view cũ trước khi load (tránh trùng lặp nếu reload)
        layoutOrderUpdates.removeAllViews();

        Cursor cursor = orderDAO.getNotifications();

        if (cursor != null && cursor.moveToFirst()) {
            tvNoOrders.setVisibility(View.GONE); // Ẩn dòng "Không có thông báo"

            do {
                // Lấy dữ liệu từ cột (Cần khớp thứ tự trong DBHelper)
                // 0: id, 1: title, 2: content, 3: date
                String title = cursor.getString(1);
                String content = cursor.getString(2);
                String time = cursor.getString(3);

                // Thêm vào giao diện (Dùng icon mặc định hoặc logic riêng)
                // Nếu bạn chưa có icon ic_package, có thể thay bằng android.R.drawable.ic_dialog_email
                addOrderNotification(android.R.drawable.ic_dialog_info, title, content, time);

            } while (cursor.moveToNext());

            cursor.close();
        } else {
            // Nếu không có dữ liệu
            tvNoOrders.setVisibility(View.VISIBLE);
        }
    }

    private void handleEvents() {
        ivCart.setOnClickListener(v -> startActivity(new Intent(NotifyActivity.this, CartActivity.class)));

        // Xử lý click BottomNavigationView (Giữ nguyên code của bạn)
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_home) {
                startActivity(new Intent(NotifyActivity.this, MainActivity.class));
                overridePendingTransition(0, 0);
                return true;
            } else if (id == R.id.nav_notify) {
                return true;
            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(NotifyActivity.this, ProfileActivity.class));
                overridePendingTransition(0, 0);
                return true;
            }
            return false;
        });
    }

    /**
     * Thêm thông báo đơn hàng vào layout (Giữ nguyên logic inflate view của bạn)
     */
    private void addOrderNotification(int imageRes, String title, String content, String time) {
        // Cần đảm bảo file item_order_notify.xml đã tồn tại
        try {
            View itemView = LayoutInflater.from(this).inflate(R.layout.item_order_notify, layoutOrderUpdates, false);

            ImageView imgProduct = itemView.findViewById(R.id.imgProduct);
            TextView tvTitle = itemView.findViewById(R.id.tvOrderTitle);
            TextView tvContent = itemView.findViewById(R.id.tvOrderContent);
            TextView tvTime = itemView.findViewById(R.id.tvOrderTime);

            imgProduct.setImageResource(imageRes);
            tvTitle.setText(title);
            tvContent.setText(content);
            tvTime.setText(time);

            layoutOrderUpdates.addView(itemView);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Reload lại khi quay lại trang này (để cập nhật thông báo mới nếu có)
    @Override
    protected void onResume() {
        super.onResume();
        bottomNav.setSelectedItemId(R.id.nav_notify);
        loadNotificationsFromDB();
    }
}