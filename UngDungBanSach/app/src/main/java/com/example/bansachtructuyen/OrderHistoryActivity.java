package com.example.bansachtructuyen;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.bansachtructuyen.adapter.OrderAdapter;
import com.example.bansachtructuyen.data.OrderDAO;
import com.example.bansachtructuyen.utils.AccountStorage;
import com.google.android.material.tabs.TabLayout;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class OrderHistoryActivity extends AppCompatActivity {

    ListView lvOrders;
    ImageView btnBack;
    TabLayout tabStatus;

    OrderDAO orderDAO;
    List<OrderAdapter.OrderItem> listData;
    OrderAdapter adapter;
    String currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_history);

        btnBack = findViewById(R.id.btnBack);
        lvOrders = findViewById(R.id.lvOrders);
        tabStatus = findViewById(R.id.tabStatus);

        btnBack.setOnClickListener(v -> finish());

        orderDAO = new OrderDAO(this);
        listData = new ArrayList<>();
        currentUser = AccountStorage.getCurrentUser(this);

        // 1. Thiết lập các Tab
        setupTabs();

        // 2. Kiểm tra xem User bấm từ nút nào bên Profile để chọn đúng Tab
        String statusFilter = getIntent().getStringExtra("STATUS_FILTER");

        if (statusFilter != null && !statusFilter.isEmpty()) {
            if (statusFilter.equals("Đang xử lý")) {
                tabStatus.getTabAt(1).select(); // Tab Chờ xác nhận
            } else if (statusFilter.equals("Đang đóng gói")) {
                tabStatus.getTabAt(2).select(); // Tab Chờ lấy hàng
            } else if (statusFilter.equals("Đang giao hàng")) {
                tabStatus.getTabAt(3).select(); // Tab Chờ giao
            } else if (statusFilter.equals("Hoàn thành")) {
                tabStatus.getTabAt(4).select(); // Tab Đánh giá
            }
            loadOrders(statusFilter);
        } else {
            loadOrders(""); // Mặc định load Tab "Tất cả"
        }
    }

    // 🔥 TẠO CÁC TAB RIÊNG BIỆT TẠI ĐÂY
    private void setupTabs() {
        // Lấy số lượng để hiện lên tiêu đề Tab
        int c1 = orderDAO.getCountByStatus(currentUser, "Đang xử lý");
        int c2 = orderDAO.getCountByStatus(currentUser, "Đang đóng gói");
        int c3 = orderDAO.getCountByStatus(currentUser, "Đang giao hàng");
        int c4 = orderDAO.getCountByStatus(currentUser, "Hoàn thành");

        // Thêm 5 Tab rõ ràng
        tabStatus.addTab(tabStatus.newTab().setText("Tất cả")); // Index 0

        tabStatus.addTab(tabStatus.newTab().setText("Chờ xác nhận" + (c1 > 0 ? " (" + c1 + ")" : ""))); // Index 1

        tabStatus.addTab(tabStatus.newTab().setText("Chờ lấy hàng" + (c2 > 0 ? " (" + c2 + ")" : ""))); // Index 2

        tabStatus.addTab(tabStatus.newTab().setText("Đang giao" + (c3 > 0 ? " (" + c3 + ")" : "")));    // Index 3

        tabStatus.addTab(tabStatus.newTab().setText("Đánh giá" + (c4 > 0 ? " (" + c4 + ")" : "")));     // Index 4

        // Xử lý sự kiện bấm Tab
        tabStatus.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                int position = tab.getPosition();
                switch (position) {
                    case 0: loadOrders(""); break;              // Tất cả
                    case 1: loadOrders("Đang xử lý"); break;    // Chờ xác nhận
                    case 2: loadOrders("Đang đóng gói"); break; // Chờ lấy hàng
                    case 3: loadOrders("Đang giao hàng"); break;// Chờ giao
                    case 4: loadOrders("Hoàn thành"); break;    // Đánh giá
                }
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    private void loadOrders(String statusFilter) {
        Cursor cursor = orderDAO.getOrdersCursor(currentUser, statusFilter);

        listData.clear();
        if (cursor != null && cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(0);
                String date = cursor.getString(2);
                double total = cursor.getDouble(3);
                String status = cursor.getString(5);

                String priceStr = NumberFormat.getCurrencyInstance(new Locale("vi", "VN")).format(total);
                listData.add(new OrderAdapter.OrderItem(id, date, status, priceStr));

            } while (cursor.moveToNext());
            cursor.close();
        }

        if (adapter == null) {
            adapter = new OrderAdapter(this, listData);
            lvOrders.setAdapter(adapter);
        } else {
            adapter.notifyDataSetChanged();
        }
    }
}