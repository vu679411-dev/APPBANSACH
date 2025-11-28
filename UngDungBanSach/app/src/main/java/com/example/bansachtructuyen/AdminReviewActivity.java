package com.example.bansachtructuyen;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.bansachtructuyen.adapter.AdminReviewAdapter;
import com.example.bansachtructuyen.data.OrderDAO;
import java.util.ArrayList;
import java.util.List;

public class AdminReviewActivity extends AppCompatActivity {

    ListView lvReviews;
    OrderDAO orderDAO;
    List<AdminReviewAdapter.ReviewItem> list;
    AdminReviewAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 1. SỬA: Trỏ vào đúng file giao diện mới tạo
        setContentView(R.layout.activity_admin_review);

        ImageView btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        // 2. SỬA: Tìm đúng ID lvReviews (không dùng lvVouchers nữa)
        lvReviews = findViewById(R.id.lvReviews);

        orderDAO = new OrderDAO(this);
        list = new ArrayList<>();

        loadReviews();
    }

    private void loadReviews() {
        Cursor cursor = orderDAO.getAllReviews();
        list.clear();
        if (cursor != null && cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(0);
                String username = cursor.getString(2);
                float rating = cursor.getFloat(3);
                String comment = cursor.getString(4);
                String date = cursor.getString(5);
                String bookTitle = cursor.getString(6);

                list.add(new AdminReviewAdapter.ReviewItem(id, username, bookTitle, rating, comment, date));
            } while (cursor.moveToNext());
            cursor.close();
        }

        if (list.isEmpty()) {
            Toast.makeText(this, "Chưa có đánh giá nào!", Toast.LENGTH_SHORT).show();
        }

        adapter = new AdminReviewAdapter(this, list);
        lvReviews.setAdapter(adapter);
    }
}