package com.example.bansachtructuyen.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.bansachtructuyen.model.Book;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class OrderDAO {

    private DBHelper dbHelper;

    public OrderDAO(Context context) {
        dbHelper = new DBHelper(context);
    }

    // 1. [USER] Thêm đơn hàng mới
    public long addOrder(String username, List<Book> cartList, double totalAmount, String address) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        long orderId = -1;

        try {
            db.beginTransaction();

            ContentValues cvOrder = new ContentValues();
            cvOrder.put("username", username);
            cvOrder.put("date", getDateTime());
            cvOrder.put("total_price", totalAmount);
            cvOrder.put("address", address);
            cvOrder.put("status", "Đang xử lý");

            orderId = db.insert("Orders", null, cvOrder);

            if (orderId > 0) {
                for (Book book : cartList) {
                    ContentValues cvDetail = new ContentValues();
                    cvDetail.put("order_id", orderId);
                    cvDetail.put("book_id", book.getId());
                    cvDetail.put("quantity", book.getQuantityInCart());
                    cvDetail.put("price", book.getPrice());

                    db.insert("OrderDetails", null, cvDetail);
                }
                db.setTransactionSuccessful();
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            db.endTransaction();
        }
        return orderId;
    }

    // 2. Lấy danh sách đơn hàng theo username
    public Cursor getOrdersCursor(String username, String statusFilter) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql;
        String[] args;

        if (statusFilter != null && !statusFilter.isEmpty()) {
            sql = "SELECT * FROM Orders WHERE username = ? AND status = ? ORDER BY id DESC";
            args = new String[]{username, statusFilter};
        } else {
            sql = "SELECT * FROM Orders WHERE username = ? ORDER BY id DESC";
            args = new String[]{username};
        }
        return db.rawQuery(sql, args);
    }

    // Hàm cũ
    public List<String> getOrdersByUsername(String username) {
        List<String> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT * FROM Orders WHERE username=? ORDER BY id DESC",
                new String[]{username});

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(0);
                String date = cursor.getString(2);
                double total = cursor.getDouble(3);
                String status = cursor.getString(5);

                list.add("Đơn #" + id + " - " + status + "\n" + date + " | " + total + "đ");

            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    // 3. Admin lấy tất cả đơn hàng
    public Cursor getAllOrders() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        return db.rawQuery("SELECT * FROM Orders ORDER BY id DESC", null);
    }

    // 4. Cập nhật trạng thái đơn hàng → tự động tạo thông báo
    public boolean updateOrderStatus(int orderId, String newStatus) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("status", newStatus);

        int rows = db.update("Orders", values, "id=?", new String[]{String.valueOf(orderId)});

        if (rows > 0) {
            createNotification(
                    "Cập nhật đơn hàng #" + orderId,
                    "Đơn hàng của bạn đã chuyển sang trạng thái: " + newStatus
            );
        }
        return rows > 0;
    }

    // 5. Lấy danh sách sách trong 1 đơn hàng
    public List<Book> getBooksInOrder(int orderId) {
        List<Book> list = new ArrayList<>();

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT b.* FROM Books b JOIN OrderDetails od ON b.id = od.book_id WHERE od.order_id=?";

        Cursor cursor = db.rawQuery(sql, new String[]{String.valueOf(orderId)});

        if (cursor.moveToFirst()) {
            do {
                Book b = new Book();
                b.setId(cursor.getInt(0));
                b.setSku(cursor.getString(1));
                b.setTitle(cursor.getString(2));
                b.setAuthor(cursor.getString(3));
                b.setCategory(cursor.getString(4));
                b.setDescription(cursor.getString(5));
                b.setPrice(cursor.getDouble(6));
                b.setImagePath(cursor.getString(8));

                list.add(b);
            } while (cursor.moveToNext());
        }

        cursor.close();
        return list;
    }

    // 6. [ĐÁNH GIÁ] Lưu đánh giá
    public void addReview(int bookId, String username, float rating, String comment) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("book_id", bookId);
        values.put("username", username);
        values.put("rating", rating);
        values.put("comment", comment);
        values.put("date", getDateTime());

        // ✔ Sửa lỗi TABLE_REVIEW → dùng đúng bảng Reviews
        db.insert("Reviews", null, values);
    }

    // 7. Tạo thông báo
    public void createNotification(String title, String content) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("title", title);
        values.put("content", content);
        values.put("date", getDateTime());
        values.put("isRead", 0);

        db.insert("Notifications", null, values);
    }

    // 8. Lấy thông báo mới nhất
    public Cursor getNotifications() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        return db.rawQuery("SELECT * FROM Notifications ORDER BY id DESC", null);
    }

    // 9. Đếm số đơn hàng theo trạng thái
    public int getCountByStatus(String username, String status) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM Orders WHERE username=? AND status=?",
                new String[]{username, status}
        );

        int count = 0;
        if (cursor.moveToFirst()) count = cursor.getInt(0);

        cursor.close();
        return count;
    }

    private String getDateTime() {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                .format(new Date());
    }
    // -----------------------------------------------------------
    // 🔥 DÁN THÊM 2 HÀM NÀY VÀO CUỐI FILE OrderDAO.java
    // -----------------------------------------------------------

    // 10. [THỐNG KÊ] Tính tổng doanh thu (Chỉ tính đơn Hoàn thành)
    public double getTotalRevenue() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        double total = 0;

        // SQL: Cộng tổng tiền (total_price) của các đơn có status = 'Hoàn thành'
        Cursor cursor = db.rawQuery("SELECT SUM(total_price) FROM Orders WHERE status = ?", new String[]{"Hoàn thành"});

        if (cursor.moveToFirst()) {
            total = cursor.getDouble(0);
        }
        cursor.close();
        return total;
    }

    // 11. [THỐNG KÊ] Đếm số đơn đã bán thành công
    public int getSoldOrdersCount() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        int count = 0;

        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM Orders WHERE status = ?", new String[]{"Hoàn thành"});

        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }
    // 12. [ADMIN] Lấy tất cả đánh giá (Kèm tên sách)
    public Cursor getAllReviews() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        // Dùng LEFT JOIN để lấy tên sách từ bảng Books dựa vào book_id
        String sql = "SELECT r.*, b.title " +
                "FROM Reviews r " +
                "LEFT JOIN Books b ON r.book_id = b.id " +
                "ORDER BY r.id DESC";
        return db.rawQuery(sql, null);
    }

    // 13. [ADMIN] Xóa đánh giá (Nếu nội dung không phù hợp)
    public boolean deleteReview(int reviewId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        return db.delete("Reviews", "id=?", new String[]{String.valueOf(reviewId)}) > 0;
    }
}
