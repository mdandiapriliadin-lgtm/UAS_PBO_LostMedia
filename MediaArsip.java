package model;

public class MediaArsip {
    private int id;
    private String judul;
    private String kategori;
    private int tahunRilis;
    private String sumberJejak;
    private String lokasiFisik;
    private String urlReferensi;
    private String statusArsip;
    private String catatan;

    public MediaArsip() {
    }

    public MediaArsip(
            int id,
            String judul,
            String kategori,
            int tahunRilis,
            String sumberJejak,
            String lokasiFisik,
            String urlReferensi,
            String statusArsip,
            String catatan
    ) {
        this.id = id;
        this.judul = judul;
        this.kategori = kategori;
        this.tahunRilis = tahunRilis;
        this.sumberJejak = sumberJejak;
        this.lokasiFisik = lokasiFisik;
        this.urlReferensi = urlReferensi;
        this.statusArsip = statusArsip;
        this.catatan = catatan;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getJudul() {
        return judul;
    }

    public void setJudul(String judul) {
        this.judul = judul;
    }

    public String getKategori() {
        return kategori;
    }

    public void setKategori(String kategori) {
        this.kategori = kategori;
    }

    public int getTahunRilis() {
        return tahunRilis;
    }

    public void setTahunRilis(int tahunRilis) {
        this.tahunRilis = tahunRilis;
    }

    public String getSumberJejak() {
        return sumberJejak;
    }

    public void setSumberJejak(String sumberJejak) {
        this.sumberJejak = sumberJejak;
    }

    public String getLokasiFisik() {
        return lokasiFisik;
    }

    public void setLokasiFisik(String lokasiFisik) {
        this.lokasiFisik = lokasiFisik;
    }

    public String getUrlReferensi() {
        return urlReferensi;
    }

    public void setUrlReferensi(String urlReferensi) {
        this.urlReferensi = urlReferensi;
    }

    public String getStatusArsip() {
        return statusArsip;
    }

    public void setStatusArsip(String statusArsip) {
        this.statusArsip = statusArsip;
    }

    public String getCatatan() {
        return catatan;
    }

    public void setCatatan(String catatan) {
        this.catatan = catatan;
    }

    @Override
    public String toString() {
        return judul + " (" + tahunRilis + ") - " + statusArsip;
    }
}