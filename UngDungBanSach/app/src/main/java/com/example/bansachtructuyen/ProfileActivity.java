package com.example.bansachtructuyen;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.bansachtructuyen.data.OrderDAO;
import com.example.bansachtructuyen.utils.AccountStorage;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class ProfileActivity extends AppCompatActivity {

    private OrderDAO orderDAO;
    private String currentUser;

    // Khai báo các TextView badge (chấm đỏ)
    private TextView badgeWaitConfirm, badgeWaitPickup, badgeWaitDelivery, badgeReview;

    // BottomNavigationView
    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        orderDAO = new OrderDAO(this);
        currentUser = AccountStorage.getCurrentUser(this);

        initViews();
        handleEvents();
        setupBottomNavigation();
    }

    private void initViews() {
        // Hiển thị tên người dùng
        TextView tvUsername = findViewById(R.id.tvUsername);
        tvUsername.setText(currentUser != null && !currentUser.isEmpty() ? currentUser : "Khách");

        // Ánh xạ Badge (Chấm đỏ)
        badgeWaitConfirm = findViewById(R.id.badgeWaitConfirm);
        badgeWaitPickup = findViewById(R.id.badgeWaitPickup);
        badgeWaitDelivery = findViewById(R.id.badgeWaitDelivery);
        badgeReview = findViewById(R.id.badgeReview);

        // BottomNavigationView
        bottomNavigationView = findViewById(R.id.bottomNav);
    }

    private void handleEvents() {
        // Cài đặt sự kiện click cho các nút trên profile
        findViewById(R.id.btnSetting).setOnClickListener(v ->
                startActivity(new Intent(this, SettingActivity.class)));

        findViewById(R.id.tvHistory).setOnClickListener(v -> openOrderHistory("")); // Tất cả

        findViewById(R.id.btnWaitConfirm).setOnClickListener(v -> openOrderHistory("Đang xử lý"));
        findViewById(R.id.btnWaitPickup).setOnClickListener(v -> openOrderHistory("Đang đóng gói"));
        findViewById(R.id.btnWaitDelivery).setOnClickListener(v -> openOrderHistory("Đang giao hàng"));
        findViewById(R.id.btnReview).setOnClickListener(v -> openOrderHistory("Hoàn thành"));

        findViewById(R.id.layoutVoucher).setOnClickListener(v ->
                startActivity(new Intent(this, VoucherActivity.class)));
        findViewById(R.id.layoutMembership).setOnClickListener(v ->
                startActivity(new Intent(this, MembershipActivity.class)));
        findViewById(R.id.layoutRebuy).setOnClickListener(v ->
                startActivity(new Intent(this, OrderHistoryActivity.class))); // Mua lại -> tất cả
    }

    private void openOrderHistory(String status) {
        Intent intent = new Intent(this, OrderHistoryActivity.class);
        intent.putExtra("STATUS_FILTER", status);
        startActivity(intent);
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateBadges();
    }

    // 🔥 HÀM CẬP NHẬT SỐ LƯỢNG (BADGE)
    private void updateBadges() {
        if (currentUser == null) return;

        int countConfirm = orderDAO.getCountByStatus(currentUser, "Đang xử lý");
        int countPickup = orderDAO.getCountByStatus(currentUser, "Đang đóng gói");
        int countDelivery = orderDAO.getCountByStatus(currentUser, "Đang giao hàng");
        int countReview = orderDAO.getCountByStatus(currentUser, "Hoàn thành");

        showBadge(badgeWaitConfirm, countConfirm);
        showBadge(badgeWaitPickup, countPickup);
        showBadge(badgeWaitDelivery, countDelivery);
        showBadge(badgeReview, countReview);
    }

    private void showBadge(TextView badge, int count) {
        if (badge != null) {
            if (count > 0) {
                badge.setText(String.valueOf(count));
                badge.setVisibility(View.VISIBLE);
            } else {
                badge.setVisibility(View.GONE);
            }
        }
    }

    // 🔥 Cài đặt BottomNavigationView
    private void setupBottomNavigation() {
        if (bottomNavigationView == null) return;

        // Chọn mục mặc định là Profile
        bottomNavigationView.setSelectedItemId(R.id.nav_profile);

        bottomNavigationView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_home) {
                startActivity(new Intent(ProfileActivity.this, MainActivity.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            } else if (id == R.id.nav_notify) {
                startActivity(new Intent(ProfileActivity.this, NotifyActivity.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            } else if (id == R.id.nav_profile) {
                // Đang ở Profile, không làm gì
                return true;
            }
            return false;
        });
    }

}
