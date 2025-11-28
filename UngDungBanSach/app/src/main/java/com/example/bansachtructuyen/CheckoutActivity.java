package com.example.bansachtructuyen;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.bansachtructuyen.data.DBHelper;
import com.example.bansachtructuyen.data.OrderDAO;
import com.example.bansachtructuyen.model.Book;
import com.example.bansachtructuyen.utils.AccountStorage;
import com.example.bansachtructuyen.utils.CartManager;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class CheckoutActivity extends AppCompatActivity {

    // Khai báo View
    private EditText edtAddress;
    private TextView tvOrderSummary, tvTotalPayment, tvVoucherSelected, tvDiscountAmount, tvSubTotal;
    private Button btnConfirmOrder;
    private ImageView ivBack;
    private LinearLayout layoutVoucher;

    // Dữ liệu
    private CartManager cartManager;
    private OrderDAO orderDAO;
    private List<Book> cartList;

    // Biến tính tiền
    private double subTotal = 0;    // Tiền hàng
    private double discount = 0;    // Tiền giảm
    private double finalTotal = 0;  // Tổng thanh toán

    private static final int REQUEST_CODE_VOUCHER = 999;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkout);

        try {
            initViews();

            DBHelper dbHelper = new DBHelper(this);
            String savedAddress = dbHelper.getLastAddress();
            if (savedAddress != null && !savedAddress.isEmpty()) {
                edtAddress.setText(savedAddress);
            }

            cartManager = new CartManager(this);
            orderDAO = new OrderDAO(this);
            cartList = cartManager.getCart();

            if (cartList == null || cartList.isEmpty()) {
                Toast.makeText(this, "Giỏ hàng trống!", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }

            calculateSubTotal();
            updateUI();
            handleEvents();

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Lỗi: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void initViews() {
        edtAddress = findViewById(R.id.edtAddress);
        tvOrderSummary = findViewById(R.id.tvOrderSummary);
        tvTotalPayment = findViewById(R.id.tvTotalPayment);
        tvVoucherSelected = findViewById(R.id.tvVoucherSelected);
        tvDiscountAmount = findViewById(R.id.tvDiscountAmount);
        tvSubTotal = findViewById(R.id.tvSubTotal);
        btnConfirmOrder = findViewById(R.id.btnConfirmOrder);
        ivBack = findViewById(R.id.ivBack);
        layoutVoucher = findViewById(R.id.layoutVoucher);
    }

    private void calculateSubTotal() {
        subTotal = 0;
        StringBuilder summary = new StringBuilder();
        for (Book b : cartList) {
            int qty = b.getQuantityInCart() > 0 ? b.getQuantityInCart() : 1;
            summary.append("• ").append(b.getTitle()).append(" (x").append(qty).append(")\n");
            subTotal += (b.getPrice() * qty);
        }
        tvOrderSummary.setText(summary.toString());
    }

    private void updateUI() {
        finalTotal = subTotal - discount;
        if (finalTotal < 0) finalTotal = 0;

        tvSubTotal.setText(formatPrice(subTotal));
        tvDiscountAmount.setText("-" + formatPrice(discount));
        tvTotalPayment.setText(formatPrice(finalTotal));
    }

    private void handleEvents() {
        ivBack.setOnClickListener(v -> finish());

        layoutVoucher.setOnClickListener(v -> {
            Intent intent = new Intent(CheckoutActivity.this, VoucherActivity.class);
            startActivityForResult(intent, REQUEST_CODE_VOUCHER);
        });

        btnConfirmOrder.setOnClickListener(v -> {
            try {
                String address = edtAddress.getText().toString().trim();
                if (address.isEmpty()) {
                    Toast.makeText(this, "Nhập địa chỉ nhận hàng!", Toast.LENGTH_SHORT).show();
                    edtAddress.requestFocus();
                    return;
                }

                String username = AccountStorage.getCurrentUser(this);
                if (username == null || username.isEmpty()) username = "Khách";

                long orderId = orderDAO.addOrder(username, cartList, finalTotal, address);

                if (orderId > 0) {
                    cartManager.clearCart();
                    showSuccessDialog(orderId);
                } else {
                    Toast.makeText(this, "Lỗi tạo đơn hàng!", Toast.LENGTH_SHORT).show();
                }
            } catch (Exception e) {
                Toast.makeText(this, "Lỗi đặt hàng: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    // 🔥 ĐOẠN ĐÃ SỬA: Nhận dữ liệu Voucher chuẩn hơn
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_CODE_VOUCHER && resultCode == RESULT_OK && data != null) {
            // Lấy dữ liệu với key chuẩn (khớp với file VoucherActivity ở bài trước)
            String code = data.getStringExtra("VOUCHER_CODE"); // Sửa từ VOUCHER_NAME thành VOUCHER_CODE
            double value = data.getDoubleExtra("DISCOUNT_VALUE", 0);

            // Cập nhật
            this.discount = value;
            tvVoucherSelected.setText("Mã: " + code);

            // Đặt màu chữ (Dùng mã màu Hex cho an toàn)
            tvVoucherSelected.setTextColor(android.graphics.Color.parseColor("#FF5722")); // Màu cam đậm

            updateUI(); // Tính lại tiền
            Toast.makeText(this, "Đã áp dụng mã: " + code, Toast.LENGTH_SHORT).show();
        }
    }

    private void showSuccessDialog(long orderId) {
        new AlertDialog.Builder(this)
                .setTitle("🎉 Đặt hàng thành công!")
                .setMessage("Mã đơn hàng: #" + orderId + "\nTổng tiền: " + formatPrice(finalTotal))
                .setCancelable(false)
                .setPositiveButton("Về trang chủ", (dialog, which) -> {
                    Intent intent = new Intent(CheckoutActivity.this, MainActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    finish();
                })
                .show();
    }

    private String formatPrice(double price) {
        return NumberFormat.getCurrencyInstance(new Locale("vi", "VN")).format(price);
    }
}