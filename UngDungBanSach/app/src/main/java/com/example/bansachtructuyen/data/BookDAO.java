package com.example.bansachtructuyen.data;

import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.bansachtructuyen.model.Book;

import java.util.ArrayList;
import java.util.List;

public class BookDAO {
    private final DBHelper dbHelper;

    public BookDAO(Context context) {
        dbHelper = new DBHelper(context);
    }

    // 1. Lấy tất cả sách
    @SuppressLint("Range") // Bỏ qua cảnh báo Range nếu dùng getColumnIndex
    public List<Book> getAllBooks() {
        List<Book> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        // Query lấy tất cả dữ liệu
        Cursor cursor = db.rawQuery("SELECT * FROM " + DBHelper.TABLE_BOOK, null);

        if (cursor.moveToFirst()) {
            do {
                Book b = new Book();
                // Ánh xạ từ cột trong DB vào Object Book
                // ⚠️ QUAN TRỌNG: Phải lấy đúng tên cột như trong DBHelper
                b.setId(cursor.getInt(cursor.getColumnIndex(DBHelper.COL_BOOK_ID)));
                b.setSku(cursor.getString(cursor.getColumnIndex(DBHelper.COL_SKU)));
                b.setTitle(cursor.getString(cursor.getColumnIndex(DBHelper.COL_TITLE)));
                b.setAuthor(cursor.getString(cursor.getColumnIndex(DBHelper.COL_AUTHOR)));
                b.setCategory(cursor.getString(cursor.getColumnIndex(DBHelper.COL_CATEGORY)));
                b.setDescription(cursor.getString(cursor.getColumnIndex(DBHelper.COL_DESCRIPTION)));

                // 🔥 SỬA LỖI CỦA BẠN TẠI ĐÂY: Đọc giá tiền lên
                b.setPrice(cursor.getDouble(cursor.getColumnIndex(DBHelper.COL_PRICE)));

                // Nếu bạn có lưu giá cũ (oldPrice) trong DB thì lấy, nếu không thì giả lập
                // Trong DBHelper bạn không tạo cột oldPrice nên ta có thể set tạm
                b.setOldPrice(b.getPrice() * 1.2); // Giả sử giá gốc cao hơn 20%

                b.setStock(cursor.getInt(cursor.getColumnIndex(DBHelper.COL_STOCK)));
                b.setImagePath(cursor.getString(cursor.getColumnIndex(DBHelper.COL_IMAGE)));

                // Tính toán % giảm giá để hiển thị
                b.autoCalculateDiscount();

                list.add(b);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    // 2. Thêm sách mới (ĐÃ SỬA: Trả về boolean thay vì void)
    public boolean insertBook(Book b) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(DBHelper.COL_SKU, b.getSku());
        values.put(DBHelper.COL_TITLE, b.getTitle());
        values.put(DBHelper.COL_AUTHOR, b.getAuthor());
        values.put(DBHelper.COL_CATEGORY, b.getCategory());
        values.put(DBHelper.COL_DESCRIPTION, b.getDescription());

        // Giá tiền
        values.put(DBHelper.COL_PRICE, b.getPrice());

        // Các trường khác
        values.put(DBHelper.COL_STOCK, b.getStock());
        values.put(DBHelper.COL_IMAGE, b.getImagePath());

        // Lấy kết quả insert (trả về -1 nếu lỗi, ngược lại là ID dòng vừa thêm)
        long result = db.insert(DBHelper.TABLE_BOOK, null, values);
        db.close();

        return result != -1; // Trả về true nếu thêm thành công
    }
    // 3. [ADMIN] Xóa sách theo ID
    public boolean deleteBook(int id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        // Xóa dòng trong bảng Books tại vị trí id truyền vào
        long result = db.delete(DBHelper.TABLE_BOOK,
                DBHelper.COL_BOOK_ID + "=?",
                new String[]{String.valueOf(id)});
        db.close();
        return result > 0; // Trả về true nếu xóa thành công
    }

    // 4. [ADMIN] Cập nhật thông tin sách (Sửa sách)
    public boolean updateBook(Book b) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(DBHelper.COL_SKU, b.getSku());
        values.put(DBHelper.COL_TITLE, b.getTitle());
        values.put(DBHelper.COL_AUTHOR, b.getAuthor());
        values.put(DBHelper.COL_CATEGORY, b.getCategory());
        values.put(DBHelper.COL_DESCRIPTION, b.getDescription());
        values.put(DBHelper.COL_PRICE, b.getPrice()); // Cập nhật giá
        values.put(DBHelper.COL_STOCK, b.getStock()); // Cập nhật tồn kho
        values.put(DBHelper.COL_IMAGE, b.getImagePath());

        // Cập nhật tại dòng có id tương ứng
        long result = db.update(DBHelper.TABLE_BOOK, values,
                DBHelper.COL_BOOK_ID + "=?",
                new String[]{String.valueOf(b.getId())});
        db.close();
        return result > 0;
    }
}