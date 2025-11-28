package com.example.bansachtructuyen;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.bansachtructuyen.adapter.AdminOrderAdapter; // Dùng lại adapter của Admin
import com.example.bansachtructuyen.data.OrderDAO;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class StatisticActivity extends AppCompatActivity {

    TextView tvTotalRevenue, tvTotalOrders;
    ListView lvOrders;
    ImageView btnBack;
    OrderDAO orderDAO;
    AdminOrderAdapter adapter;
    List<AdminOrderAdapter.OrderItem> listData;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_statistic);

        initViews();
        orderDAO = new OrderDAO(this);

        // Gọi hàm tải dữ liệu
        loadStatistics();
    }

    private void initViews() {
        tvTotalRevenue = findViewById(R.id.tvTotalRevenue);
        tvTotalOrders = findViewById(R.id.tvTotalOrders);
        lvOrders = findViewById(R.id.lvRevenueOrders);
        btnBack = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(v -> finish());
    }

    private void loadStatistics() {
        // 1. Hiển thị tổng doanh thu
        double totalMoney = orderDAO.getTotalRevenue();
        String formattedMoney = NumberFormat.getCurrencyInstance(new Locale("vi", "VN")).format(totalMoney);
        tvTotalRevenue.setText(formattedMoney);

        // 2. Hiển thị tổng số đơn
        int totalCount = orderDAO.getSoldOrdersCount();
        tvTotalOrders.setText(String.valueOf(totalCount));

        // 3. Hiển thị danh sách chi tiết (Chỉ lấy đơn Hoàn thành)
        loadCompletedOrdersList();
    }

    private void loadCompletedOrdersList() {
        listData = new ArrayList<>();
        // Gọi hàm getOrdersCursor của bạn nhưng lọc theo trạng thái "Hoàn thành"
        // Lưu ý: Bạn cần dùng hàm getOrdersCursor đã viết ở bài trước, nhưng sửa tham số username thành null để lấy của tất cả mọi người
        // Tuy nhiên hàm cũ của bạn đang bắt buộc truyền username.
        // Nên ta sẽ dùng hàm getAllOrders() sau đó lọc bằng Java cho nhanh (hoặc viết hàm SQL mới).
        // Ở đây tôi dùng cách gọi getAllOrders và lọc tay:

        Cursor cursor = orderDAO.getAllOrders();
        if (cursor != null && cursor.moveToFirst()) {
            do {
                String status = cursor.getString(5); // Cột status

                // Chỉ lấy đơn Hoàn thành
                if ("Hoàn thành".equals(status)) {
                    int id = cursor.getInt(0);
                    String username = cursor.getString(1);
                    String date = cursor.getString(2);
                    double total = cursor.getDouble(3);

                    listData.add(new AdminOrderAdapter.OrderItem(id, username, date, total, status));
                }
            } while (cursor.moveToNext());
            cursor.close();
        }

        // Gán Adapter (Dùng lại AdminOrderAdapter đã có)
        adapter = new AdminOrderAdapter(this, listData);
        lvOrders.setAdapter(adapter);
    }
}