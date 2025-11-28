package com.example.bansachtructuyen;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.bansachtructuyen.data.DBHelper;
import com.example.bansachtructuyen.utils.AccountStorage;

import java.text.NumberFormat;
import java.util.Locale;

public class MembershipActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_membership);

        try {
            // 1. Xử lý nút QUAY LẠI
            ImageView btnBack = findViewById(R.id.btnBack);
            btnBack.setOnClickListener(v -> finish());

            // 2. Ánh xạ view
            TextView tvRank = findViewById(R.id.tvRank);
            TextView tvTotalSpent = findViewById(R.id.tvTotalSpent);
            ProgressBar progressBar = findViewById(R.id.progressBar);

            // 3. Tính toán tiền (Có bắt lỗi Database)
            double totalSpent = calculateTotalSpent();

            // 4. Hiển thị tiền
            String money = NumberFormat.getCurrencyInstance(new Locale("vi", "VN")).format(totalSpent);
            tvTotalSpent.setText("Tổng chi tiêu: " + money);

            // 5. Logic xếp hạng
            if (totalSpent < 200000) {
                tvRank.setText("THÀNH VIÊN BẠC");
                tvRank.setTextColor(0xFF9E9E9E); // Xám
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
                    progressBar.setProgressTintList(android.content.res.ColorStateList.valueOf(0xFF9E9E9E));
                }
                progressBar.setMax(200000);
            } else if (totalSpent < 1000000) {
                tvRank.setText("THÀNH VIÊN VÀNG");
                tvRank.setTextColor(0xFFFFD700); // Vàng
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
                    progressBar.setProgressTintList(android.content.res.ColorStateList.valueOf(0xFFFFD700));
                }
                progressBar.setMax(1000000);
            } else {
                tvRank.setText("THÀNH VIÊN KIM CƯƠNG");
                tvRank.setTextColor(0xFF00BCD4); // Xanh ngọc
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
                    progressBar.setProgressTintList(android.content.res.ColorStateList.valueOf(0xFF00BCD4));
                }
                progressBar.setMax((int) totalSpent + 500000);
            }

            progressBar.setProgress((int) totalSpent);

        } catch (Exception e) {
            // ⚠️ QUAN TRỌNG: Nếu lỗi, hiện thông báo chứ không hiện màn hình trắng
            e.printStackTrace();
            Toast.makeText(this, "Lỗi hiển thị: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private double calculateTotalSpent() {
        double total = 0;
        SQLiteDatabase db = null;
        Cursor cursor = null;
        try {
            DBHelper dbHelper = new DBHelper(this);
            db = dbHelper.getReadableDatabase();
            String user = AccountStorage.getCurrentUser(this);

            if (user == null) user = ""; // Tránh lỗi null user

            // Kiểm tra xem bảng Orders có tồn tại không (để tránh crash)
            cursor = db.rawQuery("SELECT name FROM sqlite_master WHERE type='table' AND name='Orders'", null);
            if (cursor.getCount() > 0) {
                cursor.close();
                // Nếu bảng tồn tại mới truy vấn
                cursor = db.rawQuery("SELECT SUM(total_price) FROM Orders WHERE username = ?", new String[]{user});
                if (cursor.moveToFirst()) {
                    total = cursor.getDouble(0);
                }
            }
        } catch (Exception e) {
            e.printStackTrace(); // Nếu lỗi DB thì trả về 0
        } finally {
            if (cursor != null) cursor.close();
            if (db != null) db.close();
        }
        return total;
    }
}