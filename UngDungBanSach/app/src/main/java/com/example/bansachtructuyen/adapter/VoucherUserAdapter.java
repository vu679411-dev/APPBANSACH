package com.example.bansachtructuyen.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;
import com.example.bansachtructuyen.R;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class VoucherUserAdapter extends BaseAdapter {

    private Context context;
    private List<Map<String, String>> voucherList;

    public VoucherUserAdapter(Context context, List<Map<String, String>> voucherList) {
        this.context = context;
        this.voucherList = voucherList;
    }

    @Override
    public int getCount() {
        return voucherList.size();
    }

    @Override
    public Object getItem(int position) {
        return voucherList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        // Inflate giao diện item_voucher_shopee
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_voucher_shopee, parent, false);
        }

        // Ánh xạ
        TextView tvDiscountLeft = convertView.findViewById(R.id.tvDiscountLeft);
        TextView tvCode = convertView.findViewById(R.id.tvCode);
        TextView tvDesc = convertView.findViewById(R.id.tvDesc);

        // Lấy dữ liệu
        Map<String, String> voucher = voucherList.get(position);
        String code = voucher.get("code");
        String desc = voucher.get("description");
        double discount = Double.parseDouble(voucher.get("discount"));

        // Định dạng tiền tệ
        String discountStr = NumberFormat.getCurrencyInstance(new Locale("vi", "VN")).format(discount);

        // Gán dữ liệu
        tvCode.setText(code);
        tvDesc.setText(desc);

        // Phần hiển thị bên trái (VD: "10.000đ")
        // Nếu muốn ngắn gọn kiểu "10k" thì bạn có thể xử lý chuỗi ở đây
        tvDiscountLeft.setText(discountStr);

        return convertView;
    }
}