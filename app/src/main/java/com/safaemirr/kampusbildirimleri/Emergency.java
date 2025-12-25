package com.safaemirr.kampusbildirimleri;

/**Uygulama içerisindeki acil durum verilerini temsil eden model sınıfı.*/
public class Emergency {

    // Veritabanı sütunları ile eşleşen alanlar
    private int id;
    private String title;
    private String description;
    private String category;
    private String status;   
    private String date;

    // Tam veri seti ile nesne oluşturma (Status dahil)
    public Emergency(int id,
                     String title,
                     String description,
                     String category,
                     String status,
                     String date) {

        this.id = id;
        this.title = title;
        this.description = description;
        this.category = category;
        this.status = status;
        this.date = date;
    }

    // Durum bilgisi olmayan eski veriler için varsayılan yapıcı metod
    public Emergency(int id,
                     String title,
                     String description,
                     String category,
                     String date) {

        this.id = id;
        this.title = title;
        this.description = description;
        this.category = category;
        this.status = "ACTIVE";   // Durumu varsayılan olarak AKTİF yapıyoruz
        this.date = date;
    }

    // ================= GETTERS (Veri Erişimi) ================= //

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getCategory() {
        return category;
    }

    public String getStatus() {
        return status;
    }

    public String getDate() {
        return date;
    }

    // ================= HELPERS (Yardımcı Kontroller) ================= //

    // Acil durumun yayında olup olmadığını kontrol eder
    public boolean isActive() {
        return "ACTIVE".equalsIgnoreCase(status);
    }

    // Acil durumun kapatılıp kapatılmadığını kontrol eder
    public boolean isClosed() {
        return "CLOSED".equalsIgnoreCase(status);
    }
}