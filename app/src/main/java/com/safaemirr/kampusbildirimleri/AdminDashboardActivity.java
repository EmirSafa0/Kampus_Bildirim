package com.safaemirr.kampusbildirimleri;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class AdminDashboardActivity extends AppCompatActivity {

    // Veritabanı işlemlerini gerçekleştirmek için DatabaseHelper nesnesini kullanıyoruz
    DatabaseHelper db;

    // Admin panelinde gösterdiğimiz rapor ve duyuru bilgilerini tutuyoruz
    TextView txtTotalReports, txtPendingReports, txtSolvedReports, txtAnnouncementCount, btnBackAdminDashboard;

    // Admin işlemleri için kullandığımız kart yapıları
    LinearLayout cardManageReports, cardManageAnnouncements, cardAddAnnouncement;

    // Admin çıkış işlemini gerçekleştirdiğimiz buton
    Button btnAdminLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        // Veritabanı bağlantısını oluşturuyoruz
        db = new DatabaseHelper(this);

        // Kullanıcı oturum bilgisini kontrol ediyoruz
        SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
        String email = prefs.getString("email", null);

        // Oturum bilgisi yoksa login ekranına yönlendiriyoruz
        if (email == null) {
            goToLogin();
            return;
        }

        // Kullanıcının rol bilgisini veritabanından alıyoruz
        String role = db.getUserRole(email);

        // Admin olmayan kullanıcıların bu ekrana erişmesini engelliyoruz
        if (!"ADMIN".equals(role)) {
            Toast.makeText(this, "Bu sayfaya erişim yetkiniz yok!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Arayüz bileşenlerini Activity ile bağlıyoruz
        txtTotalReports      = findViewById(R.id.txtTotalReports);
        txtPendingReports    = findViewById(R.id.txtPendingReports);
        txtSolvedReports     = findViewById(R.id.txtSolvedReports);
        txtAnnouncementCount = findViewById(R.id.txtAnnouncementCount);

        btnBackAdminDashboard = findViewById(R.id.btnBackAdminDashboard);
        btnAdminLogout        = findViewById(R.id.btnAdminLogout);

        cardManageReports       = findViewById(R.id.cardManageReports);
        cardManageAnnouncements = findViewById(R.id.cardManageAnnouncements);
        cardAddAnnouncement     = findViewById(R.id.cardAddAnnouncement);

        // Dashboard üzerinde gösterdiğimiz sayısal verileri veritabanından çekiyoruz
        txtTotalReports.setText(getString(R.string.total_reports, db.countReports()));
        txtPendingReports.setText(getString(R.string.pending_reports, db.countPendingReports()));
        txtSolvedReports.setText(getString(R.string.solved_reports, db.countSolvedReports()));
        txtAnnouncementCount.setText(getString(R.string.total_announcements, db.countAnnouncements()));

        // Rapor yönetim ekranına yönlendiriyoruz
        cardManageReports.setOnClickListener(v ->
                startActivity(new Intent(this, AdminReportsListActivity.class)));

        // Duyuru listeleme ekranına yönlendiriyoruz
        cardManageAnnouncements.setOnClickListener(v ->
                startActivity(new Intent(this, EmergencyActivity.class)));

        // Yeni duyuru ekleme ekranına yönlendiriyoruz
        cardAddAnnouncement.setOnClickListener(v ->
                startActivity(new Intent(this, AddEmergencyActivity.class)));

        // Ana ekrana geri dönüş işlemini yapıyoruz
        btnBackAdminDashboard.setOnClickListener(v -> goToMain());

        // Çıkış işlemini yapıyor ve login ekranına yönlendiriyoruz
        btnAdminLogout.setOnClickListener(v -> {
            prefs.edit().clear().apply();
            goToLogin();
        });

        // Geri tuşuna basıldığında ana ekrana yönlendiriyoruz
        getOnBackPressedDispatcher().addCallback(this, new androidx.activity.OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                goToMain();
            }
        });
    }

    // Kullanıcıyı ana ekrana yönlendiriyoruz
    private void goToMain() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(intent);
        finish();
    }

    // Kullanıcıyı login ekranına yönlendiriyoruz
    private void goToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }

}
