package com.safaemirr.kampusbildirimleri;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

public class ForgotPasswordActivity extends AppCompatActivity {

    // === Şifremi unuttum ekranında kullanılan UI elemanları ===
    private EditText etForgotEmail;
    private TextView tvForgotMessage;
    private Button btnForgotSend;

    // === Veritabanı işlemleri için helper ===
    private DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // === Forgot Password ekranının layout'unu bağlıyoruz ===
        setContentView(R.layout.activity_forgot_password);

        // === Database helper başlatılıyor ===
        db = new DatabaseHelper(this);

        // === XML tarafındaki UI elemanlarını Java ile bağlıyoruz ===
        etForgotEmail = findViewById(R.id.etForgotEmail);
        tvForgotMessage = findViewById(R.id.tvForgotMessage);
        btnForgotSend = findViewById(R.id.btnForgotSend);

        // === Geri butonuna basıldığında bir önceki ekrana dön ===
        findViewById(R.id.btnBackForgot).setOnClickListener(v -> finish());

        // === Gönder butonuna basıldığında şifre sıfırlama işlemi ===
        btnForgotSend.setOnClickListener(v -> {

            // === Kullanıcının girdiği e-posta adresi alınıyor ===
            String email = etForgotEmail.getText().toString().trim();

            // === Önce bilgilendirme mesajını gizliyoruz ===
            tvForgotMessage.setVisibility(View.GONE);

            // === E-posta alanı boş mu kontrolü ===
            if (email.isEmpty()) {
                tvForgotMessage.setText("Lütfen e-posta adresinizi giriniz.");
                tvForgotMessage.setVisibility(View.VISIBLE);
                return;
            }

            // === Girilen e-posta sistemde kayıtlı mı kontrol ediliyor ===
            boolean exists = db.isEmailExists(email);

            if (exists) {
                // === E-posta sistemde varsa kullanıcıya bilgi ver ===
                tvForgotMessage.setText("E-posta adresinize sıfırlama bağlantısı gönderildi.");
                tvForgotMessage.setTextColor(0xFF2E7D32); // yeşil
                tvForgotMessage.setVisibility(View.VISIBLE);
            } else {
                // === E-posta sistemde yoksa hata mesajı ===
                tvForgotMessage.setText("Bu e-posta adresi sistemde kayıtlı değil.");
                tvForgotMessage.setTextColor(0xFFD32F2F); // kırmızı
                tvForgotMessage.setVisibility(View.VISIBLE);
            }
        });
    }
}
