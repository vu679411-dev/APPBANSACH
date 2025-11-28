package com.example.bansachtructuyen.model;

import java.io.Serializable;

public class Book implements Serializable {
    private int id;
    private String sku;       // Mã sách (Admin gọi là bookId)
    private String title;
    private String author;
    private String category;
    private String description;
    private String imagePath;
    private double price;     // Giá bán hiện tại
    private double oldPrice;  // 💰 Giá gốc (Admin gọi là salePrice)
    private int discount;     // 🔥 % giảm giá
    private int stock;

    // 👉 Biến lưu số lượng sách trong giỏ hàng (Mặc định là 1)
    private int quantityInCart = 1;

    public Book() {}

    // ✅ Constructor đầy đủ
    public Book(String sku, String title, String author, String category,
                String description, double price, double oldPrice, int discount,
                int stock, String imagePath) {
        this.sku = sku;
        this.title = title;
        this.author = author;
        this.category = category;
        this.description = description;
        this.price = price;
        this.oldPrice = oldPrice;
        this.discount = discount;
        this.stock = stock;
        this.imagePath = imagePath;
    }

    // ✅ Constructor tương thích code cũ
    public Book(String sku, String title, String author, String category,
                String description, double price, int stock, String imagePath) {
        this(sku, title, author, category, description, price, price, 0, stock, imagePath);
    }

    // === Getter & Setter ===

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }

    // 🔥 QUAN TRỌNG: Thêm 2 hàm này để AdminBookActivity không bị lỗi
    // Nó sẽ dùng chung dữ liệu với biến 'sku'
    public String getBookId() { return sku; }
    public void setBookId(String bookId) { this.sku = bookId; }

    // 🔥 QUAN TRỌNG: Thêm 2 hàm này để tương thích giá gốc
    // Nó sẽ dùng chung dữ liệu với biến 'oldPrice'
    public double getSalePrice() { return oldPrice; }
    public void setSalePrice(double salePrice) { this.oldPrice = salePrice; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public double getOldPrice() { return oldPrice; }
    public void setOldPrice(double oldPrice) { this.oldPrice = oldPrice; }

    public int getDiscount() { return discount; }
    public void setDiscount(int discount) { this.discount = discount; }

    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }

    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }

    // 👉 Getter & Setter cho số lượng trong giỏ
    public int getQuantityInCart() {
        return quantityInCart;
    }

    public void setQuantityInCart(int quantityInCart) {
        this.quantityInCart = quantityInCart;
    }

    // Hàm tự tính giảm giá
    public void autoCalculateDiscount() {
        if (oldPrice > 0 && price < oldPrice) {
            this.discount = (int) Math.round((1 - price / oldPrice) * 100);
        } else {
            this.discount = 0;
        }
    }
}