package com.example.bansachtructuyen;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.bansachtructuyen.model.Book;
import com.example.bansachtructuyen.utils.CartManager;

public class BookDetailActivity extends AppCompatActivity {

    private TextView tvBookTitle, tvBookAuthor, tvBookPrice, tvBookDesc;
    private ImageView ivBookImage, ivBack;
    private Button btnAddToCart, btnViewCart;
    private CartManager cartManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_book_detail);

        // Ánh xạ View
        ivBack = findViewById(R.id.ivBack);
        tvBookTitle = findViewById(R.id.tvBookTitle);
        tvBookAuthor = findViewById(R.id.tvBookAuthor);
        tvBookPrice = findViewById(R.id.tvBookPrice);
        tvBookDesc = findViewById(R.id.tvBookDesc);
        ivBookImage = findViewById(R.id.ivBookImage);
        btnAddToCart = findViewById(R.id.btnAddToCart);
        btnViewCart = findViewById(R.id.btnViewCart);

        cartManager = new CartManager(this);

        // Lấy sách từ Intent
        Book book = (Book) getIntent().getSerializableExtra("book");
        if (book == null) {
            Toast.makeText(this, "Không tìm thấy sách!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Hiển thị thông tin sách
        tvBookTitle.setText(book.getTitle());
        tvBookAuthor.setText("Tác giả: " + book.getAuthor());
        tvBookPrice.setText(String.format("%,.0f đ", book.getPrice()));
        tvBookDesc.setText(book.getDescription());

        // Hiển thị ảnh sách
        // Hiển thị ảnh sách
        // Hiển thị ảnh sách
        String imagePath = (book.getImagePath() != null) ? book.getImagePath().trim() : "";
        if (!imagePath.isEmpty()) {
            if (imagePath.startsWith("http")) {
                Glide.with(this).load(imagePath)
                        .placeholder(R.drawable.ic_book_placeholder)
                        .error(R.drawable.ic_book_placeholder)
                        .into(ivBookImage);
            } else {
                // Tải ảnh trong drawable qua tên
                int resId = getResources().getIdentifier(imagePath, "drawable", getPackageName());
                if (resId != 0) {
                    Glide.with(this).load(resId).into(ivBookImage);
                } else {
                    ivBookImage.setImageResource(R.drawable.ic_book_placeholder);
                }
            }
        } else {
            ivBookImage.setImageResource(R.drawable.ic_book_placeholder);
        }



        // Nút quay lại
        ivBack.setOnClickListener(v -> finish());

        // Thêm sách vào giỏ
        btnAddToCart.setOnClickListener(v -> {
            cartManager.addToCart(book);
            Toast.makeText(this, "Đã thêm sách vào giỏ!", Toast.LENGTH_SHORT).show();
        });

        // Xem giỏ hàng
        btnViewCart.setOnClickListener(v -> {
            Intent intent = new Intent(BookDetailActivity.this, CartActivity.class);
            startActivity(intent);
        });
    }
}
