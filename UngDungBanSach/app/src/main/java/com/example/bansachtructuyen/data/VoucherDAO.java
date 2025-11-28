package com.example.bansachtructuyen.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class VoucherDAO {
    private DBHelper dbHelper;

    public VoucherDAO(Context context) {
        dbHelper = new DBHelper(context);
    }

    // 1. Lấy tất cả Voucher
    public List<Map<String, String>> getAllVouchers() {
        List<Map<String, String>> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM Vouchers ORDER BY id DESC", null);

        if (cursor.moveToFirst()) {
            do {
                Map<String, String> map = new HashMap<>();
                map.put("id", cursor.getString(0));
                map.put("code", cursor.getString(1));
                map.put("discount", cursor.getString(2));
                map.put("description", cursor.getString(3));
                list.add(map);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    // 2. Thêm Voucher (Cách xử lý chuẩn: Dùng try-catch)
    public boolean addVoucher(String code, double discount, String description) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("code", code);
        values.put("discount", discount);
        values.put("description", description);

        try {
            // Nếu insert thành công -> trả về số dòng > -1
            // Nếu trùng mã (UNIQUE) -> trả về -1
            long result = db.insert("Vouchers", null, values);
            return result != -1;
        } catch (Exception e) {
            return false; // Lỗi do trùng mã hoặc lỗi khác
        }
    }

    // 3. Sửa Voucher (Cách xử lý chuẩn)
    public boolean updateVoucher(int id, String newCode, double newDiscount, String newDesc) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("code", newCode);
        values.put("discount", newDiscount);
        values.put("description", newDesc);

        try {
            // Hàm update sẽ ném ra lỗi nếu ta cố tình sửa thành một mã đã tồn tại ở dòng khác
            int rows = db.update("Vouchers", values, "id=?", new String[]{String.valueOf(id)});
            return rows > 0;
        } catch (Exception e) {
            return false; // Lỗi do trùng mã với voucher khác
        }
    }

    // 4. Xóa Voucher
    public boolean deleteVoucher(int id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        return db.delete("Vouchers", "id=?", new String[]{String.valueOf(id)}) > 0;
    }
}