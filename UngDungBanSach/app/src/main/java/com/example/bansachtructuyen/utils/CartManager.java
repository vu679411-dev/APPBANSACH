package com.example.bansachtructuyen.utils;

import android.content.Context;
import com.example.bansachtructuyen.model.Book;
import java.util.ArrayList;
import java.util.List;

public class CartManager {

    // 🔥 Dùng static để dữ liệu luôn đồng bộ giữa các màn hình
    // Khi bạn sửa số lượng ở CartActivity, biến này sẽ cập nhật theo
    private static List<Book> cartList = new ArrayList<>();

    public CartManager(Context context) {
        // Không cần SharedPreferences nữa
    }

    // Lấy danh sách giỏ hàng
    public List<Book> getCart() {
        return cartList;
    }

    // Thêm sách vào giỏ (Logic tự tăng số lượng)
    public void addToCart(Book book) {
        if (book == null) return;

        boolean exists = false;
        for (Book b : cartList) {
            // Kiểm tra trùng ID
            if (b.getId() == book.getId()) {
                // Nếu đã có -> Tăng số lượng lên 1
                b.setQuantityInCart(b.getQuantityInCart() + 1);
                exists = true;
                break;
            }
        }

        // Nếu chưa có -> Thêm mới vào danh sách
        if (!exists) {
            book.setQuantityInCart(1); // Đặt mặc định là 1
            cartList.add(book);
        }
    }

    // Xóa sách theo ID
    public void removeFromCart(Book book) {
        if (book == null) return;

        for (int i = 0; i < cartList.size(); i++) {
            if (cartList.get(i).getId() == book.getId()) {
                cartList.remove(i);
                break;
            }
        }
    }

    // Xóa sạch giỏ hàng (khi thanh toán xong)
    public void clearCart() {
        cartList.clear();
    }

    // Tính tổng tiền (Hàm tiện ích nếu cần dùng)
    public double getTotalPrice() {
        double total = 0;
        for (Book b : cartList) {
            total += (b.getPrice() * b.getQuantityInCart());
        }
        return total;
    }
}