package com.safaemirr.kampusbildirimleri;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

public class LoginActivity extends AppCompatActivity {

    // === Giriş ekranında kullanılacak UI elemanları ===
    private EditText etEmail, etPassword;
    private Button btnLogin;
    private TextView tvRegister, tvForgotPassword, tvError;

    // === Veritabanı işlemleri için helper ===
    private DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // === Kullanıcı daha önce giriş yaptıysa tekrar login göstermiyoruz ===
        // === Direkt ana sayfaya yönlendiriyoruz ===
        if (SessionManager.isLoggedIn(this)) {
            startActivity(new Intent(LoginActivity.this, MainActivity.class));
            finish();
            return;
        }

        // === Login ekranının layout'unu bağlıyoruz ===
        setContentView(R.layout.activity_login);

        // === Database helper başlatılıyor ===
        db = new DatabaseHelper(this);

        // === XML tarafındaki UI elemanlarını Java ile bağlıyoruz ===
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvRegister = findViewById(R.id.tvRegister);
        tvForgotPassword = findViewById(R.id.tvForgotPassword);
        tvError = findViewById(R.id.tvError);

        // === Giriş yap butonuna basıldığında login işlemi ===
        btnLogin.setOnClickListener(v -> doLogin());

        // === Kayıt ol yazısına basınca Register ekranına geç ===
        tvRegister.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class))
        );

        // === Şifremi unuttum alanı ===
        tvForgotPassword.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, ForgotPasswordActivity.class))
        );
    }

    // === Giriş işlemlerinin yapıldığı ana fonksiyon ===
    private void doLogin() {

        // === Kullanıcının girdiği e-posta ve şifre alınıyor ===
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        // === Önce hata mesajını gizliyoruz ===
        tvError.setVisibility(View.GONE);

        // === Alanlar boş mu kontrolü ===
        if (email.isEmpty() || password.isEmpty()) {
            tvError.setText("Lütfen e-posta ve şifrenizi giriniz.");
            tvError.setVisibility(View.VISIBLE);
            return;
        }

        // === Veritabanında kullanıcı var mı kontrolü ===
        boolean exists = db.checkUser(email, password);

        if (exists) {

            // === Kullanıcının rol bilgisini çekiyoruz ===
            String role = db.getUserRole(email);

            // === Giriş başarılıysa session bilgileri kaydediliyor ===
            SessionManager.saveUser(this, email, role);

            // === Login başarılı → Ana sayfaya geç ===
            startActivity(new Intent(LoginActivity.this, MainActivity.class));
            finish();

        } else {
            // === Giriş başarısızsa hata mesajı göster ===
            tvError.setText("E-posta veya şifreniz hatalı.");
            tvError.setVisibility(View.VISIBLE);
        }
    }
}
