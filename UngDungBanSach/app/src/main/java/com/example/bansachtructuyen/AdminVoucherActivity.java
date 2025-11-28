package com.example.bansachtructuyen;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.example.bansachtructuyen.data.VoucherDAO;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class AdminVoucherActivity extends AppCompatActivity {

    ListView lvVouchers;
    VoucherDAO voucherDAO;
    List<Map<String, String>> listData; // Dữ liệu gốc
    List<String> displayList;           // Dữ liệu chữ để hiển thị
    ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_voucher);

        lvVouchers = findViewById(R.id.lvVouchers);
        ImageView btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) btnBack.setOnClickListener(v -> finish());

        voucherDAO = new VoucherDAO(this);
        displayList = new ArrayList<>();

        // Tải danh sách lên
        loadVouchers();

        // 1. Sự kiện bấm nút THÊM
        findViewById(R.id.btnAddVoucher).setOnClickListener(v -> showDialog(0, "", "", "", false));

        // 2. Sự kiện bấm vào dòng để SỬA
        lvVouchers.setOnItemClickListener((parent, view, position, id) -> {
            Map<String, String> item = listData.get(position);
            int vId = Integer.parseInt(item.get("id"));
            showDialog(vId, item.get("code"), item.get("discount"), item.get("description"), true);
        });

        // 3. Sự kiện nhấn giữ để XÓA
        lvVouchers.setOnItemLongClickListener((parent, view, position, id) -> {
            Map<String, String> item = listData.get(position);
            int vId = Integer.parseInt(item.get("id"));

            new AlertDialog.Builder(this)
                    .setTitle("Xóa Voucher")
                    .setMessage("Bạn chắc chắn muốn xóa mã này?")
                    .setPositiveButton("Xóa", (d, w) -> {
                        if (voucherDAO.deleteVoucher(vId)) {
                            Toast.makeText(this, "Đã xóa!", Toast.LENGTH_SHORT).show();
                            loadVouchers();
                        }
                    })
                    .setNegativeButton("Hủy", null).show();
            return true;
        });
    }

    // Hàm tải danh sách từ DB
    private void loadVouchers() {
        listData = voucherDAO.getAllVouchers();
        displayList.clear();

        if (listData.isEmpty()) {
            displayList.add("Chưa có mã giảm giá nào.");
        } else {
            for (Map<String, String> m : listData) {
                // Định dạng dòng chữ hiển thị
                String text = "MÃ: " + m.get("code") + "  (-" + m.get("discount") + "đ)\n" + m.get("description");
                displayList.add(text);
            }
        }

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, displayList);
        lvVouchers.setAdapter(adapter);
    }

    // Hàm hiển thị hộp thoại (Dùng chung cho Thêm và Sửa)
    private void showDialog(int id, String oldCode, String oldDiscount, String oldDesc, boolean isEdit) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(isEdit ? "Cập nhật Voucher" : "Thêm Voucher Mới");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 20, 50, 20);

        final EditText edtCode = new EditText(this);
        edtCode.setHint("Mã Code (VD: SALE100)");
        edtCode.setText(oldCode);
        layout.addView(edtCode);

        final EditText edtDiscount = new EditText(this);
        edtDiscount.setHint("Số tiền giảm (VD: 50000)");
        edtDiscount.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        edtDiscount.setText(oldDiscount);
        layout.addView(edtDiscount);

        final EditText edtDesc = new EditText(this);
        edtDesc.setHint("Mô tả ngắn");
        edtDesc.setText(oldDesc);
        layout.addView(edtDesc);

        builder.setView(layout);

        builder.setPositiveButton("Lưu", (dialog, which) -> {
            String code = edtCode.getText().toString().toUpperCase().trim();
            String discountStr = edtDiscount.getText().toString().trim();
            String desc = edtDesc.getText().toString().trim();

            if (code.isEmpty() || discountStr.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập đủ thông tin!", Toast.LENGTH_SHORT).show();
                return;
            }

            double discount = Double.parseDouble(discountStr);
            boolean success;

            if (isEdit) {
                success = voucherDAO.updateVoucher(id, code, discount, desc);
            } else {
                success = voucherDAO.addVoucher(code, discount, desc);
            }

            if (success) {
                Toast.makeText(this, "Thành công!", Toast.LENGTH_SHORT).show();
                loadVouchers();
            } else {
                Toast.makeText(this, "Lỗi! Có thể mã đã tồn tại.", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Hủy", null);
        builder.show();
    }
}