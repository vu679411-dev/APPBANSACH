package com.example.bansachtructuyen;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bansachtructuyen.adapter.CartAdapter;
import com.example.bansachtructuyen.model.Book;
import com.example.bansachtructuyen.utils.CartManager;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class CartActivity extends AppCompatActivity {

    private RecyclerView rvCart;
    private TextView tvTotal;
    private Button btnCheckout;
    private ImageView ivBack;

    private CartAdapter adapter;
    private CartManager cartManager;
    private List<Book> cartList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        initViews();

        // 1. Khởi tạo CartManager
        cartManager = new CartManager(this);

        // 2. Lấy tham chiếu đến danh sách static (QUAN TRỌNG)
        // Lúc này cartList trỏ thẳng vào dữ liệu gốc
        cartList = cartManager.getCart();

        setupRecyclerView();
        updateTotal();
        handleEvents();
    }

    private void initViews() {
        rvCart = findViewById(R.id.rvCart);
        tvTotal = findViewById(R.id.tvTotal);
        btnCheckout = findViewById(R.id.btnCheckout);
        ivBack = findViewById(R.id.ivBack);
    }

    private void setupRecyclerView() {
        rvCart.setLayoutManager(new LinearLayoutManager(this));

        // Khởi tạo Adapter
        adapter = new CartAdapter(this, cartList, () -> {
            // Khi Adapter báo có thay đổi (tăng/giảm/xóa), tính lại tiền
            updateTotal();
        });

        rvCart.setAdapter(adapter);
    }

    private void handleEvents() {
        ivBack.setOnClickListener(v -> finish());

        btnCheckout.setOnClickListener(v -> {
            if (cartList == null || cartList.isEmpty()) {
                Toast.makeText(this, "Giỏ hàng đang trống!", Toast.LENGTH_SHORT).show();
            } else {
                Intent intent = new Intent(CartActivity.this, CheckoutActivity.class);
                startActivity(intent);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // 🔥 SỬA LỖI TẠI ĐÂY:
        // Tuyệt đối KHÔNG dùng cartList.clear() vì nó sẽ xóa luôn dữ liệu gốc (do dùng static)
        // Chỉ cần báo Adapter cập nhật lại giao diện là đủ.

        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
        updateTotal();
    }

    private void updateTotal() {
        double total = 0;
        if (cartList != null && !cartList.isEmpty()) {
            for (Book book : cartList) {
                // Tính tiền: Giá * Số lượng
                total += (book.getPrice() * book.getQuantityInCart());
            }
            btnCheckout.setEnabled(true);
            btnCheckout.setAlpha(1.0f);
        } else {
            btnCheckout.setEnabled(false);
            btnCheckout.setAlpha(0.5f);
        }

        // Format tiền Việt Nam
        NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));
        tvTotal.setText("Tổng: " + currencyFormat.format(total));
    }
}