package com.example.bansachtructuyen.adapter;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.graphics.Paint;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bansachtructuyen.R;
import com.example.bansachtructuyen.model.Book;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class BookAdapter extends RecyclerView.Adapter<BookAdapter.VH> {
    private final Context ctx;
    private final List<Book> list;
    private final OnItemClickListener listener;

    public interface OnItemClickListener {
        void onClick(Book b);
    }

    public BookAdapter(Context ctx, List<Book> list, OnItemClickListener listener) {
        this.ctx = ctx;
        this.list = list;
        this.listener = listener;
    }

    public static class VH extends RecyclerView.ViewHolder {
        ImageView ivCover;
        TextView tvTitle, tvAuthor, tvPrice, tvOldPrice, tvDiscount;

        public VH(View itemView) {
            super(itemView);
            ivCover = itemView.findViewById(R.id.ivCover);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvAuthor = itemView.findViewById(R.id.tvAuthor);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            tvOldPrice = itemView.findViewById(R.id.tvOldPrice);
            tvDiscount = itemView.findViewById(R.id.tvDiscount);
        }
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(ctx).inflate(R.layout.item_book, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int pos) {
        Book b = list.get(pos);

        holder.tvTitle.setText(b.getTitle());
        holder.tvAuthor.setText(b.getAuthor());

        NumberFormat nf = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));

        if (b.getDiscount() > 0) {
            holder.tvDiscount.setVisibility(View.VISIBLE);
            holder.tvDiscount.setText("-" + b.getDiscount() + "%");
            holder.tvOldPrice.setVisibility(View.VISIBLE);
            holder.tvOldPrice.setText(nf.format(b.getOldPrice()));
            holder.tvOldPrice.setPaintFlags(holder.tvOldPrice.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        } else {
            holder.tvDiscount.setVisibility(View.GONE);
            holder.tvOldPrice.setVisibility(View.GONE);
        }

        holder.tvPrice.setText(nf.format(b.getPrice()));

        // 🔥  Xử lý ảnh an toàn hơn
        String imgPath = b.getImagePath();

        try {
            if (imgPath != null && !imgPath.trim().isEmpty()) {
                // 1. Nếu là đường dẫn file từ điện thoại (khi thêm ảnh từ thư viện)
                if (imgPath.startsWith("content://") || imgPath.startsWith("file://")) {
                    holder.ivCover.setImageURI(Uri.parse(imgPath));
                }
                // 2. Nếu là tên ảnh trong drawable (an_vat, cha_giau...)
                else {
                    // Xóa khoảng trắng và đuôi file (.jpg, .png) để tránh lỗi không tìm thấy
                    String imgName = imgPath.trim().toLowerCase()
                            .replace(".jpg", "")
                            .replace(".png", "");

                    int resId = ctx.getResources().getIdentifier(imgName, "drawable", ctx.getPackageName());

                    if (resId != 0) {
                        holder.ivCover.setImageResource(resId);
                    } else {
                        // Không tìm thấy ảnh -> Hiện ảnh mặc định
                        holder.ivCover.setImageResource(R.drawable.ic_book_placeholder);
                    }
                }
            } else {
                holder.ivCover.setImageResource(R.drawable.ic_book_placeholder);
            }
        } catch (Exception e) {
            holder.ivCover.setImageResource(R.drawable.ic_book_placeholder);
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onClick(b);
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }
}