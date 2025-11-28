package com.example.bansachtructuyen.adapter;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bansachtructuyen.R;
import com.example.bansachtructuyen.model.Voucher;

import java.util.List;

public class VoucherAdapter extends RecyclerView.Adapter<VoucherAdapter.VoucherViewHolder> {

    private Context context;
    private List<Voucher> voucherList;

    public VoucherAdapter(Context context, List<Voucher> voucherList) {
        this.context = context;
        this.voucherList = voucherList;
    }

    @NonNull
    @Override
    public VoucherViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_voucher, parent, false);
        return new VoucherViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VoucherViewHolder holder, int position) {
        Voucher voucher = voucherList.get(position);

        holder.tvAmount.setText(voucher.getAmount());
        holder.tvTitle.setText(voucher.getTitle());
        holder.tvDate.setText("HSD: " + voucher.getDate());

        // Xử lý sự kiện bấm nút "Dùng ngay" (Bấm vào cả cái thẻ)
        holder.itemView.setOnClickListener(v -> {
            if (context instanceof Activity) {
                Activity activity = (Activity) context;

                // Tính toán số tiền giảm giá từ chuỗi (VD: "20k" -> 20000)
                double discountValue = parseDiscount(voucher.getAmount());

                // Gửi dữ liệu về CheckoutActivity
                Intent intent = new Intent();
                intent.putExtra("VOUCHER_NAME", voucher.getTitle());
                intent.putExtra("DISCOUNT_VALUE", discountValue);

                activity.setResult(Activity.RESULT_OK, intent);
                activity.finish(); // Đóng màn hình Voucher
            } else {
                Toast.makeText(context, "Chỉ xem được thôi!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Hàm chuyển đổi "20k" -> 20000
    private double parseDiscount(String amountStr) {
        try {
            if (amountStr.toLowerCase().contains("k")) {
                String number = amountStr.toLowerCase().replace("k", "").trim();
                return Double.parseDouble(number) * 1000;
            }
            if (amountStr.equalsIgnoreCase("Free")) {
                return 15000; // Giả sử freeship giảm 15k
            }
            if (amountStr.contains("%")) {
                // Tạm thời giảm cứng 50k cho các mã % để tránh lỗi tính toán phức tạp
                return 50000;
            }
            return 0;
        } catch (Exception e) {
            return 0;
        }
    }

    @Override
    public int getItemCount() {
        return voucherList != null ? voucherList.size() : 0;
    }

    public static class VoucherViewHolder extends RecyclerView.ViewHolder {
        TextView tvAmount, tvTitle, tvDate;

        public VoucherViewHolder(@NonNull View itemView) {
            super(itemView);
            tvAmount = itemView.findViewById(R.id.tvDiscountAmount);
            tvTitle = itemView.findViewById(R.id.tvVoucherName);
            tvDate = itemView.findViewById(R.id.tvVoucherDate);
        }
    }
}