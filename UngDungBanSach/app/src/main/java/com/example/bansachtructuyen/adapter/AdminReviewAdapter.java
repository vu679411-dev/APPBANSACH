package com.example.bansachtructuyen.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import com.example.bansachtructuyen.R;
import com.example.bansachtructuyen.data.OrderDAO;
import java.util.List;

public class AdminReviewAdapter extends ArrayAdapter<AdminReviewAdapter.ReviewItem> {

    private Context context;
    private OrderDAO orderDAO;

    public static class ReviewItem {
        public int id;
        public String username;
        public String bookTitle;
        public float rating;
        public String comment;
        public String date;

        public ReviewItem(int id, String username, String bookTitle, float rating, String comment, String date) {
            this.id = id;
            this.username = username;
            this.bookTitle = bookTitle;
            this.rating = rating;
            this.comment = comment;
            this.date = date;
        }
    }

    public AdminReviewAdapter(@NonNull Context context, List<ReviewItem> list) {
        super(context, 0, list);
        this.context = context;
        this.orderDAO = new OrderDAO(context);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_admin_review, parent, false);
        }

        ReviewItem item = getItem(position);

        TextView tvUser = convertView.findViewById(R.id.tvUsername);
        TextView tvBook = convertView.findViewById(R.id.tvBookTitle);
        TextView tvRating = convertView.findViewById(R.id.tvRating);
        TextView tvComment = convertView.findViewById(R.id.tvComment);
        TextView tvDate = convertView.findViewById(R.id.tvDate);
        ImageView btnDelete = convertView.findViewById(R.id.btnDelete);

        if (item != null) {
            tvUser.setText(item.username);
            tvBook.setText("Sách: " + (item.bookTitle != null ? item.bookTitle : "Đã bị xóa"));
            tvRating.setText(String.valueOf(item.rating));
            tvComment.setText(item.comment);
            tvDate.setText(item.date);

            // Xử lý xóa đánh giá
            btnDelete.setOnClickListener(v -> {
                new AlertDialog.Builder(context)
                        .setTitle("Xóa đánh giá?")
                        .setMessage("Bạn có chắc muốn xóa đánh giá này không?")
                        .setPositiveButton("Xóa", (dialog, which) -> {
                            if (orderDAO.deleteReview(item.id)) {
                                remove(item); // Xóa khỏi list
                                notifyDataSetChanged();
                                Toast.makeText(context, "Đã xóa!", Toast.LENGTH_SHORT).show();
                            }
                        })
                        .setNegativeButton("Hủy", null).show();
            });
        }
        return convertView;
    }
}