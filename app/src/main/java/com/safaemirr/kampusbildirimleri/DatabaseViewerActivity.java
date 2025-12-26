package com.safaemirr.kampusbildirimleri;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;

import java.util.ArrayList;

public class DatabaseViewerActivity extends AppCompatActivity {

    // Veritabaný tablolarýný görüntülemek için kullandýðýmýz butonlar
    Button btnUsers, btnAnnouncements, btnReports;

    // Seçilen verileri listelemek için kullandýðýmýz ListView
    ListView listData;

    // Veritabaný iþlemlerini gerçekleþtirmek için DatabaseHelper nesnesini kullanýyoruz
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_database_viewer);

        // Veritabaný baðlantýsýný oluþturuyoruz
        db = new DatabaseHelper(this);

        // Arayüz bileþenlerini tanýmlýyoruz
        btnUsers = findViewById(R.id.btnUsers);
        btnAnnouncements = findViewById(R.id.btnAnnouncements);
        btnReports = findViewById(R.id.btnReports);
        listData = findViewById(R.id.listData);

        // Geri butonuna basýldýðýnda önceki ekrana dönüyoruz
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        // Kullanýcý, duyuru ve rapor verilerini yüklemek için butonlarý baðlýyoruz
        btnUsers.setOnClickListener(v -> loadUsers());
        btnAnnouncements.setOnClickListener(v -> loadAnnouncements());
        btnReports.setOnClickListener(v -> loadReports());
    }

    // Kullanýcý verilerini veritabanýndan alýp listeliyoruz
    private void loadUsers() {
        ArrayList<String> data = new ArrayList<>();
        for (UserModel u : db.getAllUsers()) {
            data.add(u.getName() + " (" + u.getEmail() + ") | Role: " + u.getRole());
        }
        listData.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, data));
    }

    // Duyuru verilerini veritabanýndan alýp listeliyoruz
    private void loadAnnouncements() {
        ArrayList<String> data = new ArrayList<>();
        for (Emergency a : db.getAllAnnouncements()) {
            data.add(a.getTitle() + " - " + a.getCategory());
        }
        listData.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, data));
    }

    // Rapor verilerini veritabanýndan alýp listeliyoruz
    private void loadReports() {
        ArrayList<String> data = new ArrayList<>();
        for (Report r : db.getAllReports()) {
            data.add("#" + r.getId() + " " + r.getTitle() + " - " + r.getStatus());
        }
        listData.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, data));
    }
}
