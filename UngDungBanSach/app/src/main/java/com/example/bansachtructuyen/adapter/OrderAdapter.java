package com.example.bansachtructuyen.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;

import com.example.bansachtructuyen.CartActivity;
import com.example.bansachtructuyen.R;
import com.example.bansachtructuyen.data.OrderDAO;
import com.example.bansachtructuyen.model.Book;
import com.example.bansachtructuyen.utils.AccountStorage;
import com.example.bansachtructuyen.utils.CartManager;

import java.util.List;

public class OrderAdapter extends ArrayAdapter<OrderAdapter.OrderItem> {

    private Context context;
    private OrderDAO orderDAO;

    // Class nội bộ để chứa dữ liệu 1 dòng đơn hàng
    public static class OrderItem {
        public int id;
        public String date;
        public String status;
        public String total;

        public OrderItem(int id, String date, String status, String total) {
            this.id = id;
            this.date = date;
            this.status = status;
            this.total = total;
        }
    }

    public OrderAdapter(@NonNull Context context, List<OrderItem> orders) {
        super(context, 0, orders);
        this.context = context;
        this.orderDAO = new OrderDAO(context);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            // Dùng layout item_order_history (đã có nút bấm)
            convertView = LayoutInflater.from(context).inflate(R.layout.item_order_history, parent, false);
        }

        OrderItem item = getItem(position);

        TextView tvOrderId = convertView.findViewById(R.id.tvOrderId);
        TextView tvStatus = convertView.findViewById(R.id.tvStatus);
        TextView tvDate = convertView.findViewById(R.id.tvDate);
        TextView tvTotal = convertView.findViewById(R.id.tvTotal);
        Button btnRebuy = convertView.findViewById(R.id.btnRebuy);
        Button btnRate = convertView.findViewById(R.id.btnRate);

        if (item != null) {
            tvOrderId.setText("Đơn #" + item.id);
            tvStatus.setText(item.status);
            tvDate.setText(item.date);
            tvTotal.setText(item.total);

            // Chỉ hiện nút Đánh giá khi đơn "Hoàn thành"
            if ("Hoàn thành".equalsIgnoreCase(item.status)) {
                btnRate.setVisibility(View.VISIBLE);
            } else {
                btnRate.setVisibility(View.GONE);
            }

            // --- SỰ KIỆN NÚT MUA LẠI ---
            btnRebuy.setOnClickListener(v -> {
                List<Book> books = orderDAO.getBooksInOrder(item.id);
                CartManager cartManager = new CartManager(context);
                for (Book b : books) {
                    cartManager.addToCart(b);
                }
                Toast.makeText(context, "Đã thêm vào giỏ hàng!", Toast.LENGTH_SHORT).show();
                context.startActivity(new Intent(context, CartActivity.class));
            });

            // --- SỰ KIỆN NÚT ĐÁNH GIÁ ---
            btnRate.setOnClickListener(v -> showRatingDialog(item.id));
        }

        return convertView;
    }

    private void showRatingDialog(int orderId) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        // Cần file dialog_rating.xml (chứa RatingBar + EditText)
        View view = LayoutInflater.from(context).inflate(R.layout.dialog_rating, null);

        RatingBar ratingBar = view.findViewById(R.id.ratingBar);
        EditText edtComment = view.findViewById(R.id.edtComment);

        builder.setView(view)
                .setTitle("Đánh giá đơn #" + orderId)
                .setPositiveButton("Gửi", (dialog, which) -> {
                    float stars = ratingBar.getRating();
                    String comment = edtComment.getText().toString();
                    String username = AccountStorage.getCurrentUser(context);

                    // Lưu review cho các sách trong đơn
                    List<Book> books = orderDAO.getBooksInOrder(orderId);
                    for(Book b : books) {
                        orderDAO.addReview(b.getId(), username, stars, comment);
                    }
                    Toast.makeText(context, "Cảm ơn đánh giá của bạn!", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Hủy", null)
                .show();
    }
}