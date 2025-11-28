package com.example.bansachtructuyen.utils;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;

import java.util.ArrayList;
import java.util.List;

public class AccountStorage {
    // 👇 QUAN TRỌNG: Đã đổi tên file để reset toàn bộ dữ liệu cũ
    private static final String PREF_NAME = "saved_accounts_final_v3";

    private static final String KEY_ACCOUNTS = "accounts";
    private static final String KEY_CURRENT_USER = "current_user";

    // 📌 1. Thêm 1 tài khoản vào danh sách lịch sử
    public static void addAccount(Context ctx, String username) {
        SharedPreferences prefs = ctx.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String json = prefs.getString(KEY_ACCOUNTS, "[]");

        try {
            JSONArray arr = new JSONArray(json);
            if (!containsUser(arr, username)) {
                arr.put(username);
                prefs.edit().putString(KEY_ACCOUNTS, arr.toString()).apply();
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    // 📌 2. Lưu tài khoản hiện tại đang đăng nhập
    public static void setCurrentUser(Context ctx, String username) {
        SharedPreferences prefs = ctx.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY_CURRENT_USER, username).apply();
    }

    // 📌 3. Lấy tài khoản hiện tại (để hiển thị hoặc thanh toán)
    public static String getCurrentUser(Context ctx) {
        SharedPreferences prefs = ctx.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_CURRENT_USER, "");
    }

    // 📌 4. Đăng xuất (Xóa session hiện tại)
    public static void clear(Context ctx) {
        SharedPreferences prefs = ctx.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        // Chỉ xóa người dùng hiện tại, giữ lại danh sách tài khoản đã lưu
        prefs.edit().remove(KEY_CURRENT_USER).apply();
    }

    // 📌 5. Lấy toàn bộ danh sách tài khoản đã lưu
    public static List<String> getAccounts(Context ctx) {
        SharedPreferences prefs = ctx.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String json = prefs.getString(KEY_ACCOUNTS, "[]");
        List<String> list = new ArrayList<>();

        try {
            JSONArray arr = new JSONArray(json);
            for (int i = 0; i < arr.length(); i++) {
                list.add(arr.getString(i));
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }

        return list;
    }

    // 📌 6. Lấy tài khoản đăng nhập gần nhất (để điền sẵn vào ô Login)
    public static String getLastAccount(Context ctx) {
        List<String> accounts = getAccounts(ctx);
        if (accounts.isEmpty()) return "";
        return accounts.get(accounts.size() - 1);
    }

    // 📌 7. Xóa sạch toàn bộ dữ liệu (Reset app)
    public static void clearAccounts(Context ctx) {
        SharedPreferences prefs = ctx.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit().clear().apply();
    }

    // 📌 8. Xóa 1 tài khoản cụ thể khỏi danh sách
    public static void removeAccount(Context ctx, String username) {
        SharedPreferences prefs = ctx.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String json = prefs.getString(KEY_ACCOUNTS, "[]");

        try {
            JSONArray arr = new JSONArray(json);
            JSONArray newArr = new JSONArray();

            for (int i = 0; i < arr.length(); i++) {
                if (!arr.getString(i).equals(username)) {
                    newArr.put(arr.getString(i));
                }
            }

            prefs.edit().putString(KEY_ACCOUNTS, newArr.toString()).apply();

            // Nếu xóa tài khoản đang đăng nhập -> đăng xuất luôn
            String currentUser = getCurrentUser(ctx);
            if (currentUser.equals(username)) {
                clear(ctx);
            }

        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    // Helper: Kiểm tra user đã có trong mảng JSON chưa
    private static boolean containsUser(JSONArray arr, String username) throws JSONException {
        for (int i = 0; i < arr.length(); i++) {
            if (arr.getString(i).equalsIgnoreCase(username)) return true;
        }
        return false;
    }
}