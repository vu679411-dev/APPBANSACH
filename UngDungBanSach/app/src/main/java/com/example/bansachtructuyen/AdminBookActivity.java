package com.example.bansachtructuyen;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.bansachtructuyen.data.BookDAO;
import com.example.bansachtructuyen.model.Book;

import java.util.ArrayList;
import java.util.List;

public class AdminBookActivity extends AppCompatActivity {

    ListView lvBooks;
    Button btnAddBook;
    ImageView btnBack;

    BookDAO bookDAO;
    List<Book> bookList;
    ArrayAdapter<String> adapter;
    List<String> displayList;

    // Biến tạm để lưu ảnh đang chọn
    private Uri selectedImageUri = null;
    private ImageView imgPreviewInDialog; // Để cập nhật ảnh trong dialog
    private static final int PICK_IMAGE_REQUEST = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_book);

        initViews();
        bookDAO = new BookDAO(this);
        displayList = new ArrayList<>();

        loadBooks();
        handleEvents();
    }

    private void initViews() {
        lvBooks = findViewById(R.id.lvBooks);
        btnAddBook = findViewById(R.id.btnAddBook);
        btnBack = findViewById(R.id.btnBack);
    }

    private void handleEvents() {
        btnBack.setOnClickListener(v -> finish());

        // Bấm nút Thêm -> Mở dialog trống
        btnAddBook.setOnClickListener(v -> showBookDialog(null));

        // Bấm vào dòng sách -> Mở dialog SỬA
        lvBooks.setOnItemClickListener((parent, view, position, id) -> {
            Book bookToEdit = bookList.get(position);
            showBookDialog(bookToEdit);
        });

        // Bấm giữ dòng sách -> XÓA
        lvBooks.setOnItemLongClickListener((parent, view, position, id) -> {
            Book bookToDelete = bookList.get(position);
            confirmDelete(bookToDelete);
            return true;
        });
    }

    private void loadBooks() {
        bookList = bookDAO.getAllBooks();
        displayList.clear();
        if (bookList.isEmpty()) {
            displayList.add("Kho sách trống!");
        } else {
            for (Book b : bookList) {
                displayList.add("[" + b.getSku() + "] " + b.getTitle() + "\nGiá: " + b.getPrice() + " - Kho: " + b.getStock());
            }
        }
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, displayList);
        lvBooks.setAdapter(adapter);
    }

    // Hàm hiển thị Dialog (Dùng chung cho Thêm và Sửa)
    private void showBookDialog(@Nullable Book book) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_book, null);

        // Ánh xạ View trong Dialog
        TextView tvTitle = view.findViewById(R.id.tvDialogTitle);
        EditText edtSku = view.findViewById(R.id.edtSku);
        EditText edtName = view.findViewById(R.id.edtTitle);
        EditText edtAuthor = view.findViewById(R.id.edtAuthor);
        EditText edtCategory = view.findViewById(R.id.edtCategory);
        EditText edtPrice = view.findViewById(R.id.edtPrice);
        EditText edtStock = view.findViewById(R.id.edtStock);
        EditText edtDesc = view.findViewById(R.id.edtDesc);
        imgPreviewInDialog = view.findViewById(R.id.imgPreview);
        Button btnSelectImage = view.findViewById(R.id.btnSelectImage);

        // Reset ảnh tạm
        selectedImageUri = null;

        // Nếu là SỬA (book != null) -> Điền dữ liệu cũ vào
        if (book != null) {
            tvTitle.setText("CẬP NHẬT SÁCH");
            edtSku.setText(book.getSku());
            edtSku.setEnabled(false); // Không cho sửa mã SKU
            edtName.setText(book.getTitle());
            edtAuthor.setText(book.getAuthor());
            edtCategory.setText(book.getCategory());
            edtPrice.setText(String.valueOf(book.getPrice()));
            edtStock.setText(String.valueOf(book.getStock()));
            edtDesc.setText(book.getDescription());

            // Hiển thị ảnh cũ
            if (book.getImagePath() != null && !book.getImagePath().isEmpty()) {
                try {
                    // Nếu là đường dẫn file/uri
                    imgPreviewInDialog.setImageURI(Uri.parse(book.getImagePath()));
                    selectedImageUri = Uri.parse(book.getImagePath()); // Giữ lại đường dẫn cũ
                } catch (Exception e) {
                    // Nếu là tên file trong drawable (dữ liệu mẫu cũ)
                    int resId = getResources().getIdentifier(book.getImagePath(), "drawable", getPackageName());
                    if (resId != 0) imgPreviewInDialog.setImageResource(resId);
                }
            }
        } else {
            tvTitle.setText("THÊM SÁCH MỚI");
            // Tạo mã SKU tự động nếu thêm mới
            edtSku.setText("S" + System.currentTimeMillis());
        }

        // Sự kiện chọn ảnh
        btnSelectImage.setOnClickListener(v -> openGallery());

        builder.setView(view)
                .setPositiveButton("Lưu", (dialog, which) -> {
                    try {
                        // Lấy dữ liệu từ ô nhập
                        String sku = edtSku.getText().toString();
                        String title = edtName.getText().toString();
                        String author = edtAuthor.getText().toString();
                        String cat = edtCategory.getText().toString();
                        String desc = edtDesc.getText().toString();
                        double price = Double.parseDouble(edtPrice.getText().toString());
                        int stock = Integer.parseInt(edtStock.getText().toString());

                        String imagePath = "ic_book_placeholder"; // Ảnh mặc định
                        if (selectedImageUri != null) {
                            imagePath = selectedImageUri.toString();
                        }

                        Book newBook = new Book(sku, title, author, cat, desc, price, price*1.2, 0, stock, imagePath);
                        newBook.setId(book != null ? book.getId() : 0); // Nếu sửa thì giữ ID cũ

                        if (book == null) {
                            // THÊM MỚI
                            bookDAO.insertBook(newBook);
                            Toast.makeText(this, "Đã thêm sách!", Toast.LENGTH_SHORT).show();
                        } else {
                            // CẬP NHẬT
                            if (bookDAO.updateBook(newBook)) {
                                Toast.makeText(this, "Cập nhật thành công!", Toast.LENGTH_SHORT).show();
                            } else {
                                Toast.makeText(this, "Lỗi cập nhật!", Toast.LENGTH_SHORT).show();
                            }
                        }
                        loadBooks(); // Load lại danh sách

                    } catch (Exception e) {
                        Toast.makeText(this, "Lỗi nhập liệu: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void confirmDelete(Book book) {
        new AlertDialog.Builder(this)
                .setTitle("Cảnh báo")
                .setMessage("Bạn có chắc muốn xóa sách: " + book.getTitle() + "?")
                .setPositiveButton("Xóa ngay", (d, w) -> {
                    if (bookDAO.deleteBook(book.getId())) {
                        Toast.makeText(this, "Đã xóa!", Toast.LENGTH_SHORT).show();
                        loadBooks();
                    } else {
                        Toast.makeText(this, "Xóa thất bại!", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    // Mở thư viện ảnh
    private void openGallery() {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_OPEN_DOCUMENT); // Dùng cái này để lấy quyền đọc lâu dài
        startActivityForResult(Intent.createChooser(intent, "Chọn ảnh bìa"), PICK_IMAGE_REQUEST);
    }

    // Nhận kết quả chọn ảnh
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            selectedImageUri = data.getData();

            // Cấp quyền đọc vĩnh viễn cho URI này (để lần sau mở app vẫn thấy ảnh)
            try {
                getContentResolver().takePersistableUriPermission(selectedImageUri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
            } catch (Exception e) {
                e.printStackTrace();
            }

            if (imgPreviewInDialog != null) {
                imgPreviewInDialog.setImageURI(selectedImageUri);
            }
        }
    }
}