package com.example.bansachtructuyen.adapter;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.bansachtructuyen.R;
import com.example.bansachtructuyen.model.Book;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {

    private Context context;
    private List<Book> cartList;
    private OnCartChangeListener cartChangeListener;

    // Interface để báo cho Activity tính lại tổng tiền
    public interface OnCartChangeListener {
        void onCartChanged();
    }

    public CartAdapter(Context context, List<Book> cartList, OnCartChangeListener listener) {
        this.context = context;
        this.cartList = cartList;
        this.cartChangeListener = listener;
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Load giao diện item_cart.xml mà bạn đã gửi
        View view = LayoutInflater.from(context).inflate(R.layout.item_cart, parent, false);
        return new CartViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, @SuppressLint("RecyclerView") int position) {
        Book book = cartList.get(position);

        // 1. Hiển thị Tên và Giá
        holder.tvBookTitle.setText(book.getTitle());

        // Format tiền (VD: 100.000 đ)
        String formattedPrice = NumberFormat.getCurrencyInstance(new Locale("vi", "VN")).format(book.getPrice());
        holder.tvBookPrice.setText(formattedPrice);

        // 2. Hiển thị Số lượng hiện tại (lấy từ model Book)
        holder.tvQuantity.setText(String.valueOf(book.getQuantityInCart()));

        // 3. Hiển thị Ảnh sách (Dùng Glide)
        String imagePath = book.getImagePath();
        if (imagePath != null && !imagePath.isEmpty()) {
            if (imagePath.startsWith("http")) {
                Glide.with(context).load(imagePath).into(holder.ivBook);
            } else {
                // Xử lý tên ảnh (bỏ đuôi .png, .jpg nếu có)
                String imgName = imagePath.replace(".png", "").replace(".jpg", "").trim();
                int resId = context.getResources().getIdentifier(imgName, "drawable", context.getPackageName());
                Glide.with(context)
                        .load(resId != 0 ? resId : R.drawable.ic_book_placeholder)
                        .into(holder.ivBook);
            }
        } else {
            holder.ivBook.setImageResource(R.drawable.ic_book_placeholder);
        }

        // 4. Xử lý nút GIẢM (-) (ivDecrease)
        holder.ivDecrease.setOnClickListener(v -> {
            int currentQty = book.getQuantityInCart();
            if (currentQty > 1) {
                book.setQuantityInCart(currentQty - 1);
                holder.tvQuantity.setText(String.valueOf(book.getQuantityInCart()));
                cartChangeListener.onCartChanged(); // Tính lại tổng tiền
            } else {
                Toast.makeText(context, "Số lượng tối thiểu là 1", Toast.LENGTH_SHORT).show();
            }
        });

        // 5. Xử lý nút TĂNG (+) (ivIncrease)
        holder.ivIncrease.setOnClickListener(v -> {
            int currentQty = book.getQuantityInCart();
            // Có thể kiểm tra tồn kho ở đây nếu muốn (ví dụ: if currentQty < book.getStock())
            book.setQuantityInCart(currentQty + 1);
            holder.tvQuantity.setText(String.valueOf(book.getQuantityInCart()));
            cartChangeListener.onCartChanged(); // Tính lại tổng tiền
        });

        // 6. Xử lý nút XÓA (ivRemove)
        holder.ivRemove.setOnClickListener(v -> {
            cartList.remove(position);
            notifyItemRemoved(position);
            notifyItemRangeChanged(position, cartList.size());
            cartChangeListener.onCartChanged(); // Tính lại tổng tiền
            Toast.makeText(context, "Đã xóa sách khỏi giỏ", Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    public int getItemCount() {
        return cartList.size();
    }

    // ViewHolder khớp với các ID trong file item_cart.xml của bạn
    static class CartViewHolder extends RecyclerView.ViewHolder {
        ImageView ivBook, ivDecrease, ivIncrease, ivRemove;
        TextView tvBookTitle, tvBookPrice, tvQuantity;

        CartViewHolder(@NonNull View itemView) {
            super(itemView);
            ivBook = itemView.findViewById(R.id.ivBook);
            tvBookTitle = itemView.findViewById(R.id.tvBookTitle);
            tvBookPrice = itemView.findViewById(R.id.tvBookPrice);

            ivDecrease = itemView.findViewById(R.id.ivDecrease); // Nút trừ
            ivIncrease = itemView.findViewById(R.id.ivIncrease); // Nút cộng
            tvQuantity = itemView.findViewById(R.id.tvQuantity); // Số lượng

            ivRemove = itemView.findViewById(R.id.ivRemove);     // Nút xóa
        }
    }
}