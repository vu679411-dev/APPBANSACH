package com.example.bansachtructuyen;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.example.bansachtructuyen.data.OrderDAO;
import java.util.ArrayList;
import java.util.List;

public class AdminOrderActivity extends AppCompatActivity {

    ListView lvOrders;
    OrderDAO orderDAO;
    List<String> orderData;
    List<Integer> orderIds;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_history); // Tái sử dụng layout lịch sử

        lvOrders = findViewById(R.id.lvOrders);
        orderDAO = new OrderDAO(this);
        orderData = new ArrayList<>();
        orderIds = new ArrayList<>();

        loadAllOrders();

        // Bấm vào đơn để đổi trạng thái
        lvOrders.setOnItemClickListener((parent, view, position, id) -> {
            int selectedOrderId = orderIds.get(position);
            showUpdateStatusDialog(selectedOrderId);
        });
    }

    private void loadAllOrders() {
        Cursor cursor = orderDAO.getAllOrders(); // Hàm mới thêm ở Bước 1
        orderData.clear();
        orderIds.clear();

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(0);
                String user = cursor.getString(1);
                String status = cursor.getString(5);
                double total = cursor.getDouble(3);

                orderIds.add(id);
                orderData.add("Đơn #" + id + " | " + user + "\nTT: " + status + " | Giá: " + total);
            } while (cursor.moveToNext());
        }
        cursor.close();

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, orderData);
        lvOrders.setAdapter(adapter);
    }

    private void showUpdateStatusDialog(int orderId) {
        String[] statuses = {"Đang xử lý", "Đang đóng gói", "Đang giao hàng", "Hoàn thành", "Hủy"};

        new AlertDialog.Builder(this)
                .setTitle("Cập nhật trạng thái Đơn #" + orderId)
                .setItems(statuses, (dialog, which) -> {
                    String newStatus = statuses[which];
                    orderDAO.updateOrderStatus(orderId, newStatus); // Hàm mới thêm ở Bước 1
                    loadAllOrders();
                    Toast.makeText(this, "Đã cập nhật: " + newStatus, Toast.LENGTH_SHORT).show();
                })
                .show();
    }
}