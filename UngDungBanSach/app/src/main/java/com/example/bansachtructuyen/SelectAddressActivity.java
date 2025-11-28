package com.example.bansachtructuyen;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.HashMap;
import java.util.Map;

public class SelectAddressActivity extends AppCompatActivity {

    private ListView listView;
    private Button btnBack;

    private String selectedProvince = null;
    private String selectedDistrict = null;
    private String selectedWard = null;

    // Dữ liệu mẫu (đã thêm Bình Dương)
    private final String[] provinces = {
            "TP. Hồ Chí Minh",
            "Hà Nội",
            "Bình Dương"   // ➕ Thêm mới
    };

    private final Map<String, String[]> districts = new HashMap<String, String[]>() {{
        put("TP. Hồ Chí Minh", new String[]{"Quận 1", "Quận 3", "Quận 7"});
        put("Hà Nội", new String[]{"Ba Đình", "Hoàn Kiếm", "Cầu Giấy"});

        // ➕ Thêm Bình Dương
        put("Bình Dương", new String[]{
                "Thủ Dầu Một",
                "Dĩ An",
                "Thuận An",
        });
    }};

    private final Map<String, String[]> wards = new HashMap<String, String[]>() {{
        // HCM
        put("Quận 1", new String[]{"Phường Bến Nghé", "Phường Bến Thành"});
        put("Quận 3", new String[]{"Phường 3", "Phường 7"});
        put("Quận 7", new String[]{"Tân Phong", "Tân Phú"});

        // Hà Nội
        put("Ba Đình", new String[]{"Liễu Giai", "Đội Cấn"});
        put("Hoàn Kiếm", new String[]{"Hàng Trống", "Tràng Tiền"});
        put("Cầu Giấy", new String[]{"Dịch Vọng", "Nghĩa Tân"});

        // ➕ Bình Dương
        put("Thủ Dầu Một", new String[]{"Phú Cường", "Hiệp Thành","Chánh Nghĩa","Phú Hòa","Phú Lợi"});
        put("Dĩ An", new String[]{"Dĩ An", "Đông Hòa","Tân Bình","Tân Đông Hiệp","An Bình"});
        put("Thuận An", new String[]{"Lái Thiêu", "An Thạnh","Thuận Giao","Vĩnh Phú","Bình Chuẩn"});
    }};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_select_address);

        listView = findViewById(R.id.listViewAddress);
        btnBack = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(v -> finish());

        loadProvinces();
    }

    private void loadProvinces() {
        selectedProvince = null;
        selectedDistrict = null;
        selectedWard = null;

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, provinces);
        listView.setAdapter(adapter);

        listView.setOnItemClickListener((adapterView, view, i, l) -> {
            selectedProvince = provinces[i];
            loadDistricts(selectedProvince);
        });
    }

    private void loadDistricts(String province) {
        selectedDistrict = null;

        String[] list = districts.get(province);

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, list);
        listView.setAdapter(adapter);

        listView.setOnItemClickListener((adapterView, view, i, l) -> {
            selectedDistrict = list[i];
            loadWards(selectedDistrict);
        });
    }

    private void loadWards(String district) {
        String[] list = wards.get(district);

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, list);
        listView.setAdapter(adapter);

        listView.setOnItemClickListener((adapterView, view, i, l) -> {
            selectedWard = list[i];

            Intent data = new Intent();
            data.putExtra("province", selectedProvince);
            data.putExtra("district", selectedDistrict);
            data.putExtra("ward", selectedWard);

            setResult(RESULT_OK, data);
            finish();
        });
    }
}
