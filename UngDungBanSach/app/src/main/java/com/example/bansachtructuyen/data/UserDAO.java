package com.example.bansachtructuyen.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import com.example.bansachtructuyen.model.User;

import java.io.ByteArrayOutputStream;

public class UserDAO {
    private DBHelper dbHelper;

    public UserDAO(Context context) {
        dbHelper = new DBHelper(context);
    }

    // ✅ Thêm user mới
    public long insertUser(User user) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DBHelper.COL_USERNAME, user.getUsername());
        values.put(DBHelper.COL_EMAIL, user.getEmail());
        values.put(DBHelper.COL_PHONE, user.getPhone());
        values.put(DBHelper.COL_PASSWORD, user.getPassword());
        values.put("followers", user.getFollowers());
        values.put("following", user.getFollowing());

        // Xử lý ảnh Avatar (nếu có)
        if (user.getAvatar() != null) {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            user.getAvatar().compress(Bitmap.CompressFormat.PNG, 100, baos);
            values.put("avatar", baos.toByteArray());
        }
        return db.insert(DBHelper.TABLE_USER, null, values);
    }

    // ✅ Kiểm tra username tồn tại
    public boolean checkUserExists(String username) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(
                DBHelper.TABLE_USER,
                new String[]{DBHelper.COL_ID},
                DBHelper.COL_USERNAME + "=?",
                new String[]{username},
                null,
                null,
                null
        );
        boolean exists = (cursor != null && cursor.moveToFirst());
        if (cursor != null) cursor.close();
        return exists;
    }

    // ✅ Lấy user theo username
    public User getUserByUsername(String username) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(
                DBHelper.TABLE_USER,
                null,
                DBHelper.COL_USERNAME + "=?",
                new String[]{username},
                null,
                null,
                null
        );

        if (cursor != null && cursor.moveToFirst()) {
            User user = cursorToUser(cursor);
            cursor.close();
            return user;
        }
        return null;
    }

    // ✅ Cập nhật user
    public int updateUser(User user) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DBHelper.COL_EMAIL, user.getEmail());
        values.put(DBHelper.COL_PHONE, user.getPhone());
        values.put(DBHelper.COL_PASSWORD, user.getPassword());
        values.put("followers", user.getFollowers());
        values.put("following", user.getFollowing());

        if (user.getAvatar() != null) {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            user.getAvatar().compress(Bitmap.CompressFormat.PNG, 100, baos);
            values.put("avatar", baos.toByteArray());
        }

        return db.update(
                DBHelper.TABLE_USER,
                values,
                DBHelper.COL_ID + "=?",
                new String[]{String.valueOf(user.getId())}
        );
    }

    // ✅ Đăng nhập
    public User login(String username, String password) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(
                DBHelper.TABLE_USER,
                null,
                DBHelper.COL_USERNAME + "=? AND " + DBHelper.COL_PASSWORD + "=?",
                new String[]{username, password},
                null,
                null,
                null
        );

        if (cursor != null && cursor.moveToFirst()) {
            User user = cursorToUser(cursor);
            cursor.close();
            return user;
        }
        return null;
    }

    // ⭐ Chuyển Cursor thành User (Hàm phụ trợ)
    private User cursorToUser(Cursor cursor) {
        User user = new User();
        // Sử dụng getColumnIndexOrThrow để tránh lỗi -1 nếu không tìm thấy cột
        user.setId(cursor.getInt(cursor.getColumnIndexOrThrow(DBHelper.COL_ID)));
        user.setUsername(cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COL_USERNAME)));
        user.setEmail(cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COL_EMAIL)));
        user.setPhone(cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COL_PHONE)));
        user.setPassword(cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COL_PASSWORD)));

        // Kiểm tra xem cột có tồn tại không trước khi lấy (đề phòng database cũ chưa cập nhật)
        int idxFollowers = cursor.getColumnIndex("followers");
        if(idxFollowers != -1) user.setFollowers(cursor.getInt(idxFollowers));

        int idxFollowing = cursor.getColumnIndex("following");
        if(idxFollowing != -1) user.setFollowing(cursor.getInt(idxFollowing));

        int idxAvatar = cursor.getColumnIndex("avatar");
        if (idxAvatar != -1) {
            byte[] avatarBlob = cursor.getBlob(idxAvatar);
            if (avatarBlob != null) {
                Bitmap avatarBitmap = BitmapFactory.decodeByteArray(avatarBlob, 0, avatarBlob.length);
                user.setAvatar(avatarBitmap);
            }
        }
        return user;
    }

    // ✅ Xóa tài khoản theo username
    public boolean deleteUser(String username) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int result = db.delete(DBHelper.TABLE_USER,
                DBHelper.COL_USERNAME + "=?",
                new String[]{username});
        return result > 0;
    }

    // 🔥 [QUAN TRỌNG] HÀM ĐỔI MẬT KHẨU
    public boolean changePassword(String username, String oldPass, String newPass) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        // 1. Kiểm tra mật khẩu cũ có đúng không
        Cursor cursor = db.rawQuery("SELECT * FROM " + DBHelper.TABLE_USER +
                        " WHERE " + DBHelper.COL_USERNAME + " = ? AND " +
                        DBHelper.COL_PASSWORD + " = ?",
                new String[]{username, oldPass});

        if (cursor.getCount() > 0) {
            // Mật khẩu cũ đúng -> Cập nhật mật khẩu mới
            ContentValues values = new ContentValues();
            values.put(DBHelper.COL_PASSWORD, newPass);

            int rows = db.update(DBHelper.TABLE_USER, values,
                    DBHelper.COL_USERNAME + " = ?",
                    new String[]{username});
            cursor.close();
            return rows > 0; // Trả về true nếu thành công
        }

        cursor.close();
        return false; // Trả về false nếu mật khẩu cũ sai
    }

    // ✅ Kiểm tra email có tồn tại trong hệ thống hay không
    public boolean checkEmailExists(String email) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(
                DBHelper.TABLE_USER,
                new String[]{DBHelper.COL_ID},
                DBHelper.COL_EMAIL + "=?",
                new String[]{email},
                null,
                null,
                null
        );

        boolean exists = (cursor != null && cursor.moveToFirst());
        if (cursor != null) cursor.close();
        return exists;
    }
    // 🔥 10. [THỐNG KÊ] Tính tổng doanh thu (Chỉ tính đơn Hoàn thành)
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

    // 🔥 11. [THỐNG KÊ] Đếm số đơn đã bán thành công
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

}