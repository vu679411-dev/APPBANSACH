package com.example.bansachtructuyen.model;

import android.graphics.Bitmap;

public class User {
    private int id;
    private String username;
    private String email;
    private String phone;
    private String password;

    // Mới thêm
    private int followers;
    private int following;
    private Bitmap avatar;

    // Constructor đầy đủ
    public User(int id, String username, String email, String phone, String password,
                int followers, int following, Bitmap avatar) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.phone = phone;
        this.password = password;
        this.followers = followers;
        this.following = following;
        this.avatar = avatar;
    }

    // Constructor cũ (giữ tương thích)
    public User(int id, String username, String email, String phone, String password) {
        this(id, username, email, phone, password, 0, 0, null);
    }

    public User(String username, String email, String phone, String password) {
        this(0, username, email, phone, password, 0, 0, null);
    }

    public User() {
        // default
    }

    // Getter và Setter
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public int getFollowers() { return followers; }
    public void setFollowers(int followers) { this.followers = followers; }

    public int getFollowing() { return following; }
    public void setFollowing(int following) { this.following = following; }

    public Bitmap getAvatar() { return avatar; }
    public void setAvatar(Bitmap avatar) { this.avatar = avatar; }
}
