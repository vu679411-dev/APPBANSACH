package com.example.bansachtructuyen;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.bansachtructuyen.data.DBHelper;
import com.example.bansachtructuyen.utils.AccountStorage;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;

public class AccountActivityLogActivity extends AppCompatActivity {

    ListView lvOrders;
    ArrayList<String> orderList;
    ArrayAdapter<String> adapter;
    DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_account_log); // Đảm bảo file xml này có ListView id là lvOrders
        setTitle("Lịch sử đơn hàng");

        lvOrders = findViewById(R.id.lvOrders); // Bạn cần thêm ListView vào file xml nếu chưa có
        orderList = new ArrayList<>();
        dbHelper = new DBHelper(this);

        loadOrders();
    }

    private void loadOrders() {
        String currentUser = AccountStorage.getCurrentUser(this);
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        // Lấy đơn hàng của user hiện tại
        Cursor cursor = db.rawQuery("SELECT * FROM Orders WHERE username = ? ORDER BY id DESC", new String[]{currentUser});

        orderList.clear();
        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(0);
                String date = cursor.getString(2);
                double total = cursor.getDouble(3);
                String status = cursor.getString(5);

                String money = NumberFormat.getCurrencyInstance(new Locale("vi", "VN")).format(total);

                String info = "Đơn hàng #" + id + "\nNgày: " + date + "\nTổng: " + money + "\nTrạng thái: " + status;
                orderList.add(info);
            } while (cursor.moveToNext());
        } else {
            orderList.add("Bạn chưa có đơn hàng nào.");
        }
        cursor.close();

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, orderList);
        lvOrders.setAdapter(adapter);
    }
}