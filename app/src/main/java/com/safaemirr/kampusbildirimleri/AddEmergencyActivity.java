package com.safaemirr.kampusbildirimleri;

import androidx.appcompat.app.AppCompatActivity;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AddEmergencyActivity extends AppCompatActivity {

    // Görsel bileşenler
    EditText etTitle, etDescription;
    Button btnPublish;
    TextView btnBack;

    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_emergency);

        db = new DatabaseHelper(this);

        // UI elemanlarını XML tarafındaki ID'leri ile bağlayalım
        etTitle       = findViewById(R.id.etTitle);
        etDescription = findViewById(R.id.etDescription);
        btnPublish    = findViewById(R.id.btnPublish);
        btnBack       = findViewById(R.id.btnBackAdd);

        btnBack.setOnClickListener(v -> finish());

        // Yetki Kontrolü: Admin olmayan kullanıcılar için yayınlama butonunu kapat
        if (!isAdmin()) {
            btnPublish.setEnabled(false);
            btnPublish.setAlpha(0.4f);

            Toast.makeText(
                    this,
                    "Bu ekran sadece ADMIN tarafından kullanılabilir!",
                    Toast.LENGTH_LONG
            ).show();
        }

        btnPublish.setOnClickListener(v -> publishEmergency());
    }

    // Kullanıcının admin olup olmadığını SharedPreferences ve DB üzerinden kontrol etme
    private boolean isAdmin() {
        SharedPreferences prefs =
                getSharedPreferences("UserSession", MODE_PRIVATE);

        String email = prefs.getString("email", "");
        String role  = db.getUserRole(email);

        return "ADMIN".equalsIgnoreCase(role);
    }

    // Formdaki bilgileri doğrulayıp yeni bir acil durum bildirimi oluşturur
    private void publishEmergency() {

        // Güvenlik amaçlı tekrar admin kontrolü
        if (!isAdmin()) {
            Toast.makeText(this, "Sadece admin acil durum yayınlayabilir!", Toast.LENGTH_SHORT).show();
            return;
        }

        String title = etTitle.getText().toString().trim();
        String desc  = etDescription.getText().toString().trim();

        // Boş alan kontrolü
        if (title.isEmpty()) {
            etTitle.setError("Başlık boş olamaz");
            return;
        }

        if (desc.isEmpty()) {
            etDescription.setError("Açıklama boş olamaz");
            return;
        }

        // Kategori ve güncel tarih bilgisini hazırlayalım
        String category = "Acil Durum";
        String date = new SimpleDateFormat(
                "dd.MM.yyyy HH:mm",
                Locale.getDefault()
        ).format(new Date());

        // Veriyi DB'ye kaydedelim
        boolean success = db.addAnnouncement(
                title,
                desc,
                category,
                date
        );

        if (success) {
            Toast.makeText(this, "🚨 Acil durum bildirimi yayınlandı!", Toast.LENGTH_SHORT).show();
            finish(); // İşlem başarılıysa ekrandan çık
        } else {
            Toast.makeText(this, "Acil durum eklenirken hata oluştu!", Toast.LENGTH_LONG).show();
        }
    }
}