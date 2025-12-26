package com.safaemirr.kampusbildirimleri;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptor;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;

public class MapActivity extends AppCompatActivity implements OnMapReadyCallback {

    // Google Map nesnesini tutuyoruz
    private GoogleMap googleMap;

    // Harita kullanım modlarını belirliyoruz
    private boolean selectMode = false;
    private boolean viewMode   = false;

    // Seçilen marker ve koordinat bilgisini tutuyoruz
    private Marker selectedMarker = null;
    private LatLng selectedLatLng = null;

    // Dışarıdan gelen konum ve kategori bilgisini tutuyoruz
    private LatLng passedLatLng = null;
    private String passedCategory = null;

    // Harita üzerinde göstereceğimiz tüm raporları tutuyoruz
    private ArrayList<Report> allReports = new ArrayList<>();

    // Veritabanı işlemleri için DatabaseHelper nesnesini kullanıyoruz
    private DatabaseHelper db;

    // Kategori sabitlerini tanımlıyoruz
    private static final String CAT_ALL      = "Tümü";
    private static final String CAT_SECURITY = "Güvenlik";
    private static final String CAT_LOST     = "Kayıp Eşya";
    private static final String CAT_VIOLENCE = "Şiddet / Kavga";
    private static final String CAT_THEFT    = "Hırsızlık";
    private static final String CAT_HEALTH   = "Sağlık";
    private static final String CAT_ENV      = "Çevre / Temizlik";
    private static final String CAT_TECH     = "Teknik Arıza";
    private static final String CAT_OTHER    = "Diğer";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map);

        // Veritabanı bağlantısını oluşturuyoruz
        db = new DatabaseHelper(this);

        // Intent üzerinden gelen modu alıyoruz
        Intent intent = getIntent();
        String mode = intent.getStringExtra("mode");
        selectMode = "select".equals(mode);
        viewMode   = "view".equals(mode);

        // View mode aktifse tek bir konum bilgisini alıyoruz
        if (viewMode) {
            double lat = intent.getDoubleExtra("lat", 0);
            double lng = intent.getDoubleExtra("lng", 0);
            passedCategory = intent.getStringExtra("category");
            if (lat != 0 && lng != 0) passedLatLng = new LatLng(lat, lng);
        }

        // Geri butonuna basıldığında önceki ekrana dönüyoruz
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        // Harita fragmentini alıp async olarak yüklüyoruz
        SupportMapFragment mapFragment =
                (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.mapFragment);

        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        // Select mode aktifse konum onay butonunu gösteriyoruz
        Button btnConfirm = findViewById(R.id.btnConfirmLocation);
        if (btnConfirm != null) {
            btnConfirm.setVisibility(selectMode ? View.VISIBLE : View.GONE);

            btnConfirm.setOnClickListener(v -> {
                if (!selectMode) return;

                if (selectedLatLng == null) {
                    Toast.makeText(this, "Konum seçiniz", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Seçilen konumu geri gönderiyoruz
                Intent result = new Intent();
                result.putExtra("lat", selectedLatLng.latitude);
                result.putExtra("lng", selectedLatLng.longitude);
                setResult(RESULT_OK, result);
                finish();
            });
        }
    }

    @Override
    public void onMapReady(@NonNull GoogleMap map) {
        googleMap = map;

        // Özel info window yapısını kullanıyoruz
        googleMap.setInfoWindowAdapter(new CustomInfoWindowAdapter(this));

        // Başlangıç konumu olarak Atatürk Üniversitesi merkezini ayarlıyoruz
        LatLng atauni = new LatLng(39.898555, 41.245585);
        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(atauni, 15.0f));

        // Kullanıcının mevcut konumunu aktif ediyoruz
        enableLocationLayer();

        // Select mode aktifse sadece konum seçme işlemini yapıyoruz
        if (selectMode) {
            View filterScroll = findViewById(R.id.filterScroll);
            if (filterScroll != null) filterScroll.setVisibility(View.GONE);

            enablePickLocationMode();
            return;
        }

        // View mode aktifse tek bir konumu gösteriyoruz
        if (viewMode && passedLatLng != null) {
            View filterScroll = findViewById(R.id.filterScroll);
            if (filterScroll != null) filterScroll.setVisibility(View.GONE);

            showSingleLocation();
            enableMarkerClickNavigation();
            return;
        }

        // Normal modda tüm raporları alıp filtreleme yapıyoruz
        ArrayList<Report> tmp = db.getAllReports();
        if (tmp != null) allReports = tmp;

        setupChipFilter();

        // İlk açılışta tüm markerları gösteriyoruz
        googleMap.clear();
        loadMarkersByCategory(CAT_ALL);

        enableMarkerClickNavigation();
    }

    // Chip filtre yapısını ayarlıyoruz
    private void setupChipFilter() {
        ChipGroup chipGroup = findViewById(R.id.chipGroupFilter);
        if (chipGroup == null) return;

        chipGroup.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == View.NO_ID || googleMap == null) return;

            Chip chip = findViewById(checkedId);
            if (chip == null) return;

            String selectedCategory = chip.getText().toString().trim();

            googleMap.clear();
            loadMarkersByCategory(selectedCategory);
        });
    }

    // Seçilen kategoriye göre markerları yüklüyoruz
    private void loadMarkersByCategory(String category) {
        if (googleMap == null || allReports == null) return;

        for (Report r : allReports) {
            if (r == null) continue;
            if (r.getLatitude() == 0 || r.getLongitude() == 0) continue;

            String reportCategory = (r.getCategory() == null) ? "" : r.getCategory().trim();

            if (!CAT_ALL.equals(category) && !reportCategory.equals(category)) {
                continue;
            }

            LatLng pos = new LatLng(r.getLatitude(), r.getLongitude());
            int iconRes = getMarkerIcon(reportCategory);

            Marker marker = googleMap.addMarker(
                    new MarkerOptions()
                            .position(pos)
                            .title(r.getTitle())
                            .snippet(reportCategory)
                            .icon(vectorToBitmap(this, iconRes))
            );

            if (marker != null) marker.setTag(r);
        }
    }

    // Tek bir konumu harita üzerinde gösteriyoruz
    private void showSingleLocation() {
        googleMap.clear();

        int iconRes = getMarkerIcon(passedCategory);

        Marker marker = googleMap.addMarker(
                new MarkerOptions()
                        .position(passedLatLng)
                        .title("Bildirilen Konum")
                        .snippet(passedCategory)
                        .icon(vectorToBitmap(this, iconRes))
        );

        if (marker != null) marker.showInfoWindow();
        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(passedLatLng, 17f));
    }

    // Marker ve info window tıklamalarını yönetiyoruz
    private void enableMarkerClickNavigation() {
        googleMap.setOnMarkerClickListener(marker -> {
            marker.showInfoWindow();
            return true;
        });

        googleMap.setOnInfoWindowClickListener(marker -> {
            Object tag = marker.getTag();
            if (tag instanceof Report) {
                Report r = (Report) tag;
                Intent intent = new Intent(this, ReportDetailActivity.class);
                intent.putExtra("report_id", r.getId());
                startActivity(intent);
            }
        });
    }

    // Harita üzerinden konum seçme işlemini aktif ediyoruz
    private void enablePickLocationMode() {
        googleMap.setOnMapClickListener(latLng -> {
            if (selectedMarker != null) selectedMarker.remove();
            selectedLatLng = latLng;

            selectedMarker = googleMap.addMarker(
                    new MarkerOptions()
                            .position(latLng)
                            .title("Seçilen Konum")
                            .icon(vectorToBitmap(this, R.drawable.pin_other))
            );

            googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(latLng, 16f));
        });
    }

    // Kullanıcı konum iznini kontrol edip aktif ediyoruz
    private void enableLocationLayer() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 101);
            return;
        }
        googleMap.setMyLocationEnabled(true);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull int[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 101 && grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            enableLocationLayer();
        }
    }

    // Kategoriye göre marker ikonunu belirliyoruz
    private int getMarkerIcon(String category) {
        if (category == null) return R.drawable.pin_other;

        switch (category.trim()) {
            case CAT_SECURITY: return R.drawable.pin_security;
            case CAT_LOST:     return R.drawable.pin_lost;
            case CAT_VIOLENCE: return R.drawable.pin_violence;
            case CAT_THEFT:    return R.drawable.pin_theft;
            case CAT_HEALTH:   return R.drawable.pin_health;
            case CAT_ENV:      return R.drawable.pin_environment;
            case CAT_TECH:     return R.drawable.pin_technical;
            case CAT_OTHER:    return R.drawable.pin_other;
            default:           return R.drawable.pin_other;
        }
    }

    // Vector drawable ikonları bitmap'e çeviriyoruz
    private BitmapDescriptor vectorToBitmap(Context context, int vectorResId) {
        Drawable vectorDrawable = ContextCompat.getDrawable(context, vectorResId);
        if (vectorDrawable == null) return null;

        vectorDrawable.setBounds(0, 0,
                vectorDrawable.getIntrinsicWidth(),
                vectorDrawable.getIntrinsicHeight());

        Bitmap bitmap = Bitmap.createBitmap(
                vectorDrawable.getIntrinsicWidth(),
                vectorDrawable.getIntrinsicHeight(),
                Bitmap.Config.ARGB_8888);

        Canvas canvas = new Canvas(bitmap);
        vectorDrawable.draw(canvas);

        return BitmapDescriptorFactory.fromBitmap(bitmap);
    }

    // Marker bilgi penceresi için özel adapter kullanıyoruz
    class CustomInfoWindowAdapter implements GoogleMap.InfoWindowAdapter {

        private final View window;

        CustomInfoWindowAdapter(Context context) {
            window = View.inflate(context, R.layout.custom_info_window, null);
        }

        // Info window içeriğini dolduruyoruz
        private void render(Marker marker, View view) {
            TextView title = view.findViewById(R.id.info_title);
            TextView snippet = view.findViewById(R.id.info_snippet);

            if (title != null) title.setText(marker.getTitle());

            if (snippet != null) {
                String snip = marker.getSnippet();
                if (snip != null && !snip.isEmpty()) {
                    snippet.setText(snip);
                    snippet.setVisibility(View.VISIBLE);
                } else {
                    snippet.setVisibility(View.GONE);
                }
            }
        }

        @Override
        public View getInfoWindow(Marker marker) {
            render(marker, window);
            return window;
        }

        @Override
        public View getInfoContents(Marker marker) {
            return null;
        }
    }
}
