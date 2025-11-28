package com.example.bansachtructuyen.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;

import com.example.bansachtructuyen.R;
import com.example.bansachtructuyen.data.OrderDAO;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class AdminOrderAdapter extends ArrayAdapter<AdminOrderAdapter.OrderItem> {

    private Context context;
    private OrderDAO orderDAO;
    private List<OrderItem> orderList;

    // Class nội bộ để chứa dữ liệu 1 dòng đơn hàng
    public static class OrderItem {
        public int id;
        public String username;
        public String date;
        public double total;
        public String status;

        public OrderItem(int id, String username, String date, double total, String status) {
            this.id = id;
            this.username = username;
            this.date = date;
            this.total = total;
            this.status = status;
        }
    }

    public AdminOrderAdapter(@NonNull Context context, List<OrderItem> list) {
        super(context, 0, list);
        this.context = context;
        this.orderList = list;
        this.orderDAO = new OrderDAO(context);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_admin_order, parent, false);
        }

        OrderItem item = getItem(position);

        TextView tvOrderId = convertView.findViewById(R.id.tvOrderId);
        TextView tvStatus = convertView.findViewById(R.id.tvStatus);
        TextView tvUsername = convertView.findViewById(R.id.tvUsername);
        TextView tvDate = convertView.findViewById(R.id.tvDate);
        TextView tvTotal = convertView.findViewById(R.id.tvTotal);
        Button btnUpdate = convertView.findViewById(R.id.btnUpdateStatus);

        if (item != null) {
            tvOrderId.setText("Đơn #" + item.id);
            tvStatus.setText(item.status);
            tvUsername.setText("Khách: " + item.username);
            tvDate.setText(item.date);

            NumberFormat formatter = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));
            tvTotal.setText(formatter.format(item.total));

            // Xử lý nút cập nhật trạng thái
            btnUpdate.setOnClickListener(v -> showUpdateDialog(item));
        }

        return convertView;
    }

    private void showUpdateDialog(OrderItem item) {
        String[] statuses = {"Đang xử lý", "Đang đóng gói", "Đang giao hàng", "Hoàn thành", "Đã hủy"};

        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle("Cập nhật trạng thái đơn #" + item.id);
        builder.setItems(statuses, (dialog, which) -> {
            String newStatus = statuses[which];

            boolean success = orderDAO.updateOrderStatus(item.id, newStatus);
            if (success) {
                item.status = newStatus;
                notifyDataSetChanged();
                Toast.makeText(context, "Đã cập nhật: " + newStatus, Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(context, "Lỗi cập nhật!", Toast.LENGTH_SHORT).show();
            }
        });
        builder.show();
    }
}