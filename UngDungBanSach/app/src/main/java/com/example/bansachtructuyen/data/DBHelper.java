package com.example.bansachtructuyen.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class DBHelper extends SQLiteOpenHelper {

    public static final String DB_NAME = "app_sach_v999.db";

    // 🔥 QUAN TRỌNG: Tăng version lên để cập nhật lại toàn bộ bảng
    private static final int VERSION = 9;

    // ===== Users =====
    public static final String TABLE_USER = "Users";
    public static final String COL_ID = "id";
    public static final String COL_USERNAME = "username";
    public static final String COL_EMAIL = "email";
    public static final String COL_PHONE = "phone";
    public static final String COL_PASSWORD = "password";
    public static final String COL_FOLLOWERS = "followers";
    public static final String COL_FOLLOWING = "following";
    public static final String COL_AVATAR = "avatar";

    // ===== Books =====
    public static final String TABLE_BOOK = "Books";
    public static final String COL_BOOK_ID = "id";
    public static final String COL_SKU = "sku";
    public static final String COL_TITLE = "title";
    public static final String COL_AUTHOR = "author";
    public static final String COL_CATEGORY = "category";
    public static final String COL_DESCRIPTION = "description";
    public static final String COL_PRICE = "price";
    public static final String COL_STOCK = "stock";
    public static final String COL_IMAGE = "imagePath";

    // ===== Addresses =====
    public static final String TABLE_ADDRESS = "Addresses";
    public static final String COL_A_ID = "id";
    public static final String COL_A_NAME = "name";
    public static final String COL_A_PHONE = "phone";
    public static final String COL_A_FULL = "fullAddress";
    public static final String COL_A_DEFAULT = "isDefault";

    public DBHelper(Context context) {
        super(context, DB_NAME, null, VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        // 1. Bảng User
        db.execSQL("CREATE TABLE " + TABLE_USER + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                COL_USERNAME + " TEXT UNIQUE," +
                COL_EMAIL + " TEXT," +
                COL_PHONE + " TEXT," +
                COL_PASSWORD + " TEXT," +
                COL_FOLLOWERS + " INTEGER DEFAULT 0," +
                "\"" + COL_FOLLOWING + "\" INTEGER DEFAULT 0," +
                COL_AVATAR + " BLOB)");

        // 2. Bảng Books (Có thêm oldPrice và discount)
        db.execSQL("CREATE TABLE " + TABLE_BOOK + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "sku TEXT," +
                "title TEXT," +
                "author TEXT," +
                "category TEXT," +
                "description TEXT," +
                "price REAL," +
                "oldPrice REAL," +
                "discount INTEGER," +
                "stock INTEGER," +
                "imagePath TEXT)");

        // 3. Bảng Addresses
        db.execSQL("CREATE TABLE " + TABLE_ADDRESS + " (" +
                COL_A_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                COL_A_NAME + " TEXT," +
                COL_A_PHONE + " TEXT," +
                COL_A_FULL + " TEXT," +
                COL_A_DEFAULT + " INTEGER DEFAULT 0)");

        // 4. Bảng Orders
        db.execSQL("CREATE TABLE IF NOT EXISTS Orders (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "username TEXT," +
                "date TEXT," +
                "total_price REAL," +
                "address TEXT," +
                "status TEXT)");

        // 5. Bảng OrderDetails
        db.execSQL("CREATE TABLE IF NOT EXISTS OrderDetails (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "order_id INTEGER," +
                "book_id INTEGER," +
                "quantity INTEGER," +
                "price REAL)");

        // 6. Bảng Reviews
        db.execSQL("CREATE TABLE IF NOT EXISTS Reviews (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "book_id INTEGER," +
                "username TEXT," +
                "rating REAL," +
                "comment TEXT," +
                "date TEXT)");

        // 7. Bảng Notifications
        db.execSQL("CREATE TABLE IF NOT EXISTS Notifications (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "title TEXT," +
                "content TEXT," +
                "date TEXT," +
                "isRead INTEGER DEFAULT 0)");

        // 8. Bảng Vouchers (Đã sửa lại cho khớp với VoucherDAO)
        db.execSQL("CREATE TABLE IF NOT EXISTS Vouchers (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "code TEXT UNIQUE," +  // 🔥 Phải là UNIQUE
                "discount REAL," +     // 🔥 Đổi thành REAL cho tiền
                "description TEXT)");  // 🔥 Thêm mô tả

        // ==========================================
        // DỮ LIỆU MẪU (Sample Data)
        // ==========================================

        // 🔥 Tạo Admin mặc định (Pass: admin)
        db.execSQL("INSERT INTO Users (username, password, email, phone) VALUES ('admin', 'admin', 'admin@gmail.com', '0909999999')");

        // 🔥 Thêm Voucher mẫu
        db.execSQL("INSERT INTO Vouchers (code, discount, description) VALUES ('SALE10', 10000, 'Giảm 10k cho đơn bất kỳ')");
        db.execSQL("INSERT INTO Vouchers (code, discount, description) VALUES ('TET2024', 50000, 'Lì xì Tết 50k')");

        // 🔥 Thêm Sách (Cập nhật tên ảnh chuẩn: gia_kim, de_men...)
        db.execSQL(
                "INSERT INTO Books (sku, title, author, category, description, price, oldPrice, discount, stock, imagePath) VALUES" +
                        "('B001', 'Nhà Giả Kim', 'Paulo Coelho', 'Văn học', 'Tiểu thuyết nổi tiếng thế giới', 85000, 100000, 15, 10, 'gia_kim')," +
                        "('B002', 'Dế Mèn Phiêu Lưu Ký', 'Tô Hoài', 'Thiếu nhi', 'Tác phẩm kinh điển Việt Nam', 60000, 75000, 20, 20, 'de_men')," +
                        "('B003', 'Chuyến GiIm', 'Tác giả A', 'Truyện ngắn', 'Sách hay nên đọc', 72000, 85000, 10, 15, 'chuyen_gim')," +
                        "('B004', 'Cha Giàu Cha Nghèo', 'Robert Kiyosaki', 'Kinh tế', 'Hướng dẫn tài chính cá nhân nổi tiếng', 120000, 150000, 25, 18, 'cha_giau')," +
                        "('B005', 'Ăn Vặt 101', 'Nhiều tác giả', 'Ẩm thực', 'Sách ẩm thực phổ biến', 54000, 70000, 30, 30, 'an_vat')," +
                        "('B006', 'Đắc Nhân Tâm', 'Dale Carnegie', 'Kỹ năng', 'Bí quyết phát triển bản thân', 98000, 120000, 20, 22, 'dac_nhan');"
        );
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Xóa bảng cũ nếu có cập nhật version
        db.execSQL("DROP TABLE IF EXISTS Orders");
        db.execSQL("DROP TABLE IF EXISTS OrderDetails");
        db.execSQL("DROP TABLE IF EXISTS Reviews");
        db.execSQL("DROP TABLE IF EXISTS Notifications");
        db.execSQL("DROP TABLE IF EXISTS Vouchers");
        db.execSQL("DROP TABLE IF EXISTS Addresses");
        db.execSQL("DROP TABLE IF EXISTS Books");
        db.execSQL("DROP TABLE IF EXISTS Users");

        onCreate(db);
    }

    // =====================
    // CÁC HÀM HỖ TRỢ CŨ (GIỮ NGUYÊN)
    // =====================

    public String getPasswordByEmail(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT " + COL_PASSWORD + " FROM " + TABLE_USER + " WHERE " + COL_EMAIL + "=?",
                new String[]{email});

        String pass = null;
        if (c.moveToFirst()) pass = c.getString(0);

        c.close();
        return pass;
    }

    public boolean updatePasswordByEmail(String email, String newPassword) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(COL_PASSWORD, newPassword);

        return db.update(TABLE_USER, v, COL_EMAIL + "=?", new String[]{email}) > 0;
    }

    // =====================
    // ADDRESS FUNCTIONS
    // =====================

    public void addAddress(String name, String phone, String fullAddress) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();

        v.put(COL_A_NAME, name);
        v.put(COL_A_PHONE, phone);
        v.put(COL_A_FULL, fullAddress);

        db.insert(TABLE_ADDRESS, null, v);
        db.close();
    }

    public String getDefaultAddress() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT " + COL_A_FULL + " FROM " + TABLE_ADDRESS + " WHERE " + COL_A_DEFAULT + "=1 LIMIT 1",
                null
        );

        String address = null;
        if (cursor.moveToFirst()) {
            address = cursor.getString(0);
        }
        cursor.close();
        return address;
    }

    public String getLastAddress() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT fullAddress FROM Addresses ORDER BY id DESC LIMIT 1",
                null
        );

        String address = null;
        if (cursor.moveToFirst()) {
            address = cursor.getString(0);
        }
        cursor.close();
        return address;
    }

    public ArrayList<String[]> getAllAddresses() {
        ArrayList<String[]> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT " + COL_A_NAME + ", " + COL_A_PHONE + ", " + COL_A_FULL +
                        " FROM " + TABLE_ADDRESS, null);

        if (cursor.moveToFirst()) {
            do {
                list.add(new String[]{
                        cursor.getString(0),
                        cursor.getString(1),
                        cursor.getString(2)
                });
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return list;
    }
}