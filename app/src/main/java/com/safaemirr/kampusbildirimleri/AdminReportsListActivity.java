package com.safaemirr.kampusbildirimleri;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;

public class AdminReportsListActivity extends AppCompatActivity {

    // Admin raporlarını listelemek için RecyclerView ve adapter kullanıyoruz
    RecyclerView recyclerAdminReports;
    ReportAdapter adapter;

    // Arama işlemi için kullandığımız input alanı
    EditText etSearchAdmin;

    // Filtre başlığı ve filtre seçeneklerini tuttuğumuz layoutlar
    LinearLayout layoutFilterHeaderAdmin, layoutFilterOptionsAdmin;
    TextView txtFilterSelectedAdmin;
    ImageView imgFilterArrowAdmin;

    // Filtre seçenekleri
    TextView optionAllAdmin, optionOpenAdmin, optionPendingAdmin, optionSolvedAdmin;

    // Veritabanı işlemleri için DatabaseHelper nesnesini kullanıyoruz
    DatabaseHelper db;

    // Tüm raporları tuttuğumuz ana liste
    ArrayList<Report> fullList = new ArrayList<>();

    // Aktif filtre ve arama metnini tutuyoruz
    String activeFilter = "Tümü";
    String activeSearch = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_reports_list);

        // Veritabanı bağlantısını oluşturuyoruz
        db = new DatabaseHelper(this);

        // RecyclerView yapılandırmasını yapıyoruz
        recyclerAdminReports = findViewById(R.id.recyclerAdminReports);
        recyclerAdminReports.setLayoutManager(new LinearLayoutManager(this));

        // Arama alanını tanımlıyoruz
        etSearchAdmin = findViewById(R.id.etSearchAdmin);

        // Filtre alanlarını tanımlıyoruz
        layoutFilterHeaderAdmin  = findViewById(R.id.layoutFilterHeaderAdmin);
        layoutFilterOptionsAdmin = findViewById(R.id.layoutFilterOptionsAdmin);
        txtFilterSelectedAdmin   = findViewById(R.id.txtFilterSelectedAdmin);
        imgFilterArrowAdmin      = findViewById(R.id.imgFilterArrowAdmin);

        // Filtre seçeneklerini tanımlıyoruz
        optionAllAdmin     = findViewById(R.id.optionAllAdmin);
        optionOpenAdmin    = findViewById(R.id.optionOpenAdmin);
        optionPendingAdmin = findViewById(R.id.optionPendingAdmin);
        optionSolvedAdmin  = findViewById(R.id.optionSolvedAdmin);

        // Geri butonuna basıldığında önceki ekrana dönüyoruz
        findViewById(R.id.btnBackAdminReports).setOnClickListener(v -> finish());

        // Verileri ilk kez yüklüyoruz
        loadData();

        // Arama ve filtreleme işlemlerini ayarlıyoruz
        setupSearch();
        setupFilter();
    }

    @Override
    protected void onResume() {
        super.onResume();

        // Ekran her açıldığında verileri güncelliyoruz
        loadData();
        applyFilters();
    }

    // Admin için tüm raporları veritabanından alıyoruz
    private void loadData() {
        fullList = db.getAllReports();
        if (fullList == null) fullList = new ArrayList<>();

        adapter = new ReportAdapter(this, fullList);
        recyclerAdminReports.setAdapter(adapter);
    }

    // Arama alanına yazılan metni dinliyor ve filtreleri uyguluyoruz
    private void setupSearch() {
        etSearchAdmin.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void afterTextChanged(Editable s) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                activeSearch = s.toString().trim();
                applyFilters();
            }
        });
    }

    // Filtre menüsünü ve filtre seçeneklerini ayarlıyoruz
    private void setupFilter() {

        layoutFilterHeaderAdmin.setOnClickListener(v -> toggleFilterMenu());

        optionAllAdmin.setOnClickListener(v -> setFilter("Tümü"));
        optionOpenAdmin.setOnClickListener(v -> setFilter("Açık"));
        optionPendingAdmin.setOnClickListener(v -> setFilter("İnceleniyor"));
        optionSolvedAdmin.setOnClickListener(v -> setFilter("Çözüldü"));
    }

    // Filtre menüsünü açıp kapatıyoruz
    private void toggleFilterMenu() {
        if (layoutFilterOptionsAdmin.getVisibility() == View.VISIBLE) {
            layoutFilterOptionsAdmin.setVisibility(View.GONE);
            imgFilterArrowAdmin.setRotation(0);
        } else {
            layoutFilterOptionsAdmin.setVisibility(View.VISIBLE);
            imgFilterArrowAdmin.setRotation(180);
        }
    }

    // Seçilen filtreyi aktif hale getiriyoruz
    private void setFilter(String filter) {
        activeFilter = filter;
        txtFilterSelectedAdmin.setText(filter);

        layoutFilterOptionsAdmin.setVisibility(View.GONE);
        imgFilterArrowAdmin.setRotation(0);

        applyFilters();
    }

    // Arama metni ve durum filtresini birlikte uyguluyoruz
    private void applyFilters() {

        ArrayList<Report> filteredList = new ArrayList<>();
        String search = activeSearch.toLowerCase();

        for (Report r : fullList) {

            String status = r.getStatus() == null ? "" : r.getStatus();
            String title  = r.getTitle() == null ? "" : r.getTitle();
            String desc   = r.getDescription() == null ? "" : r.getDescription();

            boolean statusOK =
                    activeFilter.equals("Tümü") ||
                            status.equalsIgnoreCase(activeFilter);

            boolean searchOK =
                    title.toLowerCase().contains(search) ||
                            desc.toLowerCase().contains(search);

            if (statusOK && searchOK) {
                filteredList.add(r);
            }
        }

        // Filtrelenmiş listeyi adapter üzerinden güncelliyoruz
        adapter.updateData(filteredList);
    }
}
