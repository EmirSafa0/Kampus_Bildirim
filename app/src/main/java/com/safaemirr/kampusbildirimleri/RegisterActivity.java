package com.safaemirr.kampusbildirimleri;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

public class RegisterActivity extends AppCompatActivity {

    // === Kayıt ekranında kullanılacak input alanları ===
    private EditText etName, etEmail, etPassword, etUnit;
    private Button btnRegister;
    private TextView tvError;

    // === Veritabanı işlemleri için helper sınıfı ===
    private DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // === Register ekranının layout'unu bağlıyoruz ===
        setContentView(R.layout.activity_register);

        // === Database helper başlatılıyor ===
        db = new DatabaseHelper(this);

        // === XML tarafındaki UI elemanlarını Java ile eşliyoruz ===
        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etUnit = findViewById(R.id.etUnit);
        btnRegister = findViewById(R.id.btnRegister);
        tvError = findViewById(R.id.tvError);

        // === Kayıt ol butonuna basıldığında register işlemi ===
        btnRegister.setOnClickListener(v -> registerUser());
    }

    // === Kullanıcı kayıt işlemlerinin yapıldığı fonksiyon ===
    private void registerUser() {

        // === Kullanıcının girdiği bilgiler alınıyor ===
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String unit = etUnit.getText().toString().trim();

        // === Önce hata mesajını gizliyoruz ===
        tvError.setVisibility(View.GONE);

        // === Alanların boş olup olmadığı kontrolü ===
        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(email) ||
                TextUtils.isEmpty(password) || TextUtils.isEmpty(unit)) {
            tvError.setText("Lütfen tüm alanları doldurunuz.");
            tvError.setVisibility(View.VISIBLE);
            return;
        }

        // === Aynı e-posta daha önce kayıtlı mı kontrolü ===
        if (db.isEmailExists(email)) {
            tvError.setText("Bu e-posta zaten kayıtlı.");
            tvError.setVisibility(View.VISIBLE);
            return;
        }

        // === Kullanıcı veritabanına ekleniyor ===
        boolean inserted = db.addUser(name, email, password, unit);

        if (inserted) {
            // === Kayıt başarılıysa kullanıcıya bilgi veriliyor ===
            Toast.makeText(this, "Kayıt başarılı! Giriş yapabilirsiniz.", Toast.LENGTH_LONG).show();
            finish();
        } else {
            // === Kayıt sırasında hata oluşursa ===
            tvError.setText("Kayıt sırasında hata oluştu.");
            tvError.setVisibility(View.VISIBLE);
        }
    }
}
