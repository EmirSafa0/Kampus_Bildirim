package com.safaemirr.kampusbildirimleri;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;

public class EmergencyActivity extends AppCompatActivity {

    // Arayüz bileşenleri
    RecyclerView recyclerView;
    TextView btnBack, txtEmpty;
    FloatingActionButton fabAdd;

    // Veri setleri ve yardımcı sınıflar
    DatabaseHelper db;
    ArrayList<Emergency> emergencyList;
    EmergencyAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_emergency);

        db = new DatabaseHelper(this);

        // Görsel nesneleri bağlayalım
        recyclerView = findViewById(R.id.recyclerEmergency);
        btnBack      = findViewById(R.id.btnBackEmergency);
        fabAdd       = findViewById(R.id.fabAddEmergency);
        txtEmpty     = findViewById(R.id.txtEmptyEmergency);

        // Geri butonu tıklama olayı
        btnBack.setOnClickListener(v -> finish());

        // Liste yapısını (RecyclerView) dikey hizada yapılandır
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Acil durumları DB'den çekip listele
        loadEmergencies();

        // Yetki kontrolü: Sadece adminler yeni acil durum ekleyebilir
        if (isAdmin()) {
            fabAdd.setVisibility(View.VISIBLE);
            fabAdd.setOnClickListener(v ->
                    startActivity(
                            new Intent(EmergencyActivity.this, AddEmergencyActivity.class)
                    )
            );
        } else {
            fabAdd.setVisibility(View.GONE);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Sayfaya dönüldüğünde (yeni kayıt sonrası vb.) listeyi tazele
        loadEmergencies();
    }

    // Veritabanındaki aktif acil durum bildirimlerini listeler
    private void loadEmergencies() {

        emergencyList = db.getActiveEmergencies();

        // Liste boşsa kullanıcıya bilgi mesajı göster, doluysa adapter'ı bağla
        if (emergencyList == null || emergencyList.isEmpty()) {
            txtEmpty.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            txtEmpty.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);

            adapter = new EmergencyAdapter(this, emergencyList);
            recyclerView.setAdapter(adapter);
        }
    }

    // Kullanıcının admin yetkisi olup olmadığını Session üzerinden sorgular
    private boolean isAdmin() {
        String email = SessionManager.getUserEmail(this);
        if (email == null) return false;

        String role = db.getUserRole(email);
        return "ADMIN".equalsIgnoreCase(role);
    }
}