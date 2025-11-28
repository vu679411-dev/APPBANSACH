package com.example.bansachtructuyen.model;

public class Voucher {
    private String title;       // Tên: Freeship, Giảm giá...
    private String description; // Mô tả: Đơn từ 0đ...
    private String amount;      // Số tiền: 20k, 15%...
    private String date;        // Hạn sử dụng

    public Voucher(String title, String description, String amount, String date) {
        this.title = title;
        this.description = description;
        this.amount = amount;
        this.date = date;
    }

    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getAmount() { return amount; }
    public String getDate() { return date; }
}