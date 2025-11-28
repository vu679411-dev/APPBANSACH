package com.example.bansachtructuyen;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bansachtructuyen.adapter.BookAdapter;
import com.example.bansachtructuyen.data.BookDAO;
import com.example.bansachtructuyen.model.Book;
import com.example.bansachtructuyen.utils.AccountStorage;
import com.example.bansachtructuyen.utils.CartManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    RecyclerView rvBooks;
    EditText edtSearch;
    ImageView ivMenu, ivFilter, ivCart;
    TabLayout tabLayout;
    DrawerLayout drawerLayout;
    NavigationView navView;
    BottomNavigationView bottomNav;

    BookDAO dao;
    List<Book> books;
    BookAdapter adapter;
    boolean isGrid = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 🔥 THÊM TRY-CATCH ĐỂ BẮT LỖI CRASH
        try {
            setContentView(R.layout.activity_main);

            initViews();

            // Cấu hình RecyclerView
            if (rvBooks != null) {
                rvBooks.setLayoutManager(new GridLayoutManager(this, 2));
                // Thêm dòng này để tránh lỗi kẹt cuộn nếu dùng NestedScrollView
                rvBooks.setNestedScrollingEnabled(false);
            }

            books = new ArrayList<>();
            adapter = new BookAdapter(this, books, b -> {
                Intent intent = new Intent(MainActivity.this, BookDetailActivity.class);
                intent.putExtra("book", b);
                startActivity(intent);
            });

            if (rvBooks != null) {
                rvBooks.setAdapter(adapter);
            }

            // Database & Dữ liệu
            dao = new BookDAO(this);

            // Gọi đúng hàm getAllBooks()
            if (dao.getAllBooks().isEmpty()) {
                seedData();
            }
            loadData();

            handleEvents();

        } catch (Exception e) {
            // Nếu có lỗi, in ra màn hình thay vì thoát ứng dụng
            e.printStackTrace();
            Toast.makeText(this, "Lỗi Main: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void initViews() {
        drawerLayout = findViewById(R.id.drawerLayout);
        navView = findViewById(R.id.navView);
        bottomNav = findViewById(R.id.bottomNav);
        rvBooks = findViewById(R.id.rvBooks);
        edtSearch = findViewById(R.id.edtSearch);
        ivMenu = findViewById(R.id.ivMenu);
        ivFilter = findViewById(R.id.ivFilter);
        ivCart = findViewById(R.id.ivCart);
        tabLayout = findViewById(R.id.tabLayout);

        // 🔥 QUAN TRỌNG: Kiểm tra tabLayout khác null mới addTab
        // Nếu file XML chưa có ID tabLayout thì dòng dưới sẽ gây crash
        if (tabLayout != null) {
            tabLayout.addTab(tabLayout.newTab().setText("TẤT CẢ"));
            tabLayout.addTab(tabLayout.newTab().setText("VĂN HỌC"));
            tabLayout.addTab(tabLayout.newTab().setText("KINH DOANH"));
            tabLayout.addTab(tabLayout.newTab().setText("THIẾU NHI"));
        }
    }

    private void handleEvents() {
        // 1. Tìm kiếm
        if (edtSearch != null) {
            edtSearch.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
                @Override public void onTextChanged(CharSequence s, int st, int b, int c) {}
                @Override public void afterTextChanged(Editable s) { filter(s.toString().trim()); }
            });
        }

        // 2. Mở Menu trái
        if (ivMenu != null) {
            ivMenu.setOnClickListener(v -> {
                if (drawerLayout != null) drawerLayout.openDrawer(GravityCompat.START);
            });
        }

        // 3. Chuyển đổi Grid/List
        if (ivFilter != null) {
            ivFilter.setOnClickListener(v -> {
                isGrid = !isGrid;
                if (rvBooks != null) {
                    rvBooks.setLayoutManager(isGrid ? new GridLayoutManager(this, 2) : new LinearLayoutManager(this));
                    adapter.notifyDataSetChanged();
                    Toast.makeText(this, isGrid ? "Dạng lưới" : "Dạng danh sách", Toast.LENGTH_SHORT).show();
                }
            });
        }

        // 4. Vào giỏ hàng
        if (ivCart != null) {
            ivCart.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, CartActivity.class)));
        }

        // 5. Xử lý Bottom Navigation (Menu dưới)
        if (bottomNav != null) {
            bottomNav.setOnItemSelectedListener(item -> {
                int id = item.getItemId();
                if (id == R.id.nav_home) {
                    loadData();
                    return true;
                } else if (id == R.id.nav_notify) {
                    startActivity(new Intent(MainActivity.this, NotifyActivity.class));
                    return true;
                } else if (id == R.id.nav_profile) {
                    startActivity(new Intent(MainActivity.this, ProfileActivity.class));
                    return true;
                }
                return false;
            });
        }

        // 6. Xử lý Drawer Navigation (Menu trái)
        if (navView != null) {
            navView.setNavigationItemSelectedListener(item -> {
                int id = item.getItemId();
                String category = "";
                CartManager cartManager = new CartManager(MainActivity.this);

                if (id == R.id.nav_home) {
                    loadData();
                } else if (id == R.id.nav_mamnon) category = "Mầm non";
                else if (id == R.id.nav_thieunhi) category = "Thiếu nhi";
                else if (id == R.id.nav_kinang) category = "Kỹ năng";
                else if (id == R.id.nav_kinhdoanh) category = "Kinh doanh";
                else if (id == R.id.nav_mevabe) category = "Mẹ và bé";
                else if (id == R.id.nav_vanhoc) category = "Văn học";
                else if (id == R.id.nav_thamkhao) category = "Tham khảo";
                else if (id == R.id.nav_logout) {
                    AccountStorage.clear(this);
                    cartManager.clearCart();
                    Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                }

                if (!category.isEmpty()) {
                    filterByCategory(category);
                    Toast.makeText(this, "Đang lọc: " + category, Toast.LENGTH_SHORT).show();
                }

                if (drawerLayout != null) drawerLayout.closeDrawer(GravityCompat.START);
                return true;
            });
        }

        // 7. Xử lý Tab Layout
        if (tabLayout != null) {
            tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
                @Override
                public void onTabSelected(TabLayout.Tab tab) {
                    if (tab.getText() != null) {
                        String cat = tab.getText().toString();
                        if (cat.equals("TẤT CẢ")) loadData();
                        else filterByCategory(cat);
                    }
                }
                @Override public void onTabUnselected(TabLayout.Tab tab) {}
                @Override public void onTabReselected(TabLayout.Tab tab) {}
            });
        }
    }

    private void seedData() {
        // Đảm bảo Constructor của Book khớp với model của bạn
        dao.insertBook(new Book("S01", "Dế Mèn Phiêu Lưu Ký", "Tô Hoài", "VĂN HỌC", "Truyện thiếu nhi kinh điển", 50000, 70000, 0, 100, "book_demen"));
        dao.insertBook(new Book("S02", "Nhà Giả Kim", "Paulo Coelho", "VĂN HỌC", "Tiểu thuyết bán chạy nhất", 85000, 100000, 0, 50, "book_nhagiakim"));
        dao.insertBook(new Book("S03", "Đắc Nhân Tâm", "Dale Carnegie", "SÁCH KĨ NĂNG", "Nghệ thuật ứng xử", 76000, 80000, 0, 200, "book_dacnhantam"));
        dao.insertBook(new Book("S04", "Cha Giàu Cha Nghèo", "Robert Kiyosaki", "SÁCH KINH DOANH", "Tư duy tài chính", 90000, 120000, 0, 30, "book_chagiau"));
        dao.insertBook(new Book("S05", "Truyện Cổ Grimm", "Grimm", "SÁCH THIẾU NHI", "Tuyển tập truyện cổ tích", 150000, 200000, 0, 10, "book_grimm"));
        dao.insertBook(new Book("S06", "Ăn Dặm Kiểu Nhật", "Nhiều tác giả", "SÁCH MẸ VÀ BÉ", "Phương pháp nuôi dạy con", 65000, 80000, 0, 15, "book_andam"));
    }

    @SuppressLint("NotifyDataSetChanged")
    private void loadData() {
        if (books != null) {
            books.clear();
            books.addAll(dao.getAllBooks());
            if (adapter != null) adapter.notifyDataSetChanged();
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    private void filter(String keyword) {
        if (books == null) return;

        List<Book> temp = new ArrayList<>();
        List<Book> allBooks = dao.getAllBooks();

        for (Book b : allBooks) {
            // Kiểm tra null để tránh crash
            if (b.getTitle() != null && b.getTitle().toLowerCase().contains(keyword.toLowerCase())) {
                temp.add(b);
            }
        }
        books.clear();
        books.addAll(temp);
        if (adapter != null) adapter.notifyDataSetChanged();
    }

    @SuppressLint("NotifyDataSetChanged")
    private void filterByCategory(String category) {
        if (books == null) return;

        List<Book> temp = new ArrayList<>();
        List<Book> allBooks = dao.getAllBooks();

        for (Book b : allBooks) {
            if (b.getCategory() != null && b.getCategory().toLowerCase().contains(category.toLowerCase())) {
                temp.add(b);
            }
        }
        books.clear();
        books.addAll(temp);
        if (adapter != null) adapter.notifyDataSetChanged();

        if (temp.isEmpty()) {
            Toast.makeText(this, "Chưa có sách mục: " + category, Toast.LENGTH_SHORT).show();
        }
    }
}