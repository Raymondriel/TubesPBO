package model;

public abstract class KamarBase {

    private int idKamar;
    private PemilikKost pemilik;
    private KategoriKamar kategori;
    private String nomorKamar;
    private String statusKamar; // 'Tersedia', 'Terisi', 'Perbaikan'
    protected double harga;
    private String fasilitas;

    public KamarBase() {
    }

    public KamarBase(int idKamar, PemilikKost pemilik, KategoriKamar kategori,
            String nomorKamar, String statusKamar, double harga, String fasilitas) {
        this.idKamar = idKamar;
        this.pemilik = pemilik;
        this.kategori = kategori;
        this.nomorKamar = nomorKamar;
        this.statusKamar = statusKamar;
        this.harga = harga;
        this.fasilitas = fasilitas;
    }

    public int getIdKamar() {
        return idKamar;
    }

    public void setIdKamar(int idKamar) {
        this.idKamar = idKamar;
    }

    public PemilikKost getPemilik() {
        return pemilik;
    }

    public void setPemilik(PemilikKost pemilik) {
        this.pemilik = pemilik;
    }

    public KategoriKamar getKategori() {
        return kategori;
    }

    public void setKategori(KategoriKamar kategori) {
        this.kategori = kategori;
    }

    public String getNomorKamar() {
        return nomorKamar;
    }

    public void setNomorKamar(String nomorKamar) {
        this.nomorKamar = nomorKamar;
    }

    public String getStatusKamar() {
        return statusKamar;
    }

    public void setStatusKamar(String statusKamar) {
        this.statusKamar = statusKamar;
    }

    public double getHarga() {
        return harga;
    }

    public void setHarga(double harga) {
        this.harga = harga;
    }

    public String getFasilitas() {
        return fasilitas;
    }

    public void setFasilitas(String fasilitas) {
        this.fasilitas = fasilitas;
    }

    public abstract double hitungBiayaBulanan();

    @Override
    public String toString() {
        String kat = (kategori != null) ? kategori.getNamaKategori() : "-";
        return nomorKamar + " - " + kat + " (" + statusKamar + ")";
    }
}
