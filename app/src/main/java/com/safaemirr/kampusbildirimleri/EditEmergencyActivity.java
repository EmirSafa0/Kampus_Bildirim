package com.safaemirr.kampusbildirimleri;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

/** Mevcut acil durum bildirimlerini düzenlemek için kullanılan aktivite.*/
public class EditEmergencyActivity extends AppCompatActivity {

    // Düzenleme alanları ve butonlar
    EditText editTitle, editDescription;
    TextView btnSave, btnCancel;

    DatabaseHelper db;
    int announcementId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_emergency);

        db = new DatabaseHelper(this);

        // UI bileşenlerini XML tarafındaki ID'ler ile bağlayalım
        editTitle       = findViewById(R.id.editTitle);
        editDescription = findViewById(R.id.editDescription);
        btnSave   = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);

        // Intent üzerinden gelen mevcut verileri yakalayalım
        announcementId = getIntent().getIntExtra("id", -1);
        String oldTitle = getIntent().getStringExtra("title");
        String oldDesc  = getIntent().getStringExtra("description");

        // Geçersiz ID kontrolü
        if (announcementId == -1) {
            Toast.makeText(this, "Acil durum bulunamadı!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Form alanlarını eski verilerle dolduralım
        editTitle.setText(oldTitle != null ? oldTitle : "");
        editDescription.setText(oldDesc != null ? oldDesc : "");

        // Buton tıklama olayları
        btnCancel.setOnClickListener(v -> finish());
        btnSave.setOnClickListener(v -> saveChanges());
    }

    /** Değişiklikleri doğrulayıp veritabanında günceller.*/
    private void saveChanges() {

        String newTitle = editTitle.getText().toString().trim();
        String newDesc  = editDescription.getText().toString().trim();

        // Basit validasyon kontrolleri
        if (newTitle.isEmpty()) {
            editTitle.setError("Başlık boş olamaz");
            return;
        }

        if (newDesc.isEmpty()) {
            editDescription.setError("Açıklama boş olamaz");
            return;
        }

        // Kategori bilgisini sabit tutarak güncellemeyi yapalım
        String category = "Acil Durum";

        boolean updated = db.editAnnouncement(
                announcementId,
                newTitle,
                category,
                newDesc
        );

        if (updated) {
            Toast.makeText(this, "Acil durum güncellendi.", Toast.LENGTH_SHORT).show();
            finish(); // Başarılıysa sayfayı kapat ve geri dön
        } else {
            Toast.makeText(this, "Güncelleme başarısız!", Toast.LENGTH_SHORT).show();
        }
    }
}